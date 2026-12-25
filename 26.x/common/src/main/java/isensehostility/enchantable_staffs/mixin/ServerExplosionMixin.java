package isensehostility.enchantable_staffs.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import isensehostility.enchantable_staffs.spell.SpellExplosions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Explosions from a staff leave out those their caster must spare (see {@link SpellExplosions}).
 */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {
    @Shadow
    @Final
    private Entity source;

    // "*": every method with this name. NeoForge moves the code to an overload and leaves a method that calls it.
    @ModifyExpressionValue(method = "hurtEntities*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"))
    private List<Entity> enchantableStaffs$spareProtected(List<Entity> inRange) {
        return SpellExplosions.affected(this.source, inRange);
    }
}
