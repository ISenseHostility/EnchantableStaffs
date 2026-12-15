package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.util.ModUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import java.util.Map;

/**
 * Temporary weapon enchantment applied by the Magical Strengthening spell.
 * It can't be found anywhere: not on tables, books, loot or trades. It is
 * stripped again when the strengthening runs out (see {@code ItemStackMixin}).
 */
public class MagicalStrengtheningEnchantment extends Enchantment {
    /** Game time at which the enchantment expires, stored on the weapon. */
    public static final String EXPIRY_TAG = "enchantable_staffs:strengthened_until";

    public MagicalStrengtheningEnchantment() {
        super(Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getMinCost(int level) {
        return 10 + 10 * (level - 1);
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 50;
    }

    /** Same bonus as 1.19.2: 1 + 1.5 per level. */
    @Override
    public float getDamageBonus(int level, MobType mobType) {
        return 1.0F + level * 1.5F;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return ModUtils.isMeleeWeapon(stack);
    }

    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public boolean isTradeable() {
        return false;
    }

    @Override
    public boolean isDiscoverable() {
        return false;
    }

    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return false;
    }

    public boolean isAllowedOnBooks() {
        return false;
    }

    /**
     * Removes the enchantment (and its timer) once the stored game time has passed.
     * Strengthening without a timer (left over from older versions, where it could be
     * found as loot) is removed straight away.
     */
    public static void tickExpiry(ItemStack stack, Level level) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return;
        }
        if (tag.contains(EXPIRY_TAG)) {
            if (level.getGameTime() < tag.getLong(EXPIRY_TAG)) {
                return;
            }
            tag.remove(EXPIRY_TAG);
        } else if (!tag.contains(ItemStack.TAG_ENCH, Tag.TAG_LIST)
                || EnchantmentHelper.getEnchantments(stack).keySet().stream().noneMatch(e -> e instanceof MagicalStrengtheningEnchantment)) {
            return;
        }
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(stack);
        if (enchantments.keySet().removeIf(e -> e instanceof MagicalStrengtheningEnchantment)) {
            EnchantmentHelper.setEnchantments(enchantments, stack);
        }
        if (tag.isEmpty()) {
            stack.setTag(null);
        }
    }
}
