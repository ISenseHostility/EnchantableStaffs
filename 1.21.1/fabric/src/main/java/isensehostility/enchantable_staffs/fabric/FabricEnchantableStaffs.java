package isensehostility.enchantable_staffs.fabric;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;

public class FabricEnchantableStaffs implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initializeMod(EnchantableStaffs.MOD_ID, EmptyLoadContext.INSTANCE, EnchantableStaffs::initialize);
    }
}
