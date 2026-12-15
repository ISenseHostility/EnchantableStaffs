package isensehostility.enchantable_staffs.network;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.ClientHooks;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * Server -> owning client: current charge, maximum and efficient element (-1 = none).
 */
public record ChargeSyncMessage(int charge, int maxCharge, int efficientElement) implements CustomPacketPayload {
    public static final Type<ChargeSyncMessage> TYPE = new Type<>(EnchantableStaffs.id("charge_sync"));

    public static final StreamCodec<ByteBuf, ChargeSyncMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ChargeSyncMessage::charge,
            ByteBufCodecs.VAR_INT, ChargeSyncMessage::maxCharge,
            ByteBufCodecs.VAR_INT.map(id -> id - 1, id -> id + 1), ChargeSyncMessage::efficientElement,
            ChargeSyncMessage::new);

    public static void handle(Player player, ChargeSyncMessage message) {
        ClientHooks.setChargeData(message.charge, message.maxCharge, message.efficientElement);
    }

    @Override
    public Type<ChargeSyncMessage> type() {
        return TYPE;
    }
}
