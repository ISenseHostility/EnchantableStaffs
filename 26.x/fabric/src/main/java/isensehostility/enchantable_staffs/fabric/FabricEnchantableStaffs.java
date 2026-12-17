package isensehostility.enchantable_staffs.fabric;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;

public class FabricEnchantableStaffs implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(EnchantableStaffs.MOD_ID, FabricLoadContext.INSTANCE, EnchantableStaffs::initialize);
    }
}
