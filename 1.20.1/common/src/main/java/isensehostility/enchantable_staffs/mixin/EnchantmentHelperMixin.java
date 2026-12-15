package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.item.SpellHolder;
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
 * Spells use a placeholder vanilla category, so the enchanting table list is
 * rebuilt for them here: only staffs, scrolls and books get (enabled) spells,
 * and the weapon-only Magical Strengthening never shows up.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void enchantableStaffs$fixSpells(int power, ItemStack stack, boolean allowTreasure, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        List<EnchantmentInstance> results = cir.getReturnValue();
        results.removeIf(instance -> instance.enchantment instanceof SpellEnchantment || instance.enchantment instanceof MagicalStrengtheningEnchantment);

        boolean book = stack.is(Items.BOOK);
        if (!book && !(stack.getItem() instanceof SpellHolder)) {
            return;
        }
        for (DeferredObject<Enchantment> holder : ModEnchantments.SPELLS.values()) {
            Enchantment spell = holder.get();
            if (!spell.isDiscoverable() || spell.isTreasureOnly() && !allowTreasure || !book && !spell.canEnchant(stack)) {
                continue;
            }
            for (int level = spell.getMaxLevel(); level >= spell.getMinLevel(); level--) {
                if (power >= spell.getMinCost(level) && power <= spell.getMaxCost(level)) {
                    results.add(new EnchantmentInstance(spell, level));
                    break;
                }
            }
        }
    }
}
