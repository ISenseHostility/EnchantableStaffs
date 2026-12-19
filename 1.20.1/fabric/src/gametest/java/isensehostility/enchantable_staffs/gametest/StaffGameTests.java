package isensehostility.enchantable_staffs.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.registry.ModPotions;
import isensehostility.enchantable_staffs.spell.MagicalStrengtheningEnchantment;
import isensehostility.enchantable_staffs.spell.SpectralWings;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.api.Balm;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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
            case FLAME_BREATH, FREEZE_BREATH, DRAGON_BREATH, HEALING_RAY -> player.setXRot(10.0F);
            case SPECTRAL_WINGS -> player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            case WARP -> player.setShiftKeyDown(true); // sets the warp point; warpRoundTrip covers the rest
            default -> {
            }
        }

        ItemStack staff = staff(type);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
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
        player.setShiftKeyDown(true);
        check(cast(helper, player, staff, SpellType.WARP), "setting a warp point failed");
        player.setShiftKeyDown(false);
        player.teleportTo(home.x + 2, home.y, home.z + 2);
        check(cast(helper, player, staff, SpellType.WARP), "warping back failed");
        check(player.position().distanceTo(home) < 0.01, "player is not at the warp point");
        discard(player);
        helper.succeed();
    }

    /** Issue #13: walls to the north and west of the target block used to cost charge without teleporting. */
    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void teleportNextToNorthAndWestWalls(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        ServerPlayer player = teleportCaster(helper, staff(SpellType.TELEPORT));
        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, SpellType.TELEPORT);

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

        int cost = ChargeManager.getSpellCost(player, SpellType.HEAL);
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
        int cost = ChargeManager.getSpellCost(player, SpellType.DRAGON_BREATH);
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
        helper.succeed();
    }

    /** Casts a projectile spell straight down and makes it hit the floor under the caster right away. */
    private static void castAndLand(GameTestHelper helper, ServerPlayer player, SpellType type, Class<? extends Projectile> projectileClass) {
        check(cast(helper, player, staff(type), type), type.getId() + " failed");
        List<? extends Projectile> projectiles = helper.getLevel().getEntitiesOfClass(projectileClass, around(player, 8), Entity::isAlive);
        check(projectiles.size() == 1, "expected one " + type.getId() + " projectile, found " + projectiles.size());
        Projectile projectile = projectiles.get(0);
        BlockPos floor = helper.absolutePos(new BlockPos(4, 0, 4));
        try {
            Method onHit = Projectile.class.getDeclaredMethod("onHit", HitResult.class);
            onHit.setAccessible(true);
            onHit.invoke(projectile, new BlockHitResult(Vec3.atCenterOf(floor).add(0.0, 0.5, 0.0), Direction.UP, floor, false));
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

    // ------------------------------------------------------------------ obtaining spells

    @GameTest(template = EMPTY_STRUCTURE, batch = BATCH)
    public void enchantingTableOffersOnlySpells(GameTestHelper helper) {
        for (int power = 5; power <= 30; power += 5) {
            List<EnchantmentInstance> staffResults = EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(ModItems.IRON_STAFF.get()), false);
            check(!staffResults.isEmpty(), "no enchantments at power " + power);
            for (EnchantmentInstance instance : staffResults) {
                check(instance.enchantment instanceof SpellEnchantment || instance.enchantment == Enchantments.UNBREAKING
                        || instance.enchantment == Enchantments.MENDING, "unexpected staff enchantment " + instance.enchantment.getDescriptionId());
            }
            for (EnchantmentInstance instance : EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(Items.DIAMOND_SWORD), false)) {
                check(!(instance.enchantment instanceof SpellEnchantment), "spell offered for a sword");
                check(instance.enchantment != ModEnchantments.MAGICAL_STRENGTHENING_WEAPON.get(), "strengthening offered for a sword");
            }
        }
        boolean bookHasSpell = EnchantmentHelper.getAvailableEnchantmentResults(30, new ItemStack(Items.BOOK), false).stream()
                .anyMatch(i -> i.enchantment instanceof SpellEnchantment);
        check(bookHasSpell, "books should be able to receive spells");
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

    // ------------------------------------------------------------------ helpers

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

    private static ServerPlayer player(GameTestHelper helper, float pitch) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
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
