package isensehostility.enchantable_staffs.viewer;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What recipe viewers (JEI, REI, EMI) show on top of the crafting recipes they find by themselves: staff modifiers,
 * scrolls in the anvil and a page about each spell. The viewers' own plugins, in {@code src/jei}, {@code src/rei} and
 * {@code src/emi}, only translate this. Client only, and needs the server's config, so ask for it in a world.
 */
public final class ViewerRecipes {
    private ViewerRecipes() {
    }

    /** Two inputs and what they make: the staff at some index in {@code staffs} becomes the one at that index in {@code results}. */
    public record Recipe(ResourceLocation id, List<ItemStack> staffs, ItemStack addition, List<ItemStack> results) {
        /** For viewers that show every staff separately. */
        public ResourceLocation id(int staff) {
            return id.withSuffix("/" + BuiltInRegistries.ITEM.getKey(staffs.get(staff).getItem()).getPath());
        }
    }

    /** A page of text about {@code stack}. */
    public record Page(ResourceLocation id, ItemStack stack, List<Component> text) {
    }

    /** Smithing table: every modifier, and the Barrier that takes it off again. */
    public static List<Recipe> modifiers() {
        List<Recipe> recipes = new ArrayList<>();
        for (StaffModifier modifier : StaffModifier.values()) {
            recipes.add(modifier(modifier));
        }
        return recipes;
    }

    public static Recipe modifier(StaffModifier modifier) {
        List<ItemStack> staffs = staffs();
        if (modifier == StaffModifier.NONE) {
            staffs.forEach(staff -> StaffModifier.set(staff, StaffModifier.GREED)); // something to take off
        }
        List<ItemStack> results = new ArrayList<>();
        for (ItemStack staff : staffs) {
            ItemStack result = staff.copy();
            StaffModifier.set(result, modifier);
            results.add(result);
        }
        return new Recipe(EnchantableStaffs.id("/modify_staff/" + modifier.getSerializedName()), staffs, new ItemStack(modifier.getMaterial()), results);
    }

    /** Anvil: a scroll of each enabled spell on every staff, for {@link ScrollApplication#XP_COST} levels. */
    public static List<Recipe> scrolls(HolderLookup.Provider registries) {
        List<Recipe> recipes = new ArrayList<>();
        for (SpellType type : SpellType.values()) {
            if (type.isEnabled()) {
                scroll(type, registries).ifPresent(scroll -> recipes.add(scrollRecipe(type, scroll)));
            }
        }
        return recipes;
    }

    private static Recipe scrollRecipe(SpellType type, ItemStack scroll) {
        List<ItemStack> staffs = staffs();
        staffs.removeIf(staff -> ScrollApplication.apply(staff, scroll).isEmpty());
        List<ItemStack> results = new ArrayList<>();
        for (ItemStack staff : staffs) {
            results.add(ScrollApplication.apply(staff, scroll));
        }
        return new Recipe(EnchantableStaffs.id("/scroll/" + type.getId()), staffs, scroll, results);
    }

    /** What each spell does and costs, and how to get it on a staff. */
    public static List<Page> pages(HolderLookup.Provider registries) {
        Component howTo = Component.translatable("viewer.enchantable_staffs.scroll", ScrollApplication.XP_COST);
        List<Page> pages = new ArrayList<>();
        pages.add(new Page(EnchantableStaffs.id("/scroll"), new ItemStack(ModItems.SCROLL.asItem()), List.of(howTo)));
        for (SpellType type : SpellType.values()) {
            if (type.isEnabled()) {
                scroll(type, registries).ifPresent(scroll -> pages.add(new Page(EnchantableStaffs.id("/spell/" + type.getId()), scroll, List.of(
                        Component.translatable("enchantment.enchantable_staffs." + type.getId() + ".desc"),
                        Component.translatable("tooltip.enchantable_staffs.charge_cost", type.getBaseChargeCost()),
                        howTo))));
            }
        }
        return pages;
    }

    /** Tells scrolls apart: viewers would otherwise show one Scroll for all spells. */
    public static Object scrollSubtype(ItemStack stack) {
        return stack.getEnchantments();
    }

    private static List<ItemStack> staffs() {
        List<ItemStack> staffs = new ArrayList<>();
        ModItems.STAFFS.forEach(staff -> staffs.add(new ItemStack(staff.asItem())));
        return staffs;
    }

    private static Optional<ItemStack> scroll(SpellType type, HolderLookup.Provider registries) {
        return registries.lookup(Registries.ENCHANTMENT).flatMap(enchantments -> enchantments.get(type.getKey())).map(spell -> {
            ItemStack scroll = new ItemStack(ModItems.SCROLL.asItem());
            scroll.enchant(spell, spell.value().getMaxLevel());
            return scroll;
        });
    }
}
