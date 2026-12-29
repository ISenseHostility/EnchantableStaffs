package isensehostility.enchantable_staffs.spell;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps spell explosions (Explosion, Fireball, Draconic Fireball, Wither Skull) from hurting or throwing around
 * those their caster must spare (see {@link SpellTargets#isProtected}). The caster gets no such protection:
 * a Fireball at your feet still hurts.
 */
public final class SpellExplosions {
    /** Who is casting the explosion about to go off, for explosions whose source is the caster. Server thread only. */
    private static ServerPlayer casting;

    private SpellExplosions() {
    }

    /** Runs {@code explosion}, which must name {@code caster} as its source, as a spell of theirs. */
    public static void explode(Entity caster, Runnable explosion) {
        casting = caster instanceof ServerPlayer player ? player : null;
        try {
            explosion.run();
        } finally {
            casting = null;
        }
    }

    /** Whether an explosion going off right now is a spell of {@code entity}. */
    static boolean isCasting(Entity entity) {
        return casting != null && entity == casting;
    }

    /** What an explosion from {@code source} affects, out of everything within its range. Called from the explosion mixin. */
    public static List<Entity> affected(Entity source, List<Entity> inRange) {
        ServerPlayer caster = casterOf(source);
        if (caster == null) {
            return inRange;
        }
        List<Entity> affected = new ArrayList<>(inRange);
        affected.removeIf(entity -> entity != caster && SpellTargets.isProtected(caster, entity));
        return affected;
    }

    private static ServerPlayer casterOf(Entity source) {
        if (source == null) {
            return null;
        }
        if (source == casting) {
            return casting;
        }
        return source instanceof Projectile projectile && Spells.isSpellEntity(source) && projectile.getOwner() instanceof ServerPlayer owner
                ? owner : null;
    }
}
