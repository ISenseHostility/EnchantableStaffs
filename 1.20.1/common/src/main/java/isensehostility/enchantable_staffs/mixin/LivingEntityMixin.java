package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Scales the knockback of a melee hit made with a staff.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements StaffHitTracker {
    @Unique
    private long enchantableStaffs$staffHitTick = Long.MIN_VALUE;

    @Override
    public void enchantableStaffs$markHitByStaff() {
        this.enchantableStaffs$staffHitTick = ((LivingEntity) (Object) this).level().getGameTime();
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
}
