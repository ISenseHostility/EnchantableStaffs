package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final TagKey<Item> STAFFS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("staffs"));
    public static final TagKey<Item> MODIFIER_MATERIALS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("modifier_materials"));
    /** Off-hand weapons Magical Strengthening can enchant. */
    public static final TagKey<Item> STRENGTHENABLE_WEAPONS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("strengthenable_weapons"));
    /** Anvil repair materials of the (reinforced) iron, (reinforced) gold and (plated) netherite staffs. */
    public static final TagKey<Item> REPAIRS_IRON_STAFFS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("repairs_iron_staffs"));
    public static final TagKey<Item> REPAIRS_GOLD_STAFFS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("repairs_gold_staffs"));
    public static final TagKey<Item> REPAIRS_NETHERITE_STAFFS = TagKey.create(Registries.ITEM, EnchantableStaffs.id("repairs_netherite_staffs"));
    /** What Necromancy can raise, one picked at random. */
    public static final TagKey<EntityType<?>> NECROMANCY_MOBS = TagKey.create(Registries.ENTITY_TYPE, EnchantableStaffs.id("necromancy_mobs"));

    private ModTags() {
    }
}
