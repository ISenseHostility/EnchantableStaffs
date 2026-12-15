package isensehostility.enchantable_staffs.network;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Client -> server: the player left-clicked with a staff. Carries no data:
 * the server only ever looks at the sender's own held items.
 */
public record StaffLeftClickMessage() implements CustomPacketPayload {
    public static final StaffLeftClickMessage INSTANCE = new StaffLeftClickMessage();
    public static final Type<StaffLeftClickMessage> TYPE = new Type<>(EnchantableStaffs.id("staff_left_click"));
    public static final StreamCodec<ByteBuf, StaffLeftClickMessage> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    public static void handle(ServerPlayer player, StaffLeftClickMessage message) {
        ModifierLogic.onLeftClick(player);
    }

    @Override
    public Type<StaffLeftClickMessage> type() {
        return TYPE;
    }
}
