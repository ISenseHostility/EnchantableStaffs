package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.item.SpellHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Map;

/**
 * The enchantment backing a {@link SpellType}.
 * <p>
 * The vanilla category is only a placeholder: which items can hold spells is
 * decided by {@link #canEnchant(ItemStack)}, and the enchanting table list is
 * corrected by {@code EnchantmentHelperMixin}, so this works the same on every loader.
 */
public class SpellEnchantment extends Enchantment {
    private static final EquipmentSlot[] HANDS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private final SpellType type;

    public SpellEnchantment(SpellType type) {
        super(type.getRarity(), EnchantmentCategory.BREAKABLE, HANDS);
        this.type = type;
    }

    public SpellType getType() {
        return type;
    }

    @Override
    public int getMinLevel() {
        return 1;
    }

    @Override
    public int getMaxLevel() {
        return type.getMaxLevel();
    }

    @Override
    public int getMinCost(int level) {
        return type.getMinCost(level);
    }

    @Override
    public int getMaxCost(int level) {
        return type.getMaxCost(level);
    }

    /** One spell per staff; Unbreaking, Mending and other non-spell enchantments stay compatible. */
    @Override
    protected boolean checkCompatibility(Enchantment other) {
        return super.checkCompatibility(other) && !(other instanceof SpellEnchantment);
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof SpellHolder && type.isEnabled();
    }

    @Override
    public boolean isTradeable() {
        return type.isEnabled();
    }

    @Override
    public boolean isDiscoverable() {
        return type.isEnabled();
    }

    // Forge extension points. Declared without @Override so the common code compiles against vanilla.

    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canEnchant(stack);
    }

    public boolean isAllowedOnBooks() {
        return type.isEnabled();
    }

    /** First spell on a stack, or {@code null}. */
    public static SpellEnchantment getSpell(ItemStack stack) {
        if (stack.isEmpty() || !stack.isEnchanted() && !stack.hasTag()) {
            return null;
        }
        for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
            if (entry.getKey() instanceof SpellEnchantment spell) {
                return spell;
            }
        }
        return null;
    }
}
