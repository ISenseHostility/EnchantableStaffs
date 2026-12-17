package isensehostility.enchantable_staffs.gametest;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.compat.Compat;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.item.ScrollApplication;
import isensehostility.enchantable_staffs.registry.ModBrewing;
import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.registry.ModPotions;
import isensehostility.enchantable_staffs.spell.MagicalStrengthening;
import isensehostility.enchantable_staffs.spell.SpectralWings;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.Balm;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Server-side tests: every spell is cast by a mock player, plus the anvil,
 * enchanting table, smithing, brewing and charge rules. Not shipped in the mod jar.
 */
public class StaffGameTests {
    /** Runs in its own batch: it switches every spell off in the config for a moment. */
    private static final String CONFIG_ENVIRONMENT = "enchantable_staffs:config";

    // ------------------------------------------------------------------ spells
    // One test per spell; castEverySpellIsCovered fails when a new spell has no test here.

    @GameTest(maxTicks = 100)
    public void castTeleport(GameTestHelper helper) {
        castSpell(helper, SpellType.TELEPORT);
    }

    @GameTest(maxTicks = 100)
    public void castCreateWater(GameTestHelper helper) {
        castSpell(helper, SpellType.CREATE_WATER);
    }

    @GameTest(maxTicks = 100)
    public void castCreateLava(GameTestHelper helper) {
        castSpell(helper, SpellType.CREATE_LAVA);
    }

    @GameTest(maxTicks = 100)
    public void castLightningBolt(GameTestHelper helper) {
        castSpell(helper, SpellType.LIGHTNING_BOLT);
    }

    @GameTest(maxTicks = 100)
    public void castFireball(GameTestHelper helper) {
        castSpell(helper, SpellType.FIREBALL);
    }

    @GameTest(maxTicks = 100)
    public void castDraconicFireball(GameTestHelper helper) {
        castSpell(helper, SpellType.DRACONIC_FIREBALL);
    }

    @GameTest(maxTicks = 100)
    public void castFlameBreath(GameTestHelper helper) {
        castSpell(helper, SpellType.FLAME_BREATH);
    }

    @GameTest(maxTicks = 100)
    public void castFreezeBreath(GameTestHelper helper) {
        castSpell(helper, SpellType.FREEZE_BREATH);
    }

    @GameTest(maxTicks = 100)
    public void castDragonBreath(GameTestHelper helper) {
        castSpell(helper, SpellType.DRAGON_BREATH);
    }

    @GameTest(maxTicks = 100)
    public void castAreaHeal(GameTestHelper helper) {
        castSpell(helper, SpellType.AREA_HEAL);
    }

    @GameTest(maxTicks = 100)
    public void castCleansing(GameTestHelper helper) {
        castSpell(helper, SpellType.CLEANSING);
    }

    @GameTest(maxTicks = 100)
    public void castExplosion(GameTestHelper helper) {
        castSpell(helper, SpellType.EXPLOSION);
    }

    @GameTest(maxTicks = 100)
    public void castCureIllness(GameTestHelper helper) {
        castSpell(helper, SpellType.CURE_ILLNESS);
    }

    @GameTest(maxTicks = 100)
    public void castCritical(GameTestHelper helper) {
        castSpell(helper, SpellType.CRITICAL);
    }

    @GameTest(maxTicks = 100)
    public void castWeatherAlteration(GameTestHelper helper) {
        castSpell(helper, SpellType.WEATHER_ALTERATION);
    }

    @GameTest(maxTicks = 100)
    public void castLightningCircle(GameTestHelper helper) {
        castSpell(helper, SpellType.LIGHTNING_CIRCLE);
    }

    @GameTest(maxTicks = 100)
    public void castRingOfFire(GameTestHelper helper) {
        castSpell(helper, SpellType.RING_OF_FIRE);
    }

    @GameTest(maxTicks = 100)
    public void castHeal(GameTestHelper helper) {
        castSpell(helper, SpellType.HEAL);
    }

    @GameTest(maxTicks = 100)
    public void castGreaterHeal(GameTestHelper helper) {
        castSpell(helper, SpellType.GREATER_HEAL);
    }

    @GameTest(maxTicks = 100)
    public void castGlow(GameTestHelper helper) {
        castSpell(helper, SpellType.GLOW);
    }

    @GameTest(maxTicks = 100)
    public void castTurnUndead(GameTestHelper helper) {
        castSpell(helper, SpellType.TURN_UNDEAD);
    }

