package isensehostility.enchantable_staffs.neoforge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import isensehostility.enchantable_staffs.e2e.SmokeTest;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Test-only mod: the server half of the end-to-end session, and the smoke test. */
@Mod("enchantable_staffs_e2e")
public class NeoForgeE2E {
    public NeoForgeE2E() {
        E2EDriver.initCommon();
        SmokeTest.init(FakePlayerFactory::getMinecraft);
    }
}
