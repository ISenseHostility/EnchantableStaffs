package isensehostility.enchantable_staffs.fabric;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.registry.ModBrewing;
import isensehostility.enchantable_staffs.registry.ModItems;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.EmptyLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

public class FabricEnchantableStaffs implements ModInitializer {
    @Override
    public void onInitialize() {
        Balm.initialize(EnchantableStaffs.MOD_ID, EmptyLoadContext.INSTANCE, () -> {
            EnchantableStaffs.initialize();
            // Fabric registers immediately, so the potions already exist here.
            ModBrewing.register();
        });
        ItemGroupEvents.modifyEntriesEvent(ModItems.CREATIVE_TAB).register(ModItems::addSpellScrolls);
    }
}