    @GameTest(maxTicks = 100)
    public void castGills(GameTestHelper helper) {
        castSpell(helper, SpellType.GILLS);
    }

    @GameTest(maxTicks = 100)
    public void castWarp(GameTestHelper helper) {
        castSpell(helper, SpellType.WARP);
    }

    @GameTest(maxTicks = 100)
    public void castSummonSkeletonHorse(GameTestHelper helper) {
        castSpell(helper, SpellType.SUMMON_SKELETON_HORSE);
    }

    @GameTest(maxTicks = 100)
    public void castNecromancy(GameTestHelper helper) {
        castSpell(helper, SpellType.NECROMANCY);
    }

    @GameTest(maxTicks = 100)
    public void castMagicalStrengthening(GameTestHelper helper) {
        castSpell(helper, SpellType.MAGICAL_STRENGTHENING);
    }

    @GameTest(maxTicks = 100)
    public void castSpectralWings(GameTestHelper helper) {
        castSpell(helper, SpellType.SPECTRAL_WINGS);
    }

    @GameTest(maxTicks = 100)
    public void castElementalEfficiency(GameTestHelper helper) {
        castSpell(helper, SpellType.ELEMENTAL_EFFICIENCY);
    }

    @GameTest(maxTicks = 100)
    public void castWitherSkull(GameTestHelper helper) {
        castSpell(helper, SpellType.WITHER_SKULL);
    }

    @GameTest(maxTicks = 100)
    public void castHealingRay(GameTestHelper helper) {
        castSpell(helper, SpellType.HEALING_RAY);
    }

    @GameTest(maxTicks = 100)
    public void castGardenGrowth(GameTestHelper helper) {
        castSpell(helper, SpellType.GARDEN_GROWTH);
    }

    @GameTest(maxTicks = 100)
    public void castBite(GameTestHelper helper) {
        castSpell(helper, SpellType.BITE);
    }

    @GameTest(maxTicks = 100)
    public void castRingOfFangs(GameTestHelper helper) {
        castSpell(helper, SpellType.RING_OF_FANGS);
    }

    @GameTest(maxTicks = 100)
    public void castSummonVex(GameTestHelper helper) {
        castSpell(helper, SpellType.SUMMON_VEX);
    }

    @GameTest(maxTicks = 100)
    public void castEvokerFangs(GameTestHelper helper) {
        castSpell(helper, SpellType.EVOKER_FANGS);
    }

    @GameTest(maxTicks = 100)
    public void castConversion(GameTestHelper helper) {
        castSpell(helper, SpellType.CONVERSION);
    }

    @GameTest
    public void castEverySpellIsCovered(GameTestHelper helper) {
        java.util.Set<String> tested = new java.util.HashSet<>();
        for (java.lang.reflect.Method method : StaffGameTests.class.getMethods()) {
            if (method.getName().startsWith("cast") && method.isAnnotationPresent(GameTest.class)) {
                tested.add(method.getName().substring(4).toLowerCase(java.util.Locale.ROOT));
            }
        }
        for (SpellType type : SpellType.values()) {
            check(tested.contains(type.name().replace("_", "").toLowerCase(java.util.Locale.ROOT)), "no game test casts " + type.name());
        }
        helper.succeed();
    }

    private static void castSpell(GameTestHelper helper, SpellType type) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        zombie.setHealth(10.0F);
        player.setHealth(10.0F);

