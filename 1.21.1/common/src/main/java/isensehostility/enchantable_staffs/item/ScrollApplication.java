package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.spell.SpellType;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;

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
        ItemEnchantments current = staff.getEnchantments();
        ItemEnchantments added = scroll.getEnchantments();
        boolean improves = false;
        for (Holder<Enchantment> enchantment : added.keySet()) {
            // canEnchant is false for spells the server switched off (EnchantmentMixin).
            if (!enchantment.value().canEnchant(staff)) {
                return ItemStack.EMPTY;
            }
            for (Holder<Enchantment> existing : current.keySet()) {
                if (!existing.equals(enchantment) && (SpellType.of(existing) != null || !Enchantment.areCompatible(existing, enchantment))) {
                    return ItemStack.EMPTY;
                }
            }
            int level = current.getLevel(enchantment);
            improves |= combinedLevel(enchantment, level, added.getLevel(enchantment)) > level;
        }
        if (!improves) {
            return ItemStack.EMPTY;
        }
        ItemStack result = staff.copyWithCount(1);
        EnchantmentHelper.updateEnchantments(result, enchantments -> {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : added.entrySet()) {
                enchantments.set(entry.getKey(), combinedLevel(entry.getKey(), current.getLevel(entry.getKey()), entry.getIntValue()));
            }
        });
        return result;
    }

    private static int combinedLevel(Holder<Enchantment> enchantment, int current, int added) {
        return current == added ? Math.max(current, Math.min(current + 1, enchantment.value().getMaxLevel())) : Math.max(current, added);
    }
}
