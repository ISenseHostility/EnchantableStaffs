package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/**
 * Who a harmful spell (breath, lightning, fangs, projectiles, explosions, Frost Nova, Entangle, Glow, Turn Undead) leaves alone, and who a
 * healing spell helps.
 */
public final class SpellTargets {
    private SpellTargets() {
    }

    /**
     * Whether a harmful spell cast by {@code caster} must spare {@code target}: the caster, players the
     * caster may not hurt (PvP off, or a team without friendly fire), teammates, the caster's own pets
     * and mounts, and friendly summons.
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
        return FriendlyMobs.isFriendly(target);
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
