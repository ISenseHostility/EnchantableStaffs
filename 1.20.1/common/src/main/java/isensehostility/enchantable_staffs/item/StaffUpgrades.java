package isensehostility.enchantable_staffs.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Crafting a better staff out of another one (Reinforced Iron, Reinforced Gold, Plated Netherite) keeps what that
 * staff had: its spell and other enchantments, modifier, warp point and name. The smithing table does so by itself.
 */
public final class StaffUpgrades {
    private StaffUpgrades() {
    }

    /**
     * What crafting {@code ingredients} into {@code result} gives: {@code result} itself, unless it is a staff made out of
     * exactly one other. The new staff is undamaged.
     */
    public static ItemStack keepMagic(ItemStack result, List<ItemStack> ingredients) {
        if (!(result.getItem() instanceof StaffItem)) {
            return result;
        }
        ItemStack old = ItemStack.EMPTY;
        for (ItemStack ingredient : ingredients) {
            if (ingredient.getItem() instanceof StaffItem) {
                if (!old.isEmpty()) {
                    return result;
                }
                old = ingredient;
            }
        }
        if (old.isEmpty()) {
            return result;
        }
        ItemStack upgraded = result.copy();
        if (old.getTag() != null) {
            CompoundTag tag = old.getTag().copy();
            if (result.getTag() != null) {
                tag.merge(result.getTag());
            }
            upgraded.setTag(tag);
        }
        upgraded.setDamageValue(0);
        return upgraded;
    }
}
