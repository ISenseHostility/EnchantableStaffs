package isensehostility.enchantable_staffs.network;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.api.network.BalmNetworking;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void initialize(BalmNetworking networking) {
        networking.registerClientboundPacket(EnchantableStaffs.id("charge_sync"), ChargeSyncMessage.class,
                ChargeSyncMessage::encode, ChargeSyncMessage::decode, ChargeSyncMessage::handle);
        networking.registerServerboundPacket(EnchantableStaffs.id("staff_left_click"), StaffLeftClickMessage.class,
                StaffLeftClickMessage::encode, StaffLeftClickMessage::decode, StaffLeftClickMessage::handle);
    }
}
