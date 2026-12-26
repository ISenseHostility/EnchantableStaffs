package isensehostility.enchantable_staffs;

import isensehostility.enchantable_staffs.charge.GreedValues;
import isensehostility.enchantable_staffs.command.StaffCommands;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.event.ModEvents;
import isensehostility.enchantable_staffs.network.ModNetworking;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.registry.ModPotions;
import isensehostility.enchantable_staffs.registry.ModRecipes;
import isensehostility.enchantable_staffs.registry.ModTriggers;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

/**
 * Loader-independent entrypoint. Fabric, NeoForge and Forge call {@link #initialize(BalmRegistrars)} through Balm.
 * <p>
 * Spells and staff enchantments are data-driven enchantments since 1.21: they live in {@code data/enchantable_staffs/enchantment}.
 * What a Greed staff takes is data too: {@code data/<namespace>/enchantable_staffs/greed_values} (see {@link GreedValues}).
 */
public final class EnchantableStaffs {
    public static final String MOD_ID = "enchantable_staffs";
    public static final Logger LOGGER = LoggerFactory.getLogger("Enchantable Staffs");

    private EnchantableStaffs() {
    }

    public static void initialize(BalmRegistrars registrars) {
        ModConfig.register();
        ModComponents.initialize(registrars);
        ModEffects.initialize(registrars);
        ModPotions.initialize(registrars);
        ModBlocks.initialize(registrars);
        ModItems.initialize(registrars);
        ModRecipes.initialize(registrars);
        ModTriggers.initialize(registrars);
        registrars.resourceReloadListeners(listeners -> listeners.register("greed_values", (Consumer<ResourceManager>) GreedValues::reload));
        ModNetworking.initialize(Balm.networking());
        ModEvents.initialize(Balm.getEvents());
        Balm.getCommands().register(StaffCommands::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
