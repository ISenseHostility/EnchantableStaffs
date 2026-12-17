package isensehostility.enchantable_staffs.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Breathe under water, suffocate on land.
 */
public class GillsEffect extends MobEffect {
    public GillsEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x3FA8C8);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.isEyeInFluid(FluidTags.WATER)) {
            entity.setAirSupply(entity.getMaxAirSupply());
        } else {
            entity.hurtServer(level, entity.damageSources().dryOut(), 1.0F);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = 50 >> amplifier;
        return interval <= 0 || duration % interval == 0;
    }
}
