package isensehostility.enchantable_staffs.effect;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Rooted to the spot: no walking, jumping or flying, but free to turn, hit and shoot.
 */
public class EntangledEffect extends MobEffect {
    public EntangledEffect() {
        super(MobEffectCategory.HARMFUL, 0x4F7A28);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, "6d0f1c52-7f0e-4c3a-9a51-2f6f1f8f3b01", -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, "6d0f1c52-7f0e-4c3a-9a51-2f6f1f8f3b02", -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        // Only horses have this one here: LivingEntityMixin keeps everyone else from jumping.
        addAttributeModifier(Attributes.JUMP_STRENGTH, "6d0f1c52-7f0e-4c3a-9a51-2f6f1f8f3b03", -1.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        // Knockback, and mobs that push themselves around without their movement speed (ghasts, phantoms).
        // Players move on their own client, where the attributes above and LivingEntityMixin are enough.
        if (!(entity instanceof Player)) {
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(0.0D, Math.min(motion.y, 0.0D), 0.0D);
        }
        if (entity.tickCount % 10 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()),
                    entity.getX(), entity.getY() + 0.1D, entity.getZ(), 6, entity.getBbWidth() / 2.0D, 0.1D, entity.getBbWidth() / 2.0D, 0.0D);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
