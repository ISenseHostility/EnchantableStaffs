package isensehostility.enchantable_staffs.network;

import isensehostility.enchantable_staffs.charge.ModifierLogic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/**
 * Client -> server: the player left-clicked with a staff. Carries no data:
 * the server only ever looks at the sender's own held items.
 */
public record StaffLeftClickMessage() {
    public static final StaffLeftClickMessage INSTANCE = new StaffLeftClickMessage();

    public static void encode(StaffLeftClickMessage message, FriendlyByteBuf buf) {
    }

    public static StaffLeftClickMessage decode(FriendlyByteBuf buf) {
        return INSTANCE;
    }

    public static void handle(ServerPlayer player, StaffLeftClickMessage message) {
        ModifierLogic.onLeftClick(player);
    }
}
