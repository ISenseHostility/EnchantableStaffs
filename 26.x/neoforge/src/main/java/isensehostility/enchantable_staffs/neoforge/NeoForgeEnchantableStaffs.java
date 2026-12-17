package isensehostility.enchantable_staffs.neoforge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(EnchantableStaffs.MOD_ID)
public class NeoForgeEnchantableStaffs {
    public NeoForgeEnchantableStaffs(IEventBus modEventBus, ModContainer container) {
        Balm.initializeMod(EnchantableStaffs.MOD_ID, new NeoForgeLoadContext(container, modEventBus), EnchantableStaffs::initialize);
    }
}
