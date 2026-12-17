package isensehostility.enchantable_staffs.neoforge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(value = EnchantableStaffs.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeEnchantableStaffsClient {
    public NeoForgeEnchantableStaffsClient(IEventBus modEventBus, ModContainer container) {
        BalmClient.initializeMod(EnchantableStaffs.MOD_ID, new NeoForgeLoadContext(container, modEventBus), EnchantableStaffsClient::initialize);
    }
}
