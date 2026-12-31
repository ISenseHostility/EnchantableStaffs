package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/**
 * Who a harmful spell (breath, lightning, fangs, projectiles, explosions, Frost Nova, Entangle, Glow, Turn Undead) leaves alone, and who a
 * healing spell helps.
 */
public final class SpellTargets {
    /** For how many ticks a kill by fire, cold or lightning counts as the caster's: longer than either lasts. */
    private static final int KILL_CREDIT = 200;

    private SpellTargets() {
    }

    /**
     * Whether a harmful spell cast by {@code caster} must spare {@code target}: the caster, players the
     * caster may not hurt (PvP off, or a team without friendly fire), teammates, the caster's own pets,
     * what the caster is riding, and friendly summons.
     */
    public static boolean isProtected(ServerPlayer caster, Entity target) {
        if (target == caster) {
            return true;
        }
        if (target instanceof Player player) {
            return !caster.canHarmPlayer(player);
        }
        if (caster.isAlliedTo(target) || target.isAlliedTo(caster)) {
            return true;
        }
        // By id: the caster is a new entity after a respawn, and getOwner() only finds those in the same level.
        if (target instanceof OwnableEntity ownable && ownable.getOwnerReference() != null && ownable.getOwnerReference().matches(caster)) {
            return true;
        }
        // Camels, pigs and striders, among others, have no owner.
        return FriendlyMobs.isFriendly(target) || target.hasIndirectPassenger(caster);
    }

    /**
     * Whether {@code target} must not take this damage, because it comes from something a staff made (evoker fangs,
     * an ice shard, fireball or wither skull, dragon's breath) and its caster must spare the target. The caster is not spared:
     * what they made hurts them as it would in vanilla.
     */
    public static boolean isSpared(DamageSource source, Entity target) {
        Entity direct = source.getDirectEntity();
        return direct != null && source.getEntity() instanceof ServerPlayer caster && direct != caster && target != caster
                && Spells.isSpellEntity(direct) && isProtected(caster, target);
    }

    /** Whether this damage comes from a spell: from something a staff made, or an explosion that names its caster as the source. */
    public static boolean isSpell(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct != null && (Spells.isSpellEntity(direct) || SpellExplosions.isCasting(direct));
    }

    /**
     * After a spell hit {@code target}: the caster's pets and summons go after it, as after a melee hit. When a
     * spell hits several creatures at once, monsters come before bystanders.
     */
    public static void onHit(ServerPlayer caster, LivingEntity target) {
        if (target instanceof ArmorStand || isProtected(caster, target)) {
            return;
        }
        LivingEntity last = caster.getLastHurtMob();
        if (last instanceof Enemy && !(target instanceof Enemy) && last.isAlive() && caster.getLastHurtMobTimestamp() == caster.tickCount) {
            return;
        }
        caster.setLastHurtMob(target);
    }

    /**
     * {@link #onHit} for fire, cold and lightning. That damage names no attacker, so this also credits the caster if
     * the target dies of it soon: otherwise it would drop no experience, nor what only players get.
     */
    public static void onIndirectHit(ServerPlayer caster, LivingEntity target) {
        if (!isProtected(caster, target)) {
            ((StaffHitTracker) target).enchantableStaffs$creditKill(caster, KILL_CREDIT);
            onHit(caster, target);
        }
    }

    /**
     * Whether Area Heal and Healing Ray help {@code target}: everyone but monsters and whatever is attacking the
     * caster. The caster's own pets and friendly summons are always healed, monsters or not.
     */
    public static boolean isHealable(ServerPlayer caster, LivingEntity target) {
        if (target instanceof Player || isProtected(caster, target)) {
            return true;
        }
        return !(target instanceof Enemy) && !(target instanceof Mob mob && mob.getTarget() == caster);
    }
}
