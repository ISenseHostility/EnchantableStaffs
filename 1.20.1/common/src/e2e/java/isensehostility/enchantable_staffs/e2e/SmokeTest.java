package isensehostility.enchantable_staffs.e2e;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.entity.Summons;
import isensehostility.enchantable_staffs.registry.ModBlocks;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellExplosions;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.Spells;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * What the Fabric game tests can't see: whether the mod works with the changes NeoForge and Forge make to
 * Minecraft. A dedicated server without players loads every class the mixins of all mods target, casts every
 * spell with the loader's fake player, gives projectiles, fangs and walls time to do their thing, and stops.
 * Enabled with -Denchantable_staffs.smoke=true; writes PASS or what went wrong to {@value #RESULT} in the
 * server's folder. A server that crashed or never got there leaves no file. Never shipped.
 */
public final class SmokeTest {
    public static final String RESULT = "smoke-result.txt";
    /** Ticks between casts, and after the last one: ice walls take the longest, up to 210 ticks. */
    private static final int INTERVAL = 8;
    private static final int SETTLE = 230;
    private static final BlockPos CENTER = new BlockPos(8, 100, 8);

    private static final List<String> FAILURES = new ArrayList<>();
    private static int ticks;

    private SmokeTest() {
    }

    /** @param fakePlayers the loader's fake player for a level */
    public static void init(Function<ServerLevel, ? extends ServerPlayer> fakePlayers) {
        if (Boolean.getBoolean("enchantable_staffs.smoke")) {
            // Balm's plain server tick doesn't work on NeoForge 1.21.1
            Balm.getEvents().onTickEvent(TickType.ServerLevel, TickPhase.End, level -> {
                if (level.dimension() == Level.OVERWORLD) {
                    tick(level.getServer(), fakePlayers);
                }
            });
        }
    }

    private static void tick(MinecraftServer server, Function<ServerLevel, ? extends ServerPlayer> fakePlayers) {
        ServerLevel level = server.overworld();
        List<SpellType> spells = spells();
        int tick = ticks++;
        if (tick == 0) {
            attempt("loading mixin targets", () -> MixinEnvironment.getCurrentEnvironment().audit());
            server.setDifficulty(Difficulty.EASY, true);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    level.setChunkForced(x, z, true); // without players, nothing ticks otherwise
                }
            }
        } else if (tick % INTERVAL == 0 && tick / INTERVAL <= spells.size()) {
            SpellType type = spells.get(tick / INTERVAL - 1);
            attempt("casting " + type.getId(), () -> cast(level, fakePlayers.apply(level), type));
        } else if (tick == INTERVAL * (spells.size() + 1)) {
            attempt("casting from a staff and a scroll", () -> useItems(level, fakePlayers.apply(level)));
            attempt("feeding a Gluttony staff", () -> feed(level, fakePlayers.apply(level)));
            attempt("crafting a better staff", () -> upgrade(level));
            attempt("a spell explosion", () -> explode(level, fakePlayers.apply(level)));
            attempt("a summon", () -> summons(level, fakePlayers.apply(level)));
        } else if (tick == INTERVAL * (spells.size() + 1) + SETTLE) {
            check(count(level, ModBlocks.CONJURED_ICE.get()) == 0, "the ice wall did not melt");
            attempt("spell hits", () -> hits(level, fakePlayers.apply(level))); // the ice wall would be in the way before
            finish(server);
        }
    }

    /** Ice Wall comes last: its wall would stand in the way of the others. */
    private static List<SpellType> spells() {
        List<SpellType> spells = new ArrayList<>(List.of(SpellType.values()));
        spells.remove(SpellType.ICE_WALL);
        spells.add(SpellType.ICE_WALL);
        return spells;
    }

    /** Casts a spell in the conditions it needs, with a zombie two blocks ahead. */
    private static void cast(ServerLevel level, ServerPlayer player, SpellType type) {
        reset(level, player);
        Zombie zombie = zombie(level, 0.0D);
        ItemStack staff = enchanted(level, ModItems.PLATED_NETHERITE_STAFF.get().getDefaultInstance(), type);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        switch (type) {
            case CURE_ILLNESS -> player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
            case CLEANSING -> {
                ItemStack cursed = new ItemStack(Items.IRON_SWORD);
                cursed.enchant(Enchantments.VANISHING_CURSE, 1);
                player.setItemInHand(InteractionHand.OFF_HAND, cursed);
            }
            case MAGICAL_STRENGTHENING -> player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.DIAMOND_SWORD));
            case FLAME_BREATH, FREEZE_BREATH, DRAGON_BREATH, ENTANGLE, ICE_SHARD, FIREBALL, DRACONIC_FIREBALL, WITHER_SKULL -> player.setXRot(10.0F);
            case HEALING_RAY, AREA_HEAL -> { // someone to heal: a fake player is in no level, so nobody finds them
                player.setXRot(10.0F);
                FriendlyMobs.makeFriendly(zombie);
                zombie.setHealth(10.0F);
            }
            case HARVEST -> {
                level.setBlockAndUpdate(CENTER.offset(-2, -1, 0), Blocks.FARMLAND.defaultBlockState());
                level.setBlockAndUpdate(CENTER.offset(-2, 0, 0), Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
            }
            case WARP -> Spells.setWarpPoint(player, staff);
            default -> {
            }
        }
        check(type.getSpell().cast(new SpellContext(level, player, staff, InteractionHand.MAIN_HAND, type.getMaxLevel())), type.getId() + " fizzled");
    }

    /** The way players cast, through the items. */
    private static void useItems(ServerLevel level, ServerPlayer player) {
        reset(level, player);
        ItemStack staff = enchanted(level, ModItems.IRON_STAFF.get().getDefaultInstance(), SpellType.HEAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        int max = ChargeManager.getMaxCharge(player);
        int cost = ChargeManager.getSpellCost(player, staff, SpellType.HEAL);
        ChargeManager.setCharge(player, max);
        check(staff.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "casting from a staff failed");
        check(ChargeManager.getCharge(player) == max - cost, "the staff took " + (max - ChargeManager.getCharge(player)) + " charge instead of " + cost);

        player.setHealth(10.0F);
        ItemStack scrolls = enchanted(level, ModItems.SCROLL.get().getDefaultInstance(), SpellType.HEAL);
        scrolls.setCount(3);
        player.setItemInHand(InteractionHand.MAIN_HAND, scrolls);
        check(scrolls.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(), "casting from a scroll failed");
        check(scrolls.getCount() == 2, "the scroll was not used up");
    }

    /** Gluttony leaves the bowl and the bottle: the loaders have their own idea of what items leave behind. */
    private static void feed(ServerLevel level, ServerPlayer player) {
        reset(level, player);
        ItemStack staff = ModItems.IRON_STAFF.get().getDefaultInstance();
        StaffModifier.set(staff, StaffModifier.GLUTTONY);
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        ChargeManager.setCharge(player, 0);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.MUSHROOM_STEW));
        ModifierLogic.onLeftClick(player);
        check(player.getOffhandItem().is(Items.BOWL), "Gluttony left " + player.getOffhandItem() + " of a stew instead of the bowl");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.HONEY_BOTTLE));
        ModifierLogic.onLeftClick(player);
        check(player.getOffhandItem().is(Items.GLASS_BOTTLE), "Gluttony left " + player.getOffhandItem() + " of a honey bottle instead of the glass bottle");
    }

    /** Crafting a better staff keeps the spell: the loaders have their own versions of shaped recipes. */
    private static void upgrade(ServerLevel level) {
        List<ItemStack> items = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));
        items.set(4, enchanted(level, new ItemStack(ModItems.IRON_STAFF.get()), SpellType.FIREBALL));
        for (int slot : new int[]{1, 2, 5}) {
            items.set(slot, new ItemStack(Items.IRON_INGOT));
        }
        items.set(6, new ItemStack(Items.EMERALD));
        TransientCraftingContainer grid = new TransientCraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public ItemStack quickMoveStack(Player player, int slot) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return true;
            }
        }, 3, 3);
        for (int i = 0; i < 9; i++) {
            grid.setItem(i, items.get(i));
        }
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        check(made.is(ModItems.REINFORCED_IRON_STAFF.get()) && EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.get(SpellType.FIREBALL), made) > 0, "crafting a better staff made " + made + " without its spell");
    }

    /** A spell explosion between a summon and a monster: only the monster gets hurt. */
    private static void explode(ServerLevel level, ServerPlayer player) {
        reset(level, player);
        Zombie summon = zombie(level, -1.5D);
        FriendlyMobs.makeFriendly(summon);
        Zombie monster = zombie(level, 1.5D);
        SpellExplosions.explode(player, () -> level.explode(player, CENTER.getX() + 0.5D, CENTER.getY() + 1.0D, CENTER.getZ() + 2.5D, 1.5F, Level.ExplosionInteraction.NONE));
        check(summon.getHealth() == summon.getMaxHealth(), "a spell explosion hurt the caster's summon");
        check(monster.getHealth() < monster.getMaxHealth(), "a spell explosion hurt nobody");
    }

    /** Fire counts as its caster's, and what a fireball hits right in front of them is what their summons go after. */
    private static void hits(ServerLevel level, ServerPlayer player) {
        reset(level, player);
        player.setXRot(10.0F);
        Zombie burning = zombie(level, 0.0D);
        castAt(level, player, SpellType.FLAME_BREATH);
        check(burning.getKillCredit() == player, "flame breath is not credited to its caster");
        check(player.getLastHurtMob() == burning, "flame breath does not count as a hit");

        reset(level, player);
        player.setXRot(10.0F);
        Zombie close = zombie(level, 0.0D);
        close.setPos(player.getX(), player.getY(), player.getZ() + 1.0D);
        castAt(level, player, SpellType.FIREBALL);
        for (LargeFireball fireball : level.getEntitiesOfClass(LargeFireball.class, player.getBoundingBox().inflate(8.0D), e -> e.getOwner() == player)) {
            for (int i = 0; i < 10 && !fireball.isRemoved(); i++) {
                fireball.tick();
            }
        }
        check(close.getHealth() < close.getMaxHealth(), "a fireball missed the monster right in front of its caster");
        check(player.getLastHurtMob() == close, "a fireball does not count as a hit");
    }

    private static void castAt(ServerLevel level, ServerPlayer player, SpellType type) {
        ItemStack staff = enchanted(level, ModItems.PLATED_NETHERITE_STAFF.get().getDefaultInstance(), type);
        check(type.getSpell().cast(new SpellContext(level, player, staff, InteractionHand.MAIN_HAND, 1)), type.getId() + " fizzled");
    }

    /** Summons stay friendly, though the loaders change how monsters pick targets and turn into others. */
    private static void summons(ServerLevel level, ServerPlayer player) {
        reset(level, player);
        Zombie summon = zombie(level, -1.5D);
        Summons.bind(summon, player);
        Zombie monster = zombie(level, 1.5D);
        summon.setTarget(player);
        check(summon.getTarget() == null, "a summon turned on its summoner");
        summon.setTarget(monster);
        check(summon.getTarget() == monster, "a summon does not fight monsters");
        Mob drowned = summon.convertTo(EntityType.DROWNED, true);
        check(drowned != null && FriendlyMobs.isFriendly(drowned) && Summons.isSummonOf(drowned, player), "a summon that drowned forgot its summoner");
    }

    /** A zombie two blocks ahead of the caster and {@code x} to the side. */
    private static Zombie zombie(ServerLevel level, double x) {
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.moveTo(CENTER.getX() + 0.5D + x, CENTER.getY(), CENTER.getZ() + 2.5D, 180.0F, 0.0F);
        level.addFreshEntity(zombie);
        return zombie;
    }

    private static void reset(ServerLevel level, ServerPlayer player) {
        for (BlockPos pos : BlockPos.betweenClosed(CENTER.offset(-7, -1, -7), CENTER.offset(7, 6, 7))) {
            Block block = pos.getY() < CENTER.getY() ? Blocks.GRASS_BLOCK : Blocks.AIR;
            if (!level.getBlockState(pos).is(block) && !level.getBlockState(pos).is(ModBlocks.CONJURED_ICE.get())) { // the ice melts by itself
                level.setBlockAndUpdate(pos, block.defaultBlockState());
            }
        }
        player.removeAllEffects();
        player.getInventory().clearContent();
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        player.moveTo(CENTER.getX() + 0.5D, CENTER.getY(), CENTER.getZ() + 0.5D, 0.0F, 60.0F);
        player.setYHeadRot(0.0F);
        player.setHealth(10.0F);
        for (Entity entity : level.getEntities(player, new AABB(CENTER).inflate(40.0D), e -> e instanceof Mob)) {
            entity.discard();
        }
    }

    private static ItemStack enchanted(ServerLevel level, ItemStack stack, SpellType type) {
        stack.enchant(ModEnchantments.get(type), type.getMaxLevel());
        return stack;
    }

    private static int count(ServerLevel level, Block block) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(CENTER.offset(-7, -1, -7), CENTER.offset(7, 6, 7))) {
            if (level.getBlockState(pos).is(block)) {
                count++;
            }
        }
        return count;
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            EnchantableStaffs.LOGGER.error("Smoke test: {}", failure);
            FAILURES.add(failure);
        }
    }

    /** Also catches errors: a mixin that doesn't fit throws one when its target loads. */
    private static void attempt(String what, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            EnchantableStaffs.LOGGER.error("Smoke test: {} failed", what, t);
            FAILURES.add(what + " failed: " + t);
        }
    }

    private static void finish(MinecraftServer server) {
        String result = FAILURES.isEmpty() ? "PASS" : String.join("\n", FAILURES);
        EnchantableStaffs.LOGGER.info("Smoke test result: {}", result);
        try {
            Files.writeString(Path.of(RESULT), result + "\n");
        } catch (IOException e) {
            EnchantableStaffs.LOGGER.error("Could not write {}", RESULT, e);
        }
        server.halt(false);
    }
}
