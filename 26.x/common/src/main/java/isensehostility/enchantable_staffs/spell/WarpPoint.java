package isensehostility.enchantable_staffs.spell;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Warp destination stored on a staff. Only the player who set it can warp there.
 */
public record WarpPoint(ResourceKey<Level> dimension, double x, double y, double z, UUID owner) {
    public static final Codec<WarpPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(WarpPoint::dimension),
            Codec.DOUBLE.fieldOf("x").forGetter(WarpPoint::x),
            Codec.DOUBLE.fieldOf("y").forGetter(WarpPoint::y),
            Codec.DOUBLE.fieldOf("z").forGetter(WarpPoint::z),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(WarpPoint::owner)
    ).apply(instance, WarpPoint::new));

    public static final StreamCodec<ByteBuf, WarpPoint> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.DIMENSION), WarpPoint::dimension,
            ByteBufCodecs.DOUBLE, WarpPoint::x,
            ByteBufCodecs.DOUBLE, WarpPoint::y,
            ByteBufCodecs.DOUBLE, WarpPoint::z,
            UUIDUtil.STREAM_CODEC, WarpPoint::owner,
            WarpPoint::new);

    public Vec3 position() {
        return new Vec3(x, y, z);
    }
}
