package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Hold Shift for elements, charge cost and modifier; hold Ctrl for the easter eggs.
 * A spell that costs more than the player's maximum charge always says so.
 */
final class StaffTooltips {
    private StaffTooltips() {
    }

    static void append(ItemStack stack, List<Component> tooltip, boolean showModifier) {
        SpellEnchantment spell = SpellEnchantment.getSpell(stack);
        StaffModifier modifier = showModifier ? StaffModifier.get(stack) : StaffModifier.NONE;
        if (spell == null && modifier == StaffModifier.NONE) {
            return;
        }

        SpellType type = spell == null ? null : spell.getType();
        Player player = Minecraft.getInstance().player;
        int cost = type == null ? 0 : player != null ? ClientHooks.getSpellCost(player, type) : type.getBaseChargeCost();
        int maxCharge = ClientHooks.getMaxCharge(); // 0 until the server has sent it
        Component tooExpensive = type != null && maxCharge > 0 && cost > maxCharge
                ? Component.translatable("tooltip.enchantable_staffs.max_charge_too_low", cost, maxCharge).withStyle(ChatFormatting.RED)
                : null;

        if (!Screen.hasShiftDown()) {
            if (tooExpensive != null) {
                tooltip.add(tooExpensive);
            }
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        if (type != null) {
            for (Element element : type.getElements()) {
                tooltip.add(element.getDisplayName().withStyle(element.getColor(), ChatFormatting.BOLD));
            }
            tooltip.add(Component.translatable("tooltip.enchantable_staffs.charge_cost", cost).withStyle(ChatFormatting.AQUA));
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
        }
    }
}
