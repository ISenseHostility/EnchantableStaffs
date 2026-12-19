package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Who a harmful spell (breath, lightning, Glow, Turn Undead, Evoker Fangs) leaves alone.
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
        if (target instanceof OwnableEntity ownable && ownable.getOwner() == caster) {
            return true;
        }
        return FriendlyMobs.isFriendly(target);
    }
}
