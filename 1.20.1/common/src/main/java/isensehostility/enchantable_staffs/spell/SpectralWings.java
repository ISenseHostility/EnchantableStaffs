package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Temporary elytra. The chestplate it replaces is stored on the player and
 * always comes back: on expiry, on death (so it drops or is kept as usual)
 * and after relogging.
 */
public final class SpectralWings {
    public static final String WINGS_TAG = "enchantable_staffs:spectral_wings";
    private static final String TICKS = "spectral_wings_ticks";
    private static final String SAVED_CHEST = "spectral_wings_chest";
    public static final int DURATION = 800;

    private SpectralWings() {
    }

    public static boolean isWings(ItemStack stack) {
        return stack.is(Items.ELYTRA) && stack.hasTag() && stack.getTag().getBoolean(WINGS_TAG);
    }

    public static boolean activate(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (isWings(chest)) {
            data.putInt(TICKS, DURATION);
            return true;
        }
        if (!chest.isEmpty() && EnchantmentHelper.hasBindingCurse(chest) && !player.isCreative()) {
            return false;
        }

        data.put(SAVED_CHEST, chest.save(new CompoundTag()));
        data.putInt(TICKS, DURATION);

        ItemStack wings = new ItemStack(Items.ELYTRA);
        wings.enchant(Enchantments.BINDING_CURSE, 1);
        wings.enchant(Enchantments.VANISHING_CURSE, 1);
        wings.enchant(Enchantments.UNBREAKING, 3);
        wings.getOrCreateTag().putBoolean(WINGS_TAG, true);
        wings.setHoverName(Component.translatable("item.enchantable_staffs.spectral_wings"));
        player.setItemSlot(EquipmentSlot.CHEST, wings);
        return true;
    }

    public static void tick(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        if (!data.contains(TICKS)) {
            return;
        }
        int ticks = data.getInt(TICKS) - 1;
        if (ticks > 0) {
            data.putInt(TICKS, ticks);
        } else {
            removeWings(player);
            restoreChest(player);
        }
    }

    /** Puts the saved chestplate back in the chest slot before death drops are handled. */
    public static void onDeath(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        if (data.contains(TICKS) || data.contains(SAVED_CHEST)) {
            removeWings(player);
            restoreChest(player);
        }
    }

    private static void removeWings(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (isWings(inventory.getItem(i))) {
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }
        if (isWings(player.containerMenu.getCarried())) {
            player.containerMenu.setCarried(ItemStack.EMPTY);
        }
    }

    private static void restoreChest(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        ItemStack saved = data.contains(SAVED_CHEST, Tag.TAG_COMPOUND) ? ItemStack.of(data.getCompound(SAVED_CHEST)) : ItemStack.EMPTY;
        data.remove(TICKS);
        data.remove(SAVED_CHEST);
        if (saved.isEmpty()) {
            return;
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            player.setItemSlot(EquipmentSlot.CHEST, saved);
        } else if (!player.getInventory().add(saved)) {
            player.drop(saved, false);
        }
    }
}
