package isensehostility.enchantable_staffs.neoforge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(EnchantableStaffs.MOD_ID)
public class NeoForgeEnchantableStaffs {
    public NeoForgeEnchantableStaffs(IEventBus modEventBus) {
        Balm.initializeMod(EnchantableStaffs.MOD_ID, new NeoForgeLoadContext(modEventBus), EnchantableStaffs::initialize);
    }
}
