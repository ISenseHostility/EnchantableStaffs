package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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
}
