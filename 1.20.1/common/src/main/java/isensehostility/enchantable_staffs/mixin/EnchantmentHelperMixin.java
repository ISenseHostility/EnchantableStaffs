package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.charge.StaffBonusEnchantment;
import isensehostility.enchantable_staffs.item.SpellHolder;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.spell.MagicalStrengtheningEnchantment;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Spells and staff enchantments use a placeholder vanilla category, so the enchanting table
 * list is rebuilt for them here: only staffs, scrolls and books get (enabled) spells, only
 * staffs and books get staff enchantments, and the weapon-only Magical Strengthening never
 * shows up.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void enchantableStaffs$fixSpells(int power, ItemStack stack, boolean allowTreasure, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> results = cir.getReturnValue();
        results.removeIf(instance -> instance.enchantment instanceof SpellEnchantment
                || instance.enchantment instanceof MagicalStrengtheningEnchantment
                || instance.enchantment instanceof StaffBonusEnchantment);

        boolean book = stack.is(Items.BOOK);
        if (book || stack.getItem() instanceof SpellHolder) {
            for (DeferredObject<Enchantment> holder : ModEnchantments.SPELLS.values()) {
                enchantableStaffs$offer(results, holder.get(), power, stack, book, allowTreasure);
            }
        }
        if (book || stack.getItem() instanceof StaffItem) {
            for (DeferredObject<Enchantment> holder : ModEnchantments.STAFF.values()) {
                enchantableStaffs$offer(results, holder.get(), power, stack, book, allowTreasure);
            }
        }
    }

    /** Adds the highest level of {@code enchantment} the power allows, like vanilla does. */
    private static void enchantableStaffs$offer(List<EnchantmentInstance> results, Enchantment enchantment, int power, ItemStack stack,
                                                boolean book, boolean allowTreasure) {
        if (!enchantment.isDiscoverable() || enchantment.isTreasureOnly() && !allowTreasure || !book && !enchantment.canEnchant(stack)) {
            return;
        }
        for (int level = enchantment.getMaxLevel(); level >= enchantment.getMinLevel(); level--) {
            if (power >= enchantment.getMinCost(level) && power <= enchantment.getMaxCost(level)) {
                results.add(new EnchantmentInstance(enchantment, level));
                return;
            }
        }
    }
}
