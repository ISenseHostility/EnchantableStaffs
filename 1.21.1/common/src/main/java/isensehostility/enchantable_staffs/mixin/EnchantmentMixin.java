package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Spells switched off in the config can't be put on anything: not in an
 * enchanting table, not with a book or scroll in an anvil.
 */
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = {"canEnchant", "isSupportedItem", "isPrimaryItem"}, at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$disabledSpell(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (SpellEnchantments.isDisabledSpell((Enchantment) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
