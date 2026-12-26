package isensehostility.enchantable_staffs.forge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import isensehostility.enchantable_staffs.e2e.SmokeTest;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

/** Forge entrypoint for the shared end-to-end driver. Dev runs only. */
@Mod("enchantable_staffs_e2e")
public class ForgeE2E {
    public ForgeE2E() {
        E2EDriver.initCommon();
        SmokeTest.init(FakePlayerFactory::getMinecraft);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> isensehostility.enchantable_staffs.e2e.E2EClientDriver::init);
    }
}
