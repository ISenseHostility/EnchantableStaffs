package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.charge.StaffStats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Everything a spell needs to run.
 *
 * @param spellLevel the level of the spell enchantment on the staff (1-based)
 */
public record SpellContext(ServerLevel level, ServerPlayer player, ItemStack staff, InteractionHand hand, int spellLevel) {
    /** A spell's range or radius after the staff's Reach. */
    public double range(double base) {
        return base * StaffStats.rangeMultiplier(staff);
    }
}
