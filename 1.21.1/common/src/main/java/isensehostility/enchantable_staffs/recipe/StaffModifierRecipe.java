package isensehostility.enchantable_staffs.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import isensehostility.enchantable_staffs.registry.ModRecipes;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;

/**
 * Smithing table recipe (no template) that applies a modifier to a staff while
 * keeping its enchantments and other data. A Barrier removes the modifier.
 */
public record StaffModifierRecipe(Ingredient base, Ingredient addition) implements SmithingRecipe {

    @Override
    public boolean matches(SmithingRecipeInput input, Level level) {
        ItemStack staff = input.base();
        ItemStack material = input.addition();
        if (!input.template().isEmpty() || !base.test(staff) || !addition.test(material)) {
            return false;
        }
        StaffModifier modifier = StaffModifier.byMaterial(material.getItem());
        return modifier != null && modifier != StaffModifier.get(staff);
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input, HolderLookup.Provider registries) {
        StaffModifier modifier = StaffModifier.byMaterial(input.addition().getItem());
        if (modifier == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = input.base().copyWithCount(1);
        StaffModifier.set(result, modifier);
        return result;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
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
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.staffModifier();
    }

    public static class Serializer implements RecipeSerializer<StaffModifierRecipe> {
        private static final MapCodec<StaffModifierRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("base").forGetter(StaffModifierRecipe::base),
                Ingredient.CODEC_NONEMPTY.fieldOf("addition").forGetter(StaffModifierRecipe::addition)
        ).apply(instance, StaffModifierRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, StaffModifierRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, StaffModifierRecipe::base,
                Ingredient.CONTENTS_STREAM_CODEC, StaffModifierRecipe::addition,
                StaffModifierRecipe::new);

        @Override
        public MapCodec<StaffModifierRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, StaffModifierRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
