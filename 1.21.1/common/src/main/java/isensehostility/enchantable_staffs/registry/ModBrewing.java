package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

/**
 * Brewing recipes. Called from {@code PotionBrewingMixin} every time the game
 * builds its brewing table (server start, joining a server), on every loader.
 */
public final class ModBrewing {
    private ModBrewing() {
    }

    public static void register(PotionBrewing.Builder builder) {
        if (!ModConfig.get().chargePotions) {
            return;
        }
        mix(builder, Potions.AWKWARD, Items.LAPIS_LAZULI, ModPotions.CHARGE_ESCALATION);
        mix(builder, ModPotions.CHARGE_ESCALATION, Items.REDSTONE, ModPotions.CHARGE_ESCALATION_LONG);
        mix(builder, ModPotions.CHARGE_ESCALATION, Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_1);
        mix(builder, ModPotions.CHARGE_ESCALATION_STRONG_1, Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_2);
        mix(builder, ModPotions.CHARGE_ESCALATION_STRONG_2, Items.GLOWSTONE_DUST, ModPotions.CHARGE_ESCALATION_STRONG_3);

        mix(builder, ModPotions.CHARGE_ESCALATION, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN);
        mix(builder, ModPotions.CHARGE_ESCALATION_LONG, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_LONG);
        mix(builder, ModPotions.CHARGE_ESCALATION_STRONG_1, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_1);
        mix(builder, ModPotions.CHARGE_ESCALATION_STRONG_2, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_2);
        mix(builder, ModPotions.CHARGE_ESCALATION_STRONG_3, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_BREAKDOWN_STRONG_3);
        mix(builder, ModPotions.CHARGE_BREAKDOWN, Items.REDSTONE, ModPotions.CHARGE_BREAKDOWN_LONG);
        mix(builder, ModPotions.CHARGE_BREAKDOWN, Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_1);
        mix(builder, ModPotions.CHARGE_BREAKDOWN_STRONG_1, Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_2);
        mix(builder, ModPotions.CHARGE_BREAKDOWN_STRONG_2, Items.GLOWSTONE_DUST, ModPotions.CHARGE_BREAKDOWN_STRONG_3);

        mix(builder, Potions.AWKWARD, Items.ICE, ModPotions.CHARGE_INSERTION);
        mix(builder, ModPotions.CHARGE_INSERTION, Items.GLOWSTONE_DUST, ModPotions.CHARGE_INSERTION_STRONG);

        mix(builder, ModPotions.CHARGE_INSERTION, Items.FERMENTED_SPIDER_EYE, ModPotions.CHARGE_SICKNESS);
        mix(builder, ModPotions.CHARGE_SICKNESS, Items.REDSTONE, ModPotions.CHARGE_SICKNESS_LONG);
    }

    private static void mix(PotionBrewing.Builder builder, Holder<Potion> input, Item ingredient, Holder<Potion> output) {
        builder.addMix(input, ingredient, output);
    }
}
