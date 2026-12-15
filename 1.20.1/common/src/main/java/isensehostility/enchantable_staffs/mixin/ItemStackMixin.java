package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.MagicalStrengtheningEnchantment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Strips Magical Strengthening from a weapon once its time is up.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "inventoryTick", at = @At("HEAD"))
    private void enchantableStaffs$expireStrengthening(Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
        if (!level.isClientSide) {
            MagicalStrengtheningEnchantment.tickExpiry((ItemStack) (Object) this, level);
        }
    }
}
