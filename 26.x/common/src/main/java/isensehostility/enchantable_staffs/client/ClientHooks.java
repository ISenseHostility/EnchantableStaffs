package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * Client-side state that common code may touch. Safe to load on a dedicated
 * server: it only references client classes inside methods that never run there.
 */
public final class ClientHooks {
    private static boolean client;
    private static int charge;
    private static int maxCharge;
    private static int efficientElement = -1;

    private ClientHooks() {
    }

    public static void markClient() {
        client = true;
    }

    public static boolean isClient() {
        return client;
    }

    public static void setChargeData(int charge, int maxCharge, int efficientElement) {
        ClientHooks.charge = charge;
        ClientHooks.maxCharge = maxCharge;
        ClientHooks.efficientElement = efficientElement;
    }

    public static int getCharge() {
        return charge;
    }

    public static int getMaxCharge() {
        return maxCharge;
    }

    public static Element getEfficientElement() {
        return efficientElement < 0 ? null : Element.byId(efficientElement);
    }

    /** What the spell costs the local player when cast with {@code staff} (a scroll counts as no staff). */
    public static int getSpellCost(Player player, ItemStack staff, SpellType type) {
        return ChargeManager.getSpellCost(player, staff, type, getEfficientElement());
    }

    public static void appendSpellTooltip(ItemStack stack, Consumer<Component> tooltip, boolean showModifier) {
        StaffTooltips.append(stack, tooltip, showModifier);
    }
}
