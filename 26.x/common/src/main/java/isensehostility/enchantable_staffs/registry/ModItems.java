package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.item.ScrollItem;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.world.item.BalmItemRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    public static final List<DeferredItem> STAFFS = new ArrayList<>();

    public static DeferredItem IRON_STAFF;
    public static DeferredItem REINFORCED_IRON_STAFF;
    public static DeferredItem GOLD_STAFF;
    public static DeferredItem REINFORCED_GOLD_STAFF;
    public static DeferredItem NETHERITE_STAFF;
    public static DeferredItem PLATED_NETHERITE_STAFF;
    public static DeferredItem SCROLL;
    public static DeferredItem GLOWING_QUILL;

    private ModItems() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.items(items -> {
            IRON_STAFF = staff(items, "iron_staff", 80, 14, false);
            REINFORCED_IRON_STAFF = staff(items, "reinforced_iron_staff", 140, 12, false);
            GOLD_STAFF = staff(items, "gold_staff", 120, 25, false);
            REINFORCED_GOLD_STAFF = staff(items, "reinforced_gold_staff", 180, 22, false);
            NETHERITE_STAFF = staff(items, "netherite_staff", 260, 15, true);
            PLATED_NETHERITE_STAFF = staff(items, "plated_netherite_staff", 280, 20, true);
            // Enchanted like a book: one spell from the enchanting table.
            SCROLL = items.register("scroll", ScrollItem::new,
                    properties -> properties.stacksTo(16).rarity(Rarity.UNCOMMON).enchantable(ScrollItem.ENCHANTABILITY)).asDeferredItem();
            GLOWING_QUILL = items.register("glowing_quill", Item::new, properties -> properties.rarity(Rarity.UNCOMMON)).asDeferredItem();
        });

        registrars.creativeModeTabs(tabs -> tabs.register(EnchantableStaffs.MOD_ID, builder -> builder
                .title(Component.translatable("itemGroup." + EnchantableStaffs.MOD_ID + "." + EnchantableStaffs.MOD_ID))
                .icon(() -> new ItemStack(PLATED_NETHERITE_STAFF.asItem()))
                .displayItems((parameters, output) -> output.acceptAll(creativeTabContents(parameters.holders())))));
    }

    private static DeferredItem staff(BalmItemRegistrar items, String name, int durability, int enchantability, boolean fireResistant) {
        DeferredItem item = items.register(name, StaffItem::new, properties -> {
            properties.durability(durability).enchantable(enchantability);
            return fireResistant ? properties.fireResistant() : properties;
        }).asDeferredItem();
        STAFFS.add(item);
        return item;
    }

    /** Every item, then one scroll per spell at its highest level. */
    private static List<ItemStack> creativeTabContents(HolderLookup.Provider holders) {
        List<ItemStack> stacks = new ArrayList<>();
        for (DeferredItem staff : STAFFS) {
            stacks.add(staff.createStack());
        }
        stacks.add(SCROLL.createStack());
        stacks.add(GLOWING_QUILL.createStack());
        holders.lookup(Registries.ENCHANTMENT).ifPresent(enchantments -> {
            for (SpellType type : SpellType.values()) {
                enchantments.get(type.getKey()).ifPresent(spell -> {
                    ItemStack scroll = SCROLL.createStack();
                    scroll.enchant(spell, spell.value().getMaxLevel());
                    stacks.add(scroll);
                });
            }
        });
        return stacks;
    }
}
