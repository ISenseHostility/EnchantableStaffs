package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.charge.StaffStats;
import isensehostility.enchantable_staffs.item.ScrollItem;
import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import isensehostility.enchantable_staffs.spell.WarpPoint;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * What a staff adds (max charge, regeneration, spell cost and range), that scrolls can be cast, and the point of a
 * Warp staff or scroll are always shown.
 * Hold Shift for elements, charge cost and modifier (with what it does); hold Ctrl for the easter eggs.
 * A staff whose spell costs more than the player's maximum charge always says so; a scroll, which needs no charge
 * to cast, only on Shift.
 */
final class StaffTooltips {
    private StaffTooltips() {
    }

    static void append(ItemStack stack, List<Component> tooltip, boolean showModifier) {
        appendStats(stack, tooltip);
        SpellType type = SpellEnchantments.getSpell(stack);
        boolean scroll = stack.getItem() instanceof ScrollItem;
        boolean castable = !scroll || ScrollItem.isCastable();
        if (scroll && castable && type != null && type.isEnabled()) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.scroll_cast").withStyle(ChatFormatting.GRAY));
        }
        if (type == SpellType.WARP && castable) {
            appendWarpPoint(stack, tooltip);
        }
        StaffModifier modifier = showModifier ? StaffModifier.get(stack) : StaffModifier.NONE;
        if (type == null && modifier == StaffModifier.NONE) {
            return;
        }

        Player player = Minecraft.getInstance().player;
        int cost = type == null ? 0 : player != null ? ClientHooks.getSpellCost(player, stack, type) : StaffStats.reduceCost(type.getBaseChargeCost(), stack);
        int maxCharge = ClientHooks.getMaxCharge(); // 0 until the server has sent it
        Component tooExpensive = type != null && maxCharge > 0 && cost > maxCharge
                ? Component.translatable("tooltip.enchantable_staffs.max_charge_too_low", cost, maxCharge).withStyle(ChatFormatting.RED)
                : null;

        if (!Screen.hasShiftDown()) {
            if (tooExpensive != null && !scroll) {
                tooltip.add(tooExpensive);
            }
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        if (type != null) {
            for (Element element : type.getElements()) {
                tooltip.add(element.getDisplayName().withStyle(element.getColor(), ChatFormatting.BOLD));
            }
            tooltip.add(Component.translatable(scroll ? "tooltip.enchantable_staffs.charge_cost_on_staff" : "tooltip.enchantable_staffs.charge_cost", cost).withStyle(ChatFormatting.AQUA));
            if (tooExpensive != null) {
                tooltip.add(tooExpensive);
            }
            if (!type.isEnabled()) {
                tooltip.add(Component.translatable("tooltip.enchantable_staffs.disabled").withStyle(ChatFormatting.RED));
            }
            if (type.getSpecialTooltip() != null && Screen.hasControlDown()) {
                tooltip.add(Component.translatable(type.getSpecialTooltip()).withStyle(type.getSpecialTooltipColor(), ChatFormatting.ITALIC));
            }
        }

        if (modifier != StaffModifier.NONE) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.modifier", modifier.getDisplayName())
                    .withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
            tooltip.add(Component.literal(" ").append(Component.translatable(modifier.getDescriptionKey())).withStyle(ChatFormatting.GRAY));
        }
    }

    /** Where a Warp staff takes you, or how to set that. Another player's point stays private. */
    private static void appendWarpPoint(ItemStack stack, List<Component> tooltip) {
        WarpPoint point = stack.get(ModComponents.warpPoint());
        Player player = Minecraft.getInstance().player;
        if (point == null) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.warp_unset").withStyle(ChatFormatting.GRAY));
        } else if (player != null && !player.getUUID().equals(point.owner())) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.warp_not_owner").withStyle(ChatFormatting.RED));
        } else {
            BlockPos pos = BlockPos.containing(point.position());
            ResourceLocation dimension = point.dimension().location();
            Component dimensionName = Component.translatableWithFallback(
                    "dimension." + dimension.getNamespace() + "." + dimension.getPath(), dimension.toString());
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.warp_point", pos.getX(), pos.getY(), pos.getZ(), dimensionName)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    /** Like vanilla attribute lines: what the staff gives while carried, and to the spells it casts. */
    private static void appendStats(ItemStack stack, List<Component> tooltip) {
        if (StaffStats.tier(stack) == null) {
            return;
        }
        int maxCharge = StaffStats.maxChargeBonus(stack);
        int regeneration = StaffStats.regenerationBonus(stack);
        if (maxCharge > 0 || regeneration > 0) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.when_carried").withStyle(ChatFormatting.GRAY));
            if (maxCharge > 0) {
                tooltip.add(stat("max_charge", maxCharge));
            }
            if (regeneration > 0) {
                tooltip.add(stat("regeneration", regeneration));
            }
        }
        int costReduction = StaffStats.costReduction(stack);
        int range = StaffStats.rangeBonus(stack);
        if (costReduction > 0 || range > 0) {
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.when_casting").withStyle(ChatFormatting.GRAY));
            if (costReduction > 0) {
                tooltip.add(stat("spell_cost", costReduction));
            }
            if (range > 0) {
                tooltip.add(stat("spell_range", range));
            }
        }
    }

    private static Component stat(String name, int value) {
        return Component.literal(" ").append(Component.translatable("tooltip.enchantable_staffs.stat." + name, value)).withStyle(ChatFormatting.BLUE);
    }
}
