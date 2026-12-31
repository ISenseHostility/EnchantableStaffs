package isensehostility.enchantable_staffs.util;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModTags;
import net.blay09.mods.balm.core.BalmHolderRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class ModUtils {
    /** How far before an obstacle a projectile starts. */
    private static final double PROJECTILE_GAP = 0.1D;

    private ModUtils() {
    }

    /**
     * The holder of something registered through Balm. Balm's register returns the holder itself
     * up to 26.2 and a registration wrapping it from 26.3, so this takes either.
     */
    @SuppressWarnings("unchecked")
    public static <T> Holder<T> holder(Object registration) {
        if (registration instanceof Holder<?> holder) {
            return (Holder<T>) holder;
        }
        return ((BalmHolderRegistration<T>) registration).asHolder();
    }

    /** Block ray trace along the player's view, up to {@code range} blocks: the block they look at, grass and flowers included. */
    public static BlockHitResult rayTrace(Level level, Player player, ClipContext.Fluid fluids, double range) {
        return rayTrace(level, player, ClipContext.Block.OUTLINE, fluids, range);
    }

    /** With {@link ClipContext.Block#COLLIDER}, only what a creature would bump into counts: not grass and flowers. */
    private static BlockHitResult rayTrace(Level level, Player player, ClipContext.Block blocks, ClipContext.Fluid fluids, double range) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getViewVector(1.0F).scale(range));
        return level.clip(new ClipContext(start, end, blocks, fluids, player));
    }

    public static boolean hitBlock(BlockHitResult result) {
        return result.getType() == HitResult.Type.BLOCK;
    }

    public static void particles(ServerLevel level, ParticleOptions type, double x, double y, double z) {
        level.sendParticles(type, x, y, z, 20, 0.5D, 0.5D, 0.5D, 0.1D);
    }

    public static void particles(ServerLevel level, ParticleOptions type, Vec3 pos) {
        particles(level, type, pos.x, pos.y, pos.z);
    }

    public static void particlesAtEyes(ServerLevel level, ParticleOptions type, Entity entity) {
        particles(level, type, entity.getX(), entity.getEyeY(), entity.getZ());
    }

    public static void sound(Level level, Vec3 pos, SoundEvent sound) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void soundAt(Level level, Entity entity, SoundEvent sound) {
        level.playSound(null, entity.getX(), entity.getEyeY(), entity.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void sound(Level level, Vec3 pos, Holder<SoundEvent> sound) {
        sound(level, pos, sound.value());
    }

    public static void soundAt(Level level, Entity entity, Holder<SoundEvent> sound) {
        soundAt(level, entity, sound.value());
    }

    /**
     * Where a projectile a player casts starts: {@code distance} blocks ahead on their line of sight, or just before
     * the first block or creature {@code hits} accepts, so it doesn't start past it. That can be a little behind the
     * eyes, when a creature stands so close that they are inside the margin projectiles hit it with.
     */
    public static Vec3 projectileOrigin(Player player, double distance, Predicate<LivingEntity> hits) {
        Vec3 eyes = player.getEyePosition();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 end = eyes.add(direction.scale(distance));
        double start = distance;
        BlockHitResult block = player.level().clip(new ClipContext(eyes, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hitBlock(block)) {
            start = eyes.distanceTo(block.getLocation()) - PROJECTILE_GAP;
        }
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(eyes, end).inflate(1.0D),
                e -> e != player && e.canBeHitByProjectile() && !e.isPassengerOfSameVehicle(player) && hits.test(e))) {
            AABB target = entity.getBoundingBox().inflate(0.3D);
            Vec3 from = target.contains(eyes) ? eyes.subtract(direction) : eyes;
            Vec3 hit = target.clip(from, end).orElse(null);
            if (hit != null) {
                start = Math.min(start, hit.subtract(eyes).dot(direction) - PROJECTILE_GAP);
            }
        }
        return eyes.add(direction.scale(start));
    }

    /**
     * Where the ground is at {@code dx}/{@code dz} from the player, close to the height they stand at: up to 4 blocks up
     * out of the ground, or 8 down to it (or to the surface of a liquid). So this stays in the room or cave they are in.
     * Under the open sky it can be any height. {@code null} when there is no ground.
     */
    public static BlockPos groundNear(ServerLevel level, Player player, double dx, double dz) {
        BlockPos column = BlockPos.containing(player.getX() + dx, player.getY(), player.getZ() + dz);
        if (isGround(level.getBlockState(column))) {
            for (int up = 1; up <= 4; up++) {
                if (!isGround(level.getBlockState(column.above(up)))) {
                    return column.above(up);
                }
            }
        } else {
            for (int down = 0; down <= 8; down++) {
                BlockPos pos = column.below(down);
                BlockState below = level.getBlockState(pos.below());
                if (isGround(below) || !below.getFluidState().isEmpty() && level.getFluidState(pos).isEmpty()) {
                    return pos;
                }
            }
        }
        return !level.dimensionType().hasCeiling() && isUnderOpenSky(player)
                ? level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column) : null;
    }

    /** Something to stand on, as the heightmaps see it: not plants, carpets or liquids. */
    private static boolean isGround(BlockState state) {
        return Heightmap.Types.OCEAN_FLOOR.isOpaque().test(state);
    }

    /** Points between the eyes and the first obstacle, one per block, start excluded. Of liquids, only {@code fluids} are obstacles. */
    public static List<Vec3> lineOfSight(Player player, double range, ClipContext.Fluid fluids) {
        Vec3 start = player.getEyePosition();
        BlockHitResult hit = rayTrace(player.level(), player, ClipContext.Block.COLLIDER, fluids, range);
        Vec3 end = hit.getType() == HitResult.Type.MISS ? start.add(player.getViewVector(1.0F).scale(range)) : hit.getLocation();
        double length = end.distanceTo(start);
        List<Vec3> points = new ArrayList<>();
        Vec3 step = end.subtract(start).normalize();
        for (double d = 1.0D; d <= length; d += 1.0D) {
            points.add(start.add(step.scale(d)));
        }
        return points;
    }

    /** Every living entity within {@code thickness} of the line of sight and not behind a wall, each one only once. */
    public static List<LivingEntity> entitiesAlong(Player player, List<Vec3> line, double thickness) {
        Set<LivingEntity> found = new LinkedHashSet<>();
        for (Vec3 point : line) {
            found.addAll(player.level().getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(thickness),
                    entity -> entity != player && entity.isAlive() && !found.contains(entity) && reaches(player, point, entity.getBoundingBox())));
        }
        return new ArrayList<>(found);
    }

    /** Whether no wall is between {@code point} and the nearest part or the middle of {@code target}. */
    private static boolean reaches(Player player, Vec3 point, AABB target) {
        Vec3 nearest = new Vec3(Math.max(target.minX, Math.min(point.x, target.maxX)), Math.max(target.minY, Math.min(point.y, target.maxY)),
                Math.max(target.minZ, Math.min(point.z, target.maxZ)));
        return isClear(player, point, nearest) || isClear(player, point, target.getCenter());
    }

    private static boolean isClear(Player player, Vec3 from, Vec3 to) {
        return !hitBlock(player.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)));
    }

    /** The first creature {@code filter} accepts along the player's view, up to {@code range} blocks and not through walls. Forgives a near miss. */
    public static LivingEntity aimedAt(Player player, double range, Predicate<LivingEntity> filter) {
        Vec3 start = player.getEyePosition();
        Vec3 end = rayTrace(player.level(), player, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, range).getLocation();
        LivingEntity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1.0D),
                e -> e != player && e.isAlive() && !e.isSpectator() && filter.test(e))) {
            AABB target = entity.getBoundingBox().inflate(0.4D);
            double distance = target.contains(start) ? 0.0D : target.clip(start, end).map(start::distanceToSqr).orElse(Double.MAX_VALUE);
            if (distance < closestDistance) {
                closest = entity;
                closestDistance = distance;
            }
        }
        return closest;
    }

    public static AABB box(Vec3 center, double radius) {
        return new AABB(center, center).inflate(radius);
    }

    public static boolean isMeleeWeapon(ItemStack stack) {
        return stack.is(ModTags.STRENGTHENABLE_WEAPONS);
    }

    public static boolean isInTemperatureRange(LivingEntity entity, float min, float max) {
        float temperature = entity.level().getBiome(entity.blockPosition()).value().getBaseTemperature();
        return temperature >= min && temperature <= max;
    }

    /** Whether a player may change the block at {@code pos} (spawn protection, claims, adventure mode). */
    public static boolean canModify(Player player, BlockPos pos) {
        Level level = player.level();
        return level.isInWorldBounds(pos) && level.mayInteract(player, pos) && player.mayBuild();
    }

    /**
     * Whether a destructive spell (Explosion, Fireball, Draconic Fireball, Wither Skull) going off at {@code pos}
     * may break blocks and start fires: the config allows it and, when a player cast it, they may build there.
     * Projectiles whose caster is gone only follow the config.
     */
    public static boolean spellMayBreakBlocks(Entity caster, BlockPos pos) {
        if (!ModConfig.get().staff.spellsBreakBlocks) {
            return false;
        }
        return !(caster instanceof Player player) || canModify(player, pos);
    }

    /** Whether the entity's eyes are in water, right now: {@code Entity#isEyeInFluid} is as old as its last tick. */
    public static boolean isUnderWater(Entity entity) {
        BlockPos eyes = BlockPos.containing(entity.getEyePosition());
        FluidState fluid = entity.level().getFluidState(eyes);
        return fluid.is(FluidTags.WATER) && entity.getEyeY() < eyes.getY() + fluid.getHeight(entity.level(), eyes);
    }

    /** Whether rain could fall on the entity's head: nothing that blocks motion is above its eyes. */
    public static boolean isUnderOpenSky(Entity entity) {
        BlockPos eyes = BlockPos.containing(entity.getEyePosition());
        return entity.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, eyes).getY() <= eyes.getY();
    }
}
