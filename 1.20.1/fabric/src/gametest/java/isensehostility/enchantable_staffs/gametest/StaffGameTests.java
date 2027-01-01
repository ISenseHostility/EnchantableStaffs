package isensehostility.enchantable_staffs.gametest;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ExperienceOrb;
import isensehostility.enchantable_staffs.block.ConjuredIceBlock;
import isensehostility.enchantable_staffs.entity.DefendSummonerGoal;
import isensehostility.enchantable_staffs.mixin.MobAccessor;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModTags;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.UUID;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.advancement.CastSpellTrigger;
import isensehostility.enchantable_staffs.charge.GreedValues;
import isensehostility.enchantable_staffs.entity.FollowSummonerGoal;
import isensehostility.enchantable_staffs.entity.Summons;
import isensehostility.enchantable_staffs.spell.Spells;
import isensehostility.enchantable_staffs.spell.WarpPoint;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.GameType;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import isensehostility.enchantable_staffs.charge.StaffBonusEnchantment;
import isensehostility.enchantable_staffs.charge.StaffEnchantment;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.item.ScrollItem;
import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.registry.ModPotions;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.MagicalStrengtheningEnchantment;
import isensehostility.enchantable_staffs.spell.SpectralWings;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellTargets;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.api.Balm;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Optional;

/**
 * Server-side tests: every spell is cast by a mock player, plus the anvil,
 * enchanting table, smithing, brewing and charge rules. Not shipped in the mod jar.
 */
public class StaffGameTests implements FabricGameTest {
    private static final String BATCH = "enchantable_staffs";

    // ------------------------------------------------------------------ spells

    @GameTestGenerator
    public Collection<TestFunction> castEverySpell() {
        List<TestFunction> tests = new ArrayList<>();
        for (SpellType type : SpellType.values()) {
            tests.add(new TestFunction(BATCH, "enchantable_staffs.cast_" + type.getId(), EMPTY_STRUCTURE, 100, 0, true,
                    helper -> castSpell(helper, type)));
        }
        return tests;
    }

    private static void castSpell(GameTestHelper helper, SpellType type) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        zombie.setHealth(10.0F);
        player.setHealth(10.0F);

