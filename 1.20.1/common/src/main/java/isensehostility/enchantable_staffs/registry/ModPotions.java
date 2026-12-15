package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.api.BalmRegistries;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {
    public static DeferredObject<Potion> CHARGE_ESCALATION;
    public static DeferredObject<Potion> CHARGE_ESCALATION_LONG;
    public static DeferredObject<Potion> CHARGE_ESCALATION_STRONG_1;
    public static DeferredObject<Potion> CHARGE_ESCALATION_STRONG_2;
    public static DeferredObject<Potion> CHARGE_ESCALATION_STRONG_3;
    public static DeferredObject<Potion> CHARGE_BREAKDOWN;
    public static DeferredObject<Potion> CHARGE_BREAKDOWN_LONG;
    public static DeferredObject<Potion> CHARGE_BREAKDOWN_STRONG_1;
    public static DeferredObject<Potion> CHARGE_BREAKDOWN_STRONG_2;
    public static DeferredObject<Potion> CHARGE_BREAKDOWN_STRONG_3;
    public static DeferredObject<Potion> CHARGE_SICKNESS;
    public static DeferredObject<Potion> CHARGE_SICKNESS_LONG;
    public static DeferredObject<Potion> CHARGE_INSERTION;
    public static DeferredObject<Potion> CHARGE_INSERTION_STRONG;

    private ModPotions() {
    }

    public static void initialize(BalmRegistries registries) {
        CHARGE_ESCALATION = register(registries, "charge_escalation", ModEffects.CHARGE_ESCALATION, 2400, 0);
        CHARGE_ESCALATION_LONG = register(registries, "charge_escalation_long", ModEffects.CHARGE_ESCALATION, 4800, 0);
        CHARGE_ESCALATION_STRONG_1 = register(registries, "charge_escalation_strong_1", ModEffects.CHARGE_ESCALATION, 2400, 1);
        CHARGE_ESCALATION_STRONG_2 = register(registries, "charge_escalation_strong_2", ModEffects.CHARGE_ESCALATION, 2400, 2);
        CHARGE_ESCALATION_STRONG_3 = register(registries, "charge_escalation_strong_3", ModEffects.CHARGE_ESCALATION, 2400, 3);
        CHARGE_BREAKDOWN = register(registries, "charge_breakdown", ModEffects.CHARGE_BREAKDOWN, 2400, 0);
        CHARGE_BREAKDOWN_LONG = register(registries, "charge_breakdown_long", ModEffects.CHARGE_BREAKDOWN, 4800, 0);
        CHARGE_BREAKDOWN_STRONG_1 = register(registries, "charge_breakdown_strong_1", ModEffects.CHARGE_BREAKDOWN, 2400, 1);
        CHARGE_BREAKDOWN_STRONG_2 = register(registries, "charge_breakdown_strong_2", ModEffects.CHARGE_BREAKDOWN, 2400, 2);
        CHARGE_BREAKDOWN_STRONG_3 = register(registries, "charge_breakdown_strong_3", ModEffects.CHARGE_BREAKDOWN, 2400, 3);
        CHARGE_SICKNESS = register(registries, "charge_sickness", ModEffects.CHARGE_SICKNESS, 600, 0);
        CHARGE_SICKNESS_LONG = register(registries, "charge_sickness_long", ModEffects.CHARGE_SICKNESS, 1200, 0);
        CHARGE_INSERTION = register(registries, "charge_insertion", ModEffects.CHARGE_INSERTION, 1, 0);
        CHARGE_INSERTION_STRONG = register(registries, "charge_insertion_strong", ModEffects.CHARGE_INSERTION, 1, 1);
    }

    private static DeferredObject<Potion> register(BalmRegistries registries, String name, DeferredObject<MobEffect> effect, int duration, int amplifier) {
        return registries.register(BuiltInRegistries.POTION, id -> new Potion(new MobEffectInstance(effect.get(), duration, amplifier)), EnchantableStaffs.id(name));
    }
}
