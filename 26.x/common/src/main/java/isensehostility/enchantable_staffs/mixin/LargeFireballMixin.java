package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A Fireball spell breaks blocks and starts fires as the spellsBreakBlocks config option and the caster's
 * build rights say, not as the mobGriefing game rule does for ghast fireballs.
 */
@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {
    // The explosion is in onHit up to 26.3, and in its own explode(ServerLevel) method from 26.4.
    private static final String EXPLODE = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)V";

    @ModifyArg(method = {"onHit", "explode"}, at = @At(value = "INVOKE", target = EXPLODE), index = 5)
    private boolean enchantableStaffs$spellFire(boolean fire) {
        LargeFireball self = (LargeFireball) (Object) this;
        return Spells.isSpellEntity(self) ? Spells.mayBreakBlocks(self) : fire;
    }

    @ModifyArg(method = {"onHit", "explode"}, at = @At(value = "INVOKE", target = EXPLODE), index = 6)
    private Level.ExplosionInteraction enchantableStaffs$spellBlocks(Level.ExplosionInteraction interaction) {
        LargeFireball self = (LargeFireball) (Object) this;
        if (!Spells.isSpellEntity(self)) {
            return interaction;
        }
        return Spells.mayBreakBlocks(self) ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE;
    }
}
