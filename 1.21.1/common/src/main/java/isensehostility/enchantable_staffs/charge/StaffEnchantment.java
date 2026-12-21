package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.registry.ModEnchantments;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Staff enchantments that work alongside the spell. They are data-driven
 * ({@code data/enchantable_staffs/enchantment/<id>.json}); their effect is coded here and in {@link StaffStats}.
 */
public enum StaffEnchantment {
    /** Maximum charge per level, while the staff is in the inventory. */
    CAPACITY("capacity", 100),
    /** Percent faster charge regeneration per level, while the staff is in the inventory. */
    ATTUNEMENT("attunement", 25),
    /** Percent cheaper spells per level, for spells cast with the staff. */
    THRIFT("thrift", 10),
    /** Percent longer spell range per level, for spells cast with the staff. */
    REACH("reach", 20);

    private final String id;
    private final ResourceKey<Enchantment> key;
    private final int perLevel;

    StaffEnchantment(String id, int perLevel) {
        this.id = id;
        this.key = ModEnchantments.key(id);
        this.perLevel = perLevel;
    }

    public String getId() {
        return id;
    }

    public ResourceKey<Enchantment> getKey() {
        return key;
    }

    public int getPerLevel() {
        return perLevel;
    }

    public int getLevel(ItemStack stack) {
        if (stack.isEmpty() || !stack.isEnchanted()) {
            return 0;
        }
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(key)) {
                return entry.getIntValue();
            }
        }
        return 0;
    }

    /** What the enchantment adds on this stack: {@link #getPerLevel()} times its level. */
    public int getBonus(ItemStack stack) {
        return perLevel * getLevel(stack);
    }
}
