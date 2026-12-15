package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.recipe.StaffModifierRecipe;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.recipe.BalmRecipes;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class ModRecipes {
    public static DeferredObject<RecipeSerializer<StaffModifierRecipe>> STAFF_MODIFIER;

    private ModRecipes() {
    }

    public static void initialize(BalmRecipes recipes) {
        STAFF_MODIFIER = recipes.registerRecipeSerializer(StaffModifierRecipe.Serializer::new, EnchantableStaffs.id("modify_staff"));
    }
}
