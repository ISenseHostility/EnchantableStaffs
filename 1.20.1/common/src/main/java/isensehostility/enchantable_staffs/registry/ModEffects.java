package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.effect.ChargeInsertionEffect;
import isensehostility.enchantable_staffs.effect.EntangledEffect;
import isensehostility.enchantable_staffs.effect.GillsEffect;
import isensehostility.enchantable_staffs.effect.StaffMobEffect;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.BalmRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

import java.util.function.Supplier;

public final class ModEffects {
    public static DeferredObject<MobEffect> GILLS;
    public static DeferredObject<MobEffect> CRITICAL;
    public static DeferredObject<MobEffect> ELEMENTAL_EFFICIENCY;
    public static DeferredObject<MobEffect> ENTANGLED;
    public static DeferredObject<MobEffect> CHARGE_ESCALATION;
    public static DeferredObject<MobEffect> CHARGE_BREAKDOWN;
    public static DeferredObject<MobEffect> CHARGE_SICKNESS;
    public static DeferredObject<MobEffect> CHARGE_INSERTION;

    private ModEffects() {
    }

    public static void initialize(BalmRegistries registries) {
        GILLS = register(registries, "gills", GillsEffect::new);
        CRITICAL = register(registries, "critical", () -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 0xE8C547));
        ELEMENTAL_EFFICIENCY = register(registries, "elemental_efficiency", () -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 0x9B59D0));
        ENTANGLED = register(registries, "entangled", EntangledEffect::new);
        CHARGE_ESCALATION = register(registries, "charge_escalation", () -> new StaffMobEffect(MobEffectCategory.BENEFICIAL, 4058623));
        CHARGE_BREAKDOWN = register(registries, "charge_breakdown", () -> new StaffMobEffect(MobEffectCategory.HARMFUL, 4171955));
        CHARGE_SICKNESS = register(registries, "charge_sickness", () -> new StaffMobEffect(MobEffectCategory.HARMFUL, 3856509));
        CHARGE_INSERTION = register(registries, "charge_insertion", ChargeInsertionEffect::new);
    }

    private static DeferredObject<MobEffect> register(BalmRegistries registries, String name, Supplier<MobEffect> supplier) {
        return registries.register(BuiltInRegistries.MOB_EFFECT, id -> supplier.get(), EnchantableStaffs.id(name));
    }
}
