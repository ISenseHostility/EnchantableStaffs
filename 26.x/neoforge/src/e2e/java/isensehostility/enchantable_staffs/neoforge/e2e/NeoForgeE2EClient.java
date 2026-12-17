package isensehostility.enchantable_staffs.neoforge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EClientDriver;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/** Test-only mod: drives the client through the end-to-end session. */
@Mod(value = "enchantable_staffs_e2e", dist = Dist.CLIENT)
public class NeoForgeE2EClient {
    public NeoForgeE2EClient() {
        E2EClientDriver.init();
    }
}
