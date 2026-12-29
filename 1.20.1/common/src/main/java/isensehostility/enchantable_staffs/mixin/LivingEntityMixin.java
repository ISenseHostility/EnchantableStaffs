package isensehostility.enchantable_staffs.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Scales the knockback of a melee hit made with a staff, keeps the Envy cooldown, and keeps pets off friendly mobs.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements StaffHitTracker {
    @Shadow
    protected Player lastHurtByPlayer;

    @Shadow
    protected int lastHurtByPlayerTime;

    @Unique
    private long enchantableStaffs$staffHitTick = Long.MIN_VALUE;

    @Unique
    private long enchantableStaffs$envyDrainTick = Long.MIN_VALUE;

    @Override
    public void enchantableStaffs$markHitByStaff() {
        this.enchantableStaffs$staffHitTick = ((LivingEntity) (Object) this).level().getGameTime();
    }

    @Override
    public boolean enchantableStaffs$tryEnvyDrain(int cooldownTicks) {
        long now = ((LivingEntity) (Object) this).level().getGameTime();
        long last = this.enchantableStaffs$envyDrainTick;
        if (last != Long.MIN_VALUE && now >= last && now - last < cooldownTicks) {
            return false;
        }
        this.enchantableStaffs$envyDrainTick = now;
        return true;
    }

    @Override
    public void enchantableStaffs$creditKill(Player player, int ticks) {
        this.lastHurtByPlayer = player;
        this.lastHurtByPlayerTime = ticks;
    }

    /** Entangled: rooted to the ground. Versions with a jump strength attribute for everyone don't need this. */
    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$rooted(CallbackInfo ci) {
        if (((LivingEntity) (Object) this).hasEffect(ModEffects.ENTANGLED.get())) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "knockback(DDD)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double enchantableStaffs$staffKnockback(double strength) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (this.enchantableStaffs$staffHitTick == self.level().getGameTime()) {
            this.enchantableStaffs$staffHitTick = Long.MIN_VALUE;
            return strength * Math.max(0.0D, ModConfig.get().staff.knockback);
        }
        return strength;
    }

    /** Pets leave friendly mobs alone: wolves would hunt your own skeletons. */
    @Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$petsSpareFriendlyMobs(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (FriendlyMobs.isPet((LivingEntity) (Object) this) && FriendlyMobs.isFriendly(target)) {
            cir.setReturnValue(false);
        }
    }
}
