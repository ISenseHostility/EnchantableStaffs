package isensehostility.enchantable_staffs.viewer.jei;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.recipe.StaffModifierRecipe;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.viewer.ViewerRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;

import java.util.ArrayList;
import java.util.List;

/** Just Enough Items: see {@link ViewerRecipes}. Only loaded when JEI is installed. */
@JeiPlugin
public final class StaffsJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return EnchantableStaffs.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.SCROLL.asItem(), new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return ViewerRecipes.scrollSubtype(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return ViewerRecipes.scrollSubtype(stack).toString();
            }
        });
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getSmithingCategory().addExtension(StaffModifierRecipe.class, new StaffModifierExtension());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RegistryAccess registries = level.registryAccess();
        List<RecipeHolder<SmithingRecipe>> smithing = new ArrayList<>();
        for (ViewerRecipes.Recipe recipe : ViewerRecipes.modifiers()) {
            smithing.add(new RecipeHolder<>(recipe.id(),
                    new StaffModifierRecipe(Ingredient.of(recipe.staffs().stream()), Ingredient.of(recipe.addition()))));
        }
        registration.addRecipes(RecipeTypes.SMITHING, smithing);

        registration.addRecipes(RecipeTypes.ANVIL, ViewerRecipes.scrolls(registries).stream()
                .map(recipe -> registration.getVanillaRecipeFactory()
                        .createAnvilRecipe(recipe.staffs(), List.of(recipe.addition()), recipe.results(), recipe.id()))
                .toList());

        for (ViewerRecipes.Page page : ViewerRecipes.pages(registries)) {
            registration.addItemStackInfo(page.stack(), page.text().toArray(Component[]::new));
        }
    }

    /** The real recipe is one for all modifiers, so it can't say what comes out: the ones above replace it. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IRecipeManager recipes = runtime.getRecipeManager();
        List<RecipeHolder<SmithingRecipe>> real = recipes.createRecipeLookup(RecipeTypes.SMITHING).get()
                .filter(recipe -> recipe.value() instanceof StaffModifierRecipe && !recipe.id().getPath().startsWith("/"))
                .toList();
        if (!real.isEmpty()) {
            recipes.hideRecipes(RecipeTypes.SMITHING, real);
        }
    }
}