        switch (type) {
            case CURE_ILLNESS -> player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            case CLEANSING -> {
                ItemStack cursed = new ItemStack(Items.IRON_SWORD);
                cursed.enchant(ench(helper, Enchantments.VANISHING_CURSE), 1);
                cursed.enchant(ench(helper, Enchantments.SHARPNESS), 2);
                player.setItemInHand(InteractionHand.OFF_HAND, cursed);
            }
            case MAGICAL_STRENGTHENING -> player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND_SWORD));
            case FLAME_BREATH, FREEZE_BREATH, DRAGON_BREATH, HEALING_RAY -> player.setXRot(10.0F);
            case SPECTRAL_WINGS -> player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            case WARP -> player.setShiftKeyDown(true); // sets the warp point; warpRoundTrip covers the rest
            default -> {
            }
        }

        ItemStack staff = staff(helper, type);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        boolean success = type.getSpell().cast(new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, type.getMaxLevel()));
        check(success, type.getId() + " should succeed in the test setup");

        switch (type) {
            case HEAL, GREATER_HEAL, AREA_HEAL -> check(player.getHealth() > 10.0F, "player was not healed");
            case HEALING_RAY -> check(zombie.getHealth() > 10.0F, "healing ray did not heal the target");
            case CURE_ILLNESS -> check(!player.hasEffect(MobEffects.POISON), "poison was not cured");
            case CLEANSING -> {
                ItemStack offhand = player.getOffhandItem();
                check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.VANISHING_CURSE), offhand) == 0, "curse not removed");
                check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.SHARPNESS), offhand) == 2, "other enchantments must stay");
            }
            case MAGICAL_STRENGTHENING -> {
                check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, ModEnchantments.MAGICAL_STRENGTHENING_WEAPON),
                        player.getOffhandItem()) > 0, "off-hand weapon was not strengthened");
                check(player.getOffhandItem().has(ModComponents.strengthenedUntil()), "strengthening has no timer");
            }
            case SPECTRAL_WINGS -> check(SpectralWings.isWings(player.getItemBySlot(EquipmentSlot.CHEST)), "wings not equipped");
            case GILLS -> check(player.hasEffect(ModEffects.GILLS), "gills effect missing");
            case CRITICAL -> check(player.hasEffect(ModEffects.CRITICAL), "critical effect missing");
            case ELEMENTAL_EFFICIENCY -> check(ChargeManager.getEfficientElement(player) != null, "no efficient element chosen");
            case CONVERSION -> check(FriendlyMobs.isFriendly(zombie), "zombie was not converted");
            case NECROMANCY, SUMMON_VEX -> check(!helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8),
                    FriendlyMobs::isFriendly).isEmpty(), "no friendly summon found");
            case SUMMON_SKELETON_HORSE -> check(!helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8),
                    m -> m.getType() == Compat.SKELETON_HORSE).isEmpty(), "no skeleton horse found");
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

    @GameTest
    public void warpRoundTrip(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.WARP);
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
    @GameTest
    public void teleportNextToNorthAndWestWalls(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        ServerPlayer player = teleportCaster(helper, staff(helper, SpellType.TELEPORT));
        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, SpellType.TELEPORT);

        InteractionResult result = player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(result.consumesAction(), "teleport next to walls should succeed, got " + result);
        Vec3 expected = helper.absoluteVec(new Vec3(4.5, 1.0, 4.5));
        check(player.position().distanceTo(expected) < 0.01, "player should stand in the middle of the target block: expected " + expected + ", got " + player.position());
        check(helper.getLevel().noCollision(player), "player was put inside a wall");
        check(ChargeManager.getCharge(player) == before - cost, "teleport should cost its charge once");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void teleportWithNoRoomKeepsCharge(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        helper.setBlock(4, 2, 4, Blocks.STONE); // one block of headroom: nowhere to stand
        ServerPlayer player = teleportCaster(helper, staff(helper, SpellType.TELEPORT));
        Vec3 start = player.position();
        int before = ChargeManager.getCharge(player);

        InteractionResult result = player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(result instanceof InteractionResult.Fail, "teleport with no room should fail, got " + result);
        check(player.position().distanceTo(start) < 0.01, "player should not move");
        check(ChargeManager.getCharge(player) == before, "a failed teleport must not cost charge");
        discard(player);
        helper.succeed();
    }

    // ------------------------------------------------------------------ casting rules

    @GameTest
    public void useConsumesChargeAndAppliesCooldown(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.HEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setHealth(10.0F);

        int cost = ChargeManager.getSpellCost(player, SpellType.HEAL);
        ChargeManager.setCharge(player, cost - 1);
        InteractionResult denied = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(denied instanceof InteractionResult.Fail, "cast without enough charge must fail, got " + denied);
        check(player.getHealth() == 10.0F, "spell must not run without enough charge");

        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player));
        int before = ChargeManager.getCharge(player);
        InteractionResult result = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(result.consumesAction(), "cast should consume, got " + result);
        check(ChargeManager.getCharge(player) == before - cost, "charge not deducted");
        check(player.getCooldowns().isOnCooldown(new ItemStack(ModItems.GOLD_STAFF.asItem())), "cooldown must apply to every staff");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void chargeRegenAndEscalationBreakdown(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 20, "expected 20 charge after 20 ticks, got " + ChargeManager.getCharge(player));

        int base = ChargeManager.getMaxCharge(player);
        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_ESCALATION, 200, 0));
        ChargeManager.tick(player);
        check(ChargeManager.getMaxCharge(player) == base * 2, "escalation should double the maximum");
        ChargeManager.setCharge(player, base * 2);

        player.removeAllEffects(); // e.g. milk
        ChargeManager.tick(player);
        check(player.hasEffect(ModEffects.CHARGE_BREAKDOWN), "clearing escalation must start breakdown");
        int max = ChargeManager.getMaxCharge(player);
        check(max < base, "breakdown should lower the maximum");
        check(ChargeManager.getCharge(player) <= max, "charge must be clamped to the new maximum");

        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_INSERTION, 1, 0));
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void spectralWingsReturnChestplate(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
        chest.enchant(ench(helper, Enchantments.PROTECTION), 3);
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

        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        check(SpectralWings.activate(player), "wings without a chestplate failed");
        for (int i = 0; i < SpectralWings.DURATION + 1; i++) {
            SpectralWings.tick(player);
        }
        check(player.getItemBySlot(EquipmentSlot.CHEST).isEmpty(), "wings must vanish when they run out");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void magicalStrengtheningExpires(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Holder<Enchantment> strengthening = ench(helper, ModEnchantments.MAGICAL_STRENGTHENING_WEAPON);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ench(helper, Enchantments.SHARPNESS), 1);
        MagicalStrengthening.apply(sword, strengthening, 2, level.getGameTime());
        MagicalStrengthening.tickExpiry(sword, level);
        check(EnchantmentHelper.getItemEnchantmentLevel(strengthening, sword) == 2, "enchantment expired too early");
        sword.set(ModComponents.strengthenedUntil(), level.getGameTime() - 1);
        MagicalStrengthening.tickExpiry(sword, level);
        check(EnchantmentHelper.getItemEnchantmentLevel(strengthening, sword) == 0, "enchantment did not expire");
        check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.SHARPNESS), sword) == 1, "other enchantments must stay");
        check(!sword.has(ModComponents.strengthenedUntil()), "expiry timer left behind");

        ItemStack legacy = new ItemStack(Items.IRON_SWORD);
        legacy.enchant(strengthening, 1);
        MagicalStrengthening.tickExpiry(legacy, level);
        check(EnchantmentHelper.getItemEnchantmentLevel(strengthening, legacy) == 0,
                "strengthening without an expiry (e.g. from old worlds) must be removed");
        helper.succeed();
    }

    @GameTest(maxTicks = 200)
    public void draconicFireballLeavesBreath(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 89.0F);
        ItemStack staff = staff(helper, SpellType.DRACONIC_FIREBALL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(cast(helper, player, staff, SpellType.DRACONIC_FIREBALL), "draconic fireball failed");
        helper.succeedWhen(() -> {
            List<DragonFireball> fireballs = helper.getLevel().getEntitiesOfClass(DragonFireball.class, around(player, 16));
            check(fireballs.isEmpty(), "fireball still flying");
            check(!helper.getLevel().getEntitiesOfClass(AreaEffectCloud.class, around(player, 16)).isEmpty(), "no dragon's breath cloud");
            discard(player);
        });
    }

    // ------------------------------------------------------------------ obtaining spells

    @GameTest
    public void enchantingTableOffersOnlySpells(GameTestHelper helper) {
        check(new ItemStack(ModItems.IRON_STAFF.asItem()).isEnchantable(), "staffs must be enchantable");
        for (int power = 5; power <= 30; power += 5) {
            List<EnchantmentInstance> staffResults = tableResults(helper, power, new ItemStack(ModItems.IRON_STAFF.asItem()));
            check(!staffResults.isEmpty(), "no enchantments at power " + power);
            for (EnchantmentInstance instance : staffResults) {
                check(SpellType.of(instance.enchantment()) != null || instance.enchantment().is(Enchantments.UNBREAKING),
                        "unexpected staff enchantment " + instance.enchantment().getRegisteredName());
            }
            for (EnchantmentInstance instance : tableResults(helper, power, new ItemStack(Items.DIAMOND_SWORD))) {
                check(SpellType.of(instance.enchantment()) == null, "spell offered for a sword");
                check(!instance.enchantment().is(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON), "strengthening offered for a sword");
            }
        }
        boolean bookHasSpell = tableResults(helper, 30, new ItemStack(Items.BOOK)).stream()
                .anyMatch(i -> SpellType.of(i.enchantment()) != null);
        check(bookHasSpell, "books should be able to receive spells");

        Holder<Enchantment> heal = ench(helper, SpellType.HEAL.getKey());
        check(heal.value().canEnchant(new ItemStack(ModItems.SCROLL.asItem())), "scrolls must accept spells");
        check(!heal.value().canEnchant(new ItemStack(Items.DIAMOND_SWORD)), "swords must not accept spells");
        check(!Enchantment.areCompatible(heal, ench(helper, SpellType.FIREBALL.getKey())), "spells must be exclusive");
        check(Enchantment.areCompatible(heal, ench(helper, Enchantments.UNBREAKING)), "spells must stack with Unbreaking");
        check(ench(helper, Enchantments.MENDING).value().canEnchant(new ItemStack(ModItems.IRON_STAFF.asItem())), "staffs must accept Mending");
        helper.succeed();
    }

    @GameTest
    public void anvilAppliesScroll(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        AnvilMenu menu = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));

        Holder<Enchantment> fireball = ench(helper, SpellType.FIREBALL.getKey());
        ItemStack scrolls = new ItemStack(ModItems.SCROLL.asItem(), 3);
        scrolls.enchant(fireball, 2);
        menu.getSlot(0).set(new ItemStack(ModItems.IRON_STAFF.asItem()));
        menu.getSlot(1).set(scrolls);
        menu.createResult();
        ItemStack result = menu.getSlot(2).getItem();
        check(EnchantmentHelper.getItemEnchantmentLevel(fireball, result) == 2, "scroll spell not applied");
        check(menu.getCost() == ScrollApplication.XP_COST, "wrong anvil cost " + menu.getCost());

        menu.getSlot(2).onTake(player, result);
        check(menu.getSlot(1).getItem().getCount() == 2, "anvil must consume exactly one scroll, left " + menu.getSlot(1).getItem().getCount());

        ItemStack enchantedStaff = staff(helper, SpellType.HEAL);
        menu.getSlot(0).set(enchantedStaff);
        menu.getSlot(1).set(scrolls.copyWithCount(1));
        menu.createResult();
        check(menu.getSlot(2).getItem().isEmpty(), "a staff can only hold one spell");

        ItemStack unbreaking = new ItemStack(ModItems.IRON_STAFF.asItem());
        unbreaking.enchant(ench(helper, Enchantments.UNBREAKING), 3);
        menu.getSlot(0).set(unbreaking);
        menu.createResult();
        check(!menu.getSlot(2).getItem().isEmpty(), "a staff with Unbreaking should still accept a spell");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void smithingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        SmithingRecipeInput upgrade = new SmithingRecipeInput(ItemStack.EMPTY, new ItemStack(ModItems.IRON_STAFF.asItem()), new ItemStack(Items.GOLD_BLOCK));
        Optional<RecipeHolder<SmithingRecipe>> gold = level.recipeAccess().getRecipeFor(RecipeType.SMITHING, upgrade, level);
        check(gold.isPresent() && gold.get().value().assemble(upgrade).is(ModItems.GOLD_STAFF.asItem()),
                "gold staff upgrade missing");

        ItemStack staff = staff(helper, SpellType.FIREBALL);
        staff.set(DataComponents.CUSTOM_NAME, Component.literal("Sparky"));
        SmithingRecipeInput modify = new SmithingRecipeInput(ItemStack.EMPTY, staff, new ItemStack(Items.BLUE_ICE));
        Optional<RecipeHolder<SmithingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.SMITHING, modify, level);
        check(recipe.isPresent(), "modifier recipe missing");
        ItemStack modified = recipe.get().value().assemble(modify);
        check(StaffModifier.get(modified) == StaffModifier.COLD_AFFINITY, "modifier not applied");
        check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, SpellType.FIREBALL.getKey()), modified) > 0, "spell lost while modifying");
        check(modified.has(DataComponents.CUSTOM_NAME), "custom name lost while modifying");

        SmithingRecipeInput same = new SmithingRecipeInput(ItemStack.EMPTY, modified, new ItemStack(Items.BLUE_ICE));
        check(level.recipeAccess().getRecipeFor(RecipeType.SMITHING, same, level).isEmpty(), "re-applying the same modifier should not match");
        helper.succeed();
    }

    @GameTest
    public void brewingRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        ItemStack escalation = ModBrewing.brew(level, awkward, new ItemStack(Items.LAPIS_LAZULI));
        check(isPotion(escalation, ModPotions.CHARGE_ESCALATION), "escalation not brewable");
        ItemStack longEscalation = ModBrewing.brew(level, escalation, new ItemStack(Items.REDSTONE));
        ItemStack longBreakdown = ModBrewing.brew(level, longEscalation, new ItemStack(Items.FERMENTED_SPIDER_EYE));
        check(isPotion(longBreakdown, ModPotions.CHARGE_BREAKDOWN_LONG), "long escalation should corrupt into long breakdown");
        ItemStack insertion = ModBrewing.brew(level, awkward, new ItemStack(Items.ICE));
        ItemStack sickness = ModBrewing.brew(level, insertion, new ItemStack(Items.FERMENTED_SPIDER_EYE));
        ItemStack longSickness = ModBrewing.brew(level, sickness, new ItemStack(Items.REDSTONE));
        check(isPotion(longSickness, ModPotions.CHARGE_SICKNESS_LONG), "long sickness should use redstone");

        // Splash and lingering forms brew like the drinkable ones, and the containers convert.
        ItemStack splash = ModBrewing.brew(level, escalation, new ItemStack(Items.GUNPOWDER));
        check(splash.is(Items.SPLASH_POTION) && isPotion(splash, ModPotions.CHARGE_ESCALATION), "gunpowder should make a splash charge potion");
        ItemStack splashBreakdown = ModBrewing.brew(level, splash, new ItemStack(Items.FERMENTED_SPIDER_EYE));
        check(splashBreakdown.is(Items.SPLASH_POTION) && isPotion(splashBreakdown, ModPotions.CHARGE_BREAKDOWN), "splash potions should brew too");
        ItemStack lingering = ModBrewing.brew(level, splashBreakdown, new ItemStack(Items.DRAGON_BREATH));
        check(lingering.is(Items.LINGERING_POTION) && isPotion(lingering, ModPotions.CHARGE_BREAKDOWN), "dragon's breath should make a lingering charge potion");
        helper.succeed();
    }

    /** Runs alone (own environment): switches the chargePotions config option off for a moment. */
    @GameTest(environment = CONFIG_ENVIRONMENT)
    public void chargePotionsSwitch(GameTestHelper helper) {
        if (!ModBrewing.DATA_DRIVEN) {
            // Before 26.3 the brewing table is built at startup, so the option applies on the next start.
            helper.succeed();
            return;
        }
        ServerLevel level = helper.getLevel();
        ItemStack awkward = PotionContents.createItemStack(Items.POTION, Potions.AWKWARD);
        setChargePotions(false);
        try {
            ItemStack brewed = ModBrewing.brew(level, awkward, new ItemStack(Items.LAPIS_LAZULI));
            check(!isPotion(brewed, ModPotions.CHARGE_ESCALATION), "charge potions should not brew with chargePotions off");
            ItemStack vanilla = ModBrewing.brew(level, awkward, new ItemStack(Items.SUGAR));
            check(isPotion(vanilla, Potions.SWIFTNESS), "vanilla brewing should still work with chargePotions off");
        } finally {
            setChargePotions(true);
        }
        check(isPotion(ModBrewing.brew(level, awkward, new ItemStack(Items.LAPIS_LAZULI)), ModPotions.CHARGE_ESCALATION),
                "charge potions should brew again with chargePotions on");
        helper.succeed();
    }

    private static void setChargePotions(boolean enabled) {
        Balm.config().updateLocalConfig(StaffConfig.class, config -> config.chargePotions = enabled);
        ModConfig.invalidate();
    }

    /** Runs alone (own environment, so its own batch): it switches every spell off in the config for a moment. */
    @GameTest(environment = CONFIG_ENVIRONMENT)
    public void disabledSpellsAreNotHandedOut(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setAllSpellsEnabled(false);
        try {
            List<Holder<Enchantment>> spells = new ArrayList<>();
            for (SpellType type : SpellType.values()) {
                spells.add(ench(helper, type.getKey()));
            }
            Holder<Enchantment> sharpness = ench(helper, Enchantments.SHARPNESS);
            List<Holder<Enchantment>> options = new ArrayList<>(spells);
            options.add(sharpness);

            // enchant_randomly loot (chest books etc.)
            LootItemFunction randomly = EnchantRandomlyFunction.randomEnchantment().withOneOf(HolderSet.direct(options)).build();
            LootContext context = new LootContext.Builder(new LootParams.Builder(level).create(LootContextParamSets.EMPTY)).create(Optional.empty());
            for (int i = 0; i < 100; i++) {
                ItemStack book = randomly.apply(new ItemStack(Items.BOOK), context);
                check(!SpellEnchantments.hasDisabledSpell(book), "enchant_randomly handed out a disabled spell: " + book.getComponents());
                check(EnchantmentHelper.getEnchantmentsForCrafting(book).getLevel(sharpness) > 0, "enchant_randomly should fall back to the allowed option");
            }

            // enchanting table / enchant_with_levels
            for (int power = 5; power <= 30; power += 5) {
                check(tableResults(helper, power, new ItemStack(ModItems.IRON_STAFF.asItem())).stream()
                        .noneMatch(i -> SpellType.of(i.enchantment()) != null), "enchanting table offered a disabled spell");
            }
            check(!spells.get(0).value().canEnchant(new ItemStack(ModItems.IRON_STAFF.asItem())), "disabled spell can still go on a staff");

            // librarian trades (data-driven since 26.1, built on enchant_randomly)
            Villager villager = helper.spawn(Compat.VILLAGER, 1, 1, 1);
            VillagerTrade bookTrade = level.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE)
                    .getOrThrow(ResourceKey.create(Registries.VILLAGER_TRADE, Identifier.withDefaultNamespace("librarian/1/emerald_and_book_enchanted_book")))
                    .value();
            LootContext tradeContext = new LootContext.Builder(new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, villager.position())
                    .withParameter(LootContextParams.THIS_ENTITY, villager)
                    .withParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED, Unit.INSTANCE)
                    .create(LootContextParamSets.VILLAGER_TRADE)).create(Optional.empty());
            int books = 0;
            for (int i = 0; i < 200; i++) {
                MerchantOffer offer = bookTrade.getOffer(tradeContext);
                if (offer != null && offer.getResult().is(Items.ENCHANTED_BOOK)) {
                    books++;
                    check(!SpellEnchantments.hasDisabledSpell(offer.getResult()), "librarian offered a disabled spell");
                }
            }
            check(books > 0, "librarian never offered an enchanted book");
        } finally {
            setAllSpellsEnabled(true);
        }
        check(SpellType.GLOW.isEnabled(), "spells were not switched back on");
        helper.succeed();
    }

    // ------------------------------------------------------------------ helpers

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(Component.literal(message), 0);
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
        player.snapTo(pos.x, pos.y, pos.z, 0.0F, pitch);
        player.setYHeadRot(0.0F);
        ChargeManager.setCharge(player, ChargeManager.getMaxCharge(player));
        return player;
    }

    private static void discard(ServerPlayer player) {
        player.level().getServer().getPlayerList().remove(player);
    }

    private static void setAllSpellsEnabled(boolean enabled) {
        Balm.config().updateLocalConfig(StaffConfig.class, config -> {
            for (Field field : StaffConfig.Spells.class.getFields()) {
                if (field.getType() == boolean.class) {
                    try {
                        field.setBoolean(config.enabledSpells, enabled);
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException(e);
                    }
                }
            }
        });
        ModConfig.invalidate();
    }

    private static ItemStack staff(GameTestHelper helper, SpellType type) {
        ItemStack staff = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        staff.enchant(ench(helper, type.getKey()), type.getMaxLevel());
        return staff;
    }

    private static Holder<Enchantment> ench(GameTestHelper helper, ResourceKey<Enchantment> key) {
        return ModEnchantments.holder(helper.getLevel().registryAccess(), key);
    }

    /** What an enchanting table can roll for the item at the given power. */
    private static List<EnchantmentInstance> tableResults(GameTestHelper helper, int power, ItemStack stack) {
        return EnchantmentHelper.getAvailableEnchantmentResults(power, stack, helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.IN_ENCHANTING_TABLE).stream());
    }

    private static boolean isPotion(ItemStack stack, Holder<Potion> potion) {
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(potion);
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
        player.snapTo(pos.x, pos.y, pos.z, 90.0F, pitch);
        player.setYHeadRot(90.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        return player;
    }

    private static AABB around(LivingEntity entity, double radius) {
        return entity.getBoundingBox().inflate(radius);
    }

    private static boolean anyBlock(GameTestHelper helper, Block block) {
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
