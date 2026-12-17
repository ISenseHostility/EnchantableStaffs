package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

/**
 * Spells switched off in the config never come out of an enchanting table or
 * an enchant-with-levels loot function, books included.
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void enchantableStaffs$dropDisabledSpells(int power, ItemStack stack, Stream<Holder<Enchantment>> possible,
                                                             CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        cir.getReturnValue().removeIf(instance -> SpellEnchantments.isDisabledSpell(instance.enchantment()));
    }
}
