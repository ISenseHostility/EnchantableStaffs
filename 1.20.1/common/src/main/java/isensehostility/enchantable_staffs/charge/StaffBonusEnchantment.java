package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.item.StaffItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * The enchantment backing a {@link StaffEnchantment} (Capacity, Attunement, Thrift, Reach).
 * <p>
 * Like spells, the vanilla category is only a placeholder: {@link #canEnchant(ItemStack)} allows
 * staffs only, and {@code EnchantmentHelperMixin} corrects the enchanting table list. Unlike spells
 * they are compatible with everything, so a staff can carry one spell and every staff enchantment.
 */
public class StaffBonusEnchantment extends Enchantment {
    private static final EquipmentSlot[] HANDS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private final StaffEnchantment type;

    public StaffBonusEnchantment(StaffEnchantment type) {
        super(type.getRarity(), EnchantmentCategory.BREAKABLE, HANDS);
        this.type = type;
    }

    public StaffEnchantment getType() {
        return type;
    }

    @Override
    public int getMaxLevel() {
        return StaffEnchantment.MAX_LEVEL;
    }

    @Override
    public int getMinCost(int level) {
        return type.getMinCost(level);
    }

    @Override
    public int getMaxCost(int level) {
        return type.getMaxCost(level);
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof StaffItem;
    }

    // Forge extension points. Declared without @Override so the common code compiles against vanilla.

    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return canEnchant(stack);
    }

    public boolean isAllowedOnBooks() {
        return true;
    }
}
