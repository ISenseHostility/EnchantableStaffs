package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.item.StaffTier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * What a staff's tier and enchantments add up to.
 * <p>
 * Max charge and regeneration come from the staffs a player carries: for each, the best staff
 * in the inventory counts (bonuses of different staffs don't add up). Spell cost and range come
 * from the staff the spell is cast with.
 */
public final class StaffStats {
    /** Spells never get more than this much cheaper from the staff (tier and Thrift together). */
    public static final int MAX_COST_REDUCTION_PERCENT = 50;

    private StaffStats() {
    }

    public static StaffTier tier(ItemStack stack) {
        return stack.getItem() instanceof StaffItem staff ? staff.getTier() : null;
    }

    /** Extra maximum charge from this staff: tier plus Capacity. */
    public static int maxChargeBonus(ItemStack stack) {
        StaffTier tier = tier(stack);
        return tier == null ? 0 : tier.maxCharge() + StaffEnchantment.CAPACITY.getBonus(stack);
    }

    /** Extra regeneration from this staff, in percent: tier plus Attunement. */
    public static int regenerationBonus(ItemStack stack) {
        StaffTier tier = tier(stack);
        return tier == null ? 0 : tier.regenerationPercent() + StaffEnchantment.ATTUNEMENT.getBonus(stack);
    }

    /** How much cheaper spells cast with this staff are, in percent: tier plus Thrift, at most {@link #MAX_COST_REDUCTION_PERCENT}. */
    public static int costReduction(ItemStack stack) {
        StaffTier tier = tier(stack);
        if (tier == null) {
            return 0;
        }
        return Math.min(MAX_COST_REDUCTION_PERCENT, tier.costReductionPercent() + StaffEnchantment.THRIFT.getBonus(stack));
    }

    /** How much further spells cast with this staff reach, in percent (Reach). */
    public static int rangeBonus(ItemStack stack) {
        return tier(stack) == null ? 0 : StaffEnchantment.REACH.getBonus(stack);
    }

    public static double rangeMultiplier(ItemStack stack) {
        return 1.0D + rangeBonus(stack) / 100.0D;
    }

    /** Spell cost after this staff's reduction (before Elemental Efficiency). */
    public static int reduceCost(int cost, ItemStack staff) {
        int reduction = costReduction(staff);
        return reduction > 0 ? cost * (100 - reduction) / 100 : cost;
    }

    /** The best max charge bonus among the staffs in the player's inventory. */
    public static int maxChargeBonus(Player player) {
        int best = 0;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof StaffItem) {
                best = Math.max(best, maxChargeBonus(stack));
            }
        }
        return best;
    }

    /** The best regeneration bonus (percent) among the staffs in the player's inventory. */
    public static int regenerationBonus(Player player) {
        int best = 0;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof StaffItem) {
                best = Math.max(best, regenerationBonus(stack));
            }
        }
        return best;
    }
}
