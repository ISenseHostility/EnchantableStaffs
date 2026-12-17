package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.item.ScrollItem;
import isensehostility.enchantable_staffs.spell.MagicalStrengthening;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Strips Magical Strengthening from a weapon once its time is up, and only
 * lets a single scroll into the enchanting table (scrolls stack).
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void enchantableStaffs$expireStrengthening(Level level, Entity owner, EquipmentSlot slot, CallbackInfo ci) {
        if (!level.isClientSide()) {
            MagicalStrengthening.tickExpiry((ItemStack) (Object) this, level);
        }
    }

    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$singleScroll(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ScrollItem && self.getCount() != 1) {
            cir.setReturnValue(false);
        }
    }
}
