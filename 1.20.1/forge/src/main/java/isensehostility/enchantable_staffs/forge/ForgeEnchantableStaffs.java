package isensehostility.enchantable_staffs.forge;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import isensehostility.enchantable_staffs.registry.ModBrewing;
import isensehostility.enchantable_staffs.registry.ModItems;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(EnchantableStaffs.MOD_ID)
public class ForgeEnchantableStaffs {

    public ForgeEnchantableStaffs() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeLoadContext context = new ForgeLoadContext(modEventBus);
        Balm.initialize(EnchantableStaffs.MOD_ID, context, EnchantableStaffs::initialize);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ForgeEnchantableStaffs::fillCreativeTab);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            BalmClient.initialize(EnchantableStaffs.MOD_ID, context, EnchantableStaffsClient::initialize);
            modEventBus.addListener(ForgeEnchantableStaffs::clientSetup);
        });
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModBrewing::register);
    }

    private static void fillCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(ModItems.CREATIVE_TAB)) {
            ModItems.addSpellScrolls(event);
        }
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(EnchantableStaffsClient::registerItemProperties);
    }
}
