package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.mixin.MobAccessor;
import net.blay09.mods.balm.Balm;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

/**
 * Summoned and converted monsters: they ignore players and hunt other monsters, and summons
 * follow and defend the player who summoned them ({@link Summons}). The sun doesn't burn them ({@code MobMixin}).
 * The flag is stored on the entity, so it survives chunk unloads and restarts.
 */
public final class FriendlyMobs {
    private static final String TAG = "enchantable_staffs:friendly";

    private FriendlyMobs() {
    }

    public static boolean isFriendly(Entity entity) {
        return Balm.hooks().getPersistentData(entity).getBooleanOr(TAG, false);
    }

    /** Marks a mob as friendly and swaps its targeting goals. Returns false for mobs that don't use goals. */
    public static boolean makeFriendly(Mob mob) {
        if (!usesTargetGoals(mob)) {
            return false;
        }
        Balm.hooks().getPersistentData(mob).putBoolean(TAG, true);
        applyGoals(mob);
        return true;
    }

    /** Re-applies the goals after a friendly mob is loaded. */
    public static void onEntityLoaded(Entity entity) {
        if (entity instanceof Mob mob && isFriendly(mob)) {
            applyGoals(mob);
        }
    }

    public static boolean usesTargetGoals(Mob mob) {
        return !((MobAccessor) mob).enchantableStaffs$getTargetSelector().getAvailableGoals().isEmpty();
    }

    private static void applyGoals(Mob mob) {
        var targetSelector = ((MobAccessor) mob).enchantableStaffs$getTargetSelector();
        mob.setTarget(null);
        targetSelector.removeAllGoals(goal -> true);
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(mob, Monster.class, 10, false, false, FriendlyMobs::isValidTarget));

        var goalSelector = ((MobAccessor) mob).enchantableStaffs$getGoalSelector();
        goalSelector.removeAllGoals(goal -> goal instanceof FollowSummonerGoal);
        if (Summons.getOwner(mob) != null) {
            goalSelector.addGoal(3, new FollowSummonerGoal(mob));
            targetSelector.addGoal(0, new DefendSummonerGoal(mob));
        }
    }

    private static boolean isValidTarget(LivingEntity target, ServerLevel level) {
        return mayTarget(target);
    }

    /** Whether a friendly mob may go after {@code target}, whoever asks it to. */
    public static boolean mayTarget(LivingEntity target) {
        return !(target instanceof Creeper) && !(target instanceof ArmorStand) && !isSparedByFriendlyMobs(target);
    }

    /** Players, pets and other friendly mobs: friendly mobs don't go after them, nor hurt them by accident. */
    private static boolean isSparedByFriendlyMobs(Entity target) {
        return target instanceof Player || isPet(target) || isFriendly(target);
    }

    public static boolean isPet(Entity entity) {
        return entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null;
    }

    /** Whether {@code target} must not take this damage: a friendly mob did it (a stray arrow, say), and it spares the target. */
    public static boolean isSpared(DamageSource source, Entity target) {
        return source.getEntity() instanceof Mob attacker && attacker != target && isSparedByFriendlyMobs(target) && isFriendly(attacker);
    }

    /** Keeps a friendly monster that turned into another one, like a zombie into a drowned, friendly and with its summoner. */
    public static void onConverted(Mob from, Mob to) {
        if (to instanceof Enemy && isFriendly(from)) {
            Summons.copyOwner(from, to);
            makeFriendly(to);
        }
    }
}
