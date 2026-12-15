package isensehostility.enchantable_staffs.neoforge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import net.neoforged.fml.common.Mod;

/** Test-only mod: equips the joining player and checks the server half of the end-to-end session. */
@Mod("enchantable_staffs_e2e")
public class NeoForgeE2E {
    public NeoForgeE2E() {
        E2EDriver.initCommon();
    }
}
