package isensehostility.enchantable_staffs.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * An instant effect (like Instant Health), for Minecraft 26.1 to 26.1.2: the vanilla base class and its
 * method are spelled differently from 26.2 on. Subclasses implement {@link #applyInstant}.
 */
public abstract class InstantEffect extends InstantenousMobEffect {
    protected InstantEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /** Applies the effect once, when a potion is drunk or the effect is given with a command. */
    protected abstract void applyInstant(ServerLevel level, LivingEntity entity, int amplifier);

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        applyInstant(level, entity, amplifier);
        return true;
    }

    @Override
    public void applyInstantenousEffect(ServerLevel level, @Nullable Entity source, @Nullable Entity indirectSource, LivingEntity entity, int amplifier, double health) {
        applyInstant(level, entity, amplifier);
    }
}
