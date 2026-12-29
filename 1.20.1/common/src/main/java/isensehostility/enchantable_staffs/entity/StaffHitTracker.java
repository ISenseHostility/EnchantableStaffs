package isensehostility.enchantable_staffs.entity;

import net.minecraft.world.entity.player.Player;

/**
 * Implemented on every LivingEntity by {@code LivingEntityMixin}: remembers a
 * melee hit from a staff until the knockback of that same hit is applied, and
 * when an Envy staff last stole charge from this creature.
 */
public interface StaffHitTracker {
    void enchantableStaffs$markHitByStaff();

    /** Whether Envy may steal from this creature now (and if so, starts its cooldown). */
    boolean enchantableStaffs$tryEnvyDrain(int cooldownTicks);

    /** Counts {@code player} as the one who hurt this creature last, for {@code ticks}: it is their kill if it dies. */
    void enchantableStaffs$creditKill(Player player, int ticks);
}
