package isensehostility.enchantable_staffs.neoforge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = EnchantableStaffs.MOD_ID, dist = Dist.CLIENT)
public class NeoForgeEnchantableStaffsClient {
    public NeoForgeEnchantableStaffsClient(IEventBus modEventBus) {
        BalmClient.initializeMod(EnchantableStaffs.MOD_ID, new NeoForgeLoadContext(modEventBus), EnchantableStaffsClient::initialize);
    }
}
