package isensehostility.enchantable_staffs.forge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for the shared end-to-end driver. Dev runs only. */
@Mod("enchantable_staffs_e2e")
public class ForgeE2E {
    public ForgeE2E() {
        E2EDriver.initCommon();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> isensehostility.enchantable_staffs.e2e.E2EClientDriver::init);
    }
}
