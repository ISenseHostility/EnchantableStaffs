package isensehostility.enchantable_staffs.forge.e2e;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import isensehostility.enchantable_staffs.e2e.E2EDriver;
import isensehostility.enchantable_staffs.e2e.SmokeTest;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.util.UUID;

/** Test-only mod that drives the end-to-end session and the smoke test. */
@Mod("enchantable_staffs_e2e")
public class ForgeE2E {
    public ForgeE2E() {
        E2EDriver.initCommon();
        SmokeTest.init(ForgeE2E::fakePlayer);
        if (FMLEnvironment.dist.isClient()) {
            ForgeE2EClient.init();
        }
    }

    /** Forge itself no longer has a fake player: one that isn't in the level and whose packets go nowhere. */
    private static ServerPlayer fakePlayer(ServerLevel level) {
        GameProfile profile = new GameProfile(new UUID(0L, 1L), "[Smoke test]");
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(level.getServer(), connection, player, CommonListenerCookie.createInitial(profile, false));
        return player;
    }
}
