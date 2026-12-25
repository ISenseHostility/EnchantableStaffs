package isensehostility.enchantable_staffs.recipe;

import com.google.gson.JsonObject;
import isensehostility.enchantable_staffs.registry.ModRecipes;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

/**
 * Smithing table recipe (no template) that applies a modifier to a staff while
 * keeping its enchantments and other data. A Barrier removes the modifier.
 */
public class StaffModifierRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    private final Ingredient base;
    private final Ingredient addition;

    public StaffModifierRecipe(ResourceLocation id, Ingredient base, Ingredient addition) {
        this.id = id;
        this.base = base;
        this.addition = addition;
    }

    public Ingredient addition() {
        return addition;
    }

    @Override
    public boolean matches(Container container, Level level) {
        ItemStack staff = container.getItem(1);
        ItemStack material = container.getItem(2);
        if (!container.getItem(0).isEmpty() || !base.test(staff) || !addition.test(material)) {
            return false;
        }
        StaffModifier modifier = StaffModifier.byMaterial(material.getItem());
        return modifier != null && modifier != StaffModifier.get(staff);
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack result = container.getItem(1).copyWithCount(1);
        StaffModifier modifier = StaffModifier.byMaterial(container.getItem(2).getItem());
        if (modifier == null) {
            return ItemStack.EMPTY;
        }
        StaffModifier.set(result, modifier);
        return result;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        ItemStack[] staffs = base.getItems();
        return staffs.length > 0 ? staffs[0].copy() : ItemStack.EMPTY;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return base.isEmpty() || addition.isEmpty();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STAFF_MODIFIER.get();
    }

    public static class Serializer implements RecipeSerializer<StaffModifierRecipe> {
        @Override
        public StaffModifierRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient base = Ingredient.fromJson(GsonHelper.getNonNull(json, "base"), false);
            Ingredient addition = Ingredient.fromJson(GsonHelper.getNonNull(json, "addition"), false);
            return new StaffModifierRecipe(id, base, addition);
        }

        @Override
        public StaffModifierRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new StaffModifierRecipe(id, Ingredient.fromNetwork(buf), Ingredient.fromNetwork(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, StaffModifierRecipe recipe) {
            recipe.base.toNetwork(buf);
            recipe.addition.toNetwork(buf);
        }
    }
}
