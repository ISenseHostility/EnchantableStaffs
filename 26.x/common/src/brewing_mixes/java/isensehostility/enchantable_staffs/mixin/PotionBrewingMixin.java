package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.registry.ModBrewing;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the charge potion recipes wherever the game builds its brewing table.
 * Every loader runs the vanilla mixes, so this one hook covers all of them.
 */
@Mixin(PotionBrewing.class)
public abstract class PotionBrewingMixin {
    @Inject(method = "addVanillaMixes", at = @At("TAIL"))
    private static void enchantableStaffs$addChargePotions(PotionBrewing.Builder builder, CallbackInfo ci) {
        ModBrewing.register(builder);
    }
}
