package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.core.BalmRegistrar;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

/**
 * Charge potions. Long and strong variants share their base potion's name,
 * like vanilla's, so they share its translations.
 */
public final class ModPotions {
    public static Holder<Potion> CHARGE_ESCALATION;
    public static Holder<Potion> CHARGE_ESCALATION_LONG;
    public static Holder<Potion> CHARGE_ESCALATION_STRONG_1;
    public static Holder<Potion> CHARGE_ESCALATION_STRONG_2;
    public static Holder<Potion> CHARGE_ESCALATION_STRONG_3;
    public static Holder<Potion> CHARGE_BREAKDOWN;
    public static Holder<Potion> CHARGE_BREAKDOWN_LONG;
    public static Holder<Potion> CHARGE_BREAKDOWN_STRONG_1;
    public static Holder<Potion> CHARGE_BREAKDOWN_STRONG_2;
    public static Holder<Potion> CHARGE_BREAKDOWN_STRONG_3;
    public static Holder<Potion> CHARGE_SICKNESS;
    public static Holder<Potion> CHARGE_SICKNESS_LONG;
    public static Holder<Potion> CHARGE_INSERTION;
    public static Holder<Potion> CHARGE_INSERTION_STRONG;

    private ModPotions() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.registrar(Registries.POTION, potions -> {
            CHARGE_ESCALATION = register(potions, "charge_escalation", "charge_escalation", ModEffects.CHARGE_ESCALATION, 2400, 0);
            CHARGE_ESCALATION_LONG = register(potions, "charge_escalation_long", "charge_escalation", ModEffects.CHARGE_ESCALATION, 4800, 0);
            CHARGE_ESCALATION_STRONG_1 = register(potions, "charge_escalation_strong_1", "charge_escalation", ModEffects.CHARGE_ESCALATION, 2400, 1);
            CHARGE_ESCALATION_STRONG_2 = register(potions, "charge_escalation_strong_2", "charge_escalation", ModEffects.CHARGE_ESCALATION, 2400, 2);
            CHARGE_ESCALATION_STRONG_3 = register(potions, "charge_escalation_strong_3", "charge_escalation", ModEffects.CHARGE_ESCALATION, 2400, 3);
            CHARGE_BREAKDOWN = register(potions, "charge_breakdown", "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 2400, 0);
            CHARGE_BREAKDOWN_LONG = register(potions, "charge_breakdown_long", "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 4800, 0);
            CHARGE_BREAKDOWN_STRONG_1 = register(potions, "charge_breakdown_strong_1", "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 2400, 1);
            CHARGE_BREAKDOWN_STRONG_2 = register(potions, "charge_breakdown_strong_2", "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 2400, 2);
            CHARGE_BREAKDOWN_STRONG_3 = register(potions, "charge_breakdown_strong_3", "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 2400, 3);
            CHARGE_SICKNESS = register(potions, "charge_sickness", "charge_sickness", ModEffects.CHARGE_SICKNESS, 600, 0);
            CHARGE_SICKNESS_LONG = register(potions, "charge_sickness_long", "charge_sickness", ModEffects.CHARGE_SICKNESS, 1200, 0);
            CHARGE_INSERTION = register(potions, "charge_insertion", "charge_insertion", ModEffects.CHARGE_INSERTION, 1, 0);
            CHARGE_INSERTION_STRONG = register(potions, "charge_insertion_strong", "charge_insertion", ModEffects.CHARGE_INSERTION, 1, 1);
        });
    }

    private static Holder<Potion> register(BalmRegistrar.Scoped<Potion> potions, String id, String name, Holder<MobEffect> effect, int duration, int amplifier) {
        return ModUtils.holder(potions.register(id, location -> new Potion(name, new MobEffectInstance(effect, duration, amplifier))));
    }
}
