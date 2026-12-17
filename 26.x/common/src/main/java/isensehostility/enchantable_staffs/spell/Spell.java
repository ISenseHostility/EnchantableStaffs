package isensehostility.enchantable_staffs.spell;

/**
 * A castable staff spell. Only ever runs on the logical server.
 */
@FunctionalInterface
public interface Spell {
    /**
     * @return {@code true} when the spell did something: charge, durability and cooldown are then consumed.
     */
    boolean cast(SpellContext context);
}
