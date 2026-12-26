package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.effect.ChargeInsertionEffect;
import isensehostility.enchantable_staffs.effect.EntangledEffect;
import isensehostility.enchantable_staffs.effect.GillsEffect;
import isensehostility.enchantable_staffs.effect.StaffMobEffect;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class ModEffects {
    public static Holder<MobEffect> GILLS;
    public static Holder<MobEffect> CRITICAL;
    public static Holder<MobEffect> ELEMENTAL_EFFICIENCY;
    public static Holder<MobEffect> ENTANGLED;
    public static Holder<MobEffect> CHARGE_ESCALATION;
    public static Holder<MobEffect> CHARGE_BREAKDOWN;
    public static Holder<MobEffect> CHARGE_SICKNESS;
    public static Holder<MobEffect> CHARGE_INSERTION;

    private ModEffects() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.registrar(Registries.MOB_EFFECT, effects -> {
            GILLS = effects.register("gills", id -> new GillsEffect());
            CRITICAL = effects.register("critical", id -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 0xE8C547));
            ELEMENTAL_EFFICIENCY = effects.register("elemental_efficiency", id -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 0x9B59D0));
            ENTANGLED = effects.register("entangled", id -> new EntangledEffect());
            CHARGE_ESCALATION = effects.register("charge_escalation", id -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 4058623));
            CHARGE_BREAKDOWN = effects.register("charge_breakdown", id -> new StaffMobEffect(MobEffectCategory.HARMFUL, 4171955));
            CHARGE_SICKNESS = effects.register("charge_sickness", id -> new StaffMobEffect(MobEffectCategory.HARMFUL, 3856509));
            CHARGE_INSERTION = effects.register("charge_insertion", id -> new ChargeInsertionEffect());
        });
    }
}
