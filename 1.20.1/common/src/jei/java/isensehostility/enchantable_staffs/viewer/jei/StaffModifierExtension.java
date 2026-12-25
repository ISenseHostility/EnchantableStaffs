package isensehostility.enchantable_staffs.viewer.jei;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.recipe.StaffModifierRecipe;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import isensehostility.enchantable_staffs.viewer.ViewerRecipes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.smithing.ISmithingCategoryExtension;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/** Draws a staff modifier in JEI's smithing category, with the modified staff as the result. */
final class StaffModifierExtension implements ISmithingCategoryExtension<StaffModifierRecipe> {
    private static ViewerRecipes.Recipe shown(StaffModifierRecipe recipe) {
        return ViewerRecipes.modifier(Arrays.stream(recipe.addition().getItems())
                .map(material -> StaffModifier.byMaterial(material.getItem()))
                .filter(Objects::nonNull).findFirst().orElse(StaffModifier.NONE));
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setTemplate(StaffModifierRecipe recipe, T slot) {
        // none needed
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setBase(StaffModifierRecipe recipe, T slot) {
        slot.addItemStacks(shown(recipe).staffs());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setAddition(StaffModifierRecipe recipe, T slot) {
        slot.addItemStack(shown(recipe).addition());
    }

    @Override
    public <T extends IIngredientAcceptor<T>> void setOutput(StaffModifierRecipe recipe, T slot) {
        slot.addItemStacks(shown(recipe).results());
    }

    /** Overrides a method that only newer JEI versions have, so there is no {@code @Override}. */
    public List<ResourceLocation> getSourceRecipeIds(StaffModifierRecipe recipe) {
        return List.of(EnchantableStaffs.id("modify_staff"));
    }

    /** Keeps the staff that goes in and the one that comes out the same, also when only one of them was looked up. */
    @Override
    public void onDisplayedIngredientsUpdate(StaffModifierRecipe recipe, IRecipeSlotDrawable templateSlot, IRecipeSlotDrawable baseSlot,
                                             IRecipeSlotDrawable additionSlot, IRecipeSlotDrawable outputSlot, IFocusGroup focuses) {
        ViewerRecipes.Recipe shown = shown(recipe);
        if (focuses.getItemStackFocuses(RecipeIngredientRole.OUTPUT).findAny().isPresent()) {
            showSameStaff(baseSlot, shown.staffs(), outputSlot);
        } else {
            showSameStaff(outputSlot, shown.results(), baseSlot);
        }
    }

    private static void showSameStaff(IRecipeSlotDrawable slot, List<ItemStack> staffs, IRecipeSlotDrawable as) {
        as.getDisplayedItemStack()
                .flatMap(staff -> staffs.stream().filter(other -> other.is(staff.getItem())).findFirst())
                .ifPresent(staff -> slot.createDisplayOverrides().addItemStack(staff));
    }
}
