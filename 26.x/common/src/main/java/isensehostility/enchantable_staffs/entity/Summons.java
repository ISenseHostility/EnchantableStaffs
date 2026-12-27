package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.entity.EntityTypeTest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Monsters and vexes a player summoned (Necromancy, Summon Vex). They remember who summoned them,
 * follow that player ({@link FollowSummonerGoal}), help them fight ({@link DefendSummonerGoal}) and count
 * toward the player's summon limit: the oldest ones are sent away when there are too many around. Both are
 * stored on the entity.
 * Skeleton horses only remember their owner, who has one at a time ({@link #replaceHorse}).
 */
public final class Summons {
    private static final String OWNER = "enchantable_staffs:owner";
    private static final String SUMMONED_AT = "enchantable_staffs:summoned_at";
    /** Summons further away than this don't count toward the limit: they lost track of their summoner. */
    public static final double LIMIT_RANGE = 128.0D;

    /** On a skeleton horse. Not {@link #OWNER}: horses don't count as summons, follow their owner or fight. */
    private static final String HORSE_OWNER = "enchantable_staffs:horse_owner";
    /** On the player: their current summoned skeleton horse. */
    private static final String HORSE = "skeleton_horse";
    /** Skeleton horses to send away on the next tick. Server thread only. */
    private static final List<Mob> REPLACED = new ArrayList<>();

    private Summons() {
    }

    /** Makes a freshly created mob a summon of {@code owner}. Call before adding it to the level. */
    public static void bind(Mob mob, ServerPlayer owner) {
        CompoundTag data = Balm.hooks().getPersistentData(mob);
        data.store(OWNER, UUIDUtil.CODEC, owner.getUUID());
        data.putLong(SUMMONED_AT, owner.level().getGameTime());
        // Summons would otherwise pick up (and lose, when sent away) whatever the player drops.
        mob.setCanPickUpLoot(false);
        FriendlyMobs.makeFriendly(mob);
    }

    /** Makes {@code to} a summon of whoever summoned {@code from}, as old as it was. Nothing changes if nobody did. */
    static void copyOwner(Mob from, Mob to) {
        UUID owner = getOwner(from);
        if (owner != null) {
            CompoundTag data = Balm.hooks().getPersistentData(to);
            data.store(OWNER, UUIDUtil.CODEC, owner);
            data.putLong(SUMMONED_AT, summonedAt(from));
            to.setCanPickUpLoot(false);
        }
    }

    /** Who summoned this entity, or {@code null} for anything that isn't a summon. */
    public static UUID getOwner(Entity entity) {
        return Balm.hooks().getPersistentData(entity).read(OWNER, UUIDUtil.CODEC).orElse(null);
    }

    public static boolean isSummonOf(Entity entity, Player player) {
        return player.getUUID().equals(getOwner(entity));
    }

    /** The summoner, if they are alive in the same level. */
    public static Player findOwner(Mob mob) {
        UUID owner = getOwner(mob);
        if (owner == null) {
            return null;
        }
        Player player = mob.level().getPlayerByUUID(owner);
        return player != null && player.isAlive() && !player.isSpectator() ? player : null;
    }

    /** The player's summons around them, oldest first. */
    public static List<Mob> around(ServerPlayer owner) {
        return owner.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(LIMIT_RANGE),
                        mob -> mob.isAlive() && isSummonOf(mob, owner)).stream()
                .sorted(Comparator.comparingLong(Summons::summonedAt).thenComparing(Comparator.comparingInt((Mob mob) -> mob.tickCount).reversed()))
                .toList();
    }

    /**
     * After a new summon joined the level: sends the oldest summons away while the player has more
     * than the limit around them, and tells them so.
     */
    public static void enforceLimit(ServerPlayer owner) {
        int limit = ModConfig.get().summons.limit;
        if (limit <= 0) {
            return;
        }
        List<Mob> summons = around(owner);
        int excess = summons.size() - limit;
        for (int i = 0; i < excess; i++) {
            dismiss(summons.get(i));
        }
        if (excess > 0) {
            owner.sendOverlayMessage(Component.translatable("message.enchantable_staffs.summon_limit", limit).withStyle(ChatFormatting.GRAY));
        }
    }

    /**
     * Makes {@code horse}, not in the level yet, the player's one summoned skeleton horse: the ones before it are
     * sent away. A horse in a chunk that isn't loaded goes when it is ({@link #onHorseLoaded}).
     */
    public static void replaceHorse(ServerPlayer owner, SkeletonHorse horse) {
        if (!ModConfig.get().summons.oneSkeletonHorse) {
            return;
        }
        boolean replaced = false;
        for (ServerLevel level : owner.level().getServer().getAllLevels()) {
            for (Mob old : List.copyOf(level.getEntities(EntityTypeTest.forClass(SkeletonHorse.class), h -> h.isAlive() && owner.getUUID().equals(horseOwner(h))))) {
                dismissHorse(old);
                replaced = true;
            }
        }
        Balm.hooks().getPersistentData(horse).store(HORSE_OWNER, UUIDUtil.CODEC, owner.getUUID());
        ChargeManager.data(owner).store(HORSE, UUIDUtil.CODEC, horse.getUUID());
        if (replaced) {
            owner.sendOverlayMessage(Component.translatable("message.enchantable_staffs.horse_replaced").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Finds horses that were replaced while their chunk wasn't loaded. They leave on the next tick: this one is still being loaded. */
    public static void onHorseLoaded(SkeletonHorse horse) {
        UUID owner = horseOwner(horse);
        if (owner == null || !(horse.level() instanceof ServerLevel level) || !ModConfig.get().summons.oneSkeletonHorse) {
            return;
        }
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        UUID current = player != null ? ChargeManager.data(player).read(HORSE, UUIDUtil.CODEC).orElse(null) : null;
        if (current != null && !current.equals(horse.getUUID())) {
            REPLACED.add(horse);
        }
    }

    public static void dismissReplacedHorses() {
        if (!REPLACED.isEmpty()) {
            REPLACED.forEach(Summons::dismissHorse);
            REPLACED.clear();
        }
    }

    private static UUID horseOwner(SkeletonHorse horse) {
        return Balm.hooks().getPersistentData(horse).read(HORSE_OWNER, UUIDUtil.CODEC).orElse(null);
    }

    /** Leaves behind what players put on the horse. */
    private static void dismissHorse(Mob horse) {
        if (horse.isRemoved() || !(horse.level() instanceof ServerLevel level)) {
            return;
        }
        if (horse.isLeashed()) {
            horse.dropLeash();
        }
        ItemStack armor = horse.getItemBySlot(EquipmentSlot.BODY);
        if (!armor.isEmpty()) {
            horse.spawnAtLocation(level, armor);
        }
        dismiss(horse);
    }

    public static void dismiss(Mob mob) {
        if (mob.level() instanceof ServerLevel level) {
            ModUtils.particles(level, ParticleTypes.SOUL, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0D, mob.getZ());
            ModUtils.soundAt(level, mob, SoundEvents.SOUL_ESCAPE);
        }
        mob.discard();
    }

    private static long summonedAt(Mob mob) {
        return Balm.hooks().getPersistentData(mob).getLongOr(SUMMONED_AT, 0L);
    }
}
