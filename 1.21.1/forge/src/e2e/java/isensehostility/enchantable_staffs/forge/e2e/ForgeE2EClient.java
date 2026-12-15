package isensehostility.enchantable_staffs.forge.e2e;

import isensehostility.enchantable_staffs.e2e.E2EClientDriver;

/** Only loaded on the physical client. */
final class ForgeE2EClient {
    private ForgeE2EClient() {
    }

    static void init() {
        E2EClientDriver.init();
    }
}
