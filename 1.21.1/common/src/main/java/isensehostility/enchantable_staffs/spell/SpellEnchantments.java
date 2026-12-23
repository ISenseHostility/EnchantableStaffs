package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.item.SpellHolder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Reading spells off staffs and scrolls. A spell holder carries at most one spell.
 */
public final class SpellEnchantments {
    private SpellEnchantments() {
    }

    /** First spell on a stack, or {@code null}. */
    public static SpellType getSpell(ItemStack stack) {
        Object2IntMap.Entry<Holder<Enchantment>> entry = getSpellEntry(stack);
        return entry != null ? SpellType.of(entry.getKey()) : null;
    }

    /** The enchantment of the first spell on a stack, or {@code null}. */
    public static Holder<Enchantment> getSpellHolder(ItemStack stack) {
        Object2IntMap.Entry<Holder<Enchantment>> entry = getSpellEntry(stack);
        return entry != null ? entry.getKey() : null;
    }

    /** Level of the first spell on a stack, or 0. */
    public static int getSpellLevel(ItemStack stack) {
        Object2IntMap.Entry<Holder<Enchantment>> entry = getSpellEntry(stack);
        return entry != null ? entry.getIntValue() : 0;
    }

    public static boolean hasSpell(ItemStack stack) {
        return getSpellEntry(stack) != null;
    }

    private static Object2IntMap.Entry<Holder<Enchantment>> getSpellEntry(ItemStack stack) {
        if (stack.isEmpty() || !stack.isEnchanted()) {
            return null;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            if (SpellType.of(entry.getKey()) != null) {
                return entry;
            }
        }
        return null;
    }

    /** Whether this enchantment is a spell that the server config switched off. */
    public static boolean isDisabledSpell(Holder<Enchantment> enchantment) {
        SpellType type = SpellType.of(enchantment);
        return type != null && !type.isEnabled();
    }

    /** Whether a stack (or the book) carries a spell that the server config switched off. */
    public static boolean hasDisabledSpell(ItemStack stack) {
        for (Holder<Enchantment> enchantment : EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet()) {
            if (isDisabledSpell(enchantment)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isDisabledSpell(Enchantment enchantment) {
        SpellType type = SpellType.of(enchantment);
        return type != null && !type.isEnabled();
    }

    /** Spells only ever go on staffs and scrolls (and books). */
    public static boolean canHoldSpells(ItemStack stack) {
        return stack.getItem() instanceof SpellHolder;
    }
}
