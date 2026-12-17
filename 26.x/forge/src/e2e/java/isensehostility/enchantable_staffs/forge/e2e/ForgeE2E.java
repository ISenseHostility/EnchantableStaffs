package isensehostility.enchantable_staffs.forge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Test-only mod that drives the end-to-end session. */
@Mod("enchantable_staffs_e2e")
public class ForgeE2E {
    public ForgeE2E() {
        E2EDriver.initCommon();
        if (FMLEnvironment.dist.isClient()) {
            ForgeE2EClient.init();
        }
    }
}
