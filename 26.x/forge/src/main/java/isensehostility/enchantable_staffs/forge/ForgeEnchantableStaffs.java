package isensehostility.enchantable_staffs.forge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(EnchantableStaffs.MOD_ID)
public class ForgeEnchantableStaffs {

    public ForgeEnchantableStaffs(FMLJavaModLoadingContext modLoadingContext) {
        ForgeLoadContext context = new ForgeLoadContext(modLoadingContext.getModBusGroup());
        Balm.initializeMod(EnchantableStaffs.MOD_ID, context, EnchantableStaffs::initialize);
        if (FMLEnvironment.dist.isClient()) {
            ForgeEnchantableStaffsClient.initialize(context);
        }
    }
}
