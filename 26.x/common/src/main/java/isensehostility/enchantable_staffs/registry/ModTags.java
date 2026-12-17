package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final TagKey<Item> STAFFS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("staffs"));
    public static final TagKey<Item> MODIFIER_MATERIALS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("modifier_materials"));
    /** Off-hand weapons Magical Strengthening can enchant. */
    public static final TagKey<Item> STRENGTHENABLE_WEAPONS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("strengthenable_weapons"));

    private ModTags() {
    }
}
