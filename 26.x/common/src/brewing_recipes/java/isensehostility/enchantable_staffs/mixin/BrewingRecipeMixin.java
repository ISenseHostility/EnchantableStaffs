package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModBrewing;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The charge potion recipes are data from 26.3 on; this keeps the chargePotions config option
 * working by making them match nothing while it is off.
 */
@Mixin(BrewingRecipe.class)
public abstract class BrewingRecipeMixin {
    @Inject(method = "matches(Lnet/minecraft/world/item/crafting/BrewingInput;)Z", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$chargePotionsSwitch(BrewingInput input, CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.get().chargePotions && ModBrewing.isChargePotion(((BrewingRecipe) (Object) this).getOutput())) {
            cir.setReturnValue(false);
        }
    }
}
