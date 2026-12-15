package isensehostility.enchantable_staffs.fabric;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.blay09.mods.balm.api.client.BalmClient;
import net.fabricmc.api.ClientModInitializer;

public class FabricEnchantableStaffsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initialize(EnchantableStaffs.MOD_ID, EmptyLoadContext.INSTANCE, () -> {
            EnchantableStaffsClient.initialize();
            EnchantableStaffsClient.registerItemProperties();
        });
    }
}
