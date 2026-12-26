package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffClientConfig;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

/**
 * Charge readout, normally while a staff is held: a label and a thin bar, coloured red / yellow / green
 * and aqua when full. The bar marks what the held staff's spell costs, and the label names the
 * element Elemental Efficiency picked while it lasts. Where it goes and when it shows is up to
 * the client config ({@link StaffClientConfig.Hud}).
 */
public final class ChargeHud {
    private static final int BAR_WIDTH = 81;
    /** Label (9 pixels), then the bar with its frame and the cost mark. */
    private static final int HEIGHT = 14;
    private static final int MARGIN = 4;

    private ChargeHud() {
    }

    public static void onGuiDraw(GuiDrawEvent.Post event) {
        if (event.getElement() != GuiDrawEvent.Element.ALL) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isSpectator()) {
            return;
        }
        StaffClientConfig.Hud config = ModConfig.client().hud;
        ItemStack staff = heldStaff(player);
        if (staff == null && !isShownWithoutStaff(config)) {
            return;
        }

        int charge = ClientHooks.getCharge();
        int max = Math.max(1, ClientHooks.getMaxCharge());
        ChatFormatting color = colorFor(charge, max);

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        Component label = withEfficientElement(player, config,
                Component.translatable("hud.enchantable_staffs.charge", charge, max).withStyle(color));
        int blockWidth = Math.max(BAR_WIDTH, font.width(label));

        StaffClientConfig.HudPosition position = config.position != null ? config.position : StaffClientConfig.HudPosition.ABOVE_HOTBAR;
        int left;
        int top;
        switch (position) {
            case TOP_LEFT -> {
                left = MARGIN;
                top = MARGIN;
            }
            case TOP_RIGHT -> {
                left = width - MARGIN - blockWidth;
                top = MARGIN;
            }
            case BOTTOM_LEFT -> {
                left = MARGIN;
                top = height - MARGIN - HEIGHT;
            }
            case BOTTOM_RIGHT -> {
                left = width - MARGIN - blockWidth;
                top = height - MARGIN - HEIGHT;
            }
            default -> {
                left = (width - blockWidth) / 2;
                top = aboveHotbarTop(player, height);
            }
        }
        left += config.offsetX;
        top += config.offsetY;

        int labelX = align(position, left, blockWidth, font.width(label));
        graphics.drawString(font, label, labelX, top, 0xFFFFFF, true);

        int x = align(position, left, blockWidth, BAR_WIDTH);
        int barY = top + 10;
        int filled = scale(Math.min(charge, max), max);
        graphics.fill(x - 1, barY - 1, x + BAR_WIDTH + 1, barY + 3, 0xC0101020);
        graphics.fill(x, barY, x + BAR_WIDTH, barY + 2, 0xFF2A2A40);
        if (filled > 0) {
            int rgb = color.getColor() != null ? color.getColor() : 0xFFFFFF;
            graphics.fill(x, barY, x + filled, barY + 2, 0xFF000000 | rgb);
        }

        SpellEnchantment spell = staff != null ? SpellEnchantment.getSpell(staff) : null;
        SpellType type = spell == null ? null : spell.getType();
        if (config.showSpellCost && type != null && !player.getAbilities().instabuild) {
            int cost = ClientHooks.getSpellCost(player, staff, type);
            if (cost > 0 && cost <= max) {
                int costX = scale(cost, max);
                if (cost <= charge) {
                    // The part of the charge this cast would use.
                    graphics.fill(x + scale(Math.min(charge, max) - cost, max), barY, x + filled, barY + 2, 0x90FFFFFF);
                } else {
                    // The charge still missing.
                    graphics.fill(x + filled, barY, x + costX, barY + 2, 0xFF6A2020);
                }
                graphics.fill(x + costX - 1, barY - 2, x + costX, barY + 4, cost <= charge ? 0xFFFFFFFF : 0xFFFF5555);
            }
        }
    }

    /** While Elemental Efficiency lasts: the element it makes cheaper and by how much, after the charge. */
    private static Component withEfficientElement(LocalPlayer player, StaffClientConfig.Hud config, Component charge) {
        MobEffectInstance efficiency = player.getEffect(ModEffects.ELEMENTAL_EFFICIENCY.get());
        Element element = ClientHooks.getEfficientElement();
        if (!config.showEfficientElement || efficiency == null || element == null) {
            return charge;
        }
        int percent = ChargeManager.efficiencyPercent(efficiency);
        return Component.empty().append(charge).append(" ")
                .append(Component.translatable("hud.enchantable_staffs.efficient_element", element.getDisplayName(), percent).withStyle(element.getColor()));
    }

    private static boolean isShownWithoutStaff(StaffClientConfig.Hud config) {
        int max = ClientHooks.getMaxCharge();
        if (max <= 0 || config.visibility == null) {
            return false; // the server hasn't sent the charge (yet)
        }
        return switch (config.visibility) {
            case HOLDING_STAFF -> false;
            case NOT_FULL -> ClientHooks.getCharge() < max;
            case ALWAYS -> true;
        };
    }

    /** The staff in the main hand, else the off hand; one with a spell wins over one without. */
    private static ItemStack heldStaff(LocalPlayer player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean mainStaff = main.getItem() instanceof StaffItem;
        boolean offStaff = off.getItem() instanceof StaffItem;
        if (mainStaff && (SpellEnchantment.getSpell(main) != null || !offStaff)) {
            return main;
        }
        return offStaff ? off : mainStaff ? main : null;
    }

    /**
     * Top of the readout above the hotbar: above the action bar text, and higher when
     * extra rows of hearts (health boost, absorption) would reach it.
     */
    private static int aboveHotbarTop(LocalPlayer player, int height) {
        int barTop = height - 87;
        if (player.isCreative()) {
            return height - 73;
        }
        float maxHealth = Math.max(player.getMaxHealth(), player.getHealth());
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        int rows = Mth.ceil((maxHealth + absorption) / 2.0F / 10.0F);
        int rowShift = Math.max(10 - (rows - 2), 3);
        int statusTop = height - 39 - (rows - 1) * rowShift - (player.getArmorValue() > 0 ? 10 : 0);
        return Math.min(barTop, statusTop - 1 - HEIGHT);
    }

    private static int align(StaffClientConfig.HudPosition position, int left, int blockWidth, int width) {
        return switch (position) {
            case TOP_LEFT, BOTTOM_LEFT -> left;
            case TOP_RIGHT, BOTTOM_RIGHT -> left + blockWidth - width;
            default -> left + (blockWidth - width) / 2;
        };
    }

    private static int scale(int value, int max) {
        return (int) ((long) BAR_WIDTH * value / max);
    }

    static ChatFormatting colorFor(int charge, int max) {
        if (charge >= max) {
            return ChatFormatting.AQUA;
        }
        if (charge * 3 <= max) {
            return ChatFormatting.RED;
        }
        if (charge * 3 <= max * 2) {
            return ChatFormatting.YELLOW;
        }
        return ChatFormatting.GREEN;
    }
}
