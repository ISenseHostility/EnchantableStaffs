package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.spell.SpellTargets;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Evoker fangs, projectiles and dragon's breath from a staff can't hurt anyone their caster must spare
 * (see {@link SpellTargets#isSpared}). Vanilla only looks at teams, and only for some of them.
 * Neither can friendly mobs hurt players, pets and each other ({@link FriendlyMobs#isSpared}).
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "isInvulnerableToBase", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$spareProtected(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (SpellTargets.isSpared(source, (Entity) (Object) this) || FriendlyMobs.isSpared(source, (Entity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
