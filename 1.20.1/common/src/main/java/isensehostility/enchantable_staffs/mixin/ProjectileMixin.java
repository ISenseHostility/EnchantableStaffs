package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ice Shard: a snowball underneath, which does its own damage here. Snowballs call this first, and the
 * nothing they do themselves afterwards has no effect on whatever was just hurt.
 */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void enchantableStaffs$iceShard(EntityHitResult result, CallbackInfo ci) {
        Spells.hitWithIceShard((Projectile) (Object) this, result.getEntity());
    }
}
