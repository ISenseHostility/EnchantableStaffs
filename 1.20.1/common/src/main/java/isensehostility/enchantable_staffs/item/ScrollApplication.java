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
     */
    public static ItemStack apply(ItemStack staff, ItemStack scroll) {
        Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(staff);
        if (current.keySet().stream().anyMatch(e -> e instanceof SpellEnchantment)) {
            return ItemStack.EMPTY;
        }
        Map<Enchantment, Integer> added = EnchantmentHelper.getEnchantments(scroll);
        for (Enchantment enchantment : added.keySet()) {
            if (!enchantment.canEnchant(staff)) {
                return ItemStack.EMPTY;
            }
            for (Enchantment existing : current.keySet()) {
                if (!existing.isCompatibleWith(enchantment)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        ItemStack result = staff.copyWithCount(1);
        current.putAll(added);
        EnchantmentHelper.setEnchantments(current, result);
        return result;
    }
}
