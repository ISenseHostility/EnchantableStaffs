package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A Wither Skull spell breaks blocks as the spellsBreakBlocks config option and the caster's build rights
 * say, not as the mobGriefing game rule does for the Wither's skulls.
 */
@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin {
    // The explosion is in onHit up to 26.3, and in its own explode() method from 26.4.
    private static final String EXPLODE = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)V";

    @ModifyArg(method = {"onHit", "explode"}, at = @At(value = "INVOKE", target = EXPLODE), index = 6)
    private Level.ExplosionInteraction enchantableStaffs$spellBlocks(Level.ExplosionInteraction interaction) {
        WitherSkull self = (WitherSkull) (Object) this;
        if (!Spells.isSpellEntity(self)) {
            return interaction;
        }
        return Spells.mayBreakBlocks(self) ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE;
    }
}
