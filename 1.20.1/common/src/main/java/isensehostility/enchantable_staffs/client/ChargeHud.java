package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.item.StaffItem;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * Charge readout above the hotbar while a staff is held: a label and a thin bar,
 * coloured red / yellow / green and aqua when full.
 */
public final class ChargeHud {
    private static final int BAR_WIDTH = 81;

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
        if (!(player.getMainHandItem().getItem() instanceof StaffItem) && !(player.getOffhandItem().getItem() instanceof StaffItem)) {
            return;
        }

        int charge = ClientHooks.getCharge();
        int max = Math.max(1, ClientHooks.getMaxCharge());
        ChatFormatting color = colorFor(charge, max);

        GuiGraphics graphics = event.getGuiGraphics();
        Font font = minecraft.font;
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        int y = height - (player.isCreative() ? 64 : 78) - (player.getAbsorptionAmount() > 0 ? 10 : 0);

        Component label = Component.translatable("hud.enchantable_staffs.charge", charge, max).withStyle(color);
        graphics.drawString(font, label, (width - font.width(label)) / 2, y - 9, 0xFFFFFF, true);

        int x = (width - BAR_WIDTH) / 2;
        int barY = y + 1;
        int filled = (int) ((long) BAR_WIDTH * Math.min(charge, max) / max);
        graphics.fill(x - 1, barY - 1, x + BAR_WIDTH + 1, barY + 3, 0xC0101020);
        graphics.fill(x, barY, x + BAR_WIDTH, barY + 2, 0xFF2A2A40);
        if (filled > 0) {
            int rgb = color.getColor() != null ? color.getColor() : 0xFFFFFF;
            graphics.fill(x, barY, x + filled, barY + 2, 0xFF000000 | rgb);
        }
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
