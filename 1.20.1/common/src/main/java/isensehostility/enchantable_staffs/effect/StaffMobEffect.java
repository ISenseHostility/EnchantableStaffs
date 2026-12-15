package isensehostility.enchantable_staffs.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Effect without per-tick behaviour (its logic lives in the charge/damage handlers).
 */
public class StaffMobEffect extends MobEffect {
    public StaffMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
