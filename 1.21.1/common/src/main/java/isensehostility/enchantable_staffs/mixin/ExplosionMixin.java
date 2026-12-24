package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellExplosions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Explosions from a staff leave out those their caster must spare (see {@link SpellExplosions}).
 */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private Entity source;

    // The only List in explode(): the entities in range, right after they are looked up.
    @ModifyVariable(method = "explode", at = @At("STORE"), ordinal = 0)
    private List<Entity> enchantableStaffs$spareProtected(List<Entity> inRange) {
        return SpellExplosions.affected(this.source, inRange);
    }
}
