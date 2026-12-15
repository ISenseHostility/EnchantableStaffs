package isensehostility.enchantable_staffs.network;

import net.blay09.mods.balm.api.network.BalmNetworking;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void initialize(BalmNetworking networking) {
        networking.registerClientboundPacket(ChargeSyncMessage.TYPE, ChargeSyncMessage.class,
                ChargeSyncMessage.STREAM_CODEC.cast(), ChargeSyncMessage::handle);
        networking.registerServerboundPacket(StaffLeftClickMessage.TYPE, StaffLeftClickMessage.class,
                StaffLeftClickMessage.STREAM_CODEC.cast(), StaffLeftClickMessage::handle);
    }
}
