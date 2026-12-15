package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.recipe.StaffModifierRecipe;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.world.item.crafting.BalmRecipeSerializerRegistration;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class ModRecipes {
    private static BalmRecipeSerializerRegistration<StaffModifierRecipe> staffModifier;

    private ModRecipes() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.recipeTypes(recipes -> staffModifier = recipes.registerSerializer("modify_staff", id -> new StaffModifierRecipe.Serializer()));
    }

    public static RecipeSerializer<StaffModifierRecipe> staffModifier() {
        return staffModifier.asHolder().value();
    }
}
