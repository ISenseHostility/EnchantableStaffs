package isensehostility.enchantable_staffs.entity;

/**
 * Implemented on every Player by {@code PlayerMixin}: the attack strength of the melee attack in
 * progress, read before vanilla resets it (it is already reset when the target takes damage).
 */
public interface AttackStrengthTracker {
    /** Attack strength (0 to 1) of this tick's melee attack, or 1 when there was none. */
    float enchantableStaffs$getAttackStrength();
}
