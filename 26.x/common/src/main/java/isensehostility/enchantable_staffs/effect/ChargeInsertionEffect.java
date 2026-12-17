package isensehostility.enchantable_staffs.effect;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.compat.InstantEffect;
import isensehostility.enchantable_staffs.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/**
 * Instantly restores 250 charge per level, then causes Charge Sickness.
 * Does nothing while the drinker is already sick.
 */
public class ChargeInsertionEffect extends InstantEffect {
    public ChargeInsertionEffect() {
        super(MobEffectCategory.BENEFICIAL, 4058623);
    }

    @Override
    protected void applyInstant(ServerLevel level, LivingEntity entity, int amplifier) {
        if (!(entity instanceof ServerPlayer player) || player.hasEffect(ModEffects.CHARGE_SICKNESS)) {
            return;
        }
        ChargeManager.addCharge(player, 250 * (amplifier + 1));
        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_SICKNESS, 600, amplifier));
    }
}
