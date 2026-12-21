package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.registry.ModEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * The staff enchantments: what they add per level, and how rare they are. Each is registered as a
 * {@link StaffBonusEnchantment}. They go on staffs only (not scrolls) and work alongside a spell.
 */
public enum StaffEnchantment {
    /** Maximum charge per level, while the staff is in the inventory. */
    CAPACITY("capacity", 100, Enchantment.Rarity.UNCOMMON, 5),
    /** Percent faster charge regeneration per level, while the staff is in the inventory. */
    ATTUNEMENT("attunement", 25, Enchantment.Rarity.UNCOMMON, 5),
    /** Percent cheaper spells per level, for spells cast with the staff. */
    THRIFT("thrift", 10, Enchantment.Rarity.RARE, 10),
    /** Percent longer spell range per level, for spells cast with the staff. */
    REACH("reach", 20, Enchantment.Rarity.UNCOMMON, 5);

    public static final int MAX_LEVEL = 3;

    private final String id;
    private final int perLevel;
    private final Enchantment.Rarity rarity;
    private final int minCostBase;

    StaffEnchantment(String id, int perLevel, Enchantment.Rarity rarity, int minCostBase) {
        this.id = id;
        this.perLevel = perLevel;
        this.rarity = rarity;
        this.minCostBase = minCostBase;
    }

    public String getId() {
        return id;
    }

    public int getPerLevel() {
        return perLevel;
    }

    public Enchantment.Rarity getRarity() {
        return rarity;
    }

    /** Enchanting table power needed for {@code level}: same as the data-driven version on 1.21+. */
    public int getMinCost(int level) {
        return minCostBase + 10 * (level - 1);
    }

    public int getMaxCost(int level) {
        return getMinCost(level) + 50;
    }

    public Enchantment get() {
        return ModEnchantments.STAFF.get(this).get();
    }

    public int getLevel(ItemStack stack) {
        if (stack.isEmpty() || !stack.isEnchanted()) {
            return 0;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(get(), stack);
    }

    /** What the enchantment adds on this stack: {@link #getPerLevel()} times its level. */
    public int getBonus(ItemStack stack) {
        return perLevel * getLevel(stack);
    }
}
