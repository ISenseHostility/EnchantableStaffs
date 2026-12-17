package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * Brewing, for versions where brewing recipes are data (26.3 on). The charge potion recipes are
 * in data/enchantable_staffs/recipe/brewing, made by tools/brewing/generate_recipes.py;
 * {@code BrewingRecipeMixin} switches them off when the chargePotions config option is off.
 */
public final class ModBrewing {
    /** Whether brewing is data recipes, read at brew time (26.3 on), or a table built at startup (before). */
    public static final boolean DATA_DRIVEN = true;

    private ModBrewing() {
    }

    /** Whether a brewing recipe with this output makes one of this mod's potions. */
    public static boolean isChargePotion(ItemStackTemplate output) {
        PotionContents contents = output.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.potion()
                .flatMap(Holder::unwrapKey)
                .map(key -> key.identifier().getNamespace().equals(EnchantableStaffs.MOD_ID))
                .orElse(false);
    }

    /** What a brewing stand makes from {@code input} and {@code reagent}; {@code input} itself if nothing. */
    public static ItemStack brew(ServerLevel level, ItemStack input, ItemStack reagent) {
        BrewingInput brewing = new BrewingInput(input, reagent);
        return level.recipeAccess().getRecipeFor(RecipeType.BREWING, brewing, level)
                .map(recipe -> recipe.value().assemble(brewing))
                .orElse(input);
    }
}
