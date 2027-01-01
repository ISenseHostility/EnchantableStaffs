package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.item.StaffUpgrades;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A staff crafted from another staff keeps its spell and the rest (see {@link StaffUpgrades}). In here rather than in a
 * recipe type of its own, so recipe viewers and datapacks still see ordinary shaped recipes.
 */
@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {
    // With its descriptor: there is a synthetic bridge of the same name.
    @Inject(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
    private void enchantableStaffs$keepMagic(CraftingContainer container, RegistryAccess registries, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        ItemStack kept = StaffUpgrades.keepMagic(result, container.getItems());
        if (kept != result) {
            cir.setReturnValue(kept);
        }
    }
}
