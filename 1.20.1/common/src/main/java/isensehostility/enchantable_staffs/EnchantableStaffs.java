package isensehostility.enchantable_staffs;

import isensehostility.enchantable_staffs.charge.GreedValues;
import isensehostility.enchantable_staffs.command.StaffCommands;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.event.ModEvents;
import isensehostility.enchantable_staffs.network.ModNetworking;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.registry.ModPotions;
import isensehostility.enchantable_staffs.registry.ModRecipes;
import isensehostility.enchantable_staffs.registry.ModTriggers;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

/**
 * Loader-independent entrypoint. Fabric and Forge call {@link #initialize()} through Balm.
 * <p>
 * What a Greed staff takes is data: {@code data/<namespace>/enchantable_staffs/greed_values} (see {@link GreedValues}).
 */
public final class EnchantableStaffs {
    public static final String MOD_ID = "enchantable_staffs";
    public static final Logger LOGGER = LoggerFactory.getLogger("Enchantable Staffs");

    private EnchantableStaffs() {
    }

    public static void initialize() {
        ModConfig.register();
        ModEffects.initialize(Balm.getRegistries());
        ModPotions.initialize(Balm.getRegistries());
        ModEnchantments.initialize(Balm.getRegistries());
        ModBlocks.initialize(Balm.getBlocks());
        ModItems.initialize(Balm.getItems());
        ModRecipes.initialize(Balm.getRecipes());
        ModTriggers.initialize();
        Balm.addServerReloadListener(id("greed_values"), (Consumer<ResourceManager>) GreedValues::reload);
        ModNetworking.initialize(Balm.getNetworking());
        ModEvents.initialize(Balm.getEvents());
        Balm.getCommands().register(StaffCommands::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
