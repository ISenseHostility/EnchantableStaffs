package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Spell behaviour. Every method runs on the server and returns whether the
 * spell took effect (only then are charge, durability and cooldown spent).
 */
public final class Spells {
    public static final String DRACONIC_LEVEL_TAG = "enchantable_staffs:draconic_fireball";
    private static final String WARP_TAG = "enchantable_staffs:warp";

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
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, 100);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        BlockPos target = hit.getBlockPos().relative(hit.getDirection());
        Vec3 destination = findStandingSpot(c.level(), player, target);
        if (destination == null) {
            return false;
        }
        teleportPlayer(c.level(), player, destination);
        return true;
    }

    static boolean warp(SpellContext c) {
        ServerPlayer player = c.player();
        ItemStack staff = c.staff();
        if (player.isShiftKeyDown()) {
            CompoundTag warp = new CompoundTag();
            warp.putString("dimension", c.level().dimension().location().toString());
            warp.putDouble("x", player.getX());
            warp.putDouble("y", player.getY());
            warp.putDouble("z", player.getZ());
            warp.putUUID("owner", player.getUUID());
            staff.getOrCreateTag().put(WARP_TAG, warp);
            ModUtils.particlesAtEyes(c.level(), ParticleTypes.ENCHANTED_HIT, player);
            ModUtils.soundAt(c.level(), player, SoundEvents.SHULKER_TELEPORT);
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.warp_set").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return true;
        }

        CompoundTag tag = staff.getTag();
        if (tag == null || !tag.contains(WARP_TAG, Tag.TAG_COMPOUND)) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.warp_unset").withStyle(ChatFormatting.RED), true);
            return false;
        }
        CompoundTag warp = tag.getCompound(WARP_TAG);
        UUID owner = warp.hasUUID("owner") ? warp.getUUID("owner") : null;
        if (!player.getUUID().equals(owner)) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.warp_not_owner").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ResourceLocation dimension = ResourceLocation.tryParse(warp.getString("dimension"));
        if (!c.level().dimension().location().equals(dimension)) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.warp_other_dimension").withStyle(ChatFormatting.RED), true);
            return false;
        }
        Vec3 destination = new Vec3(warp.getDouble("x"), warp.getDouble("y"), warp.getDouble("z"));
        if (!c.level().noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(destination))) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.warp_obstructed").withStyle(ChatFormatting.RED), true);
            return false;
        }
        teleportPlayer(c.level(), player, destination);
        return true;
    }

    static boolean spectralWings(SpellContext c) {
        if (!SpectralWings.activate(c.player())) {
            return false;
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, c.player());
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.ARMOR_EQUIP_ELYTRA);
        return true;
    }

    // ---------------------------------------------------------------- terrain

    static boolean createWater(SpellContext c) {
        if (c.level().dimensionType().ultraWarm()) {
            BlockHitResult hit = ModUtils.rayTrace(c.level(), c.player(), ClipContext.Fluid.NONE, 100);
            Vec3 at = hit.getLocation();
            c.level().playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, c.player().getSoundSource(), 0.5F, 2.6F);
            c.level().sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 8, 0.3D, 0.3D, 0.3D, 0.0D);
            return false;
        }
        return placeFluid(c, Fluids.WATER, ParticleTypes.FALLING_WATER);
    }

    static boolean createLava(SpellContext c) {
        return placeFluid(c, Fluids.LAVA, ParticleTypes.FALLING_LAVA);
    }

    private static boolean placeFluid(SpellContext c, FlowingFluid fluid, ParticleOptions particle) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(level, player, ClipContext.Fluid.SOURCE_ONLY, 100);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }

        BlockPos clicked = hit.getBlockPos();
        BlockState clickedState = level.getBlockState(clicked);
        BlockPos pos = clickedState.getBlock() instanceof LiquidBlockContainer container && container.canPlaceLiquid(level, clicked, clickedState, fluid)
                ? clicked : clicked.relative(hit.getDirection());
        if (!ModUtils.canModify(player, pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LiquidBlockContainer container && container.canPlaceLiquid(level, pos, state, fluid)) {
            container.placeLiquid(level, pos, state, fluid.getSource(false));
        } else if (state.getFluidState().isSource() && state.getFluidState().getType().isSame(fluid)) {
            return false;
        } else if (state.isAir() || state.canBeReplaced(fluid)) {
            if (!state.isAir() && !state.liquid()) {
                level.destroyBlock(pos, true);
            }
            level.setBlock(pos, fluid.defaultFluidState().createLegacyBlock(), 11);
        } else {
            return false;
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
            BlockPos pos = ModUtils.surfaceAt(level, player.getX() + offset[0], player.getZ() + offset[1], player.getY());
            if (level.getBlockState(pos).isAir() && ModUtils.canModify(player, pos) && BaseFireBlock.canBePlacedAt(level, pos, Direction.UP)) {
                level.setBlock(pos, BaseFireBlock.getState(level, pos), 11);
                placed++;
            }
        }
        if (placed == 0) {
            return false;
        }
        ModUtils.soundAt(level, player, SoundEvents.FIRECHARGE_USE);
        ModUtils.particles(level, ParticleTypes.FLAME, player.getX(), player.getEyeY(), player.getZ());
        return true;
    }

    static boolean gardenGrowth(SpellContext c) {
        ServerLevel level = c.level();
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(level, player, ClipContext.Fluid.NONE, Balm.getHooks().getBlockReachDistance(player));
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        if (!ModUtils.canModify(player, pos)) {
            return false;
        }
        ItemStack boneMeal = new ItemStack(Items.BONE_MEAL);
        boolean grown = Balm.getHooks().growCrop(boneMeal, level, pos, player);
        if (!grown) {
            BlockPos side = pos.relative(hit.getDirection());
            boolean solid = level.getBlockState(pos).isFaceSturdy(level, pos, hit.getDirection());
            if (solid && BoneMealItem.growWaterPlant(boneMeal, level, side, hit.getDirection())) {
                pos = side;
                grown = true;
            }
        }
        if (!grown) {
            return false;
        }
        level.levelEvent(1505, pos, 0);
        ModUtils.particles(level, ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        return true;
    }

    // ---------------------------------------------------------------- attacks

    static boolean lightningBolt(SpellContext c) {
        BlockHitResult hit = ModUtils.rayTrace(c.level(), c.player(), ClipContext.Fluid.NONE, 100);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        summonLightning(c, Vec3.atBottomCenterOf(pos));
        ModUtils.particles(c.level(), ParticleTypes.FIREWORK, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        return true;
    }

    static boolean lightningCircle(SpellContext c) {
        ServerPlayer player = c.player();
        int[][] offsets = {{10, 0}, {0, 10}, {-10, 0}, {0, -10}, {5, 5}, {-5, -5}, {5, -5}, {-5, 5}};
        for (int[] offset : offsets) {
            BlockPos pos = ModUtils.surfaceAt(c.level(), player.getX() + offset[0], player.getZ() + offset[1], player.getY());
            summonLightning(c, Vec3.atBottomCenterOf(pos));
            ModUtils.particles(c.level(), ParticleTypes.FIREWORK, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        }
        return true;
    }

    private static void summonLightning(SpellContext c, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(c.level());
        if (bolt != null) {
            bolt.moveTo(pos);
            bolt.setCause(c.player());
            c.level().addFreshEntity(bolt);
        }
    }

    static boolean fireball(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 origin = ModUtils.projectileOrigin(player, direction);
        LargeFireball fireball = new LargeFireball(c.level(), player, direction.x, direction.y, direction.z, c.spellLevel());
        fireball.setPos(origin);
        c.level().addFreshEntity(fireball);
        ModUtils.soundAt(c.level(), player, SoundEvents.FIRECHARGE_USE);
        ModUtils.particles(c.level(), ParticleTypes.FLAME, origin);
        return true;
    }

    static boolean draconicFireball(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 origin = ModUtils.projectileOrigin(player, direction);
        DragonFireball fireball = new DragonFireball(c.level(), player, direction.x, direction.y, direction.z);
        fireball.setPos(origin);
        Balm.getHooks().getPersistentData(fireball).putInt(DRACONIC_LEVEL_TAG, c.spellLevel());
        c.level().addFreshEntity(fireball);
        ModUtils.soundAt(c.level(), player, SoundEvents.ENDER_DRAGON_SHOOT);
        ModUtils.particles(c.level(), ParticleTypes.PORTAL, origin);
        return true;
    }

    /** Called from the DragonFireball mixin when a staff fireball hits something. */
    public static void explodeDraconicFireball(DragonFireball fireball) {
        int power = Balm.getHooks().getPersistentData(fireball).getInt(DRACONIC_LEVEL_TAG);
        if (power > 0) {
            Level.ExplosionInteraction interaction = ModConfig.get().staff.spellsBreakBlocks ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE;
            fireball.level().explode(fireball.getOwner(), fireball.getX(), fireball.getY(), fireball.getZ(), power, true, interaction);
        }
    }

    static boolean explosion(SpellContext c) {
        BlockHitResult hit = ModUtils.rayTrace(c.level(), c.player(), ClipContext.Fluid.NONE, 100);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        Vec3 pos = Vec3.atCenterOf(hit.getBlockPos().relative(hit.getDirection()));
        Level.ExplosionInteraction interaction = ModConfig.get().staff.spellsBreakBlocks ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE;
        c.level().explode(c.player(), pos.x, pos.y, pos.z, c.spellLevel() + 0.5F, interaction);
        return true;
    }

    static boolean witherSkull(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 direction = player.getViewVector(1.0F);
        Vec3 eyes = player.getEyePosition();
        c.level().levelEvent(null, 1024, player.blockPosition(), 0);
        WitherSkull skull = new WitherSkull(c.level(), player, direction.x, direction.y, direction.z);
        skull.setPos(eyes.add(direction));
        if (player.isShiftKeyDown()) {
            skull.setDangerous(true);
        }
        c.level().addFreshEntity(skull);
        ModUtils.particles(c.level(), ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0D, player.getZ());
        return true;
    }

    static boolean flameBreath(SpellContext c) {
        for (LivingEntity target : breath(c, 8, ParticleTypes.FLAME)) {
            target.setSecondsOnFire(5);
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.FIRECHARGE_USE);
        return true;
    }

    static boolean freezeBreath(SpellContext c) {
        for (LivingEntity target : breath(c, 8, ParticleTypes.SNOWFLAKE)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 30), c.player());
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 60));
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.POWDER_SNOW_PLACE);
        return true;
    }

    static boolean dragonBreath(SpellContext c) {
        DamageSource source = new DamageSource(c.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.DRAGON_BREATH), c.player());
        for (LivingEntity target : breath(c, 12, ParticleTypes.DRAGON_BREATH)) {
            target.hurt(source, 5.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 0), c.player());
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), c.player());
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.ENDER_DRAGON_GROWL);
        return true;
    }

    static boolean healingRay(SpellContext c) {
        for (LivingEntity target : breath(c, 12, ParticleTypes.HAPPY_VILLAGER)) {
            target.heal(4.0F);
            target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200), c.player());
        }
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.AMETHYST_BLOCK_RESONATE);
        return true;
    }

    /** Draws the breath and returns everything it touches, excluding the caster, each entity once. */
    private static List<LivingEntity> breath(SpellContext c, double range, ParticleOptions particle) {
        List<Vec3> line = ModUtils.lineOfSight(c.player(), range);
        for (Vec3 point : line) {
            c.level().sendParticles(particle, point.x, point.y, point.z, 8, 0.3D, 0.3D, 0.3D, 0.02D);
        }
        return ModUtils.entitiesAlong(c.player(), line, 1.5D);
    }

    static boolean turnUndead(SpellContext c) {
        ServerPlayer player = c.player();
        Vec3 center = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, 50).getLocation();
        DamageSource source = c.level().damageSources().indirectMagic(player, player);
        boolean hit = false;
        for (LivingEntity entity : c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(center, 5), LivingEntity::isInvertedHealAndHarm)) {
            entity.hurt(source, c.spellLevel() * 6.0F);
            ModUtils.particlesAtEyes(c.level(), ParticleTypes.CLOUD, entity);
            hit = true;
        }
        if (!hit) {
            return false;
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
            return false;
        }
        player.heal(amount);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.HAPPY_VILLAGER, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.AMETHYST_BLOCK_CHIME);
        return true;
    }

    static boolean areaHeal(SpellContext c) {
        boolean healed = false;
        for (LivingEntity entity : c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(c.player().position(), 15))) {
            if (entity.isAlive() && entity.getHealth() < entity.getMaxHealth()) {
                entity.heal(4.0F);
                ModUtils.particlesAtEyes(c.level(), ParticleTypes.HAPPY_VILLAGER, entity);
                healed = true;
            }
        }
        if (healed) {
            ModUtils.soundAt(c.level(), c.player(), SoundEvents.AMETHYST_BLOCK_CHIME);
        }
        return healed;
    }

    static boolean cleansing(SpellContext c) {
        ItemStack item = c.player().getItemInHand(InteractionHand.OFF_HAND);
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(item);
        if (!enchantments.keySet().removeIf(Enchantment::isCurse)) {
            return false;
        }
        EnchantmentHelper.setEnchantments(enchantments, item);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, c.player());
        ModUtils.soundAt(c.level(), c.player(), SoundEvents.ENCHANTMENT_TABLE_USE);
        return true;
    }

    static boolean cureIllness(SpellContext c) {
        ServerPlayer player = c.player();
        List<MobEffect> harmful = new ArrayList<>();
        for (MobEffectInstance instance : player.getActiveEffects()) {
            if (instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) {
                harmful.add(instance.getEffect());
            }
        }
        if (harmful.isEmpty()) {
            return false;
        }
        harmful.forEach(player::removeEffect);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.FIREWORK, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.BREWING_STAND_BREW);
        return true;
    }

    static boolean glow(SpellContext c) {
        ServerPlayer player = c.player();
        List<LivingEntity> entities = c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(player.position(), 30), e -> e != player);
        if (entities.isEmpty()) {
            return false;
        }
        for (LivingEntity entity : entities) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), player);
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.FLASH, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.FIREWORK_ROCKET_TWINKLE);
        return true;
    }

    static boolean gills(SpellContext c) {
        return selfEffect(c, ModEffects.GILLS.get(), 600, 0, ParticleTypes.BUBBLE, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE);
    }

    static boolean critical(SpellContext c) {
        if (!selfEffect(c, ModEffects.CRITICAL.get(), 600, c.spellLevel() - 1, ParticleTypes.CRIT, SoundEvents.PLAYER_ATTACK_CRIT)) {
            return false;
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, c.player());
        return true;
    }

    private static boolean selfEffect(SpellContext c, MobEffect effect, int duration, int amplifier, ParticleOptions particle, net.minecraft.sounds.SoundEvent sound) {
        if (c.player().hasEffect(effect)) {
            return false;
        }
        c.player().addEffect(new MobEffectInstance(effect, duration, amplifier));
        ModUtils.particlesAtEyes(c.level(), particle, c.player());
        ModUtils.soundAt(c.level(), c.player(), sound);
        return true;
    }

    static boolean elementalEfficiency(SpellContext c) {
        ServerPlayer player = c.player();
        if (player.hasEffect(ModEffects.ELEMENTAL_EFFICIENCY.get())) {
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
            return false;
        }
        Element element = allowed.get(player.getRandom().nextInt(allowed.size()));
        ChargeManager.setEfficientElement(player, element);
        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY.get(), 1200, c.spellLevel() - 1));
        player.sendSystemMessage(Component.translatable("message.enchantable_staffs.efficient_element",
                element.getDisplayName().withStyle(element.getColor(), ChatFormatting.BOLD)));
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.END_ROD, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.AXE_WAX_OFF);
        return true;
    }

    static boolean magicalStrengthening(SpellContext c) {
        ServerPlayer player = c.player();
        ItemStack weapon = player.getItemInHand(InteractionHand.OFF_HAND);
        Enchantment strengthening = ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get();
        if (!ModUtils.isMeleeWeapon(weapon) || EnchantmentHelper.getItemEnchantmentLevel(strengthening, weapon) > 0) {
            return false;
        }
        weapon.enchant(strengthening, c.spellLevel());
        weapon.getOrCreateTag().putLong(MagicalStrengtheningEnchantment.EXPIRY_TAG, c.level().getGameTime() + 600);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.ENCHANT, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.ENCHANTMENT_TABLE_USE);
        return true;
    }

    static boolean weatherAlteration(SpellContext c) {
        if (!c.level().dimensionType().hasSkyLight() || c.level().dimensionType().hasCeiling()) {
            c.player().displayClientMessage(Component.translatable("message.enchantable_staffs.no_weather").withStyle(ChatFormatting.RED), true);
            return false;
        }
        ServerLevel overworld = c.level().getServer().overworld();
        boolean heads = c.player().getRandom().nextBoolean();
        Vec3 at = c.player().getEyePosition();
        if (overworld.isThundering()) {
            if (heads) clear(overworld, c, at); else rain(overworld, c, at);
        } else if (overworld.isRaining()) {
            if (heads) clear(overworld, c, at); else thunder(overworld, c, at);
        } else {
            if (heads) rain(overworld, c, at); else thunder(overworld, c, at);
        }
        return true;
    }

    private static void clear(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.setWeatherParameters(6000, 0, false, false);
        ModUtils.particles(c.level(), ParticleTypes.LAVA, at);
        ModUtils.sound(c.level(), at, SoundEvents.LAVA_POP);
    }

    private static void rain(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.setWeatherParameters(0, 6000, true, false);
        ModUtils.particles(c.level(), ParticleTypes.DRIPPING_WATER, at);
        ModUtils.sound(c.level(), at, SoundEvents.WEATHER_RAIN);
    }

    private static void thunder(ServerLevel weather, SpellContext c, Vec3 at) {
        weather.setWeatherParameters(0, 6000, true, true);
        ModUtils.particles(c.level(), ParticleTypes.DRIPPING_WATER, at);
        ModUtils.particles(c.level(), ParticleTypes.FIREWORK, at);
        ModUtils.sound(c.level(), at, SoundEvents.WEATHER_RAIN);
        ModUtils.sound(c.level(), at, SoundEvents.LIGHTNING_BOLT_THUNDER);
    }

    // ---------------------------------------------------------------- summons

    static boolean summonSkeletonHorse(SpellContext c) {
        ServerPlayer player = c.player();
        SkeletonHorse horse = EntityType.SKELETON_HORSE.create(c.level());
        if (horse == null) {
            return false;
        }
        horse.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
        if (!c.level().noCollision(horse)) {
            return false;
        }
        horse.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(horse.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        horse.tameWithName(player);
        horse.equipSaddle(null);
        c.level().addFreshEntity(horse);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.SKELETON_HORSE_AMBIENT);
        return true;
    }

    static boolean necromancy(SpellContext c) {
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, 100);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        EntityType<? extends Monster> type = switch (player.getRandom().nextInt(5)) {
            case 0 -> EntityType.SKELETON;
            case 1 -> EntityType.STRAY;
            case 2 -> EntityType.ZOMBIE;
            case 3 -> EntityType.HUSK;
            default -> EntityType.ZOMBIE_VILLAGER;
        };
        Monster mob = type.create(c.level());
        if (mob == null) {
            return false;
        }
        mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, player.getYRot() + 180.0F, 0.0F);
        if (!c.level().noCollision(mob)) {
            return false;
        }
        mob.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        FriendlyMobs.makeFriendly(mob);
        c.level().addFreshEntityWithPassengers(mob);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D);
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, player);
        ModUtils.sound(c.level(), Vec3.atCenterOf(pos), SoundEvents.SOUL_ESCAPE);
        return true;
    }

    static boolean summonVex(SpellContext c) {
        ServerPlayer player = c.player();
        Vex vex = EntityType.VEX.create(c.level());
        if (vex == null) {
            return false;
        }
        vex.moveTo(player.getX(), player.getY() + 1.0D, player.getZ(), player.getYRot(), 0.0F);
        vex.finalizeSpawn(c.level(), c.level().getCurrentDifficultyAt(player.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        vex.setBoundOrigin(player.blockPosition());
        FriendlyMobs.makeFriendly(vex);
        c.level().addFreshEntity(vex);
        ModUtils.particles(c.level(), ParticleTypes.SOUL, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_PREPARE_SUMMON);
        return true;
    }

    static boolean conversion(SpellContext c) {
        ServerPlayer player = c.player();
        boolean converted = false;
        for (Monster monster : c.level().getEntitiesOfClass(Monster.class, ModUtils.box(player.position(), 30),
                m -> m.isAlive() && m.getMobType() == MobType.UNDEAD && m.canChangeDimensions() && !FriendlyMobs.isFriendly(m))) {
            if (FriendlyMobs.makeFriendly(monster)) {
                ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, monster);
                converted = true;
            }
        }
        if (!converted) {
            return false;
        }
        ModUtils.particlesAtEyes(c.level(), ParticleTypes.SOUL, player);
        ModUtils.soundAt(c.level(), player, SoundEvents.SOUL_ESCAPE);
        return true;
    }

    static boolean bite(SpellContext c) {
        ServerPlayer player = c.player();
        BlockHitResult hit = ModUtils.rayTrace(c.level(), player, ClipContext.Fluid.NONE, 50);
        if (!ModUtils.hitBlock(hit)) {
            return false;
        }
        Vec3 pos = hit.getLocation();
        c.level().addFreshEntity(new EvokerFangs(c.level(), pos.x, pos.y, pos.z, player.getYRot() * Mth.DEG_TO_RAD, 0, player));
        ModUtils.particles(c.level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_CAST_SPELL);
        return true;
    }

    static boolean ringOfFangs(SpellContext c) {
        ServerPlayer player = c.player();
        int warmup = 0;
        for (int[] offset : RING) {
            BlockPos pos = ModUtils.surfaceAt(c.level(), player.getX() + offset[0], player.getZ() + offset[1], player.getY());
            warmup++;
            c.level().addFreshEntity(new EvokerFangs(c.level(), pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    (float) Mth.atan2(offset[1], offset[0]), warmup, player));
        }
        ModUtils.particles(c.level(), ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX(), player.getY() + 1.0D, player.getZ());
        ModUtils.soundAt(c.level(), player, SoundEvents.EVOKER_CAST_SPELL);
        return true;
    }

    /** Fangs towards (or around) the nearest creature within 10 blocks, like an evoker. */
    static boolean evokerFangs(SpellContext c) {
        ServerPlayer player = c.player();
        List<LivingEntity> candidates = c.level().getEntitiesOfClass(LivingEntity.class, ModUtils.box(player.position(), 10), e -> e != player);
        LivingEntity target = c.level().getNearestEntity(candidates, TargetingConditions.forCombat(), player, player.getX(), player.getY(), player.getZ());
        if (target == null) {
            return false;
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
            level.addFreshEntity(new EvokerFangs(level, x, pos.getY() + top, z, rotation, warmup, c.player()));
        }
    }

    // ---------------------------------------------------------------- helpers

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
