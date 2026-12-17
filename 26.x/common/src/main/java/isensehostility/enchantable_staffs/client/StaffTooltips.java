package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * Hold Shift for elements, charge cost and modifier; hold Ctrl for the easter eggs.
 */
final class StaffTooltips {
    private StaffTooltips() {
    }

    static void append(ItemStack stack, Consumer<Component> tooltip, boolean showModifier) {
        SpellType type = SpellEnchantments.getSpell(stack);
        StaffModifier modifier = showModifier ? StaffModifier.get(stack) : StaffModifier.NONE;
        if (type == null && modifier == StaffModifier.NONE) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.hasShiftDown()) {
            tooltip.accept(Component.translatable("tooltip.enchantable_staffs.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        if (type != null) {
            for (Element element : type.getElements()) {
                tooltip.accept(element.getDisplayName().withStyle(element.getColor(), ChatFormatting.BOLD));
            }
            Player player = minecraft.player;
            int cost = player != null ? ClientHooks.getSpellCost(player, type) : type.getBaseChargeCost();
            tooltip.accept(Component.translatable("tooltip.enchantable_staffs.charge_cost", cost).withStyle(ChatFormatting.AQUA));
            if (!type.isEnabled()) {
                tooltip.accept(Component.translatable("tooltip.enchantable_staffs.disabled").withStyle(ChatFormatting.RED));
            }
            if (type.getSpecialTooltip() != null && minecraft.hasControlDown()) {
                tooltip.accept(Component.translatable(type.getSpecialTooltip()).withStyle(type.getSpecialTooltipColor(), ChatFormatting.ITALIC));
            }
        }

        if (modifier != StaffModifier.NONE) {
            tooltip.accept(Component.translatable("tooltip.enchantable_staffs.modifier", modifier.getDisplayName())
                    .withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC));
        }
    }
}
