package isensehostility.enchantable_staffs.effect;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Instantly restores 250 charge per level, then causes Charge Sickness.
 * Does nothing while the drinker is already sick.
 */
public class ChargeInsertionEffect extends InstantenousMobEffect {
    public ChargeInsertionEffect() {
        super(MobEffectCategory.BENEFICIAL, 4058623);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        applyInstantenousEffect(null, null, entity, amplifier, 1.0D);
        return true;
    }

    @Override
    public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirectSource, LivingEntity entity, int amplifier, double health) {
        if (!(entity instanceof ServerPlayer player) || player.hasEffect(ModEffects.CHARGE_SICKNESS)) {
            return;
        }
        ChargeManager.addCharge(player, 250 * (amplifier + 1));
        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_SICKNESS, 600, amplifier));
    }
}
