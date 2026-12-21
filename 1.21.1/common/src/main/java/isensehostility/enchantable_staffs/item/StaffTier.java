package isensehostility.enchantable_staffs.item;

/**
 * What each staff adds on top of its durability and enchantability.
 * <p>
 * Max charge and regeneration count while the staff is anywhere in the player's inventory
 * (the best staff counts); the cost reduction counts for spells cast with the staff itself.
 *
 * @param maxCharge           extra maximum charge
 * @param regenerationPercent extra charge regeneration, in percent of the normal rate
 * @param costReductionPercent how much cheaper spells cast with this staff are, in percent
 */
public record StaffTier(int maxCharge, int regenerationPercent, int costReductionPercent) {
    public static final StaffTier IRON = new StaffTier(0, 0, 0);
    public static final StaffTier REINFORCED_IRON = new StaffTier(100, 0, 0);
    public static final StaffTier GOLD = new StaffTier(100, 25, 10);
    public static final StaffTier REINFORCED_GOLD = new StaffTier(200, 25, 10);
    public static final StaffTier NETHERITE = new StaffTier(400, 25, 10);
    public static final StaffTier PLATED_NETHERITE = new StaffTier(500, 50, 15);
}
