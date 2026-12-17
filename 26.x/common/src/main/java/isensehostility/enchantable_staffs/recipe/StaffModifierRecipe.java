package isensehostility.enchantable_staffs.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Smithing table recipe (no template) that applies a modifier to a staff while
 * keeping its enchantments and other data. A Barrier removes the modifier.
 */
public final class StaffModifierRecipe implements SmithingRecipe {
    public static final MapCodec<StaffModifierRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("base").forGetter(StaffModifierRecipe::base),
            Ingredient.CODEC.fieldOf("addition").forGetter(StaffModifierRecipe::addition)
    ).apply(instance, StaffModifierRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, StaffModifierRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, StaffModifierRecipe::base,
            Ingredient.CONTENTS_STREAM_CODEC, StaffModifierRecipe::addition,
            StaffModifierRecipe::new);

    public static final RecipeSerializer<StaffModifierRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final Ingredient base;
    private final Ingredient addition;
    private @Nullable PlacementInfo placementInfo;

    public StaffModifierRecipe(Ingredient base, Ingredient addition) {
        this.base = base;
        this.addition = addition;
    }

    public Ingredient base() {
        return base;
    }

    public Ingredient addition() {
        return addition;
    }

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
    public ItemStack assemble(SmithingRecipeInput input) {
        StaffModifier modifier = StaffModifier.byMaterial(input.addition().getItem());
        if (modifier == null) {
            return ItemStack.EMPTY;
        }
        ItemStack result = input.base().copyWithCount(1);
        StaffModifier.set(result, modifier);
        return result;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.empty();
    }

    @Override
    public Ingredient baseIngredient() {
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        if (placementInfo == null) {
            placementInfo = PlacementInfo.createFromOptionals(List.of(Optional.empty(), Optional.of(base), Optional.of(addition)));
        }
        return placementInfo;
    }

    @Override
    public List<RecipeDisplay> display() {
        return List.of(new SmithingRecipeDisplay(
                SlotDisplay.Empty.INSTANCE,
                base.display(),
                addition.display(),
                base.display(),
                new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }

    @Override
    public RecipeSerializer<StaffModifierRecipe> getSerializer() {
        return SERIALIZER;
    }
}
