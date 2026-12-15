package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.item.ScrollItem;
import isensehostility.enchantable_staffs.item.StaffItem;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    public static final List<DeferredObject<Item>> STAFFS = new ArrayList<>();

    public static DeferredObject<Item> IRON_STAFF;
    public static DeferredObject<Item> REINFORCED_IRON_STAFF;
    public static DeferredObject<Item> GOLD_STAFF;
    public static DeferredObject<Item> REINFORCED_GOLD_STAFF;
    public static DeferredObject<Item> NETHERITE_STAFF;
    public static DeferredObject<Item> PLATED_NETHERITE_STAFF;
    public static DeferredObject<Item> SCROLL;
    public static DeferredObject<Item> GLOWING_QUILL;

    private ModItems() {
    }

    public static void initialize(BalmItems items) {
        IRON_STAFF = staff(items, "iron_staff", 80, 14, false);
        REINFORCED_IRON_STAFF = staff(items, "reinforced_iron_staff", 140, 12, false);
        GOLD_STAFF = staff(items, "gold_staff", 120, 25, false);
        REINFORCED_GOLD_STAFF = staff(items, "reinforced_gold_staff", 180, 22, false);
        NETHERITE_STAFF = staff(items, "netherite_staff", 260, 15, true);
        PLATED_NETHERITE_STAFF = staff(items, "plated_netherite_staff", 280, 20, true);
        SCROLL = items.registerItem(id -> new ScrollItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)), EnchantableStaffs.id("scroll"));
        GLOWING_QUILL = items.registerItem(id -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)), EnchantableStaffs.id("glowing_quill"));

        items.registerCreativeModeTab(() -> new ItemStack(PLATED_NETHERITE_STAFF.get()), EnchantableStaffs.id(EnchantableStaffs.MOD_ID));
    }

    private static DeferredObject<Item> staff(BalmItems items, String name, int durability, int enchantability, boolean fireResistant) {
        DeferredObject<Item> item = items.registerItem(id -> {
            Item.Properties properties = new Item.Properties().durability(durability);
            if (fireResistant) {
                properties.fireResistant();
            }
            return new StaffItem(properties, enchantability);
        }, EnchantableStaffs.id(name));
        STAFFS.add(item);
        return item;
    }
}