        switch (type) {
            case CURE_ILLNESS -> player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            case CLEANSING -> {
                ItemStack cursed = new ItemStack(Items.IRON_SWORD);
                cursed.enchant(Enchantments.VANISHING_CURSE, 1);
                cursed.enchant(Enchantments.SHARPNESS, 2);
                player.setItemInHand(InteractionHand.OFF_HAND, cursed);
            }
            case MAGICAL_STRENGTHENING -> player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND_SWORD));
            case FLAME_BREATH, FREEZE_BREATH, DRAGON_BREATH, ENTANGLE -> player.setXRot(10.0F);
            case HARVEST -> plant(helper, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
            case HEALING_RAY -> {
                player.setXRot(10.0F);
                FriendlyMobs.makeFriendly(zombie); // it doesn't heal hostile ones
            }
            case SPECTRAL_WINGS -> player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            default -> {
            }
        }

        ItemStack staff = staff(type);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        if (type == SpellType.WARP) {
            Spells.setWarpPoint(player, staff); // warps to where the player stands; warpRoundTrip covers the rest
        }
        boolean success = type.getSpell().cast(new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, type.getMaxLevel()));
        check(success, type.getId() + " should succeed in the test setup");

        switch (type) {
            case HEAL, GREATER_HEAL, AREA_HEAL -> check(player.getHealth() > 10.0F, "player was not healed");
            case HEALING_RAY -> check(zombie.getHealth() > 10.0F, "healing ray did not heal the target");
            case CURE_ILLNESS -> check(!player.hasEffect(MobEffects.POISON), "poison was not cured");
            case CLEANSING -> {
                ItemStack offhand = player.getOffhandItem();
                check(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.VANISHING_CURSE, offhand) == 0, "curse not removed");
                check(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SHARPNESS, offhand) == 2, "other enchantments must stay");
            }
            case MAGICAL_STRENGTHENING -> check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(),
                    player.getOffhandItem()) > 0, "off-hand weapon was not strengthened");
            case SPECTRAL_WINGS -> check(SpectralWings.isWings(player.getItemBySlot(EquipmentSlot.CHEST)), "wings not equipped");
            case GILLS -> check(player.hasEffect(ModEffects.GILLS.get()), "gills effect missing");
            case CRITICAL -> check(player.hasEffect(ModEffects.CRITICAL.get()), "critical effect missing");
            case ELEMENTAL_EFFICIENCY -> check(ChargeManager.getEfficientElement(player) != null, "no efficient element chosen");
            case CONVERSION -> check(FriendlyMobs.isFriendly(zombie), "zombie was not converted");
            case NECROMANCY, SUMMON_VEX -> check(!helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8),
                    FriendlyMobs::isFriendly).isEmpty(), "no friendly summon found");
            case SUMMON_SKELETON_HORSE -> check(!helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8),
                    m -> m.getType() == EntityType.SKELETON_HORSE).isEmpty(), "no skeleton horse found");
            case CREATE_WATER -> check(anyBlock(helper, Blocks.WATER), "no water placed");
            case CREATE_LAVA -> check(anyBlock(helper, Blocks.LAVA), "no lava placed");
            case GLOW -> check(zombie.hasEffect(MobEffects.GLOWING), "zombie is not glowing");
            case FLAME_BREATH -> check(zombie.isOnFire(), "zombie is not burning");
            case FREEZE_BREATH, FROST_NOVA -> {
                check(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "zombie is not slowed");
                check(zombie.isFullyFrozen(), "zombie is not frozen");
            }
            case ICE_SHARD -> check(!helper.getLevel().getEntitiesOfClass(Snowball.class, around(player, 8)).isEmpty(), "no ice shard found");
            case ICE_WALL -> check(countIce(helper) == 15, "expected a wall of 15 blocks, found " + countIce(helper));
            case ENTANGLE -> check(zombie.hasEffect(ModEffects.ENTANGLED.get()), "zombie is not entangled");
            case BARKSKIN -> check(player.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() == type.getMaxLevel() - 1, "wrong resistance level");
            case HARVEST -> check(helper.getBlockState(new BlockPos(2, 1, 2)).getValue(CropBlock.AGE) == 0, "wheat was not planted again");
            default -> {
            }
        }
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void warpRoundTrip(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        Vec3 home = player.position();

        check(!cast(helper, player, staff, SpellType.WARP), "warp without a point must fail");
        Spells.setWarpPoint(player, staff);
        check(WarpPoint.get(staff) != null, "setting a warp point failed");
        player.teleportTo(home.x + 2, home.y, home.z + 2);
        check(cast(helper, player, staff, SpellType.WARP), "warping back failed");
        check(player.position().distanceTo(home) < 0.01, "player is not at the warp point");
        discard(player);
        helper.succeed();
    }

    /** Nothing far away is loaded, so there was nothing to bump into: players ended up inside walls. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 200)
    public void warpChecksUnloadedPlaces(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        Vec3 home = player.position();
        Vec3 buried = new Vec3(home.x + 5000.0D, helper.getLevel().getMinBuildHeight() + 1.0D, home.z);
        Vec3 open = new Vec3(home.x + 6000.0D, home.y + 20.0D, home.z);

        setWarpPointAt(player, staff, buried, home);
        check(!helper.getLevel().hasChunkAt(BlockPos.containing(buried)), "the test needs a place that isn't loaded");
        check(!cast(helper, player, staff, SpellType.WARP), "warped into solid ground");
        check(player.position().distanceTo(home) < 0.01, "a failed warp must not move the player");

        setWarpPointAt(player, staff, open, home);
        check(!helper.getLevel().hasChunkAt(BlockPos.containing(open)), "the test needs a place that isn't loaded");
        check(cast(helper, player, staff, SpellType.WARP), "warping to a free place far away failed");
        check(player.position().distanceTo(open) < 0.01, "player is not at the warp point");
        discard(player);
        helper.succeed();
    }

    /** Only the position of the player is changed, so nothing there gets loaded. */
    private static void setWarpPointAt(ServerPlayer player, ItemStack staff, Vec3 point, Vec3 home) {
        player.setPosRaw(point.x, point.y, point.z);
        Spells.setWarpPoint(player, staff);
        player.setPosRaw(home.x, home.y, home.z);
    }

    /** Lightning Bolt, Bite, Explosion and Turn Undead used to go through creatures, to the block behind them. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void aimedSpellsHitCreatures(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 5.0F);
        Zombie summon = helper.spawn(EntityType.ZOMBIE, 4, 1, 5);
        summon.setNoAi(true);
        FriendlyMobs.makeFriendly(summon);
        Zombie enemy = helper.spawn(EntityType.ZOMBIE, 4, 1, 7);
        enemy.setNoAi(true);

        check(cast(helper, player, staff(SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        checkMadeAt(helper, player, LightningBolt.class, enemy);
        check(cast(helper, player, staff(SpellType.BITE), SpellType.BITE), "bite failed");
        checkMadeAt(helper, player, EvokerFangs.class, enemy);

        check(cast(helper, player, staff(SpellType.TURN_UNDEAD), SpellType.TURN_UNDEAD), "turn undead failed");
        check(enemy.getHealth() < enemy.getMaxHealth(), "turn undead did not hurt the zombie aimed at");
        enemy.discard();

        Zombie second = helper.spawn(EntityType.ZOMBIE, 4, 1, 7);
        second.setNoAi(true);
        ItemStack staff = staff(SpellType.EXPLOSION);
        check(SpellType.EXPLOSION.getSpell().cast(new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, 1)), "explosion failed");
        check(second.getHealth() < second.getMaxHealth(), "the explosion did not hurt the zombie aimed at");
        check(summon.getHealth() == summon.getMaxHealth(), "aimed spells must go past summons");
        discard(player);
        helper.succeed();
    }

    /** Exactly one of these was made, where {@code target} stands. Takes it away again. */
    private static void checkMadeAt(GameTestHelper helper, ServerPlayer player, Class<? extends Entity> type, Entity target) {
        List<? extends Entity> made = helper.getLevel().getEntitiesOfClass(type, around(player, 8), Entity::isAlive);
        check(made.size() == 1, "expected one " + type.getSimpleName() + " nearby, found " + made.size());
        check(made.get(0).position().distanceTo(target.position()) < 0.1D, type.getSimpleName() + " is not where the creature aimed at stands");
        made.get(0).discard();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void aimedSpellsStillHitBlocks(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 5.0F);
        Zombie hidden = helper.spawn(EntityType.ZOMBIE, 4, 1, 7);
        hidden.setNoAi(true);
        helper.setBlock(4, 1, 6, Blocks.STONE);
        helper.setBlock(4, 2, 6, Blocks.STONE);
        check(cast(helper, player, staff(SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        List<LightningBolt> bolts = helper.getLevel().getEntitiesOfClass(LightningBolt.class, around(player, 8));
        check(bolts.size() == 1, "expected one lightning bolt, found " + bolts.size());
        check(bolts.get(0).blockPosition().equals(helper.absolutePos(new BlockPos(4, 2, 5))), "the bolt should strike in front of the wall");
        bolts.get(0).discard();
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void cleansingFreesWornArmor(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(SpellType.CLEANSING);
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        helmet.enchant(Enchantments.BINDING_CURSE, 1);
        helmet.enchant(Enchantments.UNBREAKING, 2);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(Enchantments.VANISHING_CURSE, 1);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.setItemInHand(InteractionHand.OFF_HAND, sword);
        check(SpectralWings.activate(player), "wings failed");

        check(cast(helper, player, staff, SpellType.CLEANSING), "cleansing the off-hand failed");
        check(level(Enchantments.VANISHING_CURSE, player.getOffhandItem()) == 0, "the off-hand comes first");
        check(level(Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.HEAD)) == 1, "armor must wait while the off-hand is cursed");

        check(cast(helper, player, staff, SpellType.CLEANSING), "cleansing worn armor failed");
        check(level(Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.HEAD)) == 0, "the helmet is still cursed");
        check(level(Enchantments.UNBREAKING, player.getItemBySlot(EquipmentSlot.HEAD)) == 2, "other enchantments must stay");
        check(level(Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.CHEST)) == 1, "spectral wings must stay bound");
        check(!cast(helper, player, staff, SpellType.CLEANSING), "with only spectral wings on there is nothing to cleanse");
        discard(player);
        helper.succeed();
    }

    private static int level(Enchantment enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    /** Issue #13: walls to the north and west of the target block used to cost charge without teleporting. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void teleportNextToNorthAndWestWalls(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        ServerPlayer player = teleportCaster(helper, staff(SpellType.TELEPORT));
        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, player.getMainHandItem(), SpellType.TELEPORT);

        InteractionResult result = player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(result == InteractionResult.CONSUME, "teleport next to walls should succeed, got " + result);
        Vec3 expected = helper.absoluteVec(new Vec3(4.5, 1.0, 4.5));
        check(player.position().distanceTo(expected) < 0.01, "player should stand in the middle of the target block: expected " + expected + ", got " + player.position());
        check(helper.getLevel().noCollision(player), "player was put inside a wall");
        check(ChargeManager.getCharge(player) == before - cost, "teleport should cost its charge once");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void teleportWithNoRoomKeepsCharge(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        helper.setBlock(4, 2, 4, Blocks.STONE); // one block of headroom: nowhere to stand
        ServerPlayer player = teleportCaster(helper, staff(SpellType.TELEPORT));
        Vec3 start = player.position();
        int before = ChargeManager.getCharge(player);

        InteractionResult result = player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(result == InteractionResult.FAIL, "teleport with no room should fail, got " + result);
        check(player.position().distanceTo(start) < 0.01, "player should not move");
        check(ChargeManager.getCharge(player) == before, "a failed teleport must not cost charge");
        discard(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ casting rules

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void useConsumesChargeAndAppliesCooldown(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.HEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setHealth(10.0F);

        int cost = ChargeManager.getSpellCost(player, staff, SpellType.HEAL);
        ChargeManager.setCharge(player, cost - 1);
        InteractionResult denied = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(denied == InteractionResult.FAIL, "cast without enough charge must fail, got " + denied);
        check(player.getHealth() == 10.0F, "spell must not run without enough charge");

        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player));
        int before = ChargeManager.getCharge(player);
        InteractionResult result = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(result == InteractionResult.CONSUME, "cast should consume, got " + result);
        check(ChargeManager.getCharge(player) == before - cost, "charge not deducted");
        check(player.getCooldowns().isOnCooldown(ModItems.GOLD_STAFF.get()), "cooldown must apply to every staff");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void chargeRegenAndEscalationBreakdown(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 20, "expected 20 charge after 20 ticks, got " + ChargeManager.getCharge(player));

        int base = ChargeManager.getMaxCharge(player);
        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_ESCALATION.get(), 200, 0));
        ChargeManager.tick(player);
        check(ChargeManager.getMaxCharge(player) == base * 2, "escalation should double the maximum");
        ChargeManager.setCharge(player, base * 2);

        player.removeAllEffects(); // e.g. milk
        ChargeManager.tick(player);
        check(player.hasEffect(ModEffects.CHARGE_BREAKDOWN.get()), "clearing escalation must start breakdown");
        int max = ChargeManager.getMaxCharge(player);
        check(max < base, "breakdown should lower the maximum");
        check(ChargeManager.getCharge(player) <= max, "charge must be clamped to the new maximum");

        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_INSERTION.get(), 1, 0));
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spectralWingsReturnChestplate(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
        chest.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 3);
        player.setItemSlot(EquipmentSlot.CHEST, chest.copy());

        check(SpectralWings.activate(player), "wings failed");
        check(SpectralWings.activate(player), "recasting wings failed");
        for (int i = 0; i < SpectralWings.DURATION + 1; i++) {
            SpectralWings.tick(player);
        }
        ItemStack restored = player.getItemBySlot(EquipmentSlot.CHEST);
        check(ItemStack.matches(restored, chest), "chestplate was not restored after a recast, got " + restored);

        check(SpectralWings.activate(player), "wings failed");
        SpectralWings.onDeath(player);
        check(ItemStack.matches(player.getItemBySlot(EquipmentSlot.CHEST), chest), "chestplate was not restored on death");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void magicalStrengtheningExpires(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), 2);
        sword.getOrCreateTag().putLong(MagicalStrengtheningEnchantment.EXPIRY_TAG, level.getGameTime() - 1);
        MagicalStrengtheningEnchantment.tickExpiry(sword, level);
        check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), sword) == 0, "enchantment did not expire");
        check(!sword.getOrCreateTag().contains(MagicalStrengtheningEnchantment.EXPIRY_TAG), "expiry tag left behind");

        ItemStack legacy = new ItemStack(Items.IRON_SWORD);
        legacy.enchant(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), 1);
        MagicalStrengtheningEnchantment.tickExpiry(legacy, level);
        check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), legacy) == 0,
                "strengthening without an expiry (e.g. from old worlds) must be removed");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 200)
    public void draconicFireballLeavesBreath(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 89.0F);
        ItemStack staff = staff(SpellType.DRACONIC_FIREBALL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(cast(helper, player, staff, SpellType.DRACONIC_FIREBALL), "draconic fireball failed");
        helper.succeedWhen(() -> {
            List<DragonFireball> fireballs = helper.getLevel().getEntitiesOfClass(DragonFireball.class, around(player, 16));
            check(fireballs.isEmpty(), "fireball still flying");
            check(!helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, around(player, 16)).isEmpty(), "no dragon's breath cloud");
            discard(player);
        });
    }

    // ------------------------------------------------------------------ 3.2.0 fixes

    /** Spell damage names the caster as its direct source too, but it is not a melee hit: no Envy, no Critical. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spellDamageIsNotAStaffHit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        ItemStack staff = staff(SpellType.DRAGON_BREATH);
        StaffModifier.set(staff, StaffModifier.ENVY);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.addEffect(new MobEffectInstance(ModEffects.CRITICAL.get(), 600, 5)); // level 6: every melee hit crits
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);

        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, staff, SpellType.DRAGON_BREATH);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "dragon breath should hit the zombie");
        check(ChargeManager.getCharge(player) == before - cost,
                "Envy must not refund charge for spell damage: expected " + (before - cost) + ", got " + ChargeManager.getCharge(player));
        check(zombie.getHealth() > 12.0F, "Critical must not boost spell damage, zombie has " + zombie.getHealth() + " health left");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void envyNeedsChargedHitsAndCoolsDown(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.get());
        StaffModifier.set(staff, StaffModifier.ENVY);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        ChargeManager.setCharge(player, 0);
        Zombie first = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        Zombie second = helper.spawn(EntityType.ZOMBIE, 3, 1, 6);
        Zombie third = helper.spawn(EntityType.ZOMBIE, 5, 1, 6);
        for (Zombie zombie : List.of(first, second, third)) {
            zombie.setNoAi(true);
        }
        int steal = (int) Math.ceil(first.getMaxHealth());

        setAttackStrength(player, true);
        player.attack(first);
        check(ChargeManager.getCharge(player) == steal, "a charged hit should steal " + steal + ", got " + ChargeManager.getCharge(player));

        setAttackStrength(player, true);
        resetHurtCooldown(first); // so the hit lands and only Envy's own cooldown can stop it
        player.attack(first);
        check(ChargeManager.getCharge(player) == steal, "the same creature can't be drained again for " + ModifierLogic.ENVY_COOLDOWN + " ticks");

        setAttackStrength(player, false);
        player.attack(second);
        check(ChargeManager.getCharge(player) == steal, "a weak hit must not steal charge");

        setAttackStrength(player, true);
        player.attack(third);
        check(ChargeManager.getCharge(player) == 2 * steal, "a charged hit on another creature should steal again");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void explosionRespectsBuildRights(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        player.getAbilities().mayBuild = false; // adventure mode, spawn protection or a claim
        ItemStack staff = staff(SpellType.EXPLOSION);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(cast(helper, player, staff, SpellType.EXPLOSION), "the explosion should still go off");
        check(countBlocks(helper, Blocks.GRASS_BLOCK) == 64, "an explosion cast where the caster may not build broke blocks");
        discard(player);
        helper.succeed();
    }

    /** Runs alone (own batch): switches spellsBreakBlocks off for a moment. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH + "_break_blocks")
    public void spellsBreakBlocksCoversEveryExplosiveSpell(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 89.0F);
        setSpellsBreakBlocks(false);
        try {
            castAndLand(helper, player, SpellType.FIREBALL, LargeFireball.class);
            player.setShiftKeyDown(true); // the dangerous blue skull
            castAndLand(helper, player, SpellType.WITHER_SKULL, WitherSkull.class);
            player.setShiftKeyDown(false);
            castAndLand(helper, player, SpellType.DRACONIC_FIREBALL, DragonFireball.class);
            check(cast(helper, player, staff(SpellType.EXPLOSION), SpellType.EXPLOSION), "explosion failed");
            check(countBlocks(helper, Blocks.GRASS_BLOCK) == 64, "a spell broke blocks with spellsBreakBlocks off");
            check(!anyBlock(helper, Blocks.FIRE), "a spell started a fire with spellsBreakBlocks off");
        } finally {
            setSpellsBreakBlocks(true);
        }
        // Switched on, a staff fireball breaks blocks whatever the mobGriefing game rule says.
        castAndLand(helper, player, SpellType.FIREBALL, LargeFireball.class);
        check(countBlocks(helper, Blocks.GRASS_BLOCK) < 64, "a fireball should break blocks with spellsBreakBlocks on");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH) // 1.20.1 puts no roof over game tests
    public void weatherAlterationNeedsOpenSky(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(SpellType.WEATHER_ALTERATION);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        helper.setBlock(4, 4, 4, Blocks.STONE);
        int before = ChargeManager.getCharge(player);
        InteractionResult indoors = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(indoors == InteractionResult.FAIL, "weather alteration under a roof should fail, got " + indoors);
        check(ChargeManager.getCharge(player) == before, "a failed weather alteration must not cost charge");

        helper.setBlock(4, 4, 4, Blocks.AIR);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "weather alteration under the open sky should work");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsFailOnPeaceful(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Difficulty difficulty = helper.getLevel().getDifficulty();
        helper.getLevel().getServer().setDifficulty(Difficulty.PEACEFUL, true);
        try {
            check(!cast(helper, player, staff(SpellType.NECROMANCY), SpellType.NECROMANCY), "necromancy should fail on Peaceful");
            check(!cast(helper, player, staff(SpellType.SUMMON_VEX), SpellType.SUMMON_VEX), "summon vex should fail on Peaceful");
            check(helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8), FriendlyMobs::isFriendly).isEmpty(), "a summon appeared on Peaceful");
        } finally {
            helper.getLevel().getServer().setDifficulty(difficulty, true);
        }
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void harmfulSpellsSpareAlliesPetsAndSummons(GameTestHelper helper) {
        floor(helper);
        ServerPlayer caster = player(helper, 10.0F);
        ServerPlayer teammate = helper.makeMockServerPlayerInLevel();
        Vec3 teammatePos = helper.absoluteVec(new Vec3(4.5, 1.0, 6.5));
        teammate.moveTo(teammatePos.x, teammatePos.y, teammatePos.z, 0.0F, 0.0F);
        teammate.getAbilities().invulnerable = false;
        Scoreboard scoreboard = helper.getLevel().getScoreboard();
        PlayerTeam team = scoreboard.addPlayerTeam("enchantable_staffs_test");
        team.setAllowFriendlyFire(false);
        scoreboard.addPlayerToTeam(caster.getScoreboardName(), team);
        scoreboard.addPlayerToTeam(teammate.getScoreboardName(), team);

        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 6);
        wolf.tame(caster);
        Zombie friendly = helper.spawn(EntityType.ZOMBIE, 5, 1, 7);
        FriendlyMobs.makeFriendly(friendly);
        Zombie enemy = helper.spawn(EntityType.ZOMBIE, 4, 1, 7);
        for (Mob mob : List.<Mob>of(wolf, friendly, enemy)) {
            mob.setNoAi(true);
        }
        try {
            check(cast(helper, caster, staff(SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
            check(enemy.isOnFire(), "flame breath should burn the monster");
            check(!teammate.isOnFire(), "flame breath must spare a teammate without friendly fire");
            check(!wolf.isOnFire(), "flame breath must spare the caster's pet");
            check(!friendly.isOnFire(), "flame breath must spare friendly summons");

            float friendlyHealth = friendly.getHealth();
            caster.setXRot(30.0F);
            check(cast(helper, caster, staff(SpellType.TURN_UNDEAD), SpellType.TURN_UNDEAD), "turn undead failed");
            check(enemy.getHealth() < enemy.getMaxHealth(), "turn undead should hurt the monster");
            check(friendly.getHealth() == friendlyHealth, "turn undead must spare friendly summons");
        } finally {
            scoreboard.removePlayerTeam(team);
            discard(teammate);
            discard(caster);
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void evokerFangsPreferMonsters(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 1.0, 1.5));
        player.moveTo(start.x, start.y, start.z, 0.0F, 0.0F);
        helper.spawn(EntityType.VILLAGER, 4, 1, 0).setNoAi(true); // close behind the caster
        helper.spawn(EntityType.ZOMBIE, 4, 1, 6).setNoAi(true);   // further ahead
        check(cast(helper, player, staff(SpellType.EVOKER_FANGS), SpellType.EVOKER_FANGS), "evoker fangs failed");
        // Only this caster's fangs: they reach 20 blocks, into the tests running next to this one.
        List<EvokerFangs> fangs = helper.getLevel().getEntitiesOfClass(EvokerFangs.class, around(player, 24), f -> f.getOwner() == player);
        check(!fangs.isEmpty(), "no fangs were summoned");
        check(fangs.stream().allMatch(f -> f.getZ() > player.getZ()), "the fangs should go for the zombie, not the villager");
        discard(player);
        helper.succeed();
    }

    /** Lightning damage names no attacker; staff lightning has to skip protected creatures itself. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void staffLightningSparesProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 90.0F);
        Creeper friendly = helper.spawn(EntityType.CREEPER, 3, 1, 4);
        FriendlyMobs.makeFriendly(friendly);
        Creeper enemy = helper.spawn(EntityType.CREEPER, 6, 1, 4);
        friendly.setNoAi(true);
        enemy.setNoAi(true);
        check(cast(helper, player, staff(SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        helper.succeedWhen(() -> {
            check(enemy.isPowered(), "the lightning should charge the creeper");
            check(!friendly.isPowered(), "the lightning must spare the friendly creeper");
            discard(player);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void feedbackMessagesAreTranslated(GameTestHelper helper) {
        JsonObject lang;
        try (InputStream in = StaffGameTests.class.getResourceAsStream("/assets/enchantable_staffs/lang/en_us.json")) {
            check(in != null, "en_us.json not found");
            lang = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        for (SpellFeedback.Reason reason : SpellFeedback.Reason.values()) {
            check(lang.has(reason.getTranslationKey()), "missing translation " + reason.getTranslationKey());
        }
        check(lang.has("tooltip.enchantable_staffs.max_charge_too_low"), "missing the max charge tooltip");
        for (String key : List.of("tooltip.enchantable_staffs.when_carried", "tooltip.enchantable_staffs.when_casting",
                "tooltip.enchantable_staffs.stat.max_charge", "tooltip.enchantable_staffs.stat.regeneration",
                "tooltip.enchantable_staffs.stat.spell_cost", "tooltip.enchantable_staffs.stat.spell_range",
                "commands.enchantable_staffs.charge.get", "commands.enchantable_staffs.charge.set.single",
                "commands.enchantable_staffs.charge.set.multiple", "commands.enchantable_staffs.charge.add.single",
                "commands.enchantable_staffs.charge.add.multiple", "message.enchantable_staffs.summon_limit",
                "hud.enchantable_staffs.efficient_element", "tooltip.enchantable_staffs.warp_point",
                "tooltip.enchantable_staffs.warp_unset", "tooltip.enchantable_staffs.warp_not_owner",
                "dimension.minecraft.overworld", "dimension.minecraft.the_nether", "dimension.minecraft.the_end")) {
            check(lang.has(key), "missing translation " + key);
        }
        for (StaffModifier modifier : StaffModifier.values()) {
            if (modifier != StaffModifier.NONE) {
                check(lang.has(modifier.getDescriptionKey()), "missing translation " + modifier.getDescriptionKey());
            }
        }
        for (String advancement : List.of("first_cast", "all_elements", "archmage", "summoner")) {
            check(lang.has("advancements.enchantable_staffs." + advancement + ".title"), "missing title of " + advancement);
            check(lang.has("advancements.enchantable_staffs." + advancement + ".description"), "missing description of " + advancement);
        }
        for (StaffEnchantment enchantment : StaffEnchantment.values()) {
            check(lang.has(enchantment.get().getDescriptionId()), "missing translation for " + enchantment.getId());
            check(lang.has(enchantment.get().getDescriptionId() + ".desc"), "missing description for " + enchantment.getId());
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ 3.5.0

    /** Fangs only look at teams in vanilla, so they bit the caster's pets and summons. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void fangsSpareProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F); // looks at block (4, 0, 5)
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 4, 1, 5);
        wolf.tame(player);
        Creeper friendly = helper.spawn(EntityType.CREEPER, 4, 1, 5);
        FriendlyMobs.makeFriendly(friendly);
        Creeper enemy = helper.spawn(EntityType.CREEPER, 4, 1, 5);
        for (Mob mob : List.<Mob>of(wolf, friendly, enemy)) {
            mob.setNoAi(true);
        }
        check(cast(helper, player, staff(SpellType.BITE), SpellType.BITE), "bite failed");
        helper.succeedWhen(() -> {
            check(enemy.getHealth() < enemy.getMaxHealth(), "the fang should bite the enemy");
            check(wolf.getHealth() == wolf.getMaxHealth(), "the fang must spare the caster's pet");
            check(friendly.getHealth() == friendly.getMaxHealth(), "the fang must spare friendly summons");
            discard(player);
        });
    }

    /** No damage, no knockback and no Wither, even when the projectile hits the pet itself. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spellExplosionsSpareProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 5);
        wolf.tame(player);
        Creeper friendly = helper.spawn(EntityType.CREEPER, 5, 1, 5);
        FriendlyMobs.makeFriendly(friendly);
        for (Mob mob : List.<Mob>of(wolf, friendly)) {
            mob.setNoAi(true);
            mob.setDeltaMovement(Vec3.ZERO);
        }
        Map<SpellType, Class<? extends Projectile>> spells = new LinkedHashMap<>();
        spells.put(SpellType.EXPLOSION, null);
        spells.put(SpellType.FIREBALL, LargeFireball.class);
        spells.put(SpellType.WITHER_SKULL, WitherSkull.class);
        spells.put(SpellType.DRACONIC_FIREBALL, DragonFireball.class);
        spells.forEach((type, projectile) -> {
            Creeper enemy = helper.spawn(EntityType.CREEPER, 4, 1, 6);
            enemy.setNoAi(true);
            if (projectile == null) {
                check(cast(helper, player, staff(type), type), type.getId() + " failed");
            } else {
                castAndLand(helper, player, type, projectile, new EntityHitResult(wolf));
            }
            check(enemy.getHealth() < enemy.getMaxHealth(), type.getId() + " should hurt the enemy");
            check(wolf.getHealth() == wolf.getMaxHealth(), type.getId() + " must spare the caster's pet");
            check(friendly.getHealth() == friendly.getMaxHealth(), type.getId() + " must spare friendly summons");
            check(wolf.getDeltaMovement().equals(Vec3.ZERO) && friendly.getDeltaMovement().equals(Vec3.ZERO), type.getId() + " must not throw them around");
            check(!wolf.hasEffect(MobEffects.WITHER), type.getId() + " must not wither the pet");
            enemy.discard();
        });

        // The caster can have died and respawned by the time a projectile lands.
        ServerPlayer respawned = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), player.getGameProfile());
        check(SpellTargets.isProtected(respawned, wolf), "a pet must still count as the caster's after a respawn");

        // Only spells do: anyone else's explosion hurts them as always.
        helper.getLevel().explode(null, wolf.getX(), wolf.getY(), wolf.getZ(), 1.0F, Level.ExplosionInteraction.NONE);
        check(wolf.getHealth() < wolf.getMaxHealth(), "an explosion that is no spell should hurt the pet");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void draconicBreathSparesProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 4, 1, 6);
        wolf.tame(player);
        wolf.setNoAi(true);
        castAndLand(helper, player, SpellType.DRACONIC_FIREBALL, DragonFireball.class, new EntityHitResult(wolf));
        Creeper enemy = helper.spawn(EntityType.CREEPER, 4, 1, 6); // after the explosion, so only the breath can hurt it
        enemy.setNoAi(true);
        helper.succeedWhen(() -> {
            check(enemy.getHealth() < enemy.getMaxHealth(), "the breath should hurt the enemy");
            check(wolf.getHealth() == wolf.getMaxHealth(), "the breath must spare the caster's pet");
            discard(player);
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void healingSpellsSkipHostiles(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        player.setGameMode(GameType.SURVIVAL); // nothing attacks a creative player
        Zombie enemy = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        Zombie friendly = helper.spawn(EntityType.ZOMBIE, 3, 1, 6);
        FriendlyMobs.makeFriendly(friendly);
        Mob cow = helper.spawn(EntityType.COW, 5, 1, 6);
        TamableAnimal angry = helper.spawn(EntityType.WOLF, 4, 1, 7);
        for (Mob mob : List.<Mob>of(enemy, friendly, cow, angry)) {
            mob.setNoAi(true);
            mob.setHealth(2.0F);
        }
        angry.setTarget(player);

        check(cast(helper, player, staff(SpellType.AREA_HEAL), SpellType.AREA_HEAL), "area heal failed");
        check(friendly.getHealth() == 6.0F && cow.getHealth() == 6.0F, "area heal should heal summons and animals");
        check(enemy.getHealth() == 2.0F, "area heal must not heal monsters");
        check(angry.getHealth() == 2.0F, "area heal must not heal whatever attacks the caster");

        check(cast(helper, player, staff(SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray failed");
        check(friendly.getHealth() == 10.0F && cow.getHealth() == 10.0F, "healing ray should heal summons and animals");
        check(enemy.getHealth() == 2.0F && !enemy.hasEffect(MobEffects.ABSORPTION), "healing ray must not help monsters");
        check(angry.getHealth() == 2.0F, "healing ray must not heal whatever attacks the caster");

        friendly.discard();
        cow.discard();
        check(!cast(helper, player, staff(SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray should fizzle with only hostiles in its way");
        check(!cast(helper, player, staff(SpellType.AREA_HEAL), SpellType.AREA_HEAL), "area heal should fizzle with only hostiles hurt");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spectralWingsLetYouDownGently(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        check(SpectralWings.activate(player), "wings failed");
        runOutOfWings(player);
        check(!player.hasEffect(MobEffects.SLOW_FALLING), "no Slow Falling for someone on the ground");

        check(SpectralWings.activate(player), "wings failed");
        player.startFallFlying();
        runOutOfWings(player);
        check(player.getItemBySlot(EquipmentSlot.CHEST).isEmpty(), "the wings should be gone");
        check(player.hasEffect(MobEffects.SLOW_FALLING), "someone gliding should get Slow Falling when the wings vanish");
        player.removeEffect(MobEffects.SLOW_FALLING);

        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
        check(SpectralWings.activate(player), "wings failed");
        player.startFallFlying();
        runOutOfWings(player);
        check(!player.hasEffect(MobEffects.SLOW_FALLING), "someone who gets their own elytra back can keep gliding");
        discard(player);
        helper.succeed();
    }

    /** Curse of Binding doesn't hold in creative: recasting after taking the wings off deleted the chestplate they replaced. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spectralWingsTakenOffKeepTheChestplate(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
        check(SpectralWings.activate(player), "wings failed");
        player.getInventory().add(player.getItemBySlot(EquipmentSlot.CHEST).copy());
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));

        check(SpectralWings.activate(player), "recasting without the wings on failed");
        check(player.getInventory().contains(new ItemStack(Items.DIAMOND_CHESTPLATE)), "the first chestplate must come back");
        check(SpectralWings.isWings(player.getItemBySlot(EquipmentSlot.CHEST)), "the new wings should be on");
        runOutOfWings(player);
        check(player.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "the second chestplate must come back");
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            check(!SpectralWings.isWings(player.getInventory().getItem(slot)), "no wings may be left behind");
        }
        discard(player);
        helper.succeed();
    }

    private static void runOutOfWings(ServerPlayer player) {
        for (int i = 0; i < SpectralWings.DURATION; i++) {
            SpectralWings.tick(player);
        }
    }

    /** Casts a projectile spell straight down and makes it hit the floor under the caster right away. */
    private static void castAndLand(GameTestHelper helper, ServerPlayer player, SpellType type, Class<? extends Projectile> projectileClass) {
        BlockPos floor = helper.absolutePos(new BlockPos(4, 0, 4));
        castAndLand(helper, player, type, projectileClass, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false));
    }

    private static void castAndLand(GameTestHelper helper, ServerPlayer player, SpellType type, Class<? extends Projectile> projectileClass, HitResult hit) {
        check(cast(helper, player, staff(type), type), type.getId() + " failed");
        List<? extends Projectile> projectiles = helper.getLevel().getEntitiesOfClass(projectileClass, around(player, 8), Entity::isAlive);
        check(projectiles.size() == 1, "expected one " + type.getId() + " projectile, found " + projectiles.size());
        Projectile projectile = projectiles.get(0);
        try {
            Method onHit = Projectile.class.getDeclaredMethod("onHit", HitResult.class);
            onHit.setAccessible(true);
            onHit.invoke(projectile, hit);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        projectile.discard();
    }

    private static void setSpellsBreakBlocks(boolean enabled) {
        Balm.getConfig().updateLocalConfig(StaffConfig.class, config -> config.staff.spellsBreakBlocks = enabled);
        ModConfig.invalidate();
    }

    /** A fully charged attack, or one made right after the last. */
    private static void setAttackStrength(ServerPlayer player, boolean charged) {
        try {
            Field ticker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
            ticker.setAccessible(true);
            ticker.setInt(player, charged ? 100 : 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void resetHurtCooldown(Entity entity) {
        try {
            Field invulnerableTime = Entity.class.getDeclaredField("invulnerableTime");
            invulnerableTime.setAccessible(true);
            invulnerableTime.setInt(entity, 0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static int countBlocks(GameTestHelper helper, Block block) {
        int count = 0;
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                if (helper.getLevel().getBlockState(helper.absolutePos(new BlockPos(x, 0, z))).is(block)) {
                    count++;
                }
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ 3.3.0 staff tiers and enchantments

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void bestCarriedStaffRaisesMaxCharge(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        int base = ModConfig.get().maxCharge;
        check(ChargeManager.getMaxCharge(player) == base, "without a staff the maximum is the config value");

        player.getInventory().setItem(9, new ItemStack(ModItems.IRON_STAFF.get()));
        check(ChargeManager.getMaxCharge(player) == base, "the iron staff adds nothing");
        player.getInventory().setItem(10, new ItemStack(ModItems.REINFORCED_IRON_STAFF.get()));
        check(ChargeManager.getMaxCharge(player) == base + 100, "a reinforced iron staff in the inventory adds 100, got " + ChargeManager.getMaxCharge(player));

        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        player.getInventory().setItem(11, plated);
        check(ChargeManager.getMaxCharge(player) == base + 500, "only the best staff counts, got " + ChargeManager.getMaxCharge(player));
        plated.enchant(StaffEnchantment.CAPACITY.get(), 3);
        check(ChargeManager.getMaxCharge(player) == base + 800, "Capacity III adds 300, got " + ChargeManager.getMaxCharge(player));

        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_ESCALATION.get(), 200, 0));
        check(ChargeManager.getMaxCharge(player) == (base + 800) * 2, "Charge Escalation doubles the whole maximum");
        player.removeEffect(ModEffects.CHARGE_ESCALATION.get());

        player.getInventory().setItem(11, ItemStack.EMPTY);
        check(ChargeManager.getMaxCharge(player) == base + 100, "the bonus leaves with the staff");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void staffsSpeedUpRegeneration(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gold = new ItemStack(ModItems.GOLD_STAFF.get());
        player.getInventory().setItem(9, gold);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 25, "a gold staff regenerates 25% faster: expected 25 after 20 ticks, got " + ChargeManager.getCharge(player));

        gold.enchant(StaffEnchantment.ATTUNEMENT.get(), 3);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 40, "gold staff with Attunement III regenerates twice as fast: expected 40, got " + ChargeManager.getCharge(player));
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void staffsLowerSpellCosts(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        SpellType type = SpellType.CRITICAL;
        int base = type.getBaseChargeCost();
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.IRON_STAFF.get()), type) == base, "the iron staff takes nothing off");
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.GOLD_STAFF.get()), type) == base * 90 / 100, "gold staffs take 10% off");
        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        check(ChargeManager.getSpellCost(player, plated, type) == base * 85 / 100, "plated netherite takes 15% off");
        plated.enchant(StaffEnchantment.THRIFT.get(), 3);
        check(ChargeManager.getSpellCost(player, plated, type) == base * 55 / 100, "Thrift III takes another 30% off, got " + ChargeManager.getSpellCost(player, plated, type));
        ItemStack overleveled = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        overleveled.enchant(StaffEnchantment.THRIFT.get(), 10);
        check(ChargeManager.getSpellCost(player, overleveled, type) == base / 2, "the staff takes at most half off");
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.SCROLL.get()), type) == base, "a scroll is no staff");

        // Elemental Efficiency comes on top.
        ChargeManager.setEfficientElement(player, Element.PURE);
        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY.get(), 200, 1));
        int healCost = ChargeManager.getSpellCost(player, new ItemStack(ModItems.GOLD_STAFF.get()), SpellType.CURE_ILLNESS);
        int expected = SpellType.CURE_ILLNESS.getBaseChargeCost() * 90 / 100 * 70 / 100;
        check(healCost == expected, "expected " + expected + " with a gold staff and Elemental Efficiency II, got " + healCost);
        discard(player);
        helper.succeed();
    }

    /** The point of the tiers: no spell is out of reach for good, even without potions. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void topStaffsCastEverySpell(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        plated.enchant(StaffEnchantment.CAPACITY.get(), 2);
        ItemStack netherite = new ItemStack(ModItems.NETHERITE_STAFF.get());
        netherite.enchant(StaffEnchantment.CAPACITY.get(), 3);
        for (ItemStack staff : List.of(plated, netherite)) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, staff);
            int max = ChargeManager.getMaxCharge(player);
            for (SpellType type : SpellType.values()) {
                int cost = ChargeManager.getSpellCost(player, staff, type);
                check(cost <= max, type.getId() + " costs " + cost + " but " + staff.getHoverName().getString() + " only gives " + max);
            }
        }
        player.getInventory().clearContent();
        ItemStack iron = new ItemStack(ModItems.IRON_STAFF.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, iron);
        check(ChargeManager.getSpellCost(player, iron, SpellType.WARP) > ChargeManager.getMaxCharge(player), "an iron staff alone can't cast Warp");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void reachExtendsSpellRange(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(SpellType.TELEPORT);
        SpellContext context = new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, 1);
        check(context.range(100) == 100, "no Reach, no change");
        staff.enchant(StaffEnchantment.REACH.get(), 3);
        check(Math.abs(context.range(100) - 160) < 1.0E-6, "Reach III adds 60%, got " + context.range(100));
        check(new SpellContext(helper.getLevel(), player, new ItemStack(ModItems.SCROLL.get()), InteractionHand.MAIN_HAND, 1).range(8) == 8,
                "only staffs have Reach");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void staffEnchantmentsGoWithSpells(GameTestHelper helper) {
        Enchantment fireball = ModEnchantments.get(SpellType.FIREBALL);
        for (StaffEnchantment staffEnchantment : StaffEnchantment.values()) {
            Enchantment enchantment = staffEnchantment.get();
            check(enchantment.canEnchant(new ItemStack(ModItems.IRON_STAFF.get())), staffEnchantment.getId() + " must go on staffs");
            check(!enchantment.canEnchant(new ItemStack(ModItems.SCROLL.get())), staffEnchantment.getId() + " must not go on scrolls");
            check(!enchantment.canEnchant(new ItemStack(Items.DIAMOND_SWORD)), staffEnchantment.getId() + " must not go on swords");
            check(enchantment.isCompatibleWith(fireball) && fireball.isCompatibleWith(enchantment), staffEnchantment.getId() + " must work alongside a spell");
            check(enchantment.isDiscoverable() && enchantment.isTradeable() && !enchantment.isTreasureOnly() && !enchantment.isCurse(),
                    staffEnchantment.getId() + " must be obtainable like other enchantments");
            check(!(enchantment instanceof SpellEnchantment), staffEnchantment.getId() + " is not a spell");
        }

        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.get());
        staff.enchant(StaffEnchantment.CAPACITY.get(), 2);
        ItemStack scroll = new ItemStack(ModItems.SCROLL.get());
        scroll.enchant(fireball, 2);
        ItemStack result = ScrollApplication.apply(staff, scroll);
        check(spellOf(result) == SpellType.FIREBALL, "a staff with Capacity should still take a spell");
        check(StaffEnchantment.CAPACITY.getLevel(result) == 2, "Capacity lost when the spell went on");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void staffsRepairWithMaterials(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack gold = new ItemStack(Items.GOLD_INGOT);
        ItemStack scrap = new ItemStack(Items.NETHERITE_SCRAP);
        check(repairs(new ItemStack(ModItems.IRON_STAFF.get()), iron), "iron staffs repair with iron");
        check(repairs(new ItemStack(ModItems.REINFORCED_IRON_STAFF.get()), iron), "reinforced iron staffs repair with iron");
        check(!repairs(new ItemStack(ModItems.IRON_STAFF.get()), gold), "iron staffs don't repair with gold");
        check(repairs(new ItemStack(ModItems.GOLD_STAFF.get()), gold), "gold staffs repair with gold");
        check(repairs(new ItemStack(ModItems.REINFORCED_GOLD_STAFF.get()), gold), "reinforced gold staffs repair with gold");
        check(repairs(new ItemStack(ModItems.NETHERITE_STAFF.get()), scrap), "netherite staffs repair with netherite scrap");
        check(repairs(new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get()), scrap), "plated netherite staffs repair with netherite scrap");

        ServerPlayer player = player(helper, 0.0F);
        AnvilMenu menu = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
        ItemStack damaged = new ItemStack(ModItems.IRON_STAFF.get());
        damaged.enchant(ModEnchantments.get(SpellType.HEAL), 1);
        damaged.setDamageValue(damaged.getMaxDamage() - 1);
        menu.getSlot(0).set(damaged.copy());
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, 2));
        menu.createResult();
        ItemStack repaired = menu.getSlot(2).getItem();
        check(!repaired.isEmpty() && repaired.getDamageValue() < damaged.getDamageValue(), "the anvil should repair a staff with iron");
        check(spellOf(repaired) == SpellType.HEAL, "repairing must keep the spell");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void chargeCommand(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        MinecraftServer server = helper.getLevel().getServer();
        // Mock players aren't in the player list, so they are targeted as the command's own entity.
        CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput().withEntity(player);
        int max = ChargeManager.getMaxCharge(player);

        server.getCommands().performPrefixedCommand(source, "/staffs charge set @s 50");
        check(ChargeManager.getCharge(player) == 50, "set should give 50, got " + ChargeManager.getCharge(player));
        server.getCommands().performPrefixedCommand(source, "/staffs charge add @s 25");
        check(ChargeManager.getCharge(player) == 75, "add should give 75, got " + ChargeManager.getCharge(player));
        server.getCommands().performPrefixedCommand(source, "/staffs charge add @s -500");
        check(ChargeManager.getCharge(player) == 0, "charge can't go below 0");
        server.getCommands().performPrefixedCommand(source, "/staffs charge set @s 100000");
        check(ChargeManager.getCharge(player) == max, "charge can't go above the maximum");

        int got = server.getCommands().performPrefixedCommand(source, "/staffs charge get @s");
        check(got == max, "get should return the charge, got " + got);
        got = server.getCommands().performPrefixedCommand(source, "/staffs charge get");
        check(got == max, "get without a player should use the one running it, got " + got);

        server.getCommands().performPrefixedCommand(source.withPermission(0), "/staffs charge set @s 1");
        check(ChargeManager.getCharge(player) == max, "players without permission level 2 can't use /staffs");
        discard(player);
        helper.succeed();
    }

    private static boolean repairs(ItemStack staff, ItemStack material) {
        return staff.getItem().isValidRepairItem(staff, material);
    }

    private static SpellType spellOf(ItemStack stack) {
        SpellEnchantment spell = SpellEnchantment.getSpell(stack);
        return spell == null ? null : spell.getType();
    }

    // ------------------------------------------------------------------ 3.4.0: quality of life

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void greedValuesComeFromData(GameTestHelper helper) {
        check(GreedValues.value(new ItemStack(Items.DIAMOND)) == 100, "diamond should give 100, got " + GreedValues.value(new ItemStack(Items.DIAMOND)));
        check(GreedValues.value(new ItemStack(Items.NETHERITE_INGOT)) == 1000, "netherite ingot should give 1000");
        check(GreedValues.value(new ItemStack(Items.CHARCOAL)) == 10, "charcoal should give 10");
        check(GreedValues.value(new ItemStack(Items.DIRT)) == 0, "dirt must be worth nothing");
        check(ModifierLogic.feedValue(StaffModifier.GREED, new ItemStack(Items.IRON_INGOT)) == 20, "iron ingot should give a Greed staff 20");
        check(ModifierLogic.feedValue(StaffModifier.GLUTTONY, new ItemStack(Items.BREAD)) == 25, "bread should give a Gluttony staff 25");
        check(ModifierLogic.feedValue(StaffModifier.GLUTTONY, new ItemStack(Items.IRON_INGOT)) == 0, "Gluttony must not eat iron");
        check(ModifierLogic.feedValue(StaffModifier.ENVY, new ItemStack(Items.DIAMOND)) == 0, "only Greed and Gluttony are fed");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void sneakFeedsUntilFull(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack greed = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        StaffModifier.set(greed, StaffModifier.GREED);
        player.setItemInHand(InteractionHand.MAIN_HAND, greed);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT, 64));
        int max = ChargeManager.getMaxCharge(player);

        ChargeManager.setCharge(player, 0);
        ModifierLogic.onLeftClick(player);
        check(ChargeManager.getCharge(player) == 20 && player.getOffhandItem().getCount() == 63, "a click feeds one ingot");

        ChargeManager.setCharge(player, max - 90);
        player.setShiftKeyDown(true);
        ModifierLogic.onLeftClick(player);
        check(ChargeManager.getCharge(player) == max, "sneaking should fill the charge up, got " + ChargeManager.getCharge(player) + "/" + max);
        check(player.getOffhandItem().getCount() == 58, "sneaking should feed just enough (5 ingots), " + player.getOffhandItem().getCount() + " left");

        ChargeManager.setCharge(player, 0);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND, 3));
        ModifierLogic.onLeftClick(player);
        check(ChargeManager.getCharge(player) == 300 && player.getOffhandItem().isEmpty(), "sneaking with too few items should feed them all");

        ItemStack gluttony = greed.copy();
        StaffModifier.set(gluttony, StaffModifier.GLUTTONY);
        player.setItemInHand(InteractionHand.MAIN_HAND, gluttony);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BREAD, 16));
        ChargeManager.setCharge(player, max - 40);
        ModifierLogic.onLeftClick(player);
        check(ChargeManager.getCharge(player) == max && player.getOffhandItem().getCount() == 14, "Gluttony should eat 2 bread to fill up");
        player.setShiftKeyDown(false);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void selfBuffsRenewNearTheEnd(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gills = staff(SpellType.GILLS);
        check(cast(helper, player, gills, SpellType.GILLS), "first cast failed");
        check(!cast(helper, player, gills, SpellType.GILLS), "a fresh buff must not be recast");

        player.removeEffect(ModEffects.GILLS.get());
        player.addEffect(new MobEffectInstance(ModEffects.GILLS.get(), Spells.RENEW_WINDOW - 10));
        check(cast(helper, player, gills, SpellType.GILLS), "a buff in its last seconds should renew");
        MobEffectInstance renewed = player.getEffect(ModEffects.GILLS.get());
        check(renewed != null && renewed.getDuration() > Spells.RENEW_WINDOW, "renewing should restore the duration");

        player.removeEffect(ModEffects.CRITICAL.get());
        player.addEffect(new MobEffectInstance(ModEffects.CRITICAL.get(), MobEffectInstance.INFINITE_DURATION));
        check(!cast(helper, player, staff(SpellType.CRITICAL), SpellType.CRITICAL), "an endless buff can't be renewed");

        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY.get(), Spells.RENEW_WINDOW - 10, 0));
        check(cast(helper, player, staff(SpellType.ELEMENTAL_EFFICIENCY), SpellType.ELEMENTAL_EFFICIENCY), "Elemental Efficiency should renew too");

        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 340, 0)); // as from a beacon
        ItemStack barkskin = staff(SpellType.BARKSKIN);
        check(cast(helper, player, barkskin, SpellType.BARKSKIN), "weaker Resistance must not block Barkskin");
        check(player.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() == 1, "Barkskin should replace weaker Resistance");
        check(!cast(helper, player, barkskin, SpellType.BARKSKIN), "a fresh Barkskin must not be recast");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void settingTheWarpPointIsFree(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        ChargeManager.setCharge(player, 0);

        player.setShiftKeyDown(true);
        InteractionResult result = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        player.setShiftKeyDown(false);
        check(result.consumesAction(), "setting the point should work without charge, got " + result);
        check(WarpPoint.get(staff) != null, "no warp point saved");
        check(ChargeManager.getCharge(player) == 0, "setting the point must not cost charge");
        check(staff.getDamageValue() == 0, "setting the point must not cost durability");
        check(!player.getCooldowns().isOnCooldown(staff.getItem()), "setting the point must not start the cooldown");

        InteractionResult warp = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult();
        check(warp == InteractionResult.FAIL, "warping itself still costs charge, got " + warp);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void efficiencyPicksTheElementOfYourStaffs(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        List<Element> all = List.of(Element.values());
        player.setItemInHand(InteractionHand.MAIN_HAND, staff(SpellType.ELEMENTAL_EFFICIENCY));

        player.setItemInHand(InteractionHand.OFF_HAND, staff(SpellType.FREEZE_BREATH));
        check(Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, all) == Element.ICE, "the staff in the other hand decides");

        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(3, staff(SpellType.GARDEN_GROWTH));
        check(Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, List.of(Element.NATURE, Element.FIRE)) == Element.NATURE,
                "without one, the staffs in the hotbar decide");

        player.getInventory().setItem(3, ItemStack.EMPTY);
        for (int i = 0; i < 20; i++) {
            Element element = Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, List.of(Element.WATER, Element.FIRE));
            check(element == Element.WATER || element == Element.FIRE, "without staffs it picks an allowed element, got " + element);
        }

        player.setItemInHand(InteractionHand.OFF_HAND, staff(SpellType.FIREBALL));
        check(cast(helper, player, player.getMainHandItem(), SpellType.ELEMENTAL_EFFICIENCY), "Elemental Efficiency failed");
        check(ChargeManager.getEfficientElement(player) == Element.FIRE, "casting it should pick fire");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsHaveAnOwnerAndALimit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.SUMMON_VEX);
        int limit = ModConfig.get().summons.limit;
        List<Vex> vexes = new ArrayList<>();
        for (int i = 0; i <= limit; i++) {
            check(cast(helper, player, staff, SpellType.SUMMON_VEX), "summon vex failed");
            Vex newest = helper.getLevel().getEntitiesOfClass(Vex.class, around(player, 8), v -> Summons.isSummonOf(v, player) && !vexes.contains(v))
                    .stream().findFirst().orElseThrow(() -> new IllegalStateException("no new vex"));
            vexes.add(newest);
        }
        check(vexes.get(0).isRemoved(), "the oldest summon should leave once there are more than " + limit);
        check(Summons.around(player).size() == limit, "the player should have " + limit + " summons, has " + Summons.around(player).size());
        check(Summons.around(player).get(limit - 1) == vexes.get(limit), "the newest summon must stay");
        try {
            Field limited = Vex.class.getDeclaredField("hasLimitedLife");
            limited.setAccessible(true);
            check(limited.getBoolean(vexes.get(limit)), "summoned vexes should waste away like an evoker's");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        vexes.forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsFollowTheirSummoner(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie zombie = EntityType.ZOMBIE.create(helper.getLevel());
        check(zombie != null, "no zombie");
        Summons.bind(zombie, player);
        check(player.getUUID().equals(Summons.getOwner(zombie)), "the summon should know its summoner");

        FollowSummonerGoal goal = new FollowSummonerGoal(zombie);
        zombie.moveTo(player.getX() + 2, player.getY(), player.getZ());
        check(!goal.canUse(), "a summon next to its summoner stays put");
        // The spot is random: try often enough that a teleport which sometimes finds no room would show.
        for (int i = 0; i < 20; i++) {
            zombie.moveTo(player.getX() + 40, player.getY() + 10, player.getZ());
            check(goal.canUse(), "a summon far away should follow");
            goal.start();
            goal.tick();
            check(zombie.distanceTo(player) < 6.0F, "a summon far behind should catch up, " + zombie.distanceTo(player) + " away");
            goal.stop();
        }
        zombie.discard();
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void castSpellTriggerConditions(GameTestHelper helper) {
        ItemStack staff = staff(SpellType.FREEZE_BREATH);
        Enchantment freeze = ModEnchantments.get(SpellType.FREEZE_BREATH);
        Enchantment fireball = ModEnchantments.get(SpellType.FIREBALL);

        CastSpellTrigger.TriggerInstance ice = trigger("{\"element\": \"ice\"}");
        check(ice.matches(staff, freeze, SpellType.FREEZE_BREATH, 50), "freeze breath is an ice spell");
        check(!ice.matches(staff, fireball, SpellType.FIREBALL, 50), "fireball is not an ice spell");

        CastSpellTrigger.TriggerInstance big = trigger("{\"cost\": {\"min\": 800}}");
        check(big.matches(staff, freeze, SpellType.FREEZE_BREATH, 850), "850 charge is at least 800");
        check(!big.matches(staff, freeze, SpellType.FREEZE_BREATH, 799), "799 charge is less than 800");

        CastSpellTrigger.TriggerInstance spell = trigger("{\"spell\": \"enchantable_staffs:fireball\", \"item\": {\"items\": [\"enchantable_staffs:plated_netherite_staff\"]}}");
        check(spell.matches(staff, fireball, SpellType.FIREBALL, 85), "should match fireball cast with a plated netherite staff");
        check(!spell.matches(staff, freeze, SpellType.FREEZE_BREATH, 85), "should not match another spell");
        check(!spell.matches(new ItemStack(ModItems.IRON_STAFF.get()), fireball, SpellType.FIREBALL, 85), "should not match another staff");

        CastSpellTrigger.TriggerInstance list = trigger("{\"spell\": [\"enchantable_staffs:necromancy\", \"enchantable_staffs:fireball\"]}");
        check(list.matches(staff, fireball, SpellType.FIREBALL, 85), "a list of spells should match each of them");
        check(!list.matches(staff, freeze, SpellType.FREEZE_BREATH, 85), "a list of spells should match only them");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void castingAwardsAdvancements(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.HEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setHealth(10.0F);
        Advancement firstCast = helper.getLevel().getServer().getAdvancements().getAdvancement(EnchantableStaffs.id("first_cast"));
        check(firstCast != null, "advancement first_cast is missing");
        check(!player.getAdvancements().getOrStartProgress(firstCast).isDone(), "first_cast is done before any cast");
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "heal failed");
        check(player.getAdvancements().getOrStartProgress(firstCast).isDone(), "casting a spell should grant first_cast");
        for (String id : List.of("all_elements", "archmage", "summoner")) {
            check(helper.getLevel().getServer().getAdvancements().getAdvancement(EnchantableStaffs.id(id)) != null, "advancement " + id + " is missing");
        }
        discard(player);
        helper.succeed();
    }

    private static CastSpellTrigger.TriggerInstance trigger(String json) {
        return CastSpellTrigger.TriggerInstance.fromJson(JsonParser.parseString(json).getAsJsonObject(), ContextAwarePredicate.ANY);
    }

    // ------------------------------------------------------------------ obtaining spells

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void enchantingTableOffersOnlySpells(GameTestHelper helper) {
        for (int power = 5; power <= 30; power += 5) {
            List<EnchantmentInstance> staffResults = EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(ModItems.IRON_STAFF.get()), false);
            check(!staffResults.isEmpty(), "no enchantments at power " + power);
            for (EnchantmentInstance instance : staffResults) {
                check(instance.enchantment instanceof SpellEnchantment || instance.enchantment instanceof StaffBonusEnchantment
                        || instance.enchantment == Enchantments.UNBREAKING || instance.enchantment == Enchantments.MENDING,
                        "unexpected staff enchantment " + instance.enchantment.getDescriptionId());
            }
            for (EnchantmentInstance instance : EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(Items.DIAMOND_SWORD), false)) {
                check(!(instance.enchantment instanceof SpellEnchantment), "spell offered for a sword");
                check(!(instance.enchantment instanceof StaffBonusEnchantment), "staff enchantment offered for a sword");
                check(instance.enchantment != ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), "strengthening offered for a sword");
            }
        }
        boolean bookHasSpell = EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.BOOK), false).stream()
                .anyMatch(i -> i.enchantment instanceof SpellEnchantment);
        check(bookHasSpell, "books should be able to receive spells");
        for (StaffEnchantment staffEnchantment : StaffEnchantment.values()) {
            check(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(ModItems.IRON_STAFF.get()), false).stream()
                    .anyMatch(i -> i.enchantment == staffEnchantment.get()), staffEnchantment.getId() + " never offered for a staff");
            check(EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.BOOK), false).stream()
                    .anyMatch(i -> i.enchantment == staffEnchantment.get()), staffEnchantment.getId() + " never offered for a book");
        }
        for (EnchantmentInstance instance : EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(ModItems.SCROLL.get()), false)) {
            check(!(instance.enchantment instanceof StaffBonusEnchantment), "staff enchantment offered for a scroll");
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void anvilAppliesScroll(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        AnvilMenu menu = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));

        ItemStack scrolls = new ItemStack(ModItems.SCROLL.get(), 3);
        scrolls.enchant(ModEnchantments.get(SpellType.FIREBALL), 2);
        menu.getSlot(0).set(new ItemStack(ModItems.IRON_STAFF.get()));
        menu.getSlot(1).set(scrolls);
        menu.createResult();
        ItemStack result = menu.getSlot(2).getItem();
        check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.get(SpellType.FIREBALL), result) == 2, "scroll spell not applied");
        check(menu.getCost() == ScrollApplication.XP_COST, "wrong anvil cost " + menu.getCost());

        menu.getSlot(2).onTake(player, result);
        check(menu.getSlot(1).getItem().getCount() == 2, "anvil must consume exactly one scroll, left " + menu.getSlot(1).getItem().getCount());

        ItemStack enchantedStaff = staff(SpellType.HEAL);
        menu.getSlot(0).set(enchantedStaff);
        menu.getSlot(1).set(scrolls.copyWithCount(1));
        menu.createResult();
        check(menu.getSlot(2).getItem().isEmpty(), "a staff can only hold one spell");

        ItemStack unbreaking = new ItemStack(ModItems.IRON_STAFF.get());
        unbreaking.enchant(Enchantments.UNBREAKING, 3);
        menu.getSlot(0).set(unbreaking);
        menu.createResult();
        check(!menu.getSlot(2).getItem().isEmpty(), "a staff with Unbreaking should still accept a spell");
        discard(player);
        helper.succeed();
    }

    /** A scroll of the spell a staff already has raises its level, as an enchanted book does. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void scrollsRaiseTheLevelOfTheSameSpell(GameTestHelper helper) {
        check(iceShardAfterScroll(helper, 1, 1) == 2, "two of level I must make level II");
        check(iceShardAfterScroll(helper, 1, 3) == 3, "the higher level must win");
        check(iceShardAfterScroll(helper, 3, 3) == 0, "nothing goes over the maximum level");
        check(iceShardAfterScroll(helper, 2, 1) == 0, "a lower level must not be used up for nothing");
        helper.succeed();
    }

    /** The level of Ice Shard after combining a staff and a scroll that have it, or 0 if they can't be combined. */
    private static int iceShardAfterScroll(GameTestHelper helper, int onStaff, int onScroll) {
        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.get());
        staff.enchant(ModEnchantments.get(SpellType.ICE_SHARD), onStaff);
        staff.enchant(Enchantments.UNBREAKING, 2);
        ItemStack scroll = new ItemStack(ModItems.SCROLL.get());
        scroll.enchant(ModEnchantments.get(SpellType.ICE_SHARD), onScroll);
        ItemStack result = ScrollApplication.apply(staff, scroll);
        check(result.isEmpty() || EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, result) == 2, "other enchantments must stay");
        return EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.get(SpellType.ICE_SHARD), result);
    }

    /** Crafting a better staff must not cost its spell, modifier or name. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void craftedUpgradesKeepTheSpell(GameTestHelper helper) {
        Item iron = Items.IRON_INGOT;
        Item gold = Items.GOLD_INGOT;
        Item nugget = Items.GOLD_NUGGET;
        checkUpgrade(helper, ModItems.IRON_STAFF.get(), ModItems.REINFORCED_IRON_STAFF.get(), null, iron, iron, null, null, iron, Items.EMERALD, null, null);
        checkUpgrade(helper, ModItems.GOLD_STAFF.get(), ModItems.REINFORCED_GOLD_STAFF.get(), null, gold, gold, null, null, gold, Items.DIAMOND, null, null);
        checkUpgrade(helper, ModItems.NETHERITE_STAFF.get(), ModItems.PLATED_NETHERITE_STAFF.get(), nugget, gold, nugget, gold, null, gold, nugget, gold, nugget);
        helper.succeed();
    }

    /** Crafts {@code from}, in the middle of the grid, into {@code to}. */
    private static void checkUpgrade(GameTestHelper helper, Item from, Item to, Item... around) {
        ItemStack old = new ItemStack(from);
        List<ItemStack> grid = new ArrayList<>();
        for (Item item : around) {
            grid.add(item == null ? ItemStack.EMPTY : new ItemStack(item));
        }
        grid.set(4, old);
        ItemStack plain = craft(helper, grid);
        check(plain.is(to) && !plain.isEnchanted(), from + " made " + plain);

        old.enchant(ModEnchantments.get(SpellType.FIREBALL), 2);
        old.enchant(Enchantments.UNBREAKING, 3);
        StaffModifier.set(old, StaffModifier.ENVY);
        ServerPlayer player = player(helper, 0.0F);
        Spells.setWarpPoint(player, old);
        discard(player);
        old.setHoverName(Component.literal("Sparky"));
        old.setDamageValue(20);
        ItemStack made = craft(helper, grid);
        check(made.is(to) && made.getCount() == 1, from + " made " + made);
        check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.get(SpellType.FIREBALL), made) == 2, "the spell was lost in " + made);
        check(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, made) == 3, "Unbreaking was lost in " + made);
        check(StaffModifier.get(made) == StaffModifier.ENVY, "the modifier was lost in " + made);
        check(made.hasCustomHoverName(), "the name was lost in " + made);
        check(WarpPoint.get(made) != null, "the warp point was lost in " + made);
        check(made.getDamageValue() == 0, "a crafted staff must be as good as new: " + made);
        check(made.getMaxDamage() == new ItemStack(to).getMaxDamage(), "wrong durability on " + made);
        check(old.getDamageValue() == 20 && old.is(from), "crafting must not touch the ingredient");
    }

    private static ItemStack craft(GameTestHelper helper, List<ItemStack> grid) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper, 0.0F);
        CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        for (int i = 0; i < 9; i++) {
            menu.getSlot(1 + i).set(grid.get(i));
        }
        ItemStack made = menu.getSlot(0).getItem().copy();
        for (int i = 0; i < 9; i++) {
            menu.getSlot(1 + i).set(ItemStack.EMPTY);
        }
        discard(player);
        return made;
    }

    /** Cast from the off-hand, spells that work on a held item take the one in the main hand. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void itemSpellsWorkFromEitherHand(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(Enchantments.VANISHING_CURSE, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);

        ItemStack cleansing = staff(SpellType.CLEANSING);
        player.setItemInHand(InteractionHand.OFF_HAND, cleansing);
        check(SpellType.CLEANSING.getSpell().cast(new SpellContext(helper.getLevel(), player, cleansing, InteractionHand.OFF_HAND, 1)), "cleansing from the off-hand failed");
        check(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.VANISHING_CURSE, player.getMainHandItem()) == 0, "the main hand is still cursed");

        ItemStack strengthening = staff(SpellType.MAGICAL_STRENGTHENING);
        player.setItemInHand(InteractionHand.OFF_HAND, strengthening);
        check(SpellType.MAGICAL_STRENGTHENING.getSpell().cast(new SpellContext(helper.getLevel(), player, strengthening, InteractionHand.OFF_HAND, 4)), "strengthening from the off-hand failed");
        check(player.getMainHandItem().isEnchanted(), "the sword in the main hand was not strengthened");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void smithingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        SimpleContainer upgrade = new SimpleContainer(ItemStack.EMPTY, new ItemStack(ModItems.IRON_STAFF.get()), new ItemStack(Items.GOLD_BLOCK));
        Optional<SmithingRecipe> gold = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, upgrade, level);
        check(gold.isPresent() && gold.get().assemble(upgrade, level.registryAccess()).is(ModItems.GOLD_STAFF.get()), "gold staff upgrade missing");

        ItemStack staff = staff(SpellType.FIREBALL);
        SimpleContainer modify = new SimpleContainer(ItemStack.EMPTY, staff, new ItemStack(Items.BLUE_ICE));
        Optional<SmithingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, modify, level);
        check(recipe.isPresent(), "modifier recipe missing");
        ItemStack modified = recipe.get().assemble(modify, level.registryAccess());
        check(StaffModifier.get(modified) == StaffModifier.COLD_AFFINITY, "modifier not applied");
        check(EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.get(SpellType.FIREBALL), modified) > 0, "spell lost while modifying");

        SimpleContainer same = new SimpleContainer(ItemStack.EMPTY, modified, new ItemStack(Items.BLUE_ICE));
        check(level.getRecipeManager().getRecipeFor(RecipeType.SMITHING, same, level).isEmpty(), "re-applying the same modifier should not match");
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void brewingRecipes(GameTestHelper helper) {
        ItemStack awkward = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD);
        ItemStack escalation = PotionBrewing.mix(new ItemStack(Items.LAPIS_LAZULI), awkward);
        check(PotionUtils.getPotion(escalation) == ModPotions.CHARGE_ESCALATION.get(), "escalation not brewable");
        ItemStack longEscalation = PotionBrewing.mix(new ItemStack(Items.REDSTONE), escalation);
        ItemStack longBreakdown = PotionBrewing.mix(new ItemStack(Items.FERMENTED_SPIDER_EYE), longEscalation);
        check(PotionUtils.getPotion(longBreakdown) == ModPotions.CHARGE_BREAKDOWN_LONG.get(), "long escalation should corrupt into long breakdown");
        ItemStack insertion = PotionBrewing.mix(new ItemStack(Items.ICE), awkward);
        ItemStack sickness = PotionBrewing.mix(new ItemStack(Items.FERMENTED_SPIDER_EYE), insertion);
        ItemStack longSickness = PotionBrewing.mix(new ItemStack(Items.REDSTONE), sickness);
        check(PotionUtils.getPotion(longSickness) == ModPotions.CHARGE_SICKNESS_LONG.get(), "long sickness should use redstone");
        helper.succeed();
    }

    // ------------------------------------------------------------------ 3.6.0

    /** The wall keeps out of creatures, melts by itself through block ticks the chunk saves, and drops nothing. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 260)
    public void iceWallMelts(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 5);
        zombie.setNoAi(true);
        helper.setBlock(6, 1, 5, Blocks.STONE); // the wall steps up over it
        check(cast(helper, player, staff(SpellType.ICE_WALL), SpellType.ICE_WALL), "ice wall failed");
        Block ice = ModBlocks.CONJURED_ICE.get();
        check(helper.getBlockState(new BlockPos(4, 3, 5)).is(ice), "no ice in the middle");
        check(helper.getBlockState(new BlockPos(6, 1, 5)).is(Blocks.STONE), "the wall replaced a solid block");
        check(helper.getBlockState(new BlockPos(6, 4, 5)).is(ice), "the wall should step up over the stone");
        check(helper.getLevel().noCollision(zombie), "the wall buried a creature");
        for (int y = 1; y <= 3; y++) {
            check(helper.getLevel().getBlockTicks().hasScheduledTick(helper.absolutePos(new BlockPos(4, y, 5)), ice), "no melting scheduled");
        }
        discard(player);
        int placed = countIce(helper);
        helper.runAfterDelay(ConjuredIceBlock.DURATION - 5, () -> check(countIce(helper) == placed, "the wall melted too early"));
        helper.runAfterDelay(ConjuredIceBlock.DURATION + 15, () -> {
            check(countIce(helper) == 0, "the wall did not melt");
            check(helper.getLevel().getEntitiesOfClass(ItemEntity.class, zombie.getBoundingBox().inflate(8)).isEmpty(), "the wall dropped something");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void iceShardHurtsOnlyEnemies(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 6);
        wolf.setNoAi(true);
        wolf.tame(player);
        wolf.setHealth(wolf.getMaxHealth());

        castAndLand(helper, player, SpellType.ICE_SHARD, Snowball.class, new EntityHitResult(zombie));
        // Level III: 8 damage, less the zombie's 2 points of armor.
        check(zombie.getHealth() < 13.0F && zombie.getHealth() > 11.0F, "a level III ice shard should do about 8 damage, the zombie has " + zombie.getHealth());
        check(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && zombie.isFullyFrozen(), "an ice shard should slow and freeze");
        castAndLand(helper, player, SpellType.ICE_SHARD, Snowball.class, new EntityHitResult(wolf));
        check(wolf.getHealth() == wolf.getMaxHealth(), "an ice shard must spare the caster's pet");
        check(!wolf.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "an ice shard must not slow the caster's pet");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void entangledCreaturesStayPut(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        helper.setBlock(4, 1, 5, Blocks.STONE);
        helper.setBlock(4, 2, 5, Blocks.STONE);
        check(!cast(helper, player, staff(SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle must not go through walls");
        helper.setBlock(4, 1, 5, Blocks.AIR);
        helper.setBlock(4, 2, 5, Blocks.AIR);
        FriendlyMobs.makeFriendly(zombie);
        check(!cast(helper, player, staff(SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle must spare friendly summons");
        zombie.discard();

        Zombie enemy = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        check(cast(helper, player, staff(SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle failed");
        check(enemy.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.0D, "an entangled creature should have no speed");
        enemy.setDeltaMovement(0.8D, 0.6D, 0.8D); // as if knocked back
        Vec3 start = enemy.position();
        discard(player);
        helper.runAfterDelay(15, () -> {
            check(enemy.position().distanceTo(start) < 0.1D, "an entangled creature moved " + enemy.position().distanceTo(start) + " blocks");
            helper.succeed();
        });
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void harvestReplantsRipeCrops(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(SpellType.HARVEST);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        plant(helper, 3, 2, Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 3));
        int before = ChargeManager.getCharge(player);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult() == InteractionResult.FAIL, "harvest without ripe crops should fail");
        check(ChargeManager.getCharge(player) == before, "a failed harvest must not cost charge");

        plant(helper, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        helper.setBlock(5, 0, 2, Blocks.SOUL_SAND);
        helper.setBlock(5, 1, 2, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));
        helper.setBlock(6, 1, 2, Blocks.JUNGLE_LOG);
        helper.setBlock(6, 1, 3, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, CocoaBlock.MAX_AGE).setValue(CocoaBlock.FACING, Direction.NORTH));
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "harvest failed");
        check(helper.getBlockState(new BlockPos(2, 1, 2)).getValue(CropBlock.AGE) == 0, "wheat was not planted again");
        check(helper.getBlockState(new BlockPos(3, 1, 2)).getValue(CropBlock.AGE) == 3, "an unripe crop must stay as it is");
        check(helper.getBlockState(new BlockPos(5, 1, 2)).getValue(NetherWartBlock.AGE) == 0, "nether wart was not planted again");
        BlockState cocoa = helper.getBlockState(new BlockPos(6, 1, 3));
        check(cocoa.getValue(CocoaBlock.AGE) == 0 && cocoa.getValue(CocoaBlock.FACING) == Direction.NORTH, "cocoa was not planted again as it was");
        check(dropped(helper, player, Items.WHEAT) == 1, "expected 1 wheat, got " + dropped(helper, player, Items.WHEAT));
        check(dropped(helper, player, Items.COCOA_BEANS) == 2, "cocoa drops 3 beans and keeps 1, got " + dropped(helper, player, Items.COCOA_BEANS));
        check(dropped(helper, player, Items.NETHER_WART) >= 1, "nether wart dropped nothing");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void scrollsCastOnceWithoutCharge(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scrolls = scroll(helper, SpellType.HEAL);
        scrolls.setCount(2);
        player.setItemInHand(InteractionHand.MAIN_HAND, scrolls);
        ChargeManager.setCharge(player, 0);

        player.setHealth(player.getMaxHealth());
        check(scrolls.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult() == InteractionResult.FAIL, "healing at full health should fail");
        check(scrolls.getCount() == 2, "a failed cast must not use up a scroll");

        player.setHealth(10.0F);
        check(scrolls.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "casting from a scroll failed");
        check(player.getHealth() > 10.0F, "the scroll's spell did nothing");
        check(scrolls.getCount() == 1, "casting should use up one scroll, " + scrolls.getCount() + " left");
        check(ChargeManager.getCharge(player) == 0, "a scroll must not touch the charge");
        check(player.getCooldowns().isOnCooldown(ModItems.GOLD_STAFF.get()), "a scroll should put staffs on cooldown");
        check(player.getCooldowns().isOnCooldown(ModItems.SCROLL.get()), "a scroll should put scrolls on cooldown");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void warpScrollsKeepTheirPoint(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scroll = scroll(helper, SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        Vec3 home = player.position();
        player.setShiftKeyDown(true);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "a warp scroll should take a warp point");
        player.setShiftKeyDown(false);
        check(scroll.getCount() == 1 && WarpPoint.get(scroll) != null, "setting the point must not use up the scroll");
        player.teleportTo(home.x + 2, home.y, home.z + 2);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "warping with a scroll failed");
        check(player.position().distanceTo(home) < 0.01, "player is not at the warp point");
        check(scroll.isEmpty(), "warping should use up the scroll");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH + "_config")
    public void scrollCastingCanBeSwitchedOff(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scroll = scroll(helper, SpellType.BARKSKIN);
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        setCastFromScrolls(false);
        try {
            check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult() == InteractionResult.PASS, "scrolls should do nothing when switched off");
            check(!player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "the spell was cast anyway");
        } finally {
            setCastFromScrolls(true);
        }
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void creativeCastingIsFree(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        player.setGameMode(GameType.CREATIVE);
        ChargeManager.setCharge(player, 0);
        ItemStack staff = staff(SpellType.BARKSKIN);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "casting in creative mode should need no charge");
        check(player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "the spell did nothing");
        check(ChargeManager.getCharge(player) == 0 && staff.getDamageValue() == 0, "casting in creative mode must cost nothing");

        ItemStack scroll = scroll(helper, SpellType.HARVEST);
        plant(helper, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "casting from a scroll in creative mode failed");
        check(scroll.getCount() == 1, "creative mode must not use up scrolls");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void sneakingClearsTheWeather(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(SpellType.WEATHER_ALTERATION);
        player.setShiftKeyDown(true);
        ServerLevel level = helper.getLevel();
        var weather = level.getLevelData();
        level.setWeatherParameters(0, 6000, true, true);
        check(cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "clearing the weather failed");
        check(!weather.isRaining() && !weather.isThundering(), "the weather is not clear");
        check(!cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "clearing clear weather should fail");
        player.setShiftKeyDown(false);
        check(cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "altering the weather failed");
        check(weather.isRaining(), "without sneaking, clear weather turns to rain or thunder");
        level.setWeatherParameters(6000, 0, false, false);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void oneSkeletonHorseAtATime(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(SpellType.SUMMON_SKELETON_HORSE);
        check(cast(helper, player, staff, SpellType.SUMMON_SKELETON_HORSE), "first skeleton horse failed");
        SkeletonHorse first = helper.getLevel().getEntitiesOfClass(SkeletonHorse.class, around(player, 3)).get(0);
        first.moveTo(first.getX() + 2.0D, first.getY(), first.getZ() - 3.0D);
        check(!Summons.around(player).contains(first), "a skeleton horse must not count as a summon");
        check(cast(helper, player, staff, SpellType.SUMMON_SKELETON_HORSE), "second skeleton horse failed");
        check(first.isRemoved(), "the first skeleton horse should leave");
        List<SkeletonHorse> horses = helper.getLevel().getEntitiesOfClass(SkeletonHorse.class, around(player, 3), Entity::isAlive);
        check(horses.size() == 1, "expected one skeleton horse, found " + horses.size());

        // As if the second was in a chunk that wasn't loaded when a third was summoned.
        SkeletonHorse second = horses.get(0);
        Summons.onHorseLoaded(second);
        Summons.dismissReplacedHorses();
        check(second.isAlive(), "the current skeleton horse must stay");
        ChargeManager.data(player).putUUID("skeleton_horse", UUID.randomUUID());
        Summons.onHorseLoaded(second);
        Summons.dismissReplacedHorses();
        check(second.isRemoved(), "a replaced skeleton horse should leave when its chunk loads");
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void necromancyRaisesWhatTheTagLists(GameTestHelper helper) {
        List<EntityType<?>> types = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ModTags.NECROMANCY_MOBS).forEach(type -> types.add(type.value()));
        check(types.size() == 5, "expected 5 kinds of undead, found " + types);
        for (EntityType<?> type : types) {
            check(type.create(helper.getLevel()) instanceof Mob mob && FriendlyMobs.usesTargetGoals(mob), type + " can't be turned friendly");
        }
        helper.succeed();
    }

    /** A zombie that gets hit calls every zombie around for help: summoned ones came for their own summoner. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsNeverTurnOnPlayers(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie summon = helper.spawn(EntityType.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(EntityType.ZOMBIE, 6, 1, 6);
        Zombie bystander = helper.spawn(EntityType.ZOMBIE, 5, 1, 6);
        for (Mob mob : List.of(summon, wild, bystander)) {
            mob.setNoAi(true);
        }
        Summons.bind(summon, player);
        wild.setLastHurtByMob(player);
        new HurtByTargetGoal(wild).setAlertOthers().start();
        check(bystander.getTarget() == player, "a wild zombie should answer the call");
        check(summon.getTarget() == null, "a summon must not turn on its summoner");
        summon.setTarget(wild);
        check(summon.getTarget() == wild, "a summon should still fight monsters");
        List.of(summon, wild, bystander).forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    /** Drowning or freezing makes a new entity out of a monster, which was hostile again. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsStayLoyalWhenTheyConvert(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie summon = helper.spawn(EntityType.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(EntityType.ZOMBIE, 6, 1, 6);
        summon.setNoAi(true);
        wild.setNoAi(true);
        Summons.bind(summon, player);
        Mob drowned = summon.convertTo(EntityType.DROWNED, true);
        Mob wildDrowned = wild.convertTo(EntityType.DROWNED, true);
        check(drowned != null && wildDrowned != null, "the zombies should have drowned");
        check(FriendlyMobs.isFriendly(drowned), "a summon that drowns must stay friendly");
        check(Summons.isSummonOf(drowned, player) && Summons.around(player).contains(drowned), "a summon that drowns must keep its summoner");
        check(!FriendlyMobs.isFriendly(wildDrowned), "a wild zombie that drowns must not become friendly");
        drowned.discard();
        wildDrowned.discard();
        discard(player);
        helper.succeed();
    }

    /** Stray arrows and the like, and pets that hunt skeletons. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsAndPetsSpareEachOther(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 6);
        wolf.tame(player);
        Mob summon = helper.spawn(EntityType.SKELETON, 2, 1, 6);
        Mob other = helper.spawn(EntityType.SKELETON, 4, 1, 6);
        Mob wild = helper.spawn(EntityType.SKELETON, 6, 1, 6);
        for (Mob mob : List.of(wolf, summon, other, wild)) {
            mob.setNoAi(true);
        }
        Summons.bind(summon, player);
        FriendlyMobs.makeFriendly(other);
        for (LivingEntity spared : List.of(player, wolf, other)) {
            check(spared.isInvulnerableTo(summon.damageSources().mobAttack(summon)), "a summon must not hurt " + spared);
            check(spared.isInvulnerableTo(summon.damageSources().thrown(wild, summon)), "what a summon shoots must not hurt " + spared);
            check(!spared.isInvulnerableTo(wild.damageSources().mobAttack(wild)), "a wild skeleton should hurt " + spared);
        }
        check(!wild.isInvulnerableTo(summon.damageSources().mobAttack(summon)), "a summon should hurt monsters");
        check(wolf.canAttack(wild), "a pet wolf should hunt wild skeletons");
        check(!wolf.canAttack(summon), "a pet wolf must leave summoned skeletons alone");
        List.of(wolf, summon, other, wild).forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsDefendTheirSummoner(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ServerPlayer rival = helper.makeMockServerPlayerInLevel();
        rival.setGameMode(GameType.SURVIVAL);
        Zombie summon = helper.spawn(EntityType.ZOMBIE, 2, 1, 6);
        Mob golem = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 6);
        Mob cow = helper.spawn(EntityType.COW, 4, 1, 6);
        Mob creeper = helper.spawn(EntityType.CREEPER, 4, 1, 2);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 6);
        wolf.tame(player);
        List<Mob> mobs = List.of(summon, golem, cow, creeper, wolf);
        mobs.forEach(mob -> mob.setNoAi(true));
        Summons.bind(summon, player);
        check(((MobAccessor) summon).enchantableStaffs$getTargetSelector().getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof DefendSummonerGoal),
                "a summon should defend its summoner");

        DefendSummonerGoal goal = new DefendSummonerGoal(summon);
        check(!goal.canUse(), "nobody to fight yet");
        player.setLastHurtMob(cow);
        check(goal.canUse(), "a summon should join its summoner's fight");
        goal.start();
        check(summon.getTarget() == cow, "a summon should go after what its summoner hit");
        player.setLastHurtByMob(golem);
        check(goal.canUse(), "a summon should defend its summoner");
        goal.start();
        check(summon.getTarget() == golem, "whoever hurt the summoner comes first");
        player.tickCount += 200;
        check(!goal.canUse(), "a summon should forget old fights");
        for (LivingEntity spared : List.of(rival, creeper, wolf)) {
            player.setLastHurtByMob(spared);
            player.setLastHurtMob(spared);
            check(!goal.canUse(), "a summon must not go after " + spared);
        }
        mobs.forEach(Entity::discard);
        discard(rival);
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void summonsDoNotBurnInTheSun(GameTestHelper helper) {
        floor(helper);
        Zombie friendly = helper.spawn(EntityType.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(EntityType.ZOMBIE, 6, 1, 6);
        FriendlyMobs.makeFriendly(friendly);
        for (Mob mob : List.of(friendly, wild)) {
            mob.setNoAi(true);
            mob.setPos(mob.getX(), mob.getY() + 60.0D, mob.getZ()); // up in the light
        }
        // The test world's clock runs on from one run to the next, so it can be night.
        MinecraftServer server = helper.getLevel().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "time set noon");
        // Daylight takes a tick or more to arrive: wait until the wild zombie burns.
        helper.succeedWhen(() -> {
            // Other tests change the weather, and nothing burns in the rain.
            float rain = helper.getLevel().getRainLevel(1.0F);
            helper.getLevel().setRainLevel(0.0F);
            try {
                check(burnsInTheSun(wild), "a wild zombie should burn (sky: " + helper.getLevel().canSeeSky(wild.blockPosition())
                        + ", light: " + helper.getLevel().getMaxLocalRawBrightness(wild.blockPosition()) + ", rain: " + rain + ")");
                check(!burnsInTheSun(friendly), "a friendly zombie must not burn");
            } finally {
                helper.getLevel().setRainLevel(rain);
            }
            friendly.discard();
            wild.discard();
        });
    }

    /** Vanilla rolls dice every tick: roll often enough. */
    private static boolean burnsInTheSun(Mob mob) {
        try {
            Method burns = Mob.class.getDeclaredMethod("isSunBurnTick");
            burns.setAccessible(true);
            for (int i = 0; i < 2000; i++) {
                if ((boolean) burns.invoke(mob)) {
                    return true;
                }
            }
            return false;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // ------------------------------------------------------------------ 3.9.0

    /** Fireballs used to start two blocks ahead: past whoever stands right in front of the caster, and past walls. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void projectilesHitWhatIsRightInFront(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        player.getAbilities().invulnerable = true; // it is their own explosion
        Map<SpellType, Class<? extends Projectile>> spells = new LinkedHashMap<>();
        spells.put(SpellType.FIREBALL, LargeFireball.class);
        spells.put(SpellType.DRACONIC_FIREBALL, DragonFireball.class);
        spells.put(SpellType.WITHER_SKULL, WitherSkull.class);
        setSpellsBreakBlocks(false);
        try {
            spells.forEach((type, projectileClass) -> {
                for (double distance : new double[]{0.4D, 1.0D, 1.8D}) {
                    Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 5);
                    zombie.setNoAi(true);
                    zombie.setPos(player.getX(), player.getY(), player.getZ() + distance);
                    castAndFly(helper, player, type, projectileClass);
                    check(zombie.getHealth() < zombie.getMaxHealth(), type.getId() + " missed a zombie " + distance + " blocks away");
                    zombie.discard();
                }
                helper.setBlock(4, 1, 5, Blocks.STONE);
                helper.setBlock(4, 2, 5, Blocks.STONE);
                Projectile projectile = castAndFly(helper, player, type, projectileClass);
                // Up to 1.21.1, a projectile still takes its last step after it exploded.
                double behindWall = helper.absoluteVec(new Vec3(4.5, 1.0, 6.0)).z;
                check(projectile.getZ() < behindWall, type.getId() + " went through a wall");
                helper.setBlock(4, 1, 5, Blocks.AIR);
                helper.setBlock(4, 2, 5, Blocks.AIR);
            });
        } finally {
            setSpellsBreakBlocks(true);
            helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, around(player, 8)).forEach(Entity::discard);
            discard(player);
        }
        helper.succeed();
    }

    /** With a steep aim, they flew beside the line of sight. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void projectilesStartOnTheLineOfSight(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        for (float pitch : new float[]{-60.0F, 0.0F, 35.0F}) {
            player.setXRot(pitch);
            check(cast(helper, player, staff(SpellType.FIREBALL), SpellType.FIREBALL), "fireball failed");
            LargeFireball fireball = helper.getLevel().getEntitiesOfClass(LargeFireball.class, around(player, 8), Entity::isAlive).get(0);
            Vec3 expected = player.getEyePosition().add(player.getViewVector(1.0F).scale(2.0D));
            check(fireball.position().distanceTo(expected) < 0.01D, "a fireball aimed at pitch " + pitch + " starts " + fireball.position().distanceTo(expected) + " blocks off");
            fireball.discard();
        }
        discard(player);
        helper.succeed();
    }

    /** Fire, cold and lightning name no attacker, so whoever died of a spell dropped no experience. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spellsThatBurnOrFreezeGetTheKill(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (SpellType type : List.of(SpellType.FLAME_BREATH, SpellType.FREEZE_BREATH, SpellType.FROST_NOVA)) {
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
            zombie.setNoAi(true);
            zombie.setBaby(false);
            check(zombie.getKillCredit() == null, "nobody has hit the zombie yet");
            check(cast(helper, player, staff(type), type), type.getId() + " failed");
            check(zombie.getKillCredit() == player, type.getId() + " is not credited to its caster");
            zombie.hurt(zombie.damageSources().onFire(), 1000.0F);
            List<ExperienceOrb> orbs = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, around(zombie, 2));
            check(!orbs.isEmpty(), "a kill with " + type.getId() + " dropped no experience");
            orbs.forEach(Entity::discard);
            zombie.discard();
        }
        discard(player);
        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void staffLightningGetsTheKill(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 90.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 6, 1, 4);
        zombie.setNoAi(true);
        check(cast(helper, player, staff(SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        helper.succeedWhen(() -> {
            check(zombie.getHealth() < zombie.getMaxHealth(), "the lightning should hurt the zombie");
            check(zombie.getKillCredit() == player, "the lightning is not credited to its caster");
            check(player.getLastHurtMob() == zombie, "summons should go after what the lightning hit");
            discard(player);
        });
    }

    /** What a player last hit is what their pets and summons go after. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void petsAndSummonsGoAfterWhatSpellsHit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (SpellType type : List.of(SpellType.FLAME_BREATH, SpellType.FREEZE_BREATH, SpellType.DRAGON_BREATH, SpellType.FROST_NOVA,
                SpellType.TURN_UNDEAD, SpellType.ENTANGLE, SpellType.EXPLOSION)) {
            Zombie zombie = strongZombie(helper);
            check(cast(helper, player, staff(type), type), type.getId() + " failed");
            check(player.getLastHurtMob() == zombie, "summons should go after what " + type.getId() + " hit");
            zombie.discard();
        }
        player.getAbilities().invulnerable = true;
        Map<SpellType, Class<? extends Projectile>> projectiles = new LinkedHashMap<>();
        projectiles.put(SpellType.FIREBALL, LargeFireball.class);
        projectiles.put(SpellType.DRACONIC_FIREBALL, DragonFireball.class);
        projectiles.put(SpellType.WITHER_SKULL, WitherSkull.class);
        projectiles.put(SpellType.ICE_SHARD, Snowball.class);
        projectiles.forEach((type, projectileClass) -> {
            Zombie zombie = strongZombie(helper);
            castAndLand(helper, player, type, projectileClass, new EntityHitResult(zombie));
            check(player.getLastHurtMob() == zombie, "summons should go after what " + type.getId() + " hit");
            zombie.discard();
        });

        // Monsters come before bystanders, whoever is hit last, and pets are never hit at all.
        Zombie zombie = strongZombie(helper);
        Mob cow = helper.spawn(EntityType.COW, 4, 1, 7);
        TamableAnimal wolf = helper.spawn(EntityType.WOLF, 3, 1, 6);
        wolf.tame(player);
        SpellTargets.onHit(player, cow);
        check(player.getLastHurtMob() == cow, "a cow counts when nothing else was hit");
        SpellTargets.onHit(player, zombie);
        SpellTargets.onHit(player, cow);
        SpellTargets.onHit(player, wolf);
        check(player.getLastHurtMob() == zombie, "the zombie should come before the cow and the pet");
        List.of(zombie, cow, wolf).forEach(Entity::discard);
        helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, around(player, 8)).forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    /** Two blocks ahead of the caster, and it survives any spell. */
    private static Zombie strongZombie(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500.0D);
        zombie.setHealth(500.0F);
        return zombie;
    }

    /** Casts a projectile spell and lets the projectile fly until it hits something, which must be within 10 ticks. */
    private static Projectile castAndFly(GameTestHelper helper, ServerPlayer player, SpellType type, Class<? extends Projectile> projectileClass) {
        check(cast(helper, player, staff(type), type), type.getId() + " failed");
        Projectile projectile = helper.getLevel().getEntitiesOfClass(projectileClass, around(player, 8), Entity::isAlive).get(0);
        for (int i = 0; i < 10 && !projectile.isRemoved(); i++) {
            projectile.tick();
        }
        check(projectile.isRemoved(), type.getId() + " hit nothing");
        return projectile;
    }

    // ------------------------------------------------------------------ 3.9.1

    /** Under a roof or in a cave, the rings used to go off on top of it. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void ringsStayUnderTheRoof(GameTestHelper helper) {
        floor(helper);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 5, z, Blocks.STONE);
            }
        }
        ServerPlayer player = player(helper, 0.0F);
        check(cast(helper, player, staff(SpellType.RING_OF_FIRE), SpellType.RING_OF_FIRE), "ring of fire failed");
        int fires = 0;
        for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 7, 7, 7)) {
            if (helper.getLevel().getBlockState(helper.absolutePos(pos)).is(Blocks.FIRE)) {
                check(pos.getY() == 1, "fire at height " + pos.getY() + " instead of on the floor");
                helper.setBlock(pos.immutable(), Blocks.AIR);
                fires++;
            }
        }
        check(fires >= 15, "expected a ring of fire on the floor, found " + fires);

        // A pillar where the ring goes: the fang climbs onto a low one, and doesn't go through a high one to the roof.
        helper.setBlock(0, 1, 4, Blocks.STONE);
        for (int y = 1; y < 5; y++) {
            helper.setBlock(4, y, 0, Blocks.STONE);
        }
        check(cast(helper, player, staff(SpellType.RING_OF_FANGS), SpellType.RING_OF_FANGS), "ring of fangs failed");
        double floor = player.getY();
        BlockPos low = helper.absolutePos(new BlockPos(0, 2, 4));
        List<EvokerFangs> fangs = helper.getLevel().getEntitiesOfClass(EvokerFangs.class, around(player, 12), fang -> fang.getOwner() == player);
        check(fangs.size() >= 15, "expected a ring of fangs, found " + fangs.size());
        check(fangs.stream().anyMatch(fang -> fang.blockPosition().equals(low)), "no fang on the low pillar");
        for (EvokerFangs fang : fangs) {
            check(fang.getY() < floor + 2.0D, "a fang is " + (fang.getY() - floor) + " blocks above the floor");
            fang.discard();
        }
        discard(player);
        helper.succeed();
    }

    /** Grass and flowers can be looked at, so they used to stop breaths and hide creatures from aimed spells. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH, timeoutTicks = 100)
    public void grassStopsNoSpells(GameTestHelper helper) {
        floor(helper);
        for (int x = 3; x <= 5; x++) {
            BlockState grass = Blocks.TALL_GRASS.defaultBlockState();
            helper.setBlock(x, 1, 5, grass);
            helper.setBlock(x, 2, 5, grass.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
        }
        ServerPlayer player = player(helper, 10.0F);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        check(cast(helper, player, staff(SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(zombie.isOnFire(), "grass stopped the flame breath");
        check(cast(helper, player, staff(SpellType.ENTANGLE), SpellType.ENTANGLE), "grass hid the zombie from entangle");
        check(cast(helper, player, staff(SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        checkMadeAt(helper, player, LightningBolt.class, zombie);
        discard(player);
        helper.succeed();
    }

    /** Breaths ended where water begins: under water they did nothing, but took their charge. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void breathsWorkUnderWater(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (int from : new int[]{0, 6}) { // the caster under water too, then only the zombie
            for (BlockPos pos : BlockPos.betweenClosed(0, 1, from, 7, 3, 7)) {
                helper.setBlock(pos.immutable(), Blocks.WATER);
            }
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
            zombie.setNoAi(true);
            check(cast(helper, player, staff(SpellType.FREEZE_BREATH), SpellType.FREEZE_BREATH), "freeze breath failed");
            check(zombie.isFullyFrozen(), "freeze breath did not reach the zombie (water from " + from + ")");
            check(cast(helper, player, staff(SpellType.DRAGON_BREATH), SpellType.DRAGON_BREATH), "dragon breath failed");
            check(zombie.getHealth() < zombie.getMaxHealth(), "dragon breath did not reach the zombie (water from " + from + ")");
            FriendlyMobs.makeFriendly(zombie);
            check(cast(helper, player, staff(SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray did not reach the zombie (water from " + from + ")");
            zombie.discard();

            if (from == 0) {
                Zombie wet = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
                wet.setNoAi(true);
                check(!cast(helper, player, staff(SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath should fizzle under water");
                check(!wet.isOnFire(), "flame breath burned under water");
                wet.discard();
            }
            for (BlockPos pos : BlockPos.betweenClosed(0, 1, from, 7, 3, 7)) {
                helper.setBlock(pos.immutable(), Blocks.AIR);
            }
        }
        discard(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ 3.9.2

    /** Animals nobody can tame, such as camels, pigs and striders, have no owner to spare them for. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void spellsSpareTheMount(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 40.0F);
        Mob mount = helper.spawn(EntityType.PIG, 4, 1, 4);
        mount.setNoAi(true);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        check(player.startRiding(mount, true), "could not get on the pig");
        mount.positionRider(player);

        check(cast(helper, player, staff(SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(zombie.isOnFire(), "flame breath missed the zombie");
        check(!mount.isOnFire(), "flame breath burned the caster's mount");
        check(cast(helper, player, staff(SpellType.FROST_NOVA), SpellType.FROST_NOVA), "frost nova failed");
        check(zombie.isFullyFrozen(), "frost nova missed the zombie");
        check(mount.getTicksFrozen() == 0, "frost nova froze the caster's mount");
        player.setXRot(90.0F);
        check(!cast(helper, player, staff(SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle rooted the caster's mount");
        check(SpellTargets.isHealable(player, mount), "healing spells should help the caster's mount");

        player.stopRiding();
        check(!SpellTargets.isProtected(player, mount), "a pig nobody rides must not be spared");
        discard(player);
        helper.succeed();
    }

    /** Breaths are 3 blocks wide, and used to reach that far through walls too. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void breathsStopAtWalls(GameTestHelper helper) {
        floor(helper);
        for (int x = 0; x < 8; x++) {
            for (int y = 1; y <= 4; y++) {
                helper.setBlock(x, y, 6, Blocks.STONE);
            }
        }
        ServerPlayer player = player(helper, 0.0F);
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 4.95));
        player.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        Zombie behind = helper.spawn(EntityType.ZOMBIE, 4, 1, 7);
        behind.setNoAi(true);
        Zombie beside = helper.spawn(EntityType.ZOMBIE, 5, 1, 5);
        beside.setNoAi(true);
        check(cast(helper, player, staff(SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(cast(helper, player, staff(SpellType.FREEZE_BREATH), SpellType.FREEZE_BREATH), "freeze breath failed");
        check(cast(helper, player, staff(SpellType.DRAGON_BREATH), SpellType.DRAGON_BREATH), "dragon breath failed");
        check(beside.isOnFire() && beside.isFullyFrozen() && beside.getHealth() < beside.getMaxHealth(), "a breath missed the zombie on this side of the wall");
        check(!behind.isOnFire(), "flame breath went through a wall");
        check(!behind.isFullyFrozen(), "freeze breath went through a wall");
        check(behind.getHealth() == behind.getMaxHealth(), "dragon breath went through a wall");

        beside.discard();
        FriendlyMobs.makeFriendly(behind);
        check(!cast(helper, player, staff(SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray went through a wall");

        for (int x = 0; x < 8; x++) { // what sticks out above a low wall is still within reach
            for (int y = 2; y <= 4; y++) {
                helper.setBlock(x, y, 6, Blocks.AIR);
            }
        }
        check(cast(helper, player, staff(SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray stopped at a wall it goes over");
        discard(player);
        helper.succeed();
    }

    /** Gluttony used to eat the bowl with the stew. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void gluttonyLeavesBowlsAndBottles(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gluttony = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        StaffModifier.set(gluttony, StaffModifier.GLUTTONY);
        player.setItemInHand(InteractionHand.MAIN_HAND, gluttony);

        for (Item stew : List.of(Items.MUSHROOM_STEW, Items.RABBIT_STEW, Items.BEETROOT_SOUP, Items.SUSPICIOUS_STEW)) {
            ChargeManager.setCharge(player, 0);
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(stew));
            ModifierLogic.onLeftClick(player);
            check(ChargeManager.getCharge(player) > 0, "Gluttony did not eat " + stew);
            check(player.getOffhandItem().is(Items.BOWL) && player.getOffhandItem().getCount() == 1, stew + " left " + player.getOffhandItem() + " instead of a bowl");
        }

        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player) - 60);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.HONEY_BOTTLE, 5));
        player.setShiftKeyDown(true);
        ModifierLogic.onLeftClick(player);
        check(player.getOffhandItem().is(Items.HONEY_BOTTLE) && player.getOffhandItem().getCount() == 3, "Gluttony should drink 2 bottles of honey to fill up");
        check(player.getInventory().countItem(Items.GLASS_BOTTLE) == 2, "2 bottles of honey left " + player.getInventory().countItem(Items.GLASS_BOTTLE) + " glass bottles");

        for (int slot = 0; slot < 36; slot++) { // no room for the bottle
            if (player.getInventory().getItem(slot).isEmpty() || player.getInventory().getItem(slot).is(Items.GLASS_BOTTLE)) {
                player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
            }
        }
        player.setShiftKeyDown(false);
        ChargeManager.setCharge(player, 0);
        ModifierLogic.onLeftClick(player);
        check(dropped(helper, player, Items.GLASS_BOTTLE) == 1, "with a full inventory, the bottle should drop");

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BREAD, 1));
        ChargeManager.setCharge(player, 0);
        ModifierLogic.onLeftClick(player);
        check(player.getOffhandItem().isEmpty(), "bread leaves nothing behind");

        player.setGameMode(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.MUSHROOM_STEW));
        ChargeManager.setCharge(player, 0);
        ModifierLogic.onLeftClick(player);
        check(player.getOffhandItem().is(Items.MUSHROOM_STEW), "creative mode keeps the food");
        discard(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ helpers

    private static void plant(GameTestHelper helper, int x, int z, BlockState crop) {
        helper.setBlock(x, 0, z, Blocks.FARMLAND);
        helper.setBlock(x, 1, z, crop);
    }

    private static int dropped(GameTestHelper helper, ServerPlayer player, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, around(player, 8), e -> e.getItem().is(item))
                .stream().mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static int countIce(GameTestHelper helper) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(helper.absolutePos(new BlockPos(0, 0, 0)), helper.absolutePos(new BlockPos(7, 7, 7)))) {
            if (helper.getLevel().getBlockState(pos).is(ModBlocks.CONJURED_ICE.get())) {
                count++;
            }
        }
        return count;
    }

    private static ItemStack scroll(GameTestHelper helper, SpellType type) {
        ItemStack scroll = new ItemStack(ModItems.SCROLL.get());
        scroll.enchant(ModEnchantments.get(type), type.getMaxLevel());
        return scroll;
    }

    private static void setCastFromScrolls(boolean enabled) {
        Balm.getConfig().updateLocalConfig(StaffConfig.class, config -> config.staff.castFromScrolls = enabled);
        ModConfig.invalidate();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 0, z, Blocks.GRASS_BLOCK);
            }
        }
    }

    /** In survival mode: in creative mode, which mock players start in, spells are free. */
    private static ServerPlayer player(GameTestHelper helper, float pitch) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 4.5));
        player.moveTo(pos.x, pos.y, pos.z, 0.0F, pitch);
        player.setYHeadRot(0.0F);
        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player));
        return player;
    }

    private static void discard(ServerPlayer player) {
        player.getServer().getPlayerList().remove(player);
    }

    private static ItemStack staff(SpellType type) {
        ItemStack staff = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.get());
        staff.enchant(ModEnchantments.get(type), type.getMaxLevel());
        return staff;
    }

    private static boolean cast(GameTestHelper helper, ServerPlayer player, ItemStack staff, SpellType type) {
        return type.getSpell().cast(new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, type.getMaxLevel()));
    }

    /** Two-block-high walls to the north and west of block (4, 1, 4). */
    private static void cornerWalls(GameTestHelper helper) {
        for (int y = 1; y <= 2; y++) {
            helper.setBlock(3, y, 3, Blocks.STONE);
            helper.setBlock(4, y, 3, Blocks.STONE);
            helper.setBlock(3, y, 4, Blocks.STONE);
        }
    }

    /** Balm only lists plain items, so the scrolls with a spell on them are added separately. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void creativeTabListsEverySpell(GameTestHelper helper) {
        CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.get(ModItems.CREATIVE_TAB);
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess()));
        for (SpellType type : SpellType.values()) {
            ItemStack scroll = ScrollItem.of(type);
            helper.assertTrue(tab.getDisplayItems().stream().filter(stack -> ItemStack.matches(stack, scroll)).count() == 1, type + " should be in the tab once");
            helper.assertTrue(tab.getSearchTabDisplayItems().stream().anyMatch(stack -> ItemStack.matches(stack, scroll)), type + " should be found by searching");
        }
        helper.succeed();
    }

    /** A caster three blocks east of (4, 1, 4), looking west and down at the floor under it. */
    private static ServerPlayer teleportCaster(GameTestHelper helper, ItemStack staff) {
        ServerPlayer player = player(helper, 0.0F);
        Vec3 pos = helper.absoluteVec(new Vec3(7.5, 1.0, 4.5));
        float pitch = (float) Math.toDegrees(Math.atan2(player.getEyeHeight(), 3.0));
        player.moveTo(pos.x, pos.y, pos.z, 90.0F, pitch);
        player.setYHeadRot(90.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        return player;
    }

    private static AABB around(LivingEntity entity, double radius) {
        return entity.getBoundingBox().inflate(radius);
    }

    private static boolean anyBlock(GameTestHelper helper, net.minecraft.world.level.block.Block block) {
        for (int x = -2; x < 10; x++) {
            for (int y = 0; y < 8; y++) {
                for (int z = -2; z < 10; z++) {
                    if (helper.getLevel().getBlockState(helper.absolutePos(new BlockPos(x, y, z))).is(block)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
