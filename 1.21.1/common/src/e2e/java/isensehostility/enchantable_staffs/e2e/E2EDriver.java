package isensehostility.enchantable_staffs.e2e;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.PlayerLoginEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Loader-neutral end-to-end session (server half, see {@link E2EClientDriver}), enabled with -Denchantable_staffs.e2e=true.
 * The server equips joining players with a known loadout; the client joins a
 * dedicated server and checks the HUD, casting over the network, the Gluttony
 * left-click packet, synced config and the staff tooltip. Results go to
 * e2e-result.txt and screenshots/ in the client's run directory. Never shipped.
 */
public final class E2EDriver {
    public static final boolean ENABLED = Boolean.getBoolean("enchantable_staffs.e2e");

    private E2EDriver() {
    }

    public static void initCommon() {
        if (!ENABLED) {
            return;
        }
        Balm.getEvents().onEvent(PlayerLoginEvent.class, event -> event.getPlayer().getServer().execute(() -> equip(event.getPlayer())));
    }

    private static void equip(ServerPlayer player) {
        var server = player.getServer();
        player.setGameMode(GameType.SURVIVAL);
        server.overworld().setDayTime(6000);
        server.overworld().setWeatherParameters(6000, 0, false, false);

        ItemStack heal = new ItemStack(ModItems.REINFORCED_GOLD_STAFF.asItem());
        heal.enchant(ModEnchantments.holder(player.registryAccess(), SpellType.HEAL.getKey()), 2);
        StaffModifier.set(heal, StaffModifier.GLUTTONY);
        ItemStack fireball = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        fireball.enchant(ModEnchantments.holder(player.registryAccess(), SpellType.FIREBALL.getKey()), 3);
        ItemStack scroll = new ItemStack(ModItems.SCROLL.asItem());
        scroll.enchant(ModEnchantments.holder(player.registryAccess(), SpellType.BARKSKIN.getKey()), 1);
        ItemStack cold = new ItemStack(ModItems.IRON_STAFF.asItem());
        StaffModifier.set(cold, StaffModifier.COLD_AFFINITY);

        player.removeAllEffects();
        player.getInventory().clearContent();
        player.getInventory().items.set(0, heal);
        player.getInventory().items.set(1, fireball);
        player.getInventory().items.set(2, scroll);
        player.getInventory().items.set(3, cold);
        player.getInventory().items.set(4, new ItemStack(ModItems.NETHERITE_STAFF.asItem()));
        player.getInventory().items.set(5, new ItemStack(ModItems.GLOWING_QUILL.asItem()));
        player.getInventory().selected = 0;
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BREAD, 16));
        player.setHealth(8.0F);
        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player));
        ChargeManager.sync(player, true);
        player.inventoryMenu.broadcastChanges();
    }
}
