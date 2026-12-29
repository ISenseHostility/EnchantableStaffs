package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellTargets;
import isensehostility.enchantable_staffs.spell.Spells;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * Lightning from a staff does not strike anyone its caster must spare (see {@link SpellTargets#isProtected}):
 * lightning damage names no attacker, so the PvP setting would not stop it otherwise.
 */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {
    // The second lookup in tick() picks who gets struck; the first only gathers bystanders for the Surge Protector advancement.
    @ModifyArg(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
            ordinal = 1), index = 2)
    private Predicate<? super Entity> enchantableStaffs$spareProtected(Predicate<? super Entity> struck) {
        LightningBolt self = (LightningBolt) (Object) this;
        ServerPlayer caster = self.getCause();
        if (caster == null || !Spells.isSpellEntity(self)) {
            return struck;
        }
        return entity -> {
            if (!struck.test(entity) || SpellTargets.isProtected(caster, entity)) {
                return false;
            }
            if (entity instanceof LivingEntity living) {
                SpellTargets.onIndirectHit(caster, living); // it is about to be struck
            }
            return true;
        };
    }
}
