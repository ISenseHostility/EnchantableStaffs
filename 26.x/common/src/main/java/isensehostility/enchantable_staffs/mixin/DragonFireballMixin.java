package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draconic Fireball explodes on impact (and only on impact, never on chunk unload).
 */
@Mixin(DragonFireball.class)
public abstract class DragonFireballMixin {
    @Inject(method = "onHit", at = @At("HEAD"))
    private void enchantableStaffs$explode(HitResult result, CallbackInfo ci) {
        DragonFireball self = (DragonFireball) (Object) this;
        if (self.level().isClientSide()) {
            return;
        }
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() == self.getOwner()) {
            return;
        }
        Spells.explodeDraconicFireball(self);
    }

    /** The breath it leaves spares who the caster must spare, like the explosion (see SpellTargets#isSpared). */
    @ModifyArg(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private Entity enchantableStaffs$markBreath(Entity breath) {
        if (Spells.isSpellEntity((DragonFireball) (Object) this)) {
            Spells.markSpellEntity(breath);
        }
        return breath;
    }
}
