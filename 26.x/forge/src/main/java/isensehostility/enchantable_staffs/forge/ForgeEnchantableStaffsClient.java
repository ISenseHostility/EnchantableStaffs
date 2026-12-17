package isensehostility.enchantable_staffs.forge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;

/** Only loaded on the physical client. */
final class ForgeEnchantableStaffsClient {
    private ForgeEnchantableStaffsClient() {
    }

    static void initialize(ForgeLoadContext context) {
        BalmClient.initializeMod(EnchantableStaffs.MOD_ID, context, EnchantableStaffsClient::initialize);
    }
}
