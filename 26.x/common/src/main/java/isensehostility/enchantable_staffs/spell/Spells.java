package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.compat.Compat;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.entity.Summons;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModTags;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static isensehostility.enchantable_staffs.spell.SpellFeedback.Reason;
import static isensehostility.enchantable_staffs.spell.SpellFeedback.fail;

/**
 * Spell behaviour. Every method runs on the server and returns whether the
 * spell took effect (only then are charge, durability and cooldown spent).
 */
public final class Spells {
    public static final String DRACONIC_LEVEL_TAG = "enchantable_staffs:draconic_fireball";
    /** On the snowball that is an Ice Shard: its spell level. */
    public static final String ICE_SHARD_LEVEL_TAG = "enchantable_staffs:ice_shard";
    /** Marks lightning bolts, projectiles, evoker fangs and dragon's breath that a staff made. */
    public static final String SPELL_ENTITY_TAG = "enchantable_staffs:spell";
    private static final int TARGET_RANGE = 100;
    private static final int SHORT_TARGET_RANGE = 50;
    private static final int ENTANGLE_RANGE = 30;
    private static final int FROST_NOVA_RADIUS = 6;
    private static final int HARVEST_RANGE = 5;
    /** Blocks to either side of the middle of an ice wall, and its height. */
    private static final int ICE_WALL_REACH = 2;
    private static final int ICE_WALL_HEIGHT = 3;
    /** Self-buffs (Gills, Critical, Elemental Efficiency) can be cast again in their last 10 seconds. */
    public static final int RENEW_WINDOW = 200;
    // By id: from 26.4 there are no SoundEvents constants for these (blocks get their sounds from block sound sets).
    private static final SoundEvent POWDER_SNOW_PLACE = blockSound("powder_snow.place");
    private static final SoundEvent ICE_PLACE = blockSound("glass.place");
    private static final SoundEvent ROOTS_PLACE = blockSound("mangrove_roots.place");
    private static final SoundEvent WOOD_PLACE = blockSound("wood.place");
    private static final SoundEvent CROP_BREAK = blockSound("crop.break");

    /** 24 points on a radius-4 ring, in order around the caster. */
    private static final int[][] RING = {
            {4, -1}, {4, 0}, {4, 1}, {3, 2}, {3, 3}, {2, 3}, {1, 4}, {0, 4}, {-1, 4}, {-2, 3}, {-3, 3}, {-3, 2},
            {-4, 1}, {-4, 0}, {-4, -1}, {-3, -2}, {-3, -3}, {-2, -3}, {-1, -4}, {0, -4}, {1, -4}, {2, -3}, {3, -3}, {3, -2}
    };

    private Spells() {
    }

    // ---------------------------------------------------------------- movement

