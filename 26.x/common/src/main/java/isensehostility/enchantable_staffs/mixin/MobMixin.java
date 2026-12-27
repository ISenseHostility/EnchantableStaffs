package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps summoned and converted monsters friendly (see {@link FriendlyMobs}) and out of the sun's reach.
 */
@Mixin(Mob.class)
public abstract class MobMixin {
    /**
     * Their own goals only pick monsters, but others set targets too: a zombie that gets hit calls every zombie
     * around for help, and yours would come for you.
     */
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$staysFriendly(LivingEntity target, CallbackInfo ci) {
        if (target != null && FriendlyMobs.isFriendly((Mob) (Object) this) && !FriendlyMobs.mayTarget(target)) {
            ci.cancel();
        }
    }

    /** A zombie that drowns or a skeleton that freezes becomes a new entity, which knows nothing of its summoner. */
    // "*": every overload. The shorter one calls the other, and doing this twice changes nothing.
    @Inject(method = "convertTo*", at = @At("RETURN"))
    private void enchantableStaffs$staysFriendlyWhenConverted(CallbackInfoReturnable<Mob> cir) {
        Mob converted = cir.getReturnValue();
        if (converted != null) {
            FriendlyMobs.onConverted((Mob) (Object) this, converted);
        }
    }

    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$noSunburn(CallbackInfoReturnable<Boolean> cir) {
        if (FriendlyMobs.isFriendly((Mob) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
