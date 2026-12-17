package isensehostility.enchantable_staffs.entity;

/**
 * Implemented on every LivingEntity by {@code LivingEntityMixin}: remembers a
 * melee hit from a staff until the knockback of that same hit is applied.
 */
public interface StaffHitTracker {
    void enchantableStaffs$markHitByStaff();
}
