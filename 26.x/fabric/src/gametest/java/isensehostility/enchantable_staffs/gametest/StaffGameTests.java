package isensehostility.enchantable_staffs.gametest;

import net.minecraft.world.entity.ExperienceOrb;
import isensehostility.enchantable_staffs.entity.DefendSummonerGoal;
import isensehostility.enchantable_staffs.mixin.MobAccessor;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import isensehostility.enchantable_staffs.block.ConjuredIceBlock;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModTags;
import com.mojang.authlib.GameProfile;
import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.GreedValues;
import isensehostility.enchantable_staffs.compat.CastSpellTrigger;
import isensehostility.enchantable_staffs.entity.FollowSummonerGoal;
import isensehostility.enchantable_staffs.entity.Summons;
import isensehostility.enchantable_staffs.spell.Spells;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.GameType;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.charge.StaffEnchantment;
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
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import isensehostility.enchantable_staffs.spell.SpellTargets;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.Balm;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import isensehostility.enchantable_staffs.spell.Element;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.Map;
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

    @GameTest(maxTicks = 100, skyAccess = true)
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

    @GameTest(maxTicks = 100)
    public void castFrostNova(GameTestHelper helper) {
        castSpell(helper, SpellType.FROST_NOVA);
    }

    @GameTest(maxTicks = 100)
    public void castIceShard(GameTestHelper helper) {
        castSpell(helper, SpellType.ICE_SHARD);
    }

    @GameTest(maxTicks = 100)
    public void castIceWall(GameTestHelper helper) {
        castSpell(helper, SpellType.ICE_WALL);
    }

    @GameTest(maxTicks = 100)
    public void castEntangle(GameTestHelper helper) {
        castSpell(helper, SpellType.ENTANGLE);
    }

    @GameTest(maxTicks = 100)
    public void castBarkskin(GameTestHelper helper) {
        castSpell(helper, SpellType.BARKSKIN);
    }

    @GameTest(maxTicks = 100)
    public void castHarvest(GameTestHelper helper) {
        castSpell(helper, SpellType.HARVEST);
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

        ItemStack staff = staff(helper, type);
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
            case FREEZE_BREATH, FROST_NOVA -> {
                check(zombie.hasEffect(MobEffects.SLOWNESS), "zombie is not slowed");
                check(zombie.isFullyFrozen(), "zombie is not frozen");
            }
            case ICE_SHARD -> check(!helper.getLevel().getEntitiesOfClass(Snowball.class, around(player, 8)).isEmpty(), "no ice shard found");
            case ICE_WALL -> check(countIce(helper) == 15, "expected a wall of 15 blocks, found " + countIce(helper));
            case ENTANGLE -> check(zombie.hasEffect(ModEffects.ENTANGLED), "zombie is not entangled");
            case BARKSKIN -> check(player.getEffect(MobEffects.RESISTANCE).getAmplifier() == type.getMaxLevel() - 1, "wrong resistance level");
            case HARVEST -> check(helper.getBlockState(new BlockPos(2, 1, 2)).getValue(CropBlock.AGE) == 0, "wheat was not planted again");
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
        Spells.setWarpPoint(player, staff);
        check(staff.has(ModComponents.warpPoint()), "setting a warp point failed");
        player.teleportTo(home.x + 2, home.y, home.z + 2);
        check(cast(helper, player, staff, SpellType.WARP), "warping back failed");
        check(player.position().distanceTo(home) < 0.01, "player is not at the warp point");
        discard(player);
        helper.succeed();
    }

    /** Nothing far away is loaded, so there was nothing to bump into: players ended up inside walls. */
    @GameTest(maxTicks = 200)
    public void warpChecksUnloadedPlaces(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        Vec3 home = player.position();
        Vec3 buried = new Vec3(home.x + 5000.0D, helper.getLevel().getMinY() + 1.0D, home.z);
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
    @GameTest(maxTicks = 100)
    public void aimedSpellsHitCreatures(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 5.0F);
        Zombie summon = helper.spawn(Compat.ZOMBIE, 4, 1, 5);
        summon.setNoAi(true);
        FriendlyMobs.makeFriendly(summon);
        Zombie enemy = helper.spawn(Compat.ZOMBIE, 4, 1, 7);
        enemy.setNoAi(true);

        check(cast(helper, player, staff(helper, SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        checkMadeAt(helper, player, LightningBolt.class, enemy);
        check(cast(helper, player, staff(helper, SpellType.BITE), SpellType.BITE), "bite failed");
        checkMadeAt(helper, player, EvokerFangs.class, enemy);

        check(cast(helper, player, staff(helper, SpellType.TURN_UNDEAD), SpellType.TURN_UNDEAD), "turn undead failed");
        check(enemy.getHealth() < enemy.getMaxHealth(), "turn undead did not hurt the zombie aimed at");
        enemy.discard();

        Zombie second = helper.spawn(Compat.ZOMBIE, 4, 1, 7);
        second.setNoAi(true);
        ItemStack staff = staff(helper, SpellType.EXPLOSION);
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

    @GameTest
    public void aimedSpellsStillHitBlocks(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 5.0F);
        Zombie hidden = helper.spawn(Compat.ZOMBIE, 4, 1, 7);
        hidden.setNoAi(true);
        helper.setBlock(4, 1, 6, Blocks.STONE);
        helper.setBlock(4, 2, 6, Blocks.STONE);
        check(cast(helper, player, staff(helper, SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        List<LightningBolt> bolts = helper.getLevel().getEntitiesOfClass(LightningBolt.class, around(player, 8));
        check(bolts.size() == 1, "expected one lightning bolt, found " + bolts.size());
        check(bolts.get(0).blockPosition().equals(helper.absolutePos(new BlockPos(4, 2, 5))), "the bolt should strike in front of the wall");
        bolts.get(0).discard();
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void cleansingFreesWornArmor(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(helper, SpellType.CLEANSING);
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        helmet.enchant(ench(helper, Enchantments.BINDING_CURSE), 1);
        helmet.enchant(ench(helper, Enchantments.UNBREAKING), 2);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ench(helper, Enchantments.VANISHING_CURSE), 1);
        player.setItemSlot(EquipmentSlot.HEAD, helmet);
        player.setItemInHand(InteractionHand.OFF_HAND, sword);
        check(SpectralWings.activate(player), "wings failed");

        check(cast(helper, player, staff, SpellType.CLEANSING), "cleansing the off-hand failed");
        check(level(helper, Enchantments.VANISHING_CURSE, player.getOffhandItem()) == 0, "the off-hand comes first");
        check(level(helper, Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.HEAD)) == 1, "armor must wait while the off-hand is cursed");

        check(cast(helper, player, staff, SpellType.CLEANSING), "cleansing worn armor failed");
        check(level(helper, Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.HEAD)) == 0, "the helmet is still cursed");
        check(level(helper, Enchantments.UNBREAKING, player.getItemBySlot(EquipmentSlot.HEAD)) == 2, "other enchantments must stay");
        check(level(helper, Enchantments.BINDING_CURSE, player.getItemBySlot(EquipmentSlot.CHEST)) == 1, "spectral wings must stay bound");
        check(!cast(helper, player, staff, SpellType.CLEANSING), "with only spectral wings on there is nothing to cleanse");
        discard(player);
        helper.succeed();
    }

    private static int level(GameTestHelper helper, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(ench(helper, enchantment), stack);
    }

    /** Issue #13: walls to the north and west of the target block used to cost charge without teleporting. */
    @GameTest
    public void teleportNextToNorthAndWestWalls(GameTestHelper helper) {
        floor(helper);
        cornerWalls(helper);
        ServerPlayer player = teleportCaster(helper, staff(helper, SpellType.TELEPORT));
        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, player.getMainHandItem(), SpellType.TELEPORT);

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

        int cost = ChargeManager.getSpellCost(player, staff, SpellType.HEAL);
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

    // ------------------------------------------------------------------ 3.2.0 fixes

    /** Spell damage names the caster as its direct source too, but it is not a melee hit: no Envy, no Critical. */
    @GameTest
    public void spellDamageIsNotAStaffHit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        ItemStack staff = staff(helper, SpellType.DRAGON_BREATH);
        StaffModifier.set(staff, StaffModifier.ENVY);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.addEffect(new MobEffectInstance(ModEffects.CRITICAL, 600, 5)); // level 6: every melee hit crits
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);

        int before = ChargeManager.getCharge(player);
        int cost = ChargeManager.getSpellCost(player, staff, SpellType.DRAGON_BREATH);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "dragon breath should hit the zombie");
        check(ChargeManager.getCharge(player) == before - cost,
                "Envy must not refund charge for spell damage: expected " + (before - cost) + ", got " + ChargeManager.getCharge(player));
        check(zombie.getHealth() > 12.0F, "Critical must not boost spell damage, zombie has " + zombie.getHealth() + " health left");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void envyNeedsChargedHitsAndCoolsDown(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.asItem());
        StaffModifier.set(staff, StaffModifier.ENVY);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        ChargeManager.setCharge(player, 0);
        Zombie first = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        Zombie second = helper.spawn(Compat.ZOMBIE, 3, 1, 6);
        Zombie third = helper.spawn(Compat.ZOMBIE, 5, 1, 6);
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

    @GameTest
    public void explosionRespectsBuildRights(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        player.getAbilities().mayBuild = false; // adventure mode, spawn protection or a claim
        ItemStack staff = staff(helper, SpellType.EXPLOSION);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(cast(helper, player, staff, SpellType.EXPLOSION), "the explosion should still go off");
        check(countBlocks(helper, Blocks.GRASS_BLOCK) == 64, "an explosion cast where the caster may not build broke blocks");
        discard(player);
        helper.succeed();
    }

    /** Runs alone (own environment): switches spellsBreakBlocks off for a moment. */
    @GameTest(environment = CONFIG_ENVIRONMENT)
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
            check(cast(helper, player, staff(helper, SpellType.EXPLOSION), SpellType.EXPLOSION), "explosion failed");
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

    @GameTest(skyAccess = true)
    public void weatherAlterationNeedsOpenSky(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(helper, SpellType.WEATHER_ALTERATION);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        helper.setBlock(4, 4, 4, Blocks.STONE);
        int before = ChargeManager.getCharge(player);
        InteractionResult indoors = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(indoors instanceof InteractionResult.Fail, "weather alteration under a roof should fail, got " + indoors);
        check(ChargeManager.getCharge(player) == before, "a failed weather alteration must not cost charge");

        helper.setBlock(4, 4, 4, Blocks.AIR);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "weather alteration under the open sky should work");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void summonsFailOnPeaceful(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Difficulty difficulty = helper.getLevel().getDifficulty();
        helper.getLevel().getServer().setDifficulty(Difficulty.PEACEFUL, true);
        try {
            check(!cast(helper, player, staff(helper, SpellType.NECROMANCY), SpellType.NECROMANCY), "necromancy should fail on Peaceful");
            check(!cast(helper, player, staff(helper, SpellType.SUMMON_VEX), SpellType.SUMMON_VEX), "summon vex should fail on Peaceful");
            check(helper.getLevel().getEntitiesOfClass(Mob.class, around(player, 8), FriendlyMobs::isFriendly).isEmpty(), "a summon appeared on Peaceful");
        } finally {
            helper.getLevel().getServer().setDifficulty(difficulty, true);
        }
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void harmfulSpellsSpareAlliesPetsAndSummons(GameTestHelper helper) {
        floor(helper);
        ServerPlayer caster = player(helper, 10.0F);
        ServerPlayer teammate = helper.makeMockServerPlayerInLevel();
        Vec3 teammatePos = helper.absoluteVec(new Vec3(4.5, 1.0, 6.5));
        teammate.snapTo(teammatePos.x, teammatePos.y, teammatePos.z, 0.0F, 0.0F);
        teammate.getAbilities().invulnerable = false;
        Scoreboard scoreboard = helper.getLevel().getScoreboard();
        PlayerTeam team = scoreboard.addPlayerTeam("enchantable_staffs_test");
        team.setAllowFriendlyFire(false);
        scoreboard.addPlayerToTeam(caster.getScoreboardName(), team);
        scoreboard.addPlayerToTeam(teammate.getScoreboardName(), team);

        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 6);
        wolf.tame(caster);
        Zombie friendly = helper.spawn(Compat.ZOMBIE, 5, 1, 7);
        FriendlyMobs.makeFriendly(friendly);
        Zombie enemy = helper.spawn(Compat.ZOMBIE, 4, 1, 7);
        for (Mob mob : List.<Mob>of(wolf, friendly, enemy)) {
            mob.setNoAi(true);
        }
        try {
            check(cast(helper, caster, staff(helper, SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
            check(enemy.isOnFire(), "flame breath should burn the monster");
            check(!teammate.isOnFire(), "flame breath must spare a teammate without friendly fire");
            check(!wolf.isOnFire(), "flame breath must spare the caster's pet");
            check(!friendly.isOnFire(), "flame breath must spare friendly summons");

            float friendlyHealth = friendly.getHealth();
            caster.setXRot(30.0F);
            check(cast(helper, caster, staff(helper, SpellType.TURN_UNDEAD), SpellType.TURN_UNDEAD), "turn undead failed");
            check(enemy.getHealth() < enemy.getMaxHealth(), "turn undead should hurt the monster");
            check(friendly.getHealth() == friendlyHealth, "turn undead must spare friendly summons");
        } finally {
            scoreboard.removePlayerTeam(team);
            discard(teammate);
            discard(caster);
        }
        helper.succeed();
    }

    @GameTest
    public void evokerFangsPreferMonsters(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Vec3 start = helper.absoluteVec(new Vec3(4.5, 1.0, 1.5));
        player.snapTo(start.x, start.y, start.z, 0.0F, 0.0F);
        helper.spawn(Compat.VILLAGER, 4, 1, 0).setNoAi(true); // close behind the caster
        helper.spawn(Compat.ZOMBIE, 4, 1, 6).setNoAi(true);   // further ahead
        check(cast(helper, player, staff(helper, SpellType.EVOKER_FANGS), SpellType.EVOKER_FANGS), "evoker fangs failed");
        // Only this caster's fangs: they reach 20 blocks, into the tests running next to this one.
        List<EvokerFangs> fangs = helper.getLevel().getEntitiesOfClass(EvokerFangs.class, around(player, 24), f -> f.getOwner() == player);
        check(!fangs.isEmpty(), "no fangs were summoned");
        check(fangs.stream().allMatch(f -> f.getZ() > player.getZ()), "the fangs should go for the zombie, not the villager");
        discard(player);
        helper.succeed();
    }

    /** Lightning damage names no attacker; staff lightning has to skip protected creatures itself. */
    @GameTest(maxTicks = 100)
    public void staffLightningSparesProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 90.0F);
        Creeper friendly = helper.spawn(entityType("creeper"), 3, 1, 4);
        FriendlyMobs.makeFriendly(friendly);
        Creeper enemy = helper.spawn(entityType("creeper"), 6, 1, 4);
        friendly.setNoAi(true);
        enemy.setNoAi(true);
        check(cast(helper, player, staff(helper, SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        helper.succeedWhen(() -> {
            check(enemy.isPowered(), "the lightning should charge the creeper");
            check(!friendly.isPowered(), "the lightning must spare the friendly creeper");
            discard(player);
        });
    }

    @GameTest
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
            check(lang.has("enchantment.enchantable_staffs." + enchantment.getId()), "missing translation for " + enchantment.getId());
            check(lang.has("enchantment.enchantable_staffs." + enchantment.getId() + ".desc"), "missing description for " + enchantment.getId());
        }
        helper.succeed();
    }

    // ------------------------------------------------------------------ 3.5.0

    /** Fangs only look at teams in vanilla, so they bit the caster's pets and summons. */
    @GameTest(maxTicks = 100)
    public void fangsSpareProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F); // looks at block (4, 0, 5)
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 4, 1, 5);
        wolf.tame(player);
        Creeper friendly = helper.spawn(entityType("creeper"), 4, 1, 5);
        FriendlyMobs.makeFriendly(friendly);
        Creeper enemy = helper.spawn(entityType("creeper"), 4, 1, 5);
        for (Mob mob : List.<Mob>of(wolf, friendly, enemy)) {
            mob.setNoAi(true);
        }
        check(cast(helper, player, staff(helper, SpellType.BITE), SpellType.BITE), "bite failed");
        helper.succeedWhen(() -> {
            check(enemy.getHealth() < enemy.getMaxHealth(), "the fang should bite the enemy");
            check(wolf.getHealth() == wolf.getMaxHealth(), "the fang must spare the caster's pet");
            check(friendly.getHealth() == friendly.getMaxHealth(), "the fang must spare friendly summons");
            discard(player);
        });
    }

    /** No damage, no knockback and no Wither, even when the projectile hits the pet itself. */
    @GameTest
    public void spellExplosionsSpareProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 5);
        wolf.tame(player);
        Creeper friendly = helper.spawn(entityType("creeper"), 5, 1, 5);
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
            Creeper enemy = helper.spawn(entityType("creeper"), 4, 1, 6);
            enemy.setNoAi(true);
            if (projectile == null) {
                check(cast(helper, player, staff(helper, type), type), type.getId() + " failed");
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
        ServerPlayer respawned = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), player.getGameProfile(), player.clientInformation());
        check(SpellTargets.isProtected(respawned, wolf), "a pet must still count as the caster's after a respawn");

        // Only spells do: anyone else's explosion hurts them as always.
        helper.getLevel().explode(null, wolf.getX(), wolf.getY(), wolf.getZ(), 1.0F, Level.ExplosionInteraction.NONE);
        check(wolf.getHealth() < wolf.getMaxHealth(), "an explosion that is no spell should hurt the pet");
        discard(player);
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void draconicBreathSparesProtected(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 4, 1, 6);
        wolf.tame(player);
        wolf.setNoAi(true);
        castAndLand(helper, player, SpellType.DRACONIC_FIREBALL, DragonFireball.class, new EntityHitResult(wolf));
        Creeper enemy = helper.spawn(entityType("creeper"), 4, 1, 6); // after the explosion, so only the breath can hurt it
        enemy.setNoAi(true);
        helper.succeedWhen(() -> {
            check(enemy.getHealth() < enemy.getMaxHealth(), "the breath should hurt the enemy");
            check(wolf.getHealth() == wolf.getMaxHealth(), "the breath must spare the caster's pet");
            discard(player);
        });
    }

    @GameTest
    public void healingSpellsSkipHostiles(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        Zombie enemy = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        Zombie friendly = helper.spawn(Compat.ZOMBIE, 3, 1, 6);
        FriendlyMobs.makeFriendly(friendly);
        Mob cow = helper.spawn(entityType("cow"), 5, 1, 6);
        TamableAnimal angry = helper.spawn(entityType("wolf"), 4, 1, 7);
        for (Mob mob : List.<Mob>of(enemy, friendly, cow, angry)) {
            mob.setNoAi(true);
            mob.setHealth(2.0F);
        }

        // Not the mock player: it always counts as creative, and nothing may target that.
        ServerLevel level = helper.getLevel();
        ServerPlayer survivor = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "survivor"), ClientInformation.createDefault()) {
            @Override
            public GameType gameMode() {
                return GameType.SURVIVAL;
            }
        };
        survivor.getAbilities().invulnerable = false;
        check(SpellTargets.isHealable(survivor, angry), "a calm wolf should be healed");
        angry.setTarget(survivor);
        check(!SpellTargets.isHealable(survivor, angry), "whatever attacks the caster must not be healed");
        angry.discard();

        check(cast(helper, player, staff(helper, SpellType.AREA_HEAL), SpellType.AREA_HEAL), "area heal failed");
        check(friendly.getHealth() == 6.0F && cow.getHealth() == 6.0F, "area heal should heal summons and animals");
        check(enemy.getHealth() == 2.0F, "area heal must not heal monsters");

        check(cast(helper, player, staff(helper, SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray failed");
        check(friendly.getHealth() == 10.0F && cow.getHealth() == 10.0F, "healing ray should heal summons and animals");
        check(enemy.getHealth() == 2.0F && !enemy.hasEffect(MobEffects.ABSORPTION), "healing ray must not help monsters");

        friendly.discard();
        cow.discard();
        check(!cast(helper, player, staff(helper, SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray should fizzle with only hostiles in its way");
        check(!cast(helper, player, staff(helper, SpellType.AREA_HEAL), SpellType.AREA_HEAL), "area heal should fizzle with only hostiles hurt");
        discard(player);
        helper.succeed();
    }

    @GameTest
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
    @GameTest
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
        check(cast(helper, player, staff(helper, type), type), type.getId() + " failed");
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
        Balm.config().updateLocalConfig(StaffConfig.class, config -> config.staff.spellsBreakBlocks = enabled);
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

    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> entityType(String id) {
        return (EntityType<T>) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(id));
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

    @GameTest
    public void bestCarriedStaffRaisesMaxCharge(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        int base = ModConfig.get().maxCharge;
        check(ChargeManager.getMaxCharge(player) == base, "without a staff the maximum is the config value");

        player.getInventory().setItem(9, new ItemStack(ModItems.IRON_STAFF.asItem()));
        check(ChargeManager.getMaxCharge(player) == base, "the iron staff adds nothing");
        player.getInventory().setItem(10, new ItemStack(ModItems.REINFORCED_IRON_STAFF.asItem()));
        check(ChargeManager.getMaxCharge(player) == base + 100, "a reinforced iron staff in the inventory adds 100, got " + ChargeManager.getMaxCharge(player));

        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        player.getInventory().setItem(11, plated);
        check(ChargeManager.getMaxCharge(player) == base + 500, "only the best staff counts, got " + ChargeManager.getMaxCharge(player));
        plated.enchant(ench(helper, StaffEnchantment.CAPACITY.getKey()), 3);
        check(ChargeManager.getMaxCharge(player) == base + 800, "Capacity III adds 300, got " + ChargeManager.getMaxCharge(player));

        player.addEffect(new MobEffectInstance(ModEffects.CHARGE_ESCALATION, 200, 0));
        check(ChargeManager.getMaxCharge(player) == (base + 800) * 2, "Charge Escalation doubles the whole maximum");
        player.removeEffect(ModEffects.CHARGE_ESCALATION);

        player.getInventory().setItem(11, ItemStack.EMPTY);
        check(ChargeManager.getMaxCharge(player) == base + 100, "the bonus leaves with the staff");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void staffsSpeedUpRegeneration(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gold = new ItemStack(ModItems.GOLD_STAFF.asItem());
        player.getInventory().setItem(9, gold);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 25, "a gold staff regenerates 25% faster: expected 25 after 20 ticks, got " + ChargeManager.getCharge(player));

        gold.enchant(ench(helper, StaffEnchantment.ATTUNEMENT.getKey()), 3);
        ChargeManager.setCharge(player, 0);
        for (int i = 0; i < 20; i++) {
            ChargeManager.tick(player);
        }
        check(ChargeManager.getCharge(player) == 40, "gold staff with Attunement III regenerates twice as fast: expected 40, got " + ChargeManager.getCharge(player));
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void staffsLowerSpellCosts(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        SpellType type = SpellType.CRITICAL;
        int base = type.getBaseChargeCost();
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.IRON_STAFF.asItem()), type) == base, "the iron staff takes nothing off");
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.GOLD_STAFF.asItem()), type) == base * 90 / 100, "gold staffs take 10% off");
        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        check(ChargeManager.getSpellCost(player, plated, type) == base * 85 / 100, "plated netherite takes 15% off");
        plated.enchant(ench(helper, StaffEnchantment.THRIFT.getKey()), 3);
        check(ChargeManager.getSpellCost(player, plated, type) == base * 55 / 100, "Thrift III takes another 30% off, got " + ChargeManager.getSpellCost(player, plated, type));
        ItemStack overleveled = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        overleveled.enchant(ench(helper, StaffEnchantment.THRIFT.getKey()), 10);
        check(ChargeManager.getSpellCost(player, overleveled, type) == base / 2, "the staff takes at most half off");
        check(ChargeManager.getSpellCost(player, new ItemStack(ModItems.SCROLL.asItem()), type) == base, "a scroll is no staff");

        // Elemental Efficiency comes on top.
        ChargeManager.setEfficientElement(player, Element.PURE);
        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY, 200, 1));
        int healCost = ChargeManager.getSpellCost(player, new ItemStack(ModItems.GOLD_STAFF.asItem()), SpellType.CURE_ILLNESS);
        int expected = SpellType.CURE_ILLNESS.getBaseChargeCost() * 90 / 100 * 70 / 100;
        check(healCost == expected, "expected " + expected + " with a gold staff and Elemental Efficiency II, got " + healCost);
        discard(player);
        helper.succeed();
    }

    /** The point of the tiers: no spell is out of reach for good, even without potions. */
    @GameTest
    public void topStaffsCastEverySpell(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack plated = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
        plated.enchant(ench(helper, StaffEnchantment.CAPACITY.getKey()), 2);
        ItemStack netherite = new ItemStack(ModItems.NETHERITE_STAFF.asItem());
        netherite.enchant(ench(helper, StaffEnchantment.CAPACITY.getKey()), 3);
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
        ItemStack iron = new ItemStack(ModItems.IRON_STAFF.asItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, iron);
        check(ChargeManager.getSpellCost(player, iron, SpellType.WARP) > ChargeManager.getMaxCharge(player), "an iron staff alone can't cast Warp");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void reachExtendsSpellRange(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(helper, SpellType.TELEPORT);
        SpellContext context = new SpellContext(helper.getLevel(), player, staff, InteractionHand.MAIN_HAND, 1);
        check(context.range(100) == 100, "no Reach, no change");
        staff.enchant(ench(helper, StaffEnchantment.REACH.getKey()), 3);
        check(Math.abs(context.range(100) - 160) < 1.0E-6, "Reach III adds 60%, got " + context.range(100));
        check(new SpellContext(helper.getLevel(), player, new ItemStack(ModItems.SCROLL.asItem()), InteractionHand.MAIN_HAND, 1).range(8) == 8,
                "only staffs have Reach");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void staffEnchantmentsGoWithSpells(GameTestHelper helper) {
        Holder<Enchantment> fireball = ench(helper, SpellType.FIREBALL.getKey());
        for (StaffEnchantment staffEnchantment : StaffEnchantment.values()) {
            Holder<Enchantment> enchantment = ench(helper, staffEnchantment.getKey());
            check(enchantment.value().canEnchant(new ItemStack(ModItems.IRON_STAFF.asItem())), staffEnchantment.getId() + " must go on staffs");
            check(!enchantment.value().canEnchant(new ItemStack(ModItems.SCROLL.asItem())), staffEnchantment.getId() + " must not go on scrolls");
            check(!enchantment.value().canEnchant(new ItemStack(Items.DIAMOND_SWORD)), staffEnchantment.getId() + " must not go on swords");
            check(Enchantment.areCompatible(enchantment, fireball), staffEnchantment.getId() + " must work alongside a spell");
            check(enchantment.is(EnchantmentTags.IN_ENCHANTING_TABLE) && enchantment.is(EnchantmentTags.TRADEABLE)
                    && enchantment.is(EnchantmentTags.ON_RANDOM_LOOT), staffEnchantment.getId() + " must be obtainable like other enchantments");
            check(SpellType.of(enchantment) == null && SpellType.of(enchantment.value()) == null, staffEnchantment.getId() + " is not a spell");
        }

        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.asItem());
        staff.enchant(ench(helper, StaffEnchantment.CAPACITY.getKey()), 2);
        ItemStack scroll = new ItemStack(ModItems.SCROLL.asItem());
        scroll.enchant(fireball, 2);
        ItemStack result = ScrollApplication.apply(staff, scroll);
        check(SpellEnchantments.getSpell(result) == SpellType.FIREBALL, "a staff with Capacity should still take a spell");
        check(StaffEnchantment.CAPACITY.getLevel(result) == 2, "Capacity lost when the spell went on");
        helper.succeed();
    }

    @GameTest
    public void staffsRepairWithMaterials(GameTestHelper helper) {
        ItemStack iron = new ItemStack(Items.IRON_INGOT);
        ItemStack gold = new ItemStack(Items.GOLD_INGOT);
        ItemStack scrap = new ItemStack(Items.NETHERITE_SCRAP);
        check(new ItemStack(ModItems.IRON_STAFF.asItem()).isValidRepairItem(iron), "iron staffs repair with iron");
        check(new ItemStack(ModItems.REINFORCED_IRON_STAFF.asItem()).isValidRepairItem(iron), "reinforced iron staffs repair with iron");
        check(!new ItemStack(ModItems.IRON_STAFF.asItem()).isValidRepairItem(gold), "iron staffs don't repair with gold");
        check(new ItemStack(ModItems.GOLD_STAFF.asItem()).isValidRepairItem(gold), "gold staffs repair with gold");
        check(new ItemStack(ModItems.REINFORCED_GOLD_STAFF.asItem()).isValidRepairItem(gold), "reinforced gold staffs repair with gold");
        check(new ItemStack(ModItems.NETHERITE_STAFF.asItem()).isValidRepairItem(scrap), "netherite staffs repair with netherite scrap");
        check(new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem()).isValidRepairItem(scrap), "plated netherite staffs repair with netherite scrap");

        ServerPlayer player = player(helper, 0.0F);
        AnvilMenu menu = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)));
        ItemStack damaged = new ItemStack(ModItems.IRON_STAFF.asItem());
        damaged.enchant(ench(helper, SpellType.HEAL.getKey()), 1);
        damaged.setDamageValue(damaged.getMaxDamage() - 1);
        menu.getSlot(0).set(damaged.copy());
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, 2));
        menu.createResult();
        ItemStack repaired = menu.getSlot(2).getItem();
        check(!repaired.isEmpty() && repaired.getDamageValue() < damaged.getDamageValue(), "the anvil should repair a staff with iron");
        check(SpellEnchantments.getSpell(repaired) == SpellType.HEAL, "repairing must keep the spell");
        discard(player);
        helper.succeed();
    }

    @GameTest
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

        int[] result = {-1};
        CommandSourceStack withResult = source.withCallback((success, value) -> result[0] = success ? value : -2);
        server.getCommands().performPrefixedCommand(withResult, "/staffs charge get @s");
        check(result[0] == max, "get should return the charge, got " + result[0]);
        result[0] = -1;
        server.getCommands().performPrefixedCommand(withResult, "/staffs charge get");
        check(result[0] == max, "get without a player should use the one running it, got " + result[0]);

        server.getCommands().performPrefixedCommand(source.withPermission(LevelBasedPermissionSet.ALL), "/staffs charge set @s 1");
        check(ChargeManager.getCharge(player) == max, "players without permission level 2 can't use /staffs");
        discard(player);
        helper.succeed();
    }

    private static boolean isStaffEnchantment(Holder<Enchantment> enchantment) {
        for (StaffEnchantment staffEnchantment : StaffEnchantment.values()) {
            if (enchantment.is(staffEnchantment.getKey())) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ obtaining spells

    @GameTest
    public void enchantingTableOffersOnlySpells(GameTestHelper helper) {
        check(new ItemStack(ModItems.IRON_STAFF.asItem()).isEnchantable(), "staffs must be enchantable");
        for (int power = 5; power <= 30; power += 5) {
            List<EnchantmentInstance> staffResults = tableResults(helper, power, new ItemStack(ModItems.IRON_STAFF.asItem()));
            check(!staffResults.isEmpty(), "no enchantments at power " + power);
            for (EnchantmentInstance instance : staffResults) {
                check(SpellType.of(instance.enchantment()) != null || instance.enchantment().is(Enchantments.UNBREAKING)
                                || isStaffEnchantment(instance.enchantment()),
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
        for (StaffEnchantment staffEnchantment : StaffEnchantment.values()) {
            check(tableResults(helper, 30, new ItemStack(ModItems.IRON_STAFF.asItem())).stream()
                    .anyMatch(i -> i.enchantment().is(staffEnchantment.getKey())), staffEnchantment.getId() + " never offered for a staff");
        }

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

    /** A scroll of the spell a staff already has raises its level, as an enchanted book does. */
    @GameTest
    public void scrollsRaiseTheLevelOfTheSameSpell(GameTestHelper helper) {
        check(iceShardAfterScroll(helper, 1, 1) == 2, "two of level I must make level II");
        check(iceShardAfterScroll(helper, 1, 3) == 3, "the higher level must win");
        check(iceShardAfterScroll(helper, 3, 3) == 0, "nothing goes over the maximum level");
        check(iceShardAfterScroll(helper, 2, 1) == 0, "a lower level must not be used up for nothing");
        helper.succeed();
    }

    /** The level of Ice Shard after combining a staff and a scroll that have it, or 0 if they can't be combined. */
    private static int iceShardAfterScroll(GameTestHelper helper, int onStaff, int onScroll) {
        ItemStack staff = new ItemStack(ModItems.IRON_STAFF.asItem());
        staff.enchant(ench(helper, SpellType.ICE_SHARD.getKey()), onStaff);
        staff.enchant(ench(helper, Enchantments.UNBREAKING), 2);
        ItemStack scroll = new ItemStack(ModItems.SCROLL.asItem());
        scroll.enchant(ench(helper, SpellType.ICE_SHARD.getKey()), onScroll);
        ItemStack result = ScrollApplication.apply(staff, scroll);
        check(result.isEmpty() || EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.UNBREAKING), result) == 2, "other enchantments must stay");
        return EnchantmentHelper.getItemEnchantmentLevel(ench(helper, SpellType.ICE_SHARD.getKey()), result);
    }

    /** Crafting a better staff must not cost its spell, modifier or name. */
    @GameTest
    public void craftedUpgradesKeepTheSpell(GameTestHelper helper) {
        Item iron = Items.IRON_INGOT;
        Item gold = Items.GOLD_INGOT;
        Item nugget = Items.GOLD_NUGGET;
        checkUpgrade(helper, ModItems.IRON_STAFF.asItem(), ModItems.REINFORCED_IRON_STAFF.asItem(), null, iron, iron, null, null, iron, Items.EMERALD, null, null);
        checkUpgrade(helper, ModItems.GOLD_STAFF.asItem(), ModItems.REINFORCED_GOLD_STAFF.asItem(), null, gold, gold, null, null, gold, Items.DIAMOND, null, null);
        checkUpgrade(helper, ModItems.NETHERITE_STAFF.asItem(), ModItems.PLATED_NETHERITE_STAFF.asItem(), nugget, gold, nugget, gold, null, gold, nugget, gold, nugget);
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

        old.enchant(ench(helper, SpellType.FIREBALL.getKey()), 2);
        old.enchant(ench(helper, Enchantments.UNBREAKING), 3);
        StaffModifier.set(old, StaffModifier.ENVY);
        ServerPlayer player = player(helper, 0.0F);
        Spells.setWarpPoint(player, old);
        discard(player);
        old.set(DataComponents.CUSTOM_NAME, Component.literal("Sparky"));
        old.setDamageValue(20);
        ItemStack made = craft(helper, grid);
        check(made.is(to) && made.getCount() == 1, from + " made " + made);
        check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, SpellType.FIREBALL.getKey()), made) == 2, "the spell was lost in " + made);
        check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.UNBREAKING), made) == 3, "Unbreaking was lost in " + made);
        check(StaffModifier.get(made) == StaffModifier.ENVY, "the modifier was lost in " + made);
        check(made.has(DataComponents.CUSTOM_NAME), "the name was lost in " + made);
        check(made.get(ModComponents.warpPoint()) != null, "the warp point was lost in " + made);
        check(made.getDamageValue() == 0, "a crafted staff must be as good as new: " + made);
        check(made.getMaxDamage() == new ItemStack(to).getMaxDamage(), "wrong durability on " + made);
        check(old.getDamageValue() == 20 && old.is(from), "crafting must not touch the ingredient");
    }

    private static ItemStack craft(GameTestHelper helper, List<ItemStack> grid) {
        ServerLevel level = helper.getLevel();
        CraftingInput input = CraftingInput.of(3, 3, grid);
        return level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value().assemble(input);
    }

    /** Cast from the off-hand, spells that work on a held item take the one in the main hand. */
    @GameTest
    public void itemSpellsWorkFromEitherHand(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(ench(helper, Enchantments.VANISHING_CURSE), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);

        ItemStack cleansing = staff(helper, SpellType.CLEANSING);
        player.setItemInHand(InteractionHand.OFF_HAND, cleansing);
        check(SpellType.CLEANSING.getSpell().cast(new SpellContext(helper.getLevel(), player, cleansing, InteractionHand.OFF_HAND, 1)), "cleansing from the off-hand failed");
        check(EnchantmentHelper.getItemEnchantmentLevel(ench(helper, Enchantments.VANISHING_CURSE), player.getMainHandItem()) == 0, "the main hand is still cursed");

        ItemStack strengthening = staff(helper, SpellType.MAGICAL_STRENGTHENING);
        player.setItemInHand(InteractionHand.OFF_HAND, strengthening);
        check(SpellType.MAGICAL_STRENGTHENING.getSpell().cast(new SpellContext(helper.getLevel(), player, strengthening, InteractionHand.OFF_HAND, 4)), "strengthening from the off-hand failed");
        check(player.getMainHandItem().isEnchanted(), "the sword in the main hand was not strengthened");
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

    // ------------------------------------------------------------------ 3.4.0: quality of life

    @GameTest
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

    @GameTest
    public void sneakFeedsUntilFull(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack greed = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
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

    @GameTest
    public void selfBuffsRenewNearTheEnd(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gills = staff(helper, SpellType.GILLS);
        check(cast(helper, player, gills, SpellType.GILLS), "first cast failed");
        check(!cast(helper, player, gills, SpellType.GILLS), "a fresh buff must not be recast");

        player.removeEffect(ModEffects.GILLS);
        player.addEffect(new MobEffectInstance(ModEffects.GILLS, Spells.RENEW_WINDOW - 10));
        check(cast(helper, player, gills, SpellType.GILLS), "a buff in its last seconds should renew");
        MobEffectInstance renewed = player.getEffect(ModEffects.GILLS);
        check(renewed != null && renewed.getDuration() > Spells.RENEW_WINDOW, "renewing should restore the duration");

        player.removeEffect(ModEffects.CRITICAL);
        player.addEffect(new MobEffectInstance(ModEffects.CRITICAL, MobEffectInstance.INFINITE_DURATION));
        check(!cast(helper, player, staff(helper, SpellType.CRITICAL), SpellType.CRITICAL), "an endless buff can't be renewed");

        player.addEffect(new MobEffectInstance(ModEffects.ELEMENTAL_EFFICIENCY, Spells.RENEW_WINDOW - 10, 0));
        check(cast(helper, player, staff(helper, SpellType.ELEMENTAL_EFFICIENCY), SpellType.ELEMENTAL_EFFICIENCY), "Elemental Efficiency should renew too");

        player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 340, 0)); // as from a beacon
        ItemStack barkskin = staff(helper, SpellType.BARKSKIN);
        check(cast(helper, player, barkskin, SpellType.BARKSKIN), "weaker Resistance must not block Barkskin");
        check(player.getEffect(MobEffects.RESISTANCE).getAmplifier() == 1, "Barkskin should replace weaker Resistance");
        check(!cast(helper, player, barkskin, SpellType.BARKSKIN), "a fresh Barkskin must not be recast");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void settingTheWarpPointIsFree(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        ChargeManager.setCharge(player, 0);

        player.setShiftKeyDown(true);
        InteractionResult result = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        check(result.consumesAction(), "setting the point should work without charge, got " + result);
        check(staff.has(ModComponents.warpPoint()), "no warp point saved");
        check(ChargeManager.getCharge(player) == 0, "setting the point must not cost charge");
        check(staff.getDamageValue() == 0, "setting the point must not cost durability");
        check(!player.getCooldowns().isOnCooldown(staff), "setting the point must not start the cooldown");

        InteractionResult warp = staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        check(warp instanceof InteractionResult.Fail, "warping itself still costs charge, got " + warp);
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void efficiencyPicksTheElementOfYourStaffs(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        List<Element> all = List.of(Element.values());
        player.setItemInHand(InteractionHand.MAIN_HAND, staff(helper, SpellType.ELEMENTAL_EFFICIENCY));

        player.setItemInHand(InteractionHand.OFF_HAND, staff(helper, SpellType.FREEZE_BREATH));
        check(Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, all) == Element.ICE, "the staff in the other hand decides");

        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(3, staff(helper, SpellType.GARDEN_GROWTH));
        check(Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, List.of(Element.NATURE, Element.FIRE)) == Element.NATURE,
                "without one, the staffs in the hotbar decide");

        player.getInventory().setItem(3, ItemStack.EMPTY);
        for (int i = 0; i < 20; i++) {
            Element element = Spells.pickEfficientElement(player, InteractionHand.MAIN_HAND, List.of(Element.WATER, Element.FIRE));
            check(element == Element.WATER || element == Element.FIRE, "without staffs it picks an allowed element, got " + element);
        }

        player.setItemInHand(InteractionHand.OFF_HAND, staff(helper, SpellType.FIREBALL));
        check(cast(helper, player, player.getMainHandItem(), SpellType.ELEMENTAL_EFFICIENCY), "Elemental Efficiency failed");
        check(ChargeManager.getEfficientElement(player) == Element.FIRE, "casting it should pick fire");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void summonsHaveAnOwnerAndALimit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.SUMMON_VEX);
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
        check(Summons.around(player).getLast() == vexes.getLast(), "the newest summon must stay");
        try {
            Field limited = Vex.class.getDeclaredField("hasLimitedLife");
            limited.setAccessible(true);
            check(limited.getBoolean(vexes.getLast()), "summoned vexes should waste away like an evoker's");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        vexes.forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void summonsFollowTheirSummoner(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie zombie = Compat.ZOMBIE.create(helper.getLevel(), EntitySpawnReason.MOB_SUMMONED);
        check(zombie != null, "no zombie");
        Summons.bind(zombie, player);
        check(player.getUUID().equals(Summons.getOwner(zombie)), "the summon should know its summoner");

        FollowSummonerGoal goal = new FollowSummonerGoal(zombie);
        zombie.snapTo(player.getX() + 2, player.getY(), player.getZ());
        check(!goal.canUse(), "a summon next to its summoner stays put");
        // The spot is random: try often enough that a teleport which sometimes finds no room would show.
        for (int i = 0; i < 20; i++) {
            zombie.snapTo(player.getX() + 40, player.getY() + 10, player.getZ());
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

    @GameTest
    public void castSpellTriggerConditions(GameTestHelper helper) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, helper.getLevel().registryAccess());
        ItemStack staff = staff(helper, SpellType.FREEZE_BREATH);
        Holder<Enchantment> freeze = ench(helper, SpellType.FREEZE_BREATH.getKey());
        Holder<Enchantment> fireball = ench(helper, SpellType.FIREBALL.getKey());

        CastSpellTrigger.TriggerInstance ice = trigger(ops, "{\"element\": \"ice\"}");
        check(ice.matches(staff, freeze, SpellType.FREEZE_BREATH, 50), "freeze breath is an ice spell");
        check(!ice.matches(staff, fireball, SpellType.FIREBALL, 50), "fireball is not an ice spell");

        CastSpellTrigger.TriggerInstance big = trigger(ops, "{\"cost\": {\"min\": 800}}");
        check(big.matches(staff, freeze, SpellType.FREEZE_BREATH, 850), "850 charge is at least 800");
        check(!big.matches(staff, freeze, SpellType.FREEZE_BREATH, 799), "799 charge is less than 800");

        CastSpellTrigger.TriggerInstance spell = trigger(ops, "{\"spell\": \"enchantable_staffs:fireball\", \"item\": {\"items\": \"enchantable_staffs:plated_netherite_staff\"}}");
        check(spell.matches(staff, fireball, SpellType.FIREBALL, 85), "should match fireball cast with a plated netherite staff");
        check(!spell.matches(staff, freeze, SpellType.FREEZE_BREATH, 85), "should not match another spell");
        check(!spell.matches(new ItemStack(ModItems.IRON_STAFF.asItem()), fireball, SpellType.FIREBALL, 85), "should not match another staff");
        helper.succeed();
    }

    @GameTest
    public void castingAwardsAdvancements(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.HEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.setHealth(10.0F);
        AdvancementHolder firstCast = helper.getLevel().getServer().getAdvancements().get(EnchantableStaffs.id("first_cast"));
        check(firstCast != null, "advancement first_cast is missing");
        check(!player.getAdvancements().getOrStartProgress(firstCast).isDone(), "first_cast is done before any cast");
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "heal failed");
        check(player.getAdvancements().getOrStartProgress(firstCast).isDone(), "casting a spell should grant first_cast");
        for (String id : List.of("all_elements", "archmage", "summoner")) {
            check(helper.getLevel().getServer().getAdvancements().get(EnchantableStaffs.id(id)) != null, "advancement " + id + " is missing");
        }
        discard(player);
        helper.succeed();
    }

    private static CastSpellTrigger.TriggerInstance trigger(RegistryOps<JsonElement> ops, String json) {
        return CastSpellTrigger.TriggerInstance.CODEC.parse(ops, JsonParser.parseString(json)).getOrThrow();
    }

    // ------------------------------------------------------------------ 3.6.0

    /** The wall keeps out of creatures, melts by itself through block ticks the chunk saves, and drops nothing. */
    @GameTest(maxTicks = 260)
    public void iceWallMelts(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 3, 1, 5);
        zombie.setNoAi(true);
        helper.setBlock(6, 1, 5, Blocks.STONE); // the wall steps up over it
        check(cast(helper, player, staff(helper, SpellType.ICE_WALL), SpellType.ICE_WALL), "ice wall failed");
        Block ice = ModBlocks.CONJURED_ICE.asBlock();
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

    @GameTest
    public void iceShardHurtsOnlyEnemies(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 6);
        wolf.setNoAi(true);
        wolf.tame(player);
        wolf.setHealth(wolf.getMaxHealth());

        castAndLand(helper, player, SpellType.ICE_SHARD, Snowball.class, new EntityHitResult(zombie));
        // Level III: 8 damage, less the zombie's 2 points of armor.
        check(zombie.getHealth() < 13.0F && zombie.getHealth() > 11.0F, "a level III ice shard should do about 8 damage, the zombie has " + zombie.getHealth());
        check(zombie.hasEffect(MobEffects.SLOWNESS) && zombie.isFullyFrozen(), "an ice shard should slow and freeze");
        castAndLand(helper, player, SpellType.ICE_SHARD, Snowball.class, new EntityHitResult(wolf));
        check(wolf.getHealth() == wolf.getMaxHealth(), "an ice shard must spare the caster's pet");
        check(!wolf.hasEffect(MobEffects.SLOWNESS), "an ice shard must not slow the caster's pet");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void entangledCreaturesStayPut(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        helper.setBlock(4, 1, 5, Blocks.STONE);
        helper.setBlock(4, 2, 5, Blocks.STONE);
        check(!cast(helper, player, staff(helper, SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle must not go through walls");
        helper.setBlock(4, 1, 5, Blocks.AIR);
        helper.setBlock(4, 2, 5, Blocks.AIR);
        FriendlyMobs.makeFriendly(zombie);
        check(!cast(helper, player, staff(helper, SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle must spare friendly summons");
        zombie.discard();

        Zombie enemy = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        check(cast(helper, player, staff(helper, SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle failed");
        check(enemy.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.0D, "an entangled creature should have no speed");
        enemy.setDeltaMovement(0.8D, 0.6D, 0.8D); // as if knocked back
        Vec3 start = enemy.position();
        discard(player);
        helper.runAfterDelay(15, () -> {
            check(enemy.position().distanceTo(start) < 0.1D, "an entangled creature moved " + enemy.position().distanceTo(start) + " blocks");
            helper.succeed();
        });
    }

    @GameTest
    public void harvestReplantsRipeCrops(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(helper, SpellType.HARVEST);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        plant(helper, 3, 2, Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 3));
        int before = ChargeManager.getCharge(player);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Fail, "harvest without ripe crops should fail");
        check(ChargeManager.getCharge(player) == before, "a failed harvest must not cost charge");

        plant(helper, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        helper.setBlock(5, 0, 2, Blocks.SOUL_SAND);
        helper.setBlock(5, 1, 2, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, NetherWartBlock.MAX_AGE));
        helper.setBlock(6, 1, 2, Blocks.JUNGLE_LOG);
        helper.setBlock(6, 1, 3, Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, CocoaBlock.MAX_AGE).setValue(CocoaBlock.FACING, Direction.NORTH));
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "harvest failed");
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

    @GameTest
    public void scrollsCastOnceWithoutCharge(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scrolls = scroll(helper, SpellType.HEAL);
        scrolls.setCount(2);
        player.setItemInHand(InteractionHand.MAIN_HAND, scrolls);
        ChargeManager.setCharge(player, 0);

        player.setHealth(player.getMaxHealth());
        check(scrolls.use(helper.getLevel(), player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Fail, "healing at full health should fail");
        check(scrolls.getCount() == 2, "a failed cast must not use up a scroll");

        player.setHealth(10.0F);
        check(scrolls.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "casting from a scroll failed");
        check(player.getHealth() > 10.0F, "the scroll's spell did nothing");
        check(scrolls.getCount() == 1, "casting should use up one scroll, " + scrolls.getCount() + " left");
        check(ChargeManager.getCharge(player) == 0, "a scroll must not touch the charge");
        check(player.getCooldowns().isOnCooldown(staff(helper, SpellType.HEAL)), "a scroll should put staffs on cooldown");
        check(player.getCooldowns().isOnCooldown(scrolls), "a scroll should put scrolls on cooldown");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void warpScrollsKeepTheirPoint(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scroll = scroll(helper, SpellType.WARP);
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        Vec3 home = player.position();
        player.setShiftKeyDown(true);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "a warp scroll should take a warp point");
        player.setShiftKeyDown(false);
        check(scroll.getCount() == 1 && scroll.has(ModComponents.warpPoint()), "setting the point must not use up the scroll");
        player.teleportTo(home.x + 2, home.y, home.z + 2);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "warping with a scroll failed");
        check(player.position().distanceTo(home) < 0.01, "player is not at the warp point");
        check(scroll.isEmpty(), "warping should use up the scroll");
        discard(player);
        helper.succeed();
    }

    @GameTest(environment = CONFIG_ENVIRONMENT)
    public void scrollCastingCanBeSwitchedOff(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack scroll = scroll(helper, SpellType.BARKSKIN);
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        setCastFromScrolls(false);
        try {
            check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND) instanceof InteractionResult.Pass, "scrolls should do nothing when switched off");
            check(!player.hasEffect(MobEffects.RESISTANCE), "the spell was cast anyway");
        } finally {
            setCastFromScrolls(true);
        }
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void creativeCastingIsFree(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        player.setGameMode(GameType.CREATIVE);
        ChargeManager.setCharge(player, 0);
        ItemStack staff = staff(helper, SpellType.BARKSKIN);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        check(staff.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "casting in creative mode should need no charge");
        check(player.hasEffect(MobEffects.RESISTANCE), "the spell did nothing");
        check(ChargeManager.getCharge(player) == 0 && staff.getDamageValue() == 0, "casting in creative mode must cost nothing");

        ItemStack scroll = scroll(helper, SpellType.HARVEST);
        plant(helper, 2, 2, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
        player.setItemInHand(InteractionHand.MAIN_HAND, scroll);
        check(scroll.use(helper.getLevel(), player, InteractionHand.MAIN_HAND).consumesAction(), "casting from a scroll in creative mode failed");
        check(scroll.getCount() == 1, "creative mode must not use up scrolls");
        discard(player);
        helper.succeed();
    }

    @GameTest(skyAccess = true)
    public void sneakingClearsTheWeather(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack staff = staff(helper, SpellType.WEATHER_ALTERATION);
        player.setShiftKeyDown(true);
        var server = helper.getLevel().getServer();
        server.setWeatherParameters(0, 6000, true, true);
        check(cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "clearing the weather failed");
        check(!server.getWeatherData().isRaining() && !server.getWeatherData().isThundering(), "the weather is not clear");
        check(!cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "clearing clear weather should fail");
        player.setShiftKeyDown(false);
        check(cast(helper, player, staff, SpellType.WEATHER_ALTERATION), "altering the weather failed");
        check(server.getWeatherData().isRaining(), "without sneaking, clear weather turns to rain or thunder");
        server.setWeatherParameters(6000, 0, false, false);
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void oneSkeletonHorseAtATime(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 60.0F);
        ItemStack staff = staff(helper, SpellType.SUMMON_SKELETON_HORSE);
        check(cast(helper, player, staff, SpellType.SUMMON_SKELETON_HORSE), "first skeleton horse failed");
        SkeletonHorse first = helper.getLevel().getEntitiesOfClass(SkeletonHorse.class, around(player, 3)).getFirst();
        first.snapTo(first.getX() + 2.0D, first.getY(), first.getZ() - 3.0D);
        check(!Summons.around(player).contains(first), "a skeleton horse must not count as a summon");
        check(cast(helper, player, staff, SpellType.SUMMON_SKELETON_HORSE), "second skeleton horse failed");
        check(first.isRemoved(), "the first skeleton horse should leave");
        List<SkeletonHorse> horses = helper.getLevel().getEntitiesOfClass(SkeletonHorse.class, around(player, 3), Entity::isAlive);
        check(horses.size() == 1, "expected one skeleton horse, found " + horses.size());

        // As if the second was in a chunk that wasn't loaded when a third was summoned.
        SkeletonHorse second = horses.getFirst();
        Summons.onHorseLoaded(second);
        Summons.dismissReplacedHorses();
        check(second.isAlive(), "the current skeleton horse must stay");
        ChargeManager.data(player).store("skeleton_horse", UUIDUtil.CODEC, UUID.randomUUID());
        Summons.onHorseLoaded(second);
        Summons.dismissReplacedHorses();
        check(second.isRemoved(), "a replaced skeleton horse should leave when its chunk loads");
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void necromancyRaisesWhatTheTagLists(GameTestHelper helper) {
        List<EntityType<?>> types = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ModTags.NECROMANCY_MOBS).forEach(type -> types.add(type.value()));
        check(types.size() == 5, "expected 5 kinds of undead, found " + types);
        for (EntityType<?> type : types) {
            check(type.create(helper.getLevel(), EntitySpawnReason.MOB_SUMMONED) instanceof Mob mob && FriendlyMobs.usesTargetGoals(mob), type + " can't be turned friendly");
        }
        helper.succeed();
    }

    /** A zombie that gets hit calls every zombie around for help: summoned ones came for their own summoner. */
    @GameTest
    public void summonsNeverTurnOnPlayers(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie summon = helper.spawn(Compat.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(Compat.ZOMBIE, 6, 1, 6);
        Zombie bystander = helper.spawn(Compat.ZOMBIE, 5, 1, 6);
        for (Mob mob : List.of(summon, wild, bystander)) {
            mob.setNoAi(true);
        }
        Summons.bind(summon, player);
        // Mock players always count as creative here, and nothing targets those: a pet takes the player's place.
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 3);
        wolf.setNoAi(true);
        wolf.tame(player);
        wild.setLastHurtByMob(wolf);
        new HurtByTargetGoal(wild).setAlertOthers().start();
        check(bystander.getTarget() == wolf, "a wild zombie should answer the call");
        check(summon.getTarget() == null, "a summon must not turn on its summoner's pet");
        check(!FriendlyMobs.mayTarget(player), "a summon must not turn on its summoner");
        summon.setTarget(wild);
        check(summon.getTarget() == wild, "a summon should still fight monsters");
        List.of(summon, wild, bystander, wolf).forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    /** Drowning or freezing makes a new entity out of a monster, which was hostile again. */
    @GameTest
    public void summonsStayLoyalWhenTheyConvert(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        Zombie summon = helper.spawn(Compat.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(Compat.ZOMBIE, 6, 1, 6);
        summon.setNoAi(true);
        wild.setNoAi(true);
        Summons.bind(summon, player);
        Mob drowned = summon.convertTo(Compat.DROWNED, ConversionParams.single(summon, true, true), converted -> {
        });
        Mob wildDrowned = wild.convertTo(Compat.DROWNED, ConversionParams.single(wild, true, true), converted -> {
        });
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
    @GameTest
    public void summonsAndPetsSpareEachOther(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 6);
        wolf.tame(player);
        Mob summon = helper.spawn(StaffGameTests.<Mob>entityType("skeleton"), 2, 1, 6);
        Mob other = helper.spawn(StaffGameTests.<Mob>entityType("skeleton"), 4, 1, 6);
        Mob wild = helper.spawn(StaffGameTests.<Mob>entityType("skeleton"), 6, 1, 6);
        for (Mob mob : List.of(wolf, summon, other, wild)) {
            mob.setNoAi(true);
        }
        Summons.bind(summon, player);
        FriendlyMobs.makeFriendly(other);
        player.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket()); // nothing hurts a player who is still loading
        for (LivingEntity spared : List.of(player, wolf, other)) {
            check(spared.isInvulnerableTo(helper.getLevel(), summon.damageSources().mobAttack(summon)), "a summon must not hurt " + spared);
            check(spared.isInvulnerableTo(helper.getLevel(), summon.damageSources().thrown(wild, summon)), "what a summon shoots must not hurt " + spared);
            check(!spared.isInvulnerableTo(helper.getLevel(), wild.damageSources().mobAttack(wild)), "a wild skeleton should hurt " + spared);
        }
        check(!wild.isInvulnerableTo(helper.getLevel(), summon.damageSources().mobAttack(summon)), "a summon should hurt monsters");
        check(wolf.canAttack(wild), "a pet wolf should hunt wild skeletons");
        check(!wolf.canAttack(summon), "a pet wolf must leave summoned skeletons alone");
        List.of(wolf, summon, other, wild).forEach(Entity::discard);
        discard(player);
        helper.succeed();
    }

    @GameTest
    public void summonsDefendTheirSummoner(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ServerPlayer rival = helper.makeMockServerPlayerInLevel();
        rival.setGameMode(GameType.SURVIVAL);
        Zombie summon = helper.spawn(Compat.ZOMBIE, 2, 1, 6);
        Mob golem = helper.spawn(entityType("iron_golem"), 6, 1, 6);
        Mob cow = helper.spawn(entityType("cow"), 4, 1, 6);
        Mob creeper = helper.spawn(entityType("creeper"), 4, 1, 2);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 6);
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

    @GameTest(maxTicks = 100, skyAccess = true)
    public void summonsDoNotBurnInTheSun(GameTestHelper helper) {
        floor(helper);
        Zombie friendly = helper.spawn(Compat.ZOMBIE, 2, 1, 6);
        Zombie wild = helper.spawn(Compat.ZOMBIE, 6, 1, 6);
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
    @GameTest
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
                    Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 5);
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
    @GameTest
    public void projectilesStartOnTheLineOfSight(GameTestHelper helper) {
        ServerPlayer player = player(helper, 0.0F);
        for (float pitch : new float[]{-60.0F, 0.0F, 35.0F}) {
            player.setXRot(pitch);
            check(cast(helper, player, staff(helper, SpellType.FIREBALL), SpellType.FIREBALL), "fireball failed");
            LargeFireball fireball = helper.getLevel().getEntitiesOfClass(LargeFireball.class, around(player, 8), Entity::isAlive).get(0);
            Vec3 expected = player.getEyePosition().add(player.getViewVector(1.0F).scale(2.0D));
            check(fireball.position().distanceTo(expected) < 0.01D, "a fireball aimed at pitch " + pitch + " starts " + fireball.position().distanceTo(expected) + " blocks off");
            fireball.discard();
        }
        discard(player);
        helper.succeed();
    }

    /** Fire, cold and lightning name no attacker, so whoever died of a spell dropped no experience. */
    @GameTest
    public void spellsThatBurnOrFreezeGetTheKill(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (SpellType type : List.of(SpellType.FLAME_BREATH, SpellType.FREEZE_BREATH, SpellType.FROST_NOVA)) {
            Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
            zombie.setNoAi(true);
            zombie.setBaby(false);
            check(zombie.getKillCredit() == null, "nobody has hit the zombie yet");
            check(cast(helper, player, staff(helper, type), type), type.getId() + " failed");
            check(zombie.getKillCredit() == player, type.getId() + " is not credited to its caster");
            zombie.hurtServer(helper.getLevel(), zombie.damageSources().onFire(), 1000.0F);
            List<ExperienceOrb> orbs = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, around(zombie, 2));
            check(!orbs.isEmpty(), "a kill with " + type.getId() + " dropped no experience");
            orbs.forEach(Entity::discard);
            zombie.discard();
        }
        discard(player);
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void staffLightningGetsTheKill(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 90.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 6, 1, 4);
        zombie.setNoAi(true);
        check(cast(helper, player, staff(helper, SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        helper.succeedWhen(() -> {
            check(zombie.getHealth() < zombie.getMaxHealth(), "the lightning should hurt the zombie");
            check(zombie.getKillCredit() == player, "the lightning is not credited to its caster");
            check(player.getLastHurtMob() == zombie, "summons should go after what the lightning hit");
            discard(player);
        });
    }

    /** What a player last hit is what their pets and summons go after. */
    @GameTest
    public void petsAndSummonsGoAfterWhatSpellsHit(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (SpellType type : List.of(SpellType.FLAME_BREATH, SpellType.FREEZE_BREATH, SpellType.DRAGON_BREATH, SpellType.FROST_NOVA,
                SpellType.TURN_UNDEAD, SpellType.ENTANGLE, SpellType.EXPLOSION)) {
            Zombie zombie = strongZombie(helper);
            check(cast(helper, player, staff(helper, type), type), type.getId() + " failed");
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
        Mob cow = helper.spawn(entityType("cow"), 4, 1, 7);
        TamableAnimal wolf = helper.spawn(entityType("wolf"), 3, 1, 6);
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
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500.0D);
        zombie.setHealth(500.0F);
        return zombie;
    }

    /** Casts a projectile spell and lets the projectile fly until it hits something, which must be within 10 ticks. */
    private static Projectile castAndFly(GameTestHelper helper, ServerPlayer player, SpellType type, Class<? extends Projectile> projectileClass) {
        check(cast(helper, player, staff(helper, type), type), type.getId() + " failed");
        Projectile projectile = helper.getLevel().getEntitiesOfClass(projectileClass, around(player, 8), Entity::isAlive).get(0);
        for (int i = 0; i < 10 && !projectile.isRemoved(); i++) {
            projectile.tick();
        }
        check(projectile.isRemoved(), type.getId() + " hit nothing");
        return projectile;
    }

    // ------------------------------------------------------------------ 3.9.1

    /** Under a roof or in a cave, the rings used to go off on top of it. */
    @GameTest
    public void ringsStayUnderTheRoof(GameTestHelper helper) {
        floor(helper);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 5, z, Blocks.STONE);
            }
        }
        ServerPlayer player = player(helper, 0.0F);
        check(cast(helper, player, staff(helper, SpellType.RING_OF_FIRE), SpellType.RING_OF_FIRE), "ring of fire failed");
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
        check(cast(helper, player, staff(helper, SpellType.RING_OF_FANGS), SpellType.RING_OF_FANGS), "ring of fangs failed");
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
    @GameTest(maxTicks = 100)
    public void grassStopsNoSpells(GameTestHelper helper) {
        floor(helper);
        for (int x = 3; x <= 5; x++) {
            BlockState grass = Blocks.TALL_GRASS.defaultBlockState();
            helper.setBlock(x, 1, 5, grass);
            helper.setBlock(x, 2, 5, grass.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
        }
        ServerPlayer player = player(helper, 10.0F);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        check(cast(helper, player, staff(helper, SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(zombie.isOnFire(), "grass stopped the flame breath");
        check(cast(helper, player, staff(helper, SpellType.ENTANGLE), SpellType.ENTANGLE), "grass hid the zombie from entangle");
        check(cast(helper, player, staff(helper, SpellType.LIGHTNING_BOLT), SpellType.LIGHTNING_BOLT), "lightning bolt failed");
        checkMadeAt(helper, player, LightningBolt.class, zombie);
        discard(player);
        helper.succeed();
    }

    /** Breaths ended where water begins: under water they did nothing, but took their charge. */
    @GameTest
    public void breathsWorkUnderWater(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 10.0F);
        for (int from : new int[]{0, 6}) { // the caster under water too, then only the zombie
            for (BlockPos pos : BlockPos.betweenClosed(0, 1, from, 7, 3, 7)) {
                helper.setBlock(pos.immutable(), Blocks.WATER);
            }
            Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
            zombie.setNoAi(true);
            check(cast(helper, player, staff(helper, SpellType.FREEZE_BREATH), SpellType.FREEZE_BREATH), "freeze breath failed");
            check(zombie.isFullyFrozen(), "freeze breath did not reach the zombie (water from " + from + ")");
            check(cast(helper, player, staff(helper, SpellType.DRAGON_BREATH), SpellType.DRAGON_BREATH), "dragon breath failed");
            check(zombie.getHealth() < zombie.getMaxHealth(), "dragon breath did not reach the zombie (water from " + from + ")");
            FriendlyMobs.makeFriendly(zombie);
            check(cast(helper, player, staff(helper, SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray did not reach the zombie (water from " + from + ")");
            zombie.discard();

            if (from == 0) {
                Zombie wet = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
                wet.setNoAi(true);
                check(!cast(helper, player, staff(helper, SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath should fizzle under water");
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
    @GameTest
    public void spellsSpareTheMount(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 40.0F);
        Mob mount = (Mob) helper.spawn(entityType("pig"), 4, 1, 4);
        mount.setNoAi(true);
        Zombie zombie = helper.spawn(Compat.ZOMBIE, 4, 1, 6);
        zombie.setNoAi(true);
        check(player.startRiding(mount, true, false), "could not get on the pig");
        mount.positionRider(player);

        check(cast(helper, player, staff(helper, SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(zombie.isOnFire(), "flame breath missed the zombie");
        check(!mount.isOnFire(), "flame breath burned the caster's mount");
        check(cast(helper, player, staff(helper, SpellType.FROST_NOVA), SpellType.FROST_NOVA), "frost nova failed");
        check(zombie.isFullyFrozen(), "frost nova missed the zombie");
        check(mount.getTicksFrozen() == 0, "frost nova froze the caster's mount");
        player.setXRot(90.0F);
        check(!cast(helper, player, staff(helper, SpellType.ENTANGLE), SpellType.ENTANGLE), "entangle rooted the caster's mount");
        check(SpellTargets.isHealable(player, mount), "healing spells should help the caster's mount");

        player.stopRiding();
        check(!SpellTargets.isProtected(player, mount), "a pig nobody rides must not be spared");
        discard(player);
        helper.succeed();
    }

    /** Breaths are 3 blocks wide, and used to reach that far through walls too. */
    @GameTest
    public void breathsStopAtWalls(GameTestHelper helper) {
        floor(helper);
        for (int x = 0; x < 8; x++) {
            for (int y = 1; y <= 4; y++) {
                helper.setBlock(x, y, 6, Blocks.STONE);
            }
        }
        ServerPlayer player = player(helper, 0.0F);
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 1.0, 4.95));
        player.snapTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
        Zombie behind = helper.spawn(Compat.ZOMBIE, 4, 1, 7);
        behind.setNoAi(true);
        Zombie beside = helper.spawn(Compat.ZOMBIE, 5, 1, 5);
        beside.setNoAi(true);
        check(cast(helper, player, staff(helper, SpellType.FLAME_BREATH), SpellType.FLAME_BREATH), "flame breath failed");
        check(cast(helper, player, staff(helper, SpellType.FREEZE_BREATH), SpellType.FREEZE_BREATH), "freeze breath failed");
        check(cast(helper, player, staff(helper, SpellType.DRAGON_BREATH), SpellType.DRAGON_BREATH), "dragon breath failed");
        check(beside.isOnFire() && beside.isFullyFrozen() && beside.getHealth() < beside.getMaxHealth(), "a breath missed the zombie on this side of the wall");
        check(!behind.isOnFire(), "flame breath went through a wall");
        check(!behind.isFullyFrozen(), "freeze breath went through a wall");
        check(behind.getHealth() == behind.getMaxHealth(), "dragon breath went through a wall");

        beside.discard();
        FriendlyMobs.makeFriendly(behind);
        check(!cast(helper, player, staff(helper, SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray went through a wall");

        for (int x = 0; x < 8; x++) { // what sticks out above a low wall is still within reach
            for (int y = 2; y <= 4; y++) {
                helper.setBlock(x, y, 6, Blocks.AIR);
            }
        }
        check(cast(helper, player, staff(helper, SpellType.HEALING_RAY), SpellType.HEALING_RAY), "healing ray stopped at a wall it goes over");
        discard(player);
        helper.succeed();
    }

    /** Gluttony used to eat the bowl with the stew. */
    @GameTest
    public void gluttonyLeavesBowlsAndBottles(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper, 0.0F);
        ItemStack gluttony = new ItemStack(ModItems.PLATED_NETHERITE_STAFF.asItem());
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
            if (helper.getLevel().getBlockState(pos).is(ModBlocks.CONJURED_ICE.asBlock())) {
                count++;
            }
        }
        return count;
    }

    private static ItemStack scroll(GameTestHelper helper, SpellType type) {
        ItemStack scroll = new ItemStack(ModItems.SCROLL.asItem());
        scroll.enchant(ench(helper, type.getKey()), type.getMaxLevel());
        return scroll;
    }

    private static void setCastFromScrolls(boolean enabled) {
        Balm.config().updateLocalConfig(StaffConfig.class, config -> config.staff.castFromScrolls = enabled);
        ModConfig.invalidate();
    }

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

    /** In survival mode: in creative mode, which mock players start in, spells are free. */
    private static ServerPlayer player(GameTestHelper helper, float pitch) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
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
