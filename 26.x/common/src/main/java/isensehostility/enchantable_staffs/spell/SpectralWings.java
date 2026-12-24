package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.compat.Compat;
import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Temporary elytra. The chestplate it replaces is stored on the player and
 * always comes back: on expiry, on death (so it drops or is kept as usual)
 * and after relogging. The last seconds are counted down, and someone still in
 * the air when the wings vanish floats down.
 */
public final class SpectralWings {
    private static final String TICKS = "spectral_wings_ticks";
    private static final String SAVED_CHEST = "spectral_wings_chest";
    public static final int DURATION = 800;
    /** From here on, the player is told every second how long the wings last. */
    public static final int WARNING = 100;
    /** Slow Falling for someone whose wings vanish in mid-air. */
    public static final int SLOW_FALLING = 200;

    private SpectralWings() {
    }

    public static boolean isWings(ItemStack stack) {
        return stack.is(Items.ELYTRA) && stack.has(ModComponents.spectralWings());
    }

    public static boolean activate(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (isWings(chest)) {
            data.putInt(TICKS, DURATION);
            return true;
        }
        if (data.contains(TICKS) || data.contains(SAVED_CHEST)) {
            // The wings were taken off (binding doesn't hold in creative): give back what they replaced first.
            removeWings(player);
            restoreChest(player);
            chest = player.getItemBySlot(EquipmentSlot.CHEST);
        }
        if (!chest.isEmpty() && EnchantmentHelper.has(chest, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) && !player.isCreative()) {
            return false;
        }

        data.remove(SAVED_CHEST);
        if (!chest.isEmpty()) {
            data.store(SAVED_CHEST, ItemStack.CODEC, player.registryAccess().createSerializationContext(NbtOps.INSTANCE), chest);
        }
        data.putInt(TICKS, DURATION);

        ItemStack wings = new ItemStack(Items.ELYTRA);
        wings.enchant(ModEnchantments.holder(player.registryAccess(), Enchantments.BINDING_CURSE), 1);
        wings.enchant(ModEnchantments.holder(player.registryAccess(), Enchantments.VANISHING_CURSE), 1);
        wings.enchant(ModEnchantments.holder(player.registryAccess(), Enchantments.UNBREAKING), 3);
        wings.set(ModComponents.spectralWings(), Unit.INSTANCE);
        wings.set(DataComponents.ITEM_NAME, Component.translatable("item.enchantable_staffs.spectral_wings"));
        player.setItemSlot(EquipmentSlot.CHEST, wings);
        return true;
    }

    public static void tick(ServerPlayer player) {
        CompoundTag data = ChargeManager.data(player);
        if (!data.contains(TICKS)) {
            return;
        }
        int ticks = data.getIntOr(TICKS, 0) - 1;
        if (ticks > 0) {
            data.putInt(TICKS, ticks);
            if (ticks <= WARNING && ticks % 20 == 0 && isWings(player.getItemBySlot(EquipmentSlot.CHEST))) {
                warn(player, ticks);
            }
            return;
        }
        boolean inTheAir = player.isFallFlying() || player.fallDistance > player.getMaxFallDistance();
        removeWings(player);
        restoreChest(player);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (inTheAir && !chest.has(DataComponents.GLIDER)) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING));
        }
    }

    private static void warn(ServerPlayer player, int ticks) {
        player.sendOverlayMessage(Component.translatable("message.enchantable_staffs.wings_ending", ticks / 20).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (ticks == WARNING) {
            ModUtils.soundAt(player.level(), player, SoundEvents.PHANTOM_FLAP);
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
        ItemStack saved = data.read(SAVED_CHEST, ItemStack.OPTIONAL_CODEC, player.registryAccess().createSerializationContext(NbtOps.INSTANCE))
                .orElse(ItemStack.EMPTY);
        data.remove(TICKS);
        data.remove(SAVED_CHEST);
        if (saved.isEmpty()) {
            return;
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            player.setItemSlot(EquipmentSlot.CHEST, saved);
        } else if (!player.getInventory().add(saved)) {
            Compat.drop(player, saved);
        }
    }
}
