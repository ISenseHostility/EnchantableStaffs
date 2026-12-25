package isensehostility.enchantable_staffs.viewer.emi;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.viewer.ViewerRecipes;
import net.minecraft.network.chat.Component;

import java.util.List;

/** One staff with a modifier or a scroll. */
final class StaffEmiRecipe extends BasicEmiRecipe {
    private static final int WIDTH = 125;

    private final EmiStack result;
    private final Component cost;

    private StaffEmiRecipe(EmiRecipeCategory category, ViewerRecipes.Recipe recipe, int staff, Component cost) {
        super(category, recipe.id(staff), WIDTH, cost == null ? 18 : 30);
        this.inputs = List.of(EmiStack.of(recipe.staffs().get(staff)), EmiStack.of(recipe.addition()));
        this.result = EmiStack.of(recipe.results().get(staff));
        this.cost = cost;
        // No outputs: these would otherwise be listed as ways to get a plain staff.
    }

    static StaffEmiRecipe smithing(ViewerRecipes.Recipe recipe, int staff) {
        return new StaffEmiRecipe(VanillaEmiRecipeCategories.SMITHING, recipe, staff, null);
    }

    static StaffEmiRecipe anvil(ViewerRecipes.Recipe recipe, int staff) {
        return new StaffEmiRecipe(VanillaEmiRecipeCategories.ANVIL_REPAIRING, recipe, staff,
                Component.translatable("container.repair.cost", ScrollApplication.XP_COST));
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(EmiTexture.PLUS, 27, 3);
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 75, 1);
        widgets.addSlot(this.inputs.get(0), 0, 0);
        widgets.addSlot(this.inputs.get(1), 49, 0);
        widgets.addSlot(this.result, 107, 0).recipeContext(this);
        if (this.cost != null) {
            widgets.addText(this.cost, 2, 21, 0x80FF20, true);
        }
    }
}
