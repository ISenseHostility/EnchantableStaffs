package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.spell.SpellEnchantments;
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
     */
    public static ItemStack apply(ItemStack staff, ItemStack scroll) {
        if (SpellEnchantments.hasSpell(staff)) {
            return ItemStack.EMPTY;
        }
        ItemEnchantments current = staff.getEnchantments();
        ItemEnchantments added = scroll.getEnchantments();
        for (Holder<Enchantment> enchantment : added.keySet()) {
            // canEnchant is false for spells the server switched off (EnchantmentMixin).
            if (!enchantment.value().canEnchant(staff)) {
                return ItemStack.EMPTY;
            }
            for (Holder<Enchantment> existing : current.keySet()) {
                if (!Enchantment.areCompatible(existing, enchantment)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        ItemStack result = staff.copyWithCount(1);
        EnchantmentHelper.updateEnchantments(result, enchantments -> {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : added.entrySet()) {
                enchantments.set(entry.getKey(), entry.getIntValue());
            }
        });
        return result;
    }
}