    static boolean teleport(SpellContext c) {
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, c.range(TARGET_RANGE));
        if (!ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_BLOCK, Mth.floor(c.range(TARGET_RANGE)));
        }
        BlockPos target = hit.getBlockPos().relative(hit.getDirection());
        Vec3 destination = findStandingSpot(c.level(), player, target);
        if (destination == null) {
            return fail(c, Reason.NO_ROOM);
        }
        teleportPlayer(c.level(), player, destination);
        return true;
    }

    static boolean warp(SpellContext c) {
        ServerPlayer player = c.player();
        WarpPoint warp = c.staff().get(ModComponents.warpPoint());
        if (warp == null) {
            return fail(c, Reason.WARP_UNSET);
        }
        if (!player.getUUID().equals(warp.owner())) {
            return fail(c, Reason.WARP_NOT_OWNER);
        }
        if (!c.level().dimension().equals(warp.dimension())) {
            return fail(c, Reason.WARP_OTHER_DIMENSION);
        }
        Vec3 destination = warp.position();
        AABB space = player.getDimensions(player.getPose()).makeBoundingBox(destination);
        loadChunks(c.level(), space);
        if (!c.level().noCollision(player, space)) {
            return fail(c, Reason.WARP_OBSTRUCTED);
        }
        teleportPlayer(c.level(), player, destination);
        return true;
    }

    /**
     * Sneak + use with a Warp staff: saves where the player stands. Free (no charge, durability or
     * cooldown), and quiet when the point didn't move, as holding use repeats it.
     */
    public static void setWarpPoint(ServerPlayer player, ItemStack staff) {
        ServerLevel level = player.level();
        WarpPoint point = new WarpPoint(level.dimension(), player.getX(), player.getY(), player.getZ(), player.getUUID());
        WarpPoint old = staff.get(ModComponents.warpPoint());
        staff.set(ModComponents.warpPoint(), point);
        if (old != null && old.owner().equals(point.owner()) && old.dimension().equals(point.dimension())
                && old.position().distanceToSqr(point.position()) < 0.25D) {
            return;
        }
        ModUtils.particlesAtEyes(level, ParticleTypes.ENCHANTED_HIT, player);
        ModUtils.soundAt(level, player, SoundEvents.SHULKER_TELEPORT);
        BlockPos pos = player.blockPosition();
        player.sendOverlayMessage(Component.translatable("message.enchantable_staffs.warp_set", pos.getX(), pos.getY(), pos.getZ())
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    static boolean spectralWings(SpellContext c) {
        if (!SpectralWings.activate(c.player())) {
            return fail(c, Reason.CHEST_BOUND);
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, c.player());
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.ARMOR_EQUIP_ELYTRA);
        return true;
    }

    // ---------------------------------------------------------------- terrain

    static boolean createWater(SpellContext c) {
        if (c.level().environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, c.player().blockPosition())) {
            BlockHitResult hit = ModUtils.rayTrace(c.level(), c.player(), ClipContext.Fluid.NONE, c.range(TARGET_RANGE));
            Vec3 at = hit.getLocation();
            c.level().playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, c.player().getSoundSource(), 0.5F, 2.6F);
            c.level().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 8, 0.3D, 0.3D, 0.3D, 0.0D);
            return fail(c, Reason.EVAPORATES);
        }
        return placeFluid(c, Fluids.WATER, ParticleTypes.FALLING_WATER);
    }

    static boolean createLava(SpellContext c) {
        return placeFluid(c, Fluids.LAVA, ParticleTypes.FALLING_LAVA);
    }

    private static boolean placeFluid(SpellContext c, FlowingFluid fluid, ParticleOptions particle) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(level, player, ClipContext.Fluid.SOURCE_ONLY, c.range(TARGET_RANGE));
        if (!ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_BLOCK, Mth.floor(c.range(TARGET_RANGE)));
        }

        BlockPos clicked = hit.getBlockPos();
        BlockState clickedState = level.getBlockState(clicked);
        BlockPos pos = clickedState.getBlock() instanceof LiquidBlockContainer container && Compat.canPlaceLiquid(container, player, level, clicked, clickedState, fluid)
                ? clicked : clicked.relative(hit.getDirection());
        if (!ModUtils.canModify(player, pos)) {
            return fail(c, Reason.PROTECTED);
        }

        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LiquidBlockContainer container && Compat.canPlaceLiquid(container, player, level, pos, state, fluid)) {
            container.placeLiquid(level, pos, state, fluid.defaultFluidState());
        } else if (state.getFluidState().isSourceOfType(fluid)) {
            return fail(c, Reason.OCCUPIED);
        } else if (state.isAir() || state.canBeReplaced(fluid)) {
            if (!state.isAir() && !state.liquid()) {
                level.destroyBlock(pos, true);
            }
            level.setBlock(pos, fluid.defaultFluidState().createLegacyBlock(), 11);
        } else {
            return fail(c, Reason.OCCUPIED);
        }

        ModUtils.particles(level, particle, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        ModUtils.sound(level, Vec3.atCenterOf(pos), fluid == Fluids.LAVA ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY);
        return true;
    }

    static boolean ringOfFire(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        int placed = 0;
        for (int[] offset : RING) {
            BlockPos pos = ModUtils.groundNear(level, player, offset[0], offset[1]);
            if (pos != null && level.getBlockState(pos).isAir() && ModUtils.canModify(player, pos) && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP)) {
                level.setBlock(pos, BaseFireBlock.getState(level, pos), 11);
                placed++;
            }
        }
        if (placed == 0) {
            return fail(c, Reason.NO_ROOM_FOR_FIRE);
        }
        ModUtils.soundAt(level, player, SoundEvents.FIRECHARGE_USE);
        ModUtils.particles(level, ParticleTypes.FLAME, player.getX(), player.getEyeY(), player.getZ());
        return true;
    }

    static boolean gardenGrowth(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        double range = c.range(player.blockInteractionRange());
        BlockHitResult hit = ModUtils.rayTrace(level, player, ClipContext.Fluid.NONE, range);
        if (!ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_BLOCK, Mth.floor(range));
        }
        BlockPos pos = hit.getBlockPos();
        if (!ModUtils.canModify(player, pos)) {
            return fail(c, Reason.PROTECTED);
        }
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL);
        boolean grown = Balm.hooks().growCrop(boneMeal, level, pos, player);
        if (!grown) {
            BlockPos side = pos.relative(hit.getDirection());
            boolean solid = level.getBlockState(pos).isFaceSturdy(level, pos, hit.getDirection());
            if (solid && BoneMealItem.growWaterPlant(boneMeal, level, side, hit.getDirection())) {
                pos = side;
                grown = true;
            }
        }
        if (!grown) {
            return fail(c, Reason.CANNOT_GROW);
        }
        level.levelEvent(1505, pos, 0);
        ModUtils.particles(level, ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        return true;
    }

    /**
     * A wall of ice across the caster's view, on the block they look at. It follows the ground, replaces
     * nothing but air and plants, leaves out creatures, and melts after 10 seconds ({@code ConjuredIceBlock}).
     */
    static boolean iceWall(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(level, player, ClipContext.Fluid.NONE, c.range(SHORT_TARGET_RANGE));
        if (!ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_BLOCK, Mth.floor(c.range(SHORT_TARGET_RANGE)));
        }
        BlockPos middle = hit.getBlockPos().relative(hit.getDirection());
        Direction across = player.getDirection().getClockWise();
        BlockState ice = ModBlocks.CONJURED_ICE.asBlock().defaultBlockState();
        int placed = 0;
        boolean denied = false;
        for (int side = -ICE_WALL_REACH; side <= ICE_WALL_REACH; side++) {
            BlockPos foot = iceWallFoot(level, middle.relative(across, side));
            for (int y = 0; y < ICE_WALL_HEIGHT; y++) {
                BlockPos pos = foot.above(y);
                if (!hasRoomForIce(level, pos) || !level.isUnobstructed(ice, pos, CollisionContext.empty())) {
                    continue;
                }
                if (!ModUtils.canModify(player, pos)) {
                    denied = true;
                    continue;
                }
                level.setBlockAndUpdate(pos, ice);
                placed++;
            }
        }
        if (placed == 0) {
            return fail(c, denied ? Reason.PROTECTED : Reason.NO_ROOM);
        }
        Vec3 center = Vec3.atCenterOf(middle);
        ModUtils.particles(level, ParticleTypes.SNOWFLAKE, center);
        ModUtils.sound(level, center, ICE_PLACE);
        return true;
    }

    /** Where one column of an ice wall starts: up to 2 blocks up out of the ground, or 3 down to it. */
    private static BlockPos iceWallFoot(ServerLevel level, BlockPos pos) {
        for (int dy = 0; dy <= 2; dy++) {
            if (hasRoomForIce(level, pos.above(dy))) {
                if (dy > 0) {
                    return pos.above(dy);
                }
                for (int down = 0; down <= 3; down++) {
                    if (!hasRoomForIce(level, pos.below(down + 1))) {
                        return pos.below(down);
                    }
                }
                return pos; // nothing to stand on: it hangs in the air
            }
        }
        return pos;
    }

    private static boolean hasRoomForIce(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty();
    }

    /** Harvests the ripe crops around the caster and plants them again with one of the seeds they dropped. */
    static boolean harvest(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        int range = Mth.floor(c.range(HARVEST_RANGE));
        BlockPos center = player.blockPosition();
        int harvested = 0;
        boolean denied = false;
        for (BlockPos at : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            BlockState ripe = level.getBlockState(at);
            BlockState planted = replanted(ripe);
            if (planted == null) {
                continue;
            }
            if (!ModUtils.canModify(player, at)) {
                denied = true;
                continue;
            }
            BlockPos pos = at.immutable();
            ItemStack seed = ripe.getCloneItemStack(level, pos, false);
            List<ItemStack> drops = Block.getDrops(ripe, level, pos, null, player, c.staff());
            for (ItemStack drop : drops) {
                if (!drop.isEmpty() && drop.is(seed.getItem())) {
                    drop.shrink(1);
                    break;
                }
            }
            level.setBlockAndUpdate(pos, planted);
            drops.forEach(drop -> Block.popResource(level, pos, drop));
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 3, 0.3D, 0.3D, 0.3D, 0.0D);
            harvested++;
        }
        if (harvested == 0) {
            return fail(c, denied ? Reason.PROTECTED : Reason.NOTHING_RIPE);
        }
        ModUtils.soundAt(level, player, CROP_BREAK);
        return true;
    }

    /** What a ripe crop looks like freshly planted, or {@code null} for anything that isn't a ripe crop. */
    private static BlockState replanted(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) {
            return crop.isMaxAge(state) ? crop.getStateForAge(0) : null;
        }
        if (state.getBlock() instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE ? state.setValue(NetherWartBlock.AGE, 0) : null;
        }
        if (state.getBlock() instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE ? state.setValue(CocoaBlock.AGE, 0) : null;
        }
        return null;
    }

    // ---------------------------------------------------------------- attacks

    static boolean lightningBolt(SpellContext c) {
        Vec3 pos = aimedSpot(c, c.range(TARGET_RANGE));
        if (pos == null) {
            return fail(c, Reason.NO_AIM, Mth.floor(c.range(TARGET_RANGE)));
        }
        summonLightning(c, pos);
        ModUtils.particles(c.level(), ParticleTypes.FIREWORK, pos.x, pos.y + 1.0D, pos.z);
        return true;
    }

    static boolean lightningCircle(SpellContext c) {
        ServerPlayer player = c.player();
        int[][] offsets = {{10, 0}, {0, 10}, {-10, 0}, {0, -10}, {5, 5}, {-5, -5}, {5, -5}, {-5, 5}};
        boolean struck = false;
        for (int[] offset : offsets) {
            BlockPos pos = ModUtils.groundNear(c.level(), player, offset[0], offset[1]);
            if (pos == null) {
                continue;
            }
            summonLightning(c, Vec3.atBottomCenterOf(pos));
            ModUtils.particles(c.level(), ParticleTypes.FIREWORK, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
            struck = true;
        }
        return struck || fail(c, Reason.NO_GROUND);
    }

    private static void summonLightning(SpellContext c, Vec3 pos) {
        LightningBolt bolt = Compat.LIGHTNING_BOLT.create(c.level(), EntitySpawnReason.TRIGGERED);
        if (bolt != null) {
            bolt.snapTo(pos);
            bolt.setCause(c.player());
            markSpellEntity(bolt); // LightningBoltMixin: it spares whoever the caster may not harm
            c.level().addFreshEntity(bolt);
        }
    }

    static boolean fireball(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 origin = projectileOrigin(c, 2.0D);
        LargeFireball fireball = new LargeFireball(c.level(), player, direction, c.spellLevel());
        fireball.setPos(origin);
        markSpellEntity(fireball); // LargeFireballMixin: follows spellsBreakBlocks instead of mobGriefing; it also spares who it must
        c.level().addFreshEntity(fireball);
        ModUtils.soundAt(c.level(), player, SoundEvents.FIRECHARGE_USE);
        ModUtils.particles(c.level(), ParticleTypes.FLAME, origin);
        return true;
    }

    static boolean draconicFireball(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 origin = projectileOrigin(c, 2.0D);
        DragonFireball fireball = new DragonFireball(c.level(), player, direction);
        fireball.setPos(origin);
        Balm.hooks().getPersistentData(fireball).putInt(DRACONIC_LEVEL_TAG, c.spellLevel());
        markSpellEntity(fireball); // DragonFireballMixin: the breath it leaves is marked too, so it spares who it must
        c.level().addFreshEntity(fireball);
        ModUtils.soundAt(c.level(), player, SoundEvents.ENDER_DRAGON_SHOOT);
        ModUtils.particles(c.level(), ParticleTypes.PORTAL, origin);
        return true;
    }

    /** Called from the DragonFireball mixin when a staff fireball hits something. */
    public static void explodeDraconicFireball(DragonFireball fireball) {
        int power = Balm.hooks().getPersistentData(fireball).getIntOr(DRACONIC_LEVEL_TAG, 0);
        if (power > 0) {
            boolean breakBlocks = mayBreakBlocks(fireball);
            Entity owner = fireball.getOwner();
            SpellExplosions.explode(owner, () -> fireball.level().explode(owner, fireball.getX(), fireball.getY(), fireball.getZ(), power, breakBlocks,
                    breakBlocks ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE));
        }
    }

    static boolean explosion(SpellContext c) {
        Vec3 spot = aimedSpot(c, c.range(TARGET_RANGE));
        if (spot == null) {
            return fail(c, Reason.NO_AIM, Mth.floor(c.range(TARGET_RANGE)));
        }
        Vec3 pos = spot.add(0.0D, 0.5D, 0.0D);
        Level.ExplosionInteraction interaction = ModUtils.spellMayBreakBlocks(c.player(), BlockPos.containing(pos)) ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
        SpellExplosions.explode(c.player(), () -> c.level().explode(c.player(), pos.x, pos.y, pos.z, c.spellLevel() + 0.5F, interaction));
        return true;
    }

    static boolean witherSkull(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        c.level().levelEvent(null, 1024, player.blockPosition(), 0);
        WitherSkull skull = new WitherSkull(c.level(), player, direction);
        skull.setPos(projectileOrigin(c, 1.0D));
        if (player.isShiftKeyDown()) {
            skull.setDangerous(true);
        }
        markSpellEntity(skull); // WitherSkullMixin: follows spellsBreakBlocks instead of mobGriefing; it also spares who it must
        c.level().addFreshEntity(skull);
        ModUtils.particles(c.level(), ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0D, player.getZ());
        return true;
    }

    static boolean flameBreath(SpellContext c) {
        if (ModUtils.isUnderWater(c.player())) {
            return fail(c, Reason.UNDER_WATER);
        }
        for (LivingEntity target : spareProtected(c, breath(c, 8, ParticleTypes.FLAME, ClipContext.Fluid.ANY))) {
            target.igniteForSeconds(5.0F);
            SpellTargets.onIndirectHit(c.player(), target); // fire names no attacker
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.FIRECHARGE_USE);
        return true;
    }

    static boolean freezeBreath(SpellContext c) {
        for (LivingEntity target : spareProtected(c, breath(c, 8, ParticleTypes.SNOWFLAKE))) {
            chill(c.player(), target, 60, 30, 60);
        }
        ModUtils.soundAt(c.level(), c.player(), POWDER_SNOW_PLACE);
        return true;
    }

    /** Freezes and slows everything around the caster. */
    static boolean frostNova(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        double radius = c.range(FROST_NOVA_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e.isAlive() && !(e instanceof ArmorStand) && e.distanceToSqr(player) <= radius * radius && !SpellTargets.isProtected(player, e));
        if (targets.isEmpty()) {
            return fail(c, Reason.NO_CREATURES);
        }
        for (LivingEntity target : targets) {
            chill(player, target, 100, 3, 200);
            ModUtils.particlesAtEyes(level, ParticleTypes.SNOWFLAKE, target);
        }
        level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.5D, player.getZ(), 200, radius / 2.0D, 0.4D, radius / 2.0D, 0.02D);
        ModUtils.soundAt(level, player, POWDER_SNOW_PLACE);
        ModUtils.soundAt(level, player, SoundEvents.PLAYER_HURT_FREEZE);
        return true;
    }

    /** A chunk of ice: a snowball underneath, so it needs nothing new on the client. {@link #hitWithIceShard} does the damage. */
    static boolean iceShard(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Snowball shard = new Snowball(c.level(), player, new ItemStack(Items.BLUE_ICE));
        shard.shoot(direction.x, direction.y, direction.z, 2.5F, 0.0F);
        Balm.hooks().getPersistentData(shard).putInt(ICE_SHARD_LEVEL_TAG, c.spellLevel());
        markSpellEntity(shard); // EntityMixin: it spares whoever the caster may not harm
        c.level().addFreshEntity(shard);
        ModUtils.soundAt(c.level(), player, SoundEvents.SNOWBALL_THROW);
        ModUtils.particles(c.level(), ParticleTypes.SNOWFLAKE, projectileOrigin(c, 2.0D));
        return true;
    }

    /** Called from the Projectile mixin when any projectile hits something. */
    public static void hitWithIceShard(Projectile shard, Entity target) {
        if (!(shard instanceof Snowball) || !(shard.level() instanceof ServerLevel level)) {
            return;
        }
        int spellLevel = Balm.hooks().getPersistentData(shard).getIntOr(ICE_SHARD_LEVEL_TAG, 0);
        if (spellLevel <= 0 || shard.getOwner() instanceof ServerPlayer caster && target != caster && SpellTargets.isProtected(caster, target)) {
            return;
        }
        boolean hurt = target.hurtServer(level, shard.damageSources().thrown(shard, shard.getOwner()), 2.0F + 2.0F * spellLevel);
        if (hurt && target instanceof LivingEntity living) {
            chill(shard.getOwner(), living, 80, 1, 40);
            ModUtils.sound(level, target.position(), SoundEvents.PLAYER_HURT_FREEZE);
        }
    }

    /** Slows a creature down and freezes it over, as powder snow does: shivering, and hurt unless it can't freeze. */
    private static void chill(Entity caster, LivingEntity target, int slowTicks, int amplifier, int frozenTicks) {
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, slowTicks, amplifier), caster);
        target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + frozenTicks));
        if (caster instanceof ServerPlayer player) {
            SpellTargets.onIndirectHit(player, target); // cold names no attacker
        }
    }

    /** Roots the creature the caster is aiming at, and what it rides. */
    static boolean entangle(SpellContext c) {
        ServerPlayer player = c.player();
        double range = c.range(ENTANGLE_RANGE);
        LivingEntity target = ModUtils.aimedAt(player, range, e -> !(e instanceof ArmorStand) && !SpellTargets.isProtected(player, e));
        if (target == null) {
            return fail(c, Reason.NO_TARGET, Mth.floor(range));
        }
        boolean rooted = false;
        for (Entity entity = target; entity != null; entity = entity.getVehicle()) {
            if (entity instanceof LivingEntity living && !SpellTargets.isProtected(player, living)) {
                rooted |= living.addEffect(new MobEffectInstance(ModEffects.ENTANGLED, 100), player);
            }
        }
        if (!rooted) {
            return false;
        }
        SpellTargets.onHit(player, target);
        c.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()),
                target.getX(), target.getY() + 0.2D, target.getZ(), 40, target.getBbWidth() / 2.0D, 0.3D, target.getBbWidth() / 2.0D, 0.0D);
        ModUtils.soundAt(c.level(), target, ROOTS_PLACE);
        ModUtils.soundAt(c.level(), player, ROOTS_PLACE);
        return true;
    }

    static boolean dragonBreath(SpellContext c) {
        DamageSource source = new DamageSource(c.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.DRAGON_BREATH), c.player());
        for (LivingEntity target : spareProtected(c, breath(c, 12, PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F)))) {
            target.hurtServer(c.level(), source, 5.0F);
            SpellTargets.onHit(c.player(), target);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 0), c.player());
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), c.player());
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.ENDER_DRAGON_GROWL);
        return true;
    }

    static boolean healingRay(SpellContext c) {
        List<LivingEntity> targets = breath(c, 12, ParticleTypes.HAPPY_VILLAGER);
        targets.removeIf(target -> !SpellTargets.isHealable(c.player(), target));
        if (targets.isEmpty()) {
            return fail(c, Reason.NOBODY_TO_HEAL);
        }
        for (LivingEntity target : targets) {
            target.heal(4.0F);
            target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200), c.player());
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.AMETHYST_BLOCK_RESONATE);
        return true;
    }

    /** A breath that goes through water. */
    private static List<LivingEntity> breath(SpellContext c, double range, ParticleOptions particle) {
        return breath(c, range, particle, ClipContext.Fluid.NONE);
    }

    /**
     * Draws the breath ({@code range} blocks, more with Reach) and returns everything it touches, excluding the caster, each entity once.
     * Walls and {@code stoppedBy} end it.
     */
    private static List<LivingEntity> breath(SpellContext c, double range, ParticleOptions particle, ClipContext.Fluid stoppedBy) {
        List<Vec3> line = ModUtils.lineOfSight(c.player(), c.range(range), stoppedBy);
        for (Vec3 point : line) {
            c.level().sendParticles(particle, point.x, point.y, point.z, 8, 0.3D, 0.3D, 0.3D, 0.02D);
        }
        return ModUtils.entitiesAlong(c.player(), line, 1.5D);
    }

    /** Leaves out everyone a harmful spell must spare (see {@link SpellTargets#isProtected}). */
    private static List<LivingEntity> spareProtected(SpellContext c, List<LivingEntity> targets) {
        targets.removeIf(target -> SpellTargets.isProtected(c.player(), target));
        return targets;
    }

    static boolean turnUndead(SpellContext c) {
        ServerPlayer player = c.player();
        LivingEntity target = aimedCreature(c, c.range(SHORT_TARGET_RANGE));
        Vec3 center = target != null ? target.position()
                : ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, c.range(SHORT_TARGET_RANGE)).getLocation();
        DamageSource source = c.level().damageSources().indirectMagic(player, player);
        boolean hit = false;
        for (LivingEntity entity : c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(center, 5),
                e -> e.isInvertedHealAndHarm() && !SpellTargets.isProtected(player, e))) {
            entity.hurtServer(c.level(), source, c.spellLevel() * 6.0F);
            SpellTargets.onHit(player, entity);
            ModUtils.particlesAtEyes(c.level(), ParticleTypes.CLOUD, entity);
            hit = true;
        }
        if (!hit) {
            return fail(c, Reason.NO_UNDEAD_THERE);
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.SOUL_ESCAPE);
        return true;
    }

    // ---------------------------------------------------------------- support

    static boolean heal(SpellContext c) {
        return healSelf(c, c.spellLevel() * 2.0F);
    }

    static boolean greaterHeal(SpellContext c) {
        return healSelf(c, 6.0F);
    }

    private static boolean healSelf(SpellContext c, float amount) {
        ServerPlayer player = c.player();
        if (player.getHealth() >= player.getMaxHealth()) {
            return fail(c, Reason.FULL_HEALTH);
        }
        player.heal(amount);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.HAPPY_VILLAGER, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.AMETHYST_BLOCK_CHIME);
        return true;
    }

    static boolean areaHeal(SpellContext c) {
        boolean healed = false;
        for (LivingEntity entity : c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(c.player().position(), c.range(15)))) {
            if (entity.isAlive() && entity.getHealth() < entity.getMaxHealth() && SpellTargets.isHealable(c.player(), entity)) {
                entity.heal(4.0F);
                ModUtils.particlesAtEyes(c.level(), ParticleTypes.HAPPY_VILLAGER, entity);
                healed = true;
            }
        }
        if (!healed) {
            return fail(c, Reason.NOBODY_HURT);
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.AMETHYST_BLOCK_CHIME);
        return true;
    }

    /** Lifts the curses from the item in the other hand or, when that has none, from the armor the caster wears. */
    static boolean cleansing(SpellContext c) {
        ServerPlayer player = c.player();
        boolean cleansed = removeCurses(player.getItemInHand(otherHand(c.hand())));
        if (!cleansed) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack worn = player.getItemBySlot(slot);
                if (slot.isArmor() && !SpectralWings.isWings(worn)) { // the wings have to stay on until they vanish
                    cleansed |= removeCurses(worn);
                }
            }
        }
        if (!cleansed) {
            return fail(c, Reason.NO_CURSES);
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.ENCHANTMENT_TABLE_USE);
        return true;
    }

    private static boolean removeCurses(ItemStack item) {
        if (EnchantmentHelper.getEnchantmentsForCrafting(item).keySet().stream().noneMatch(enchantment -> enchantment.is(EnchantmentTags.CURSE))) {
            return false;
        }
        EnchantmentHelper.updateEnchantments(item, mutable -> mutable.removeIf(enchantment -> enchantment.is(EnchantmentTags.CURSE)));
        return true;
    }

    static boolean cureIllness(SpellContext c) {
        ServerPlayer player = c.player();
        List<Holder<MobEffect>> harmful = new ArrayList<>();
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(instance.getEffect());
            }
        }
        if (harmful.isEmpty()) {
            return fail(c, Reason.NO_HARMFUL_EFFECTS);
        }
        harmful.forEach(player::removeEffect);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.FIREWORK, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.BREWING_STAND_BREW);
        return true;
    }

    static boolean glow(SpellContext c) {
        ServerPlayer player = c.player();
        List<LivingEntity> entities = c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(player.position(), c.range(30)),
                e -> !SpellTargets.isProtected(player, e));
        if (entities.isEmpty()) {
            return fail(c, Reason.NO_CREATURES);
        }
        for (LivingEntity entity : entities) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), player);
        }
        ModUtils.particlesAtEyes(c.level(), ColorParticleOption.create(ParticleTypes.FLASH, -1), player);
        ModUtils.soundAt(c.level(), player, SoundEvents.FIREWORK_ROCKET_TWINKLE);
        return true;
    }

    static boolean gills(SpellContext c) {
        return selfEffect(c, ModEffects.GILLS, 600, 0, ParticleTypes.BUBBLE, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE);
    }

    static boolean critical(SpellContext c) {
        if (!selfEffect(c, ModEffects.CRITICAL, 600, c.spellLevel() - 1, ParticleTypes.CRIT, SoundEvents.PLAYER_ATTACK_CRIT)) {
            return false;
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, c.player());
        return true;
    }

    static boolean barkskin(SpellContext c) {
        // Resistance has other sources: a beacon's must not keep a stronger Barkskin from being cast.
        MobEffectInstance active = c.player().getEffect(MobEffects.RESISTANCE);
        if ((active == null || active.getAmplifier() >= c.spellLevel() - 1) && !canRenew(c, MobEffects.RESISTANCE)) {
            return false;
        }
        return giveEffect(c, MobEffects.RESISTANCE, 600, c.spellLevel() - 1,
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LOG.defaultBlockState()), WOOD_PLACE);
    }

    private static boolean selfEffect(SpellContext c, Holder<MobEffect> effect, int duration, int amplifier, ParticleOptions particle, net.minecraft.sounds.SoundEvent sound) {
        return canRenew(c, effect) && giveEffect(c, effect, duration, amplifier, particle, sound);
    }

    private static boolean giveEffect(SpellContext c, Holder<MobEffect> effect, int duration, int amplifier, ParticleOptions particle, net.minecraft.sounds.SoundEvent sound) {
        c.player().addEffect(new MobEffectInstance(effect, duration, amplifier));
        ModUtils.particlesAtEyes(c.level(), particle, c.player());
        ModUtils.soundAt(c.level(), c.player(), sound);
        return true;
    }

    /**
     * Self-buffs can't be stacked, but they can be renewed in their last {@link #RENEW_WINDOW} ticks,
     * so they don't run out in the middle of a fight. Says how long to wait otherwise.
     */
    private static boolean canRenew(SpellContext c, Holder<MobEffect> effect) {
        MobEffectInstance active = c.player().getEffect(effect);
        if (active == null || active.endsWithin(RENEW_WINDOW)) {
            return true;
        }
        if (active.isInfiniteDuration()) {
            return fail(c, Reason.ALREADY_ACTIVE_FOREVER, effect.value().getDisplayName());
        }
        return fail(c, Reason.ALREADY_ACTIVE, effect.value().getDisplayName(), Mth.ceil((active.getDuration() - RENEW_WINDOW) / 20.0F));
    }

    static boolean elementalEfficiency(SpellContext c) {
        ServerPlayer player = c.player();
        if (!canRenew(c, ModEffects.ELEMENTAL_EFFICIENCY)) {
            return false;
        }
        List<Element> allowed = new ArrayList<>();
        for (String name : ModConfig.get().efficiencyElements) {
            Element element = Element.byName(name);
            if (element != null && !allowed.contains(element)) {
                allowed.add(element);
            }
        }
        if (allowed.isEmpty()) {
            return fail(c, Reason.NO_ELEMENTS);
        }
        Element element = pickEfficientElement(player, c.hand(), allowed);
        ChargeManager.setEfficientElement(player, element);
        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY, 1200, c.spellLevel() - 1));
        player.sendSystemMessage(Component.translatable("message.enchantable_staffs.efficient_element",
                element.getDisplayName().withStyle(element.getColor(), ChatFormatting.BOLD)));
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.AXE_WAX_OFF);
        ChargeManager.sync(player, true);
        return true;
    }

    /**
     * The element Elemental Efficiency makes cheaper: the element of the staff in the other hand,
     * else one of the elements of the staffs in the hotbar, else any allowed one.
     */
    public static Element pickEfficientElement(Player player, InteractionHand hand, List<Element> allowed) {
        List<Element> candidates = staffElements(player.getItemInHand(otherHand(hand)), allowed);
        if (candidates.isEmpty()) {
            for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
                candidates.addAll(staffElements(player.getInventory().getItem(slot), allowed));
            }
        }
        if (candidates.isEmpty()) {
            candidates = allowed;
        }
        return candidates.get(player.getRandom().nextInt(candidates.size()));
    }

    private static List<Element> staffElements(ItemStack stack, List<Element> allowed) {
        List<Element> elements = new ArrayList<>();
        SpellType type = stack.getItem() instanceof StaffItem ? SpellEnchantments.getSpell(stack) : null;
        if (type != null) {
            for (Element element : type.getElements()) {
                if (allowed.contains(element)) {
                    elements.add(element);
                }
            }
        }
        return elements;
    }

    static boolean magicalStrengthening(SpellContext c) {
        ServerPlayer player = c.player();
        ItemStack weapon = player.getItemInHand(otherHand(c.hand()));
        Holder<Enchantment> strengthening = ModEnchantments.holder(c.level().registryAccess(), ModEnchantments.MAGICAL_STRENGTHENING_WEAPON);
        if (!ModUtils.isMeleeWeapon(weapon)) {
            return fail(c, Reason.NO_WEAPON);
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(strengthening, weapon) > 0) {
            return fail(c, Reason.ALREADY_STRENGTHENED);
        }
        MagicalStrengthening.apply(weapon, strengthening, c.spellLevel(), c.level().getGameTime());
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.ENCHANT, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.ENCHANTMENT_TABLE_USE);
        return true;
    }

    /** Changes the weather to one of the two it isn't, at random, or to clear when the caster sneaks. */
    static boolean weatherAlteration(SpellContext c) {
        if (!c.level().dimensionType().hasSkyLight() || c.level().dimensionType().hasCeiling() || !ModUtils.isUnderOpenSky(c.player())) {
            return fail(c, Reason.NO_WEATHER);
        }
        ServerLevel overworld = c.level().getServer().overworld();
        // What the weather is turning into. ServerLevel#isRaining lags behind while the sky changes.
        boolean raining = overworld.getServer().getWeatherData().isRaining();
        boolean thundering = raining && overworld.getServer().getWeatherData().isThundering();
        Vec3 at = c.player().getEyePosition();
        if (c.player().isShiftKeyDown()) {
            if (!raining) {
                return fail(c, Reason.ALREADY_CLEAR);
            }
            clear(overworld, c, at);
            return true;
        }
        boolean heads = c.player().getRandom().nextBoolean();
        if (thundering) {
            if (heads) clear(overworld, c, at); else rain(overworld, c, at);
        } else if (raining) {
            if (heads) clear(overworld, c, at); else thunder(overworld, c, at);
        } else {
            if (heads) rain(overworld, c, at); else thunder(overworld, c, at);
        }
        return true;
    }

    private static void clear(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.getServer().setWeatherParameters(6000, 0, false, false);
        ModUtils.particles(c.level(), ParticleTypes.LAVA, at);
        ModUtils.sound(c.level(), at, SoundEvents.LAVA_POP);
    }

    private static void rain(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.getServer().setWeatherParameters(0, 6000, true, false);
        ModUtils.particles(c.level(), ParticleTypes.DRIPPING_WATER, at);
        ModUtils.sound(c.level(), at, SoundEvents.WEATHER_RAIN);
    }

    private static void thunder(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.getServer().setWeatherParameters(0, 6000, true, true);
        ModUtils.particles(c.level(), ParticleTypes.DRIPPING_WATER, at);
        ModUtils.particles(c.level(), ParticleTypes.FIREWORK, at);
        ModUtils.sound(c.level(), at, SoundEvents.WEATHER_RAIN);
        ModUtils.sound(c.level(), at, SoundEvents.LIGHTNING_BOLT_THUNDER);
    }

    // ---------------------------------------------------------------- summons

    static boolean summonSkeletonHorse(SpellContext c) {
        ServerPlayer player = c.player();
        SkeletonHorse horse = Compat.SKELETON_HORSE.create(c.level(), EntitySpawnReason.MOB_SUMMONED);
        if (horse == null) {
            return false;
        }
        horse.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        if (!c.level().noCollision(horse)) {
            return fail(c, Reason.NO_ROOM);
        }
        horse.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(horse.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
        horse.tameWithName(player);
        horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));
        Summons.replaceHorse(player, horse);
        c.level().addFreshEntity(horse);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.SKELETON_HORSE_AMBIENT);
        return true;
    }

    static boolean necromancy(SpellContext c) {
        ServerPlayer player = c.player();
        if (c.level().getDifficulty() == Difficulty.PEACEFUL) {
            return fail(c, Reason.PEACEFUL); // the monster would vanish on its first tick
        }
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, c.range(TARGET_RANGE));
        if (!ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_BLOCK, Mth.floor(c.range(TARGET_RANGE)));
        }
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        Mob mob = createUndead(c);
        if (mob == null) {
            return false;
        }
        mob.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);
        if (!c.level().noCollision(mob)) {
            return fail(c, Reason.NO_ROOM);
        }
        mob.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(pos), EntitySpawnReason.MOB_SUMMONED, null);
        Summons.bind(mob, player);
        c.level().addFreshEntityWithPassengers(mob);
        Summons.enforceLimit(player);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, player);
        ModUtils.sound(c.level(), Vec3.atCenterOf(pos), SoundEvents.SOUL_ESCAPE);
        return true;
    }

    /**
     * One of the {@link ModTags#NECROMANCY_MOBS}, picked at random. Data packs may list anything there, but only
     * mobs that hunt with target goals can be turned friendly, so others are passed over.
     */
    private static Mob createUndead(SpellContext c) {
        List<EntityType<?>> types = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ModTags.NECROMANCY_MOBS).forEach(type -> types.add(type.value()));
        Collections.shuffle(types, new java.util.Random(c.player().getRandom().nextLong()));
        for (EntityType<?> type : types) {
            if (type.create(c.level(), EntitySpawnReason.MOB_SUMMONED) instanceof Mob mob && FriendlyMobs.usesTargetGoals(mob)) {
                return mob;
            }
        }
        return null;
    }

    static boolean summonVex(SpellContext c) {
        ServerPlayer player = c.player();
        if (c.level().getDifficulty() == Difficulty.PEACEFUL) {
            return fail(c, Reason.PEACEFUL); // the vex would vanish on its first tick
        }
        Vex vex = Compat.VEX.create(c.level(), EntitySpawnReason.MOB_SUMMONED);
        if (vex == null) {
            return false;
        }
        vex.snapTo(player.getX(), player.getY() + 1.0D, player.getZ(), player.getYRot(), 0.0F);
        vex.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(player.blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
        vex.setBoundOrigin(player.blockPosition());
        // Like the vexes evokers summon: they waste away after 30 to 120 seconds.
        vex.setLimitedLife(20 * (30 + player.getRandom().nextInt(90)));
        Summons.bind(vex, player);
        c.level().addFreshEntity(vex);
        Summons.enforceLimit(player);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_PREPARE_SUMMON);
        return true;
    }

    static boolean conversion(SpellContext c) {
        ServerPlayer player = c.player();
        boolean converted = false;
        for (Monster monster : c.level().getEntitiesOfClass(Monster.class, ModUtils.box(player.position(), c.range(30)),
                m -> m.isAlive() && m.is(EntityTypeTags.UNDEAD) && m.canUsePortal(false) && !FriendlyMobs.isFriendly(m))) {
            if (FriendlyMobs.makeFriendly(monster)) {
                ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, monster);
                converted = true;
            }
        }
        if (!converted) {
            return fail(c, Reason.NO_UNDEAD_NEARBY);
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.SOUL_ESCAPE);
        return true;
    }

    static boolean bite(SpellContext c) {
        ServerPlayer player = c.player();
        LivingEntity target = aimedCreature(c, c.range(SHORT_TARGET_RANGE));
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, c.range(SHORT_TARGET_RANGE));
        if (target == null && !ModUtils.hitBlock(hit)) {
            return fail(c, Reason.NO_AIM, Mth.floor(c.range(SHORT_TARGET_RANGE)));
        }
        Vec3 pos = target != null ? target.position() : hit.getLocation();
        summonFang(c, pos.x, pos.y, pos.z, player.getYRot() * Mth.DEG_TO_RAD, 0);
        ModUtils.particles(c.level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_CAST_SPELL);
        return true;
    }

    static boolean ringOfFangs(SpellContext c) {
        ServerPlayer player = c.player();
        int warmup = 0;
        boolean summoned = false;
        for (int[] offset : RING) {
            BlockPos pos = ModUtils.groundNear(c.level(), player, offset[0], offset[1]);
            warmup++;
            if (pos == null) {
                continue;
            }
            summoned = true;
            summonFang(c, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, (float) Mth.atan2(offset[1], offset[0]), warmup);
        }
        if (!summoned) {
            return fail(c, Reason.NO_GROUND);
        }
        ModUtils.particles(c.level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_CAST_SPELL);
        return true;
    }

    /** Fangs towards (or around) the nearest creature within 10 blocks (more with Reach), like an evoker. Monsters come first. */
    static boolean evokerFangs(SpellContext c) {
        ServerPlayer player = c.player();
        List<LivingEntity> candidates = c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(player.position(), c.range(10)),
                e -> !SpellTargets.isProtected(player, e));
        List<LivingEntity> monsters = candidates.stream().filter(e -> e instanceof Enemy).toList();
        LivingEntity target = c.level().getNearestEntity(monsters, TargetingConditions.forCombat(), player, player.getX(), player.getY(), player.getZ());
        if (target == null) {
            target = c.level().getNearestEntity(candidates, TargetingConditions.forCombat(), player, player.getX(), player.getY(), player.getZ());
        }
        if (target == null) {
            return fail(c, Reason.NO_CREATURES);
        }

        double minY = Math.min(target.getY(), player.getY());
        double maxY = Math.max(target.getY(), player.getY()) + 1.0D;
        float angle = (float) Mth.atan2(target.getZ() - player.getZ(), target.getX() - player.getX());
        if (player.distanceToSqr(target) < 9.0D) {
            for (int i = 0; i < 5; ++i) {
                float a = angle + i * (float) Math.PI * 0.4F;
                fangAt(c, player.getX() + Mth.cos(a) * 1.5D, player.getZ() + Mth.sin(a) * 1.5D, minY, maxY, a, 0);
            }
            for (int i = 0; i < 8; ++i) {
                float a = angle + i * (float) Math.PI * 2.0F / 8.0F + 1.2566371F;
                fangAt(c, player.getX() + Mth.cos(a) * 2.5D, player.getZ() + Mth.sin(a) * 2.5D, minY, maxY, a, 3);
            }
        } else {
            for (int i = 0; i < 16; ++i) {
                double distance = 1.25D * (i + 1);
                fangAt(c, player.getX() + Mth.cos(angle) * distance, player.getZ() + Mth.sin(angle) * distance, minY, maxY, angle, i);
            }
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_CAST_SPELL);
        return true;
    }

    private static void fangAt(SpellContext c, double x, double z, double minY, double maxY, float rotation, int warmup) {
        ServerLevel level = c.level();
        BlockPos pos = BlockPos.containing(x, maxY, z);
        boolean found = false;
        double top = 0.0D;
        do {
            BlockPos below = pos.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                if (!level.isEmptyBlock(pos)) {
                    VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
                    if (!shape.isEmpty()) {
                        top = shape.max(Direction.Axis.Y);
                    }
                }
                found = true;
                break;
            }
            pos = pos.below();
        } while (pos.getY() >= Mth.floor(minY) - 1);

        if (found) {
            summonFang(c, x, pos.getY() + top, z, rotation, warmup);
        }
    }

    private static void summonFang(SpellContext c, double x, double y, double z, float rotation, int warmup) {
        EvokerFangs fang = new EvokerFangs(c.level(), x, y, z, rotation, warmup, c.player());
        markSpellEntity(fang); // EntityMixin: it spares whoever the caster may not harm
        c.level().addFreshEntity(fang);
    }

    // ---------------------------------------------------------------- helpers

    private static SoundEvent blockSound(String name) {
        return SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("block." + name));
    }

    /** The hand that isn't casting: spells on a held item work on what is in this one. */
    private static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public static void markSpellEntity(Entity entity) {
        Balm.hooks().getPersistentData(entity).putBoolean(SPELL_ENTITY_TAG, true);
    }

    /** Whether a staff made this lightning bolt, projectile, evoker fang or cloud of dragon's breath. */
    public static boolean isSpellEntity(Entity entity) {
        return Balm.hooks().getPersistentData(entity).getBooleanOr(SPELL_ENTITY_TAG, false);
    }

    /** Whether a spell projectile exploding where it is now may break blocks and start fires. */
    public static boolean mayBreakBlocks(Projectile projectile) {
        return ModUtils.spellMayBreakBlocks(projectile.getOwner(), projectile.blockPosition());
    }

    /** Loads the chunks a box touches: {@link Level#noCollision} takes a chunk that isn't loaded for empty space. */
    private static void loadChunks(ServerLevel level, AABB box) {
        for (int x = Mth.floor(box.minX) >> 4; x <= Mth.floor(box.maxX) >> 4; x++) {
            for (int z = Mth.floor(box.minZ) >> 4; z <= Mth.floor(box.maxZ) >> 4; z++) {
                level.getChunk(x, z);
            }
        }
    }

    /** Where a projectile starts, {@code distance} blocks ahead unless it would hit something before that. */
    private static Vec3 projectileOrigin(SpellContext c, double distance) {
        return ModUtils.projectileOrigin(c.player(), distance, e -> !SpellTargets.isProtected(c.player(), e));
    }

    /**
     * The creature an aimed spell hits instead of the block behind it, or {@code null}. Whoever the caster must
     * spare doesn't stop the spell.
     */
    private static LivingEntity aimedCreature(SpellContext c, double range) {
        return ModUtils.aimedAt(c.player(), range, e -> !(e instanceof ArmorStand) && !SpellTargets.isProtected(c.player(), e));
    }

    /** Where a spell aimed at a creature or block goes off: at the creature's feet, else in front of the block, else {@code null}. */
    private static Vec3 aimedSpot(SpellContext c, double range) {
        LivingEntity target = aimedCreature(c, range);
        if (target != null) {
            return target.position();
        }
        BlockHitResult hit = ModUtils.rayTrace(c.level(), c.player(), ClipContext.Fluid.NONE, range);
        return ModUtils.hitBlock(hit) ? Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection())) : null;
    }

    /** Feet position at {@code target}, nudged up/down one block if needed; null when nothing fits. */
    private static Vec3 findStandingSpot(ServerLevel level, Player player, BlockPos target) {
        for (int dy : new int[]{0, -1, 1}) {
            Vec3 spot = Vec3.atBottomCenterOf(target.above(dy));
            if (level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(spot))) {
                return spot;
            }
        }
        return null;
    }

    private static void teleportPlayer(ServerLevel level, ServerPlayer player, Vec3 destination) {
        ModUtils.particlesAtEyes(level, ParticleTypes.PORTAL, player);
        ModUtils.soundAt(level, player, SoundEvents.ENDERMAN_TELEPORT);
        player.stopRiding();
        player.teleportTo(destination.x, destination.y, destination.z);
        player.resetFallDistance();
        ModUtils.particles(level, ParticleTypes.PORTAL, destination.x, destination.y + 1.0D, destination.z);
        ModUtils.sound(level, destination, SoundEvents.ENDERMAN_TELEPORT);
    }
}
