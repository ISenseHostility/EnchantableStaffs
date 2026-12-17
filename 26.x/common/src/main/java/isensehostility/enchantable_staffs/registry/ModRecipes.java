package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.recipe.StaffModifierRecipe;
import net.blay09.mods.balm.core.BalmRegistrars;

public final class ModRecipes {
    private ModRecipes() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.recipeTypes(recipes -> recipes.registerSerializer("modify_staff", id -> StaffModifierRecipe.SERIALIZER));
    }
}
