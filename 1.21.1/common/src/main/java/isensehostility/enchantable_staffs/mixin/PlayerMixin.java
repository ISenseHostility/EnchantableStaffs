package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.entity.AttackStrengthTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records how charged a melee attack is before vanilla resets the attack strength, for Envy.
 */
@Mixin(Player.class)
public abstract class PlayerMixin implements AttackStrengthTracker {
    @Unique
    private float enchantableStaffs$attackStrength = 1.0F;

    @Unique
    private long enchantableStaffs$attackTick = Long.MIN_VALUE;

    @Inject(method = "attack", at = @At("HEAD"))
    private void enchantableStaffs$recordAttackStrength(Entity target, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        this.enchantableStaffs$attackStrength = self.getAttackStrengthScale(0.5F);
        this.enchantableStaffs$attackTick = self.level().getGameTime();
    }

    @Override
    public float enchantableStaffs$getAttackStrength() {
        return this.enchantableStaffs$attackTick == ((Player) (Object) this).level().getGameTime() ? this.enchantableStaffs$attackStrength : 1.0F;
    }
}
