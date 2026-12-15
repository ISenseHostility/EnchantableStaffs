package isensehostility.enchantable_staffs.registry;

import com.mojang.serialization.Codec;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import isensehostility.enchantable_staffs.spell.WarpPoint;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistration;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;

/**
 * Item data. Everything is synced to clients, so nothing is lost when a
 * creative-mode client sends a stack back to the server.
 */
public final class ModComponents {
    private static BalmDataComponentTypeRegistration<StaffModifier> staffModifier;
    private static BalmDataComponentTypeRegistration<WarpPoint> warpPoint;
    private static BalmDataComponentTypeRegistration<Unit> spectralWings;
    private static BalmDataComponentTypeRegistration<Long> strengthenedUntil;

    private ModComponents() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.dataComponentTypes(components -> {
            staffModifier = components.register("staff_modifier", StaffModifier.CODEC, StaffModifier.STREAM_CODEC);
            warpPoint = components.register("warp_point", WarpPoint.CODEC, WarpPoint.STREAM_CODEC);
            spectralWings = components.register("spectral_wings", Codec.unit(Unit.INSTANCE), StreamCodec.unit(Unit.INSTANCE));
            strengthenedUntil = components.register("strengthened_until", Codec.LONG, ByteBufCodecs.VAR_LONG);
        });
    }

    /** The modifier applied to a staff in a smithing table. */
    public static DataComponentType<StaffModifier> staffModifier() {
        return staffModifier.asHolder().value();
    }

    /** Where a Warp staff takes its owner. */
    public static DataComponentType<WarpPoint> warpPoint() {
        return warpPoint.asHolder().value();
    }

    /** Marks the elytra created by Spectral Wings. */
    public static DataComponentType<Unit> spectralWings() {
        return spectralWings.asHolder().value();
    }

    /** Game time at which Magical Strengthening wears off a weapon. */
    public static DataComponentType<Long> strengthenedUntil() {
        return strengthenedUntil.asHolder().value();
    }
}
