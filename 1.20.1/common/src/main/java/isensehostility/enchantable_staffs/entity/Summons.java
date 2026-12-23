package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Monsters and vexes a player summoned (Necromancy, Summon Vex). They remember who summoned them,
 * follow that player ({@link FollowSummonerGoal}) and count toward the player's summon limit: the
 * oldest ones are sent away when there are too many around. Both are stored on the entity.
 */
public final class Summons {
    private static final String OWNER = "enchantable_staffs:owner";
    private static final String SUMMONED_AT = "enchantable_staffs:summoned_at";
    /** Summons further away than this don't count toward the limit: they lost track of their summoner. */
    public static final double LIMIT_RANGE = 128.0D;

    private Summons() {
    }

    /** Makes a freshly created mob a summon of {@code owner}. Call before adding it to the level. */
    public static void bind(Mob mob, ServerPlayer owner) {
        CompoundTag data = Balm.getHooks().getPersistentData(mob);
        data.putUUID(OWNER, owner.getUUID());
        data.putLong(SUMMONED_AT, owner.level().getGameTime());
        // Summons would otherwise pick up (and lose, when sent away) whatever the player drops.
        mob.setCanPickUpLoot(false);
        FriendlyMobs.makeFriendly(mob);
    }

    /** Who summoned this entity, or {@code null} for anything that isn't a summon. */
    public static UUID getOwner(Entity entity) {
        CompoundTag data = Balm.getHooks().getPersistentData(entity);
        return data.hasUUID(OWNER) ? data.getUUID(OWNER) : null;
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
            owner.displayClientMessage(Component.translatable("message.enchantable_staffs.summon_limit", limit).withStyle(ChatFormatting.GRAY), true);
        }
    }

    public static void dismiss(Mob mob) {
        if (mob.level() instanceof ServerLevel level) {
            ModUtils.particles(level, ParticleTypes.SOUL, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0D, mob.getZ());
            ModUtils.soundAt(level, mob, SoundEvents.SOUL_ESCAPE);
        }
        mob.discard();
    }

    private static long summonedAt(Mob mob) {
        return Balm.getHooks().getPersistentData(mob).getLong(SUMMONED_AT);
    }
}
