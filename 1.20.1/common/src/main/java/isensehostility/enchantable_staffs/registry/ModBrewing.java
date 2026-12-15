package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.mixin.PotionBrewingInvoker;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

/**
 * Brewing recipes. Called once, after registration, from each loader's setup.
 */
public final class ModBrewing {
    private static boolean registered;

    private ModBrewing() {
    }

    public static synchronized void register() {
        if (registered || !ModConfig.get().chargePotions) {
            return;
        }
        registered = true;

        mix(Potions.AWKWARD, Items.LAPIS_LAZULI, ModPotions.CHARGE_ESCALATION.get());
        mix(ModPotions.CHARGE_ESCALATION.get(), Items.REDSTONE, ModPotions.CHARGE_ESCALATION_LONG.get());
        mix(ModPotions.CHARGE_ESCALATION.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_1.get());
        mix(ModPotions.CHARGE_ESCALATION_STRONG_1.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_2.get());
        mix(ModPotions.CHARGE_ESCALATION_STRONG_2.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_3.get());

        mix(ModPotions.CHARGE_ESCALATION.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN.get());
        mix(ModPotions.CHARGE_ESCALATION_LONG.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_LONG.get());
        mix(ModPotions.CHARGE_ESCALATION_STRONG_1.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_1.get());
        mix(ModPotions.CHARGE_ESCALATION_STRONG_2.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_2.get());
        mix(ModPotions.CHARGE_ESCALATION_STRONG_3.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_3.get());
        mix(ModPotions.CHARGE_BREAKDOWN.get(), Items.REDSTONE, ModPotions.CHARGE_BREAKDOWN_LONG.get());
        mix(ModPotions.CHARGE_BREAKDOWN.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_1.get());
        mix(ModPotions.CHARGE_BREAKDOWN_STRONG_1.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_2.get());
        mix(ModPotions.CHARGE_BREAKDOWN_STRONG_2.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_3.get());

        mix(Potions.AWKWARD, Items.ICE, ModPotions.CHARGE_INSERTION.get());
        mix(ModPotions.CHARGE_INSERTION.get(), Items.GLOWSTONE_DUST, ModPotions.CHARGE_INSERTION_STRONG.get());

        mix(ModPotions.CHARGE_INSERTION.get(), Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_SICKNESS.get());
        mix(ModPotions.CHARGE_SICKNESS.get(), Items.REDSTONE, ModPotions.CHARGE_SICKNESS_LONG.get());
    }

    private static void mix(Potion input, Item ingredient, Potion output) {
        PotionBrewingInvoker.enchantableStaffs$addMix(input, ingredient, output);
    }
}
