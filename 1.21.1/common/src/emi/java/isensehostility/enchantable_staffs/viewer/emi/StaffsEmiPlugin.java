package isensehostility.enchantable_staffs.viewer.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.viewer.ViewerRecipes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;

import java.util.List;

/** EMI: see {@link ViewerRecipes}. Only loaded when EMI is installed. */
@EmiEntrypoint
public final class StaffsEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.setDefaultComparison(EmiStack.of(ModItems.SCROLL.asItem()), Comparison.compareData(stack -> ViewerRecipes.scrollSubtype(stack.getItemStack())));
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RegistryAccess registries = level.registryAccess();
        // One recipe per staff, like EMI's own enchanting recipes: its slots don't cycle together.
        for (ViewerRecipes.Recipe recipe : ViewerRecipes.modifiers()) {
            for (int staff = 0; staff < recipe.staffs().size(); staff++) {
                registry.addRecipe(StaffEmiRecipe.smithing(recipe, staff));
            }
        }
        for (ViewerRecipes.Recipe recipe : ViewerRecipes.scrolls(registries)) {
            for (int staff = 0; staff < recipe.staffs().size(); staff++) {
                registry.addRecipe(StaffEmiRecipe.anvil(recipe, staff));
            }
        }
        for (ViewerRecipes.Page page : ViewerRecipes.pages(registries)) {
            registry.addRecipe(new EmiInfoRecipe(List.of(EmiStack.of(page.stack())), page.text(), page.id()));
        }
    }
}
