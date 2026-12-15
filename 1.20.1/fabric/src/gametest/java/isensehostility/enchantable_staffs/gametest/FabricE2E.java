package isensehostility.enchantable_staffs.gametest;

import isensehostility.enchantable_staffs.e2e.E2EDriver;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoints for the shared end-to-end driver. */
public class FabricE2E implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        E2EDriver.initCommon();
    }

    @Override
    public void onInitializeClient() {
        isensehostility.enchantable_staffs.e2e.E2EClientDriver.init();
    }
}
