package isensehostility.enchantable_staffs.network;

import isensehostility.enchantable_staffs.client.ClientHooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

/**
 * Server -> owning client: current charge, maximum and efficient element (-1 = none).
 */
public record ChargeSyncMessage(int charge, int maxCharge, int efficientElement) {

    public static void encode(ChargeSyncMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.charge);
        buf.writeVarInt(message.maxCharge);
        buf.writeVarInt(message.efficientElement + 1);
    }

    public static ChargeSyncMessage decode(FriendlyByteBuf buf) {
        return new ChargeSyncMessage(buf.readVarInt(), buf.readVarInt(), buf.readVarInt() - 1);
    }

    public static void handle(Player player, ChargeSyncMessage message) {
        ClientHooks.setChargeData(message.charge, message.maxCharge, message.efficientElement);
    }
}
