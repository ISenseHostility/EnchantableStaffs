package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Map;

/**
 * Anvil logic for "staff + enchanted scroll".
 */
public final class ScrollApplication {
    public static final int XP_COST = 10;

    private ScrollApplication() {
    }

    public static boolean applies(ItemStack left, ItemStack right) {
        return left.getItem() instanceof StaffItem && right.getItem() instanceof ScrollItem && right.isEnchanted();
    }

    /**
     * The staff with the scroll's spell, or empty when it can't take it: the staff
     * may keep Unbreaking, Mending and friends, but can only hold one spell.
     * A scroll of the spell it already has raises the level as an enchanted book does: to the
     * scroll's if that is higher, or by one if both are the same.
     */
    public static ItemStack apply(ItemStack staff, ItemStack scroll) {
        Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(staff);
        Map<Enchantment, Integer> added = EnchantmentHelper.getEnchantments(scroll);
        boolean improves = false;
        for (Enchantment enchantment : added.keySet()) {
            if (!enchantment.canEnchant(staff)) {
                return ItemStack.EMPTY;
            }
            for (Enchantment existing : current.keySet()) {
                if (existing != enchantment && (existing instanceof SpellEnchantment || !existing.isCompatibleWith(enchantment))) {
                    return ItemStack.EMPTY;
                }
            }
            int level = current.getOrDefault(enchantment, 0);
            improves |= combinedLevel(enchantment, level, added.get(enchantment)) > level;
        }
        if (!improves) {
            return ItemStack.EMPTY;
        }
        ItemStack result = staff.copyWithCount(1);
        added.forEach((enchantment, level) -> current.put(enchantment, combinedLevel(enchantment, current.getOrDefault(enchantment, 0), level)));
        EnchantmentHelper.setEnchantments(current, result);
        return result;
    }

    private static int combinedLevel(Enchantment enchantment, int current, int added) {
        return current == added ? Math.max(current, Math.min(current + 1, enchantment.getMaxLevel())) : Math.max(current, added);
    }
}
