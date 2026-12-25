package isensehostility.enchantable_staffs.viewer.rei;

import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.viewer.ViewerRecipes;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.comparison.EntryComparator;
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.client.BuiltinClientPlugin;
import me.shedaniel.rei.plugin.common.displays.DefaultSmithingDisplay;
import me.shedaniel.rei.plugin.common.displays.anvil.DefaultAnvilDisplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** Roughly Enough Items: see {@link ViewerRecipes}. Only loaded when REI is installed. */
public class StaffsReiPlugin implements REIClientPlugin {
    /** Every spell's scroll is an item of its own. */
    @Override
    public void registerItemComparators(ItemComparatorRegistry registry) {
        registry.register(EntryComparator.itemComponents(), ModItems.SCROLL.asItem());
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RegistryAccess registries = level.registryAccess();
        // One display per staff: REI's slots don't cycle together, so the result would be another staff than the input.
        for (ViewerRecipes.Recipe recipe : ViewerRecipes.modifiers()) {
            for (int staff = 0; staff < recipe.staffs().size(); staff++) {
                registry.add(new DefaultSmithingDisplay(
                        List.of(EntryIngredient.empty(), EntryIngredients.of(recipe.staffs().get(staff)), EntryIngredients.of(recipe.addition())),
                        List.of(EntryIngredients.of(recipe.results().get(staff))),
                        Optional.of(recipe.id(staff))));
            }
        }
        for (ViewerRecipes.Recipe recipe : ViewerRecipes.scrolls(registries)) {
            for (int staff = 0; staff < recipe.staffs().size(); staff++) {
                registry.add(new DefaultAnvilDisplay(
                        List.of(EntryIngredients.of(recipe.staffs().get(staff)), EntryIngredients.of(recipe.addition())),
                        List.of(EntryIngredients.of(recipe.results().get(staff))),
                        Optional.of(recipe.id(staff)),
                        OptionalInt.of(ScrollApplication.XP_COST)));
            }
        }
        for (ViewerRecipes.Page page : ViewerRecipes.pages(registries)) {
            BuiltinClientPlugin.getInstance().registerInformation(EntryStacks.of(page.stack()), page.stack().getHoverName(), lines -> {
                lines.addAll(page.text());
                return lines;
            });
        }
    }
}
