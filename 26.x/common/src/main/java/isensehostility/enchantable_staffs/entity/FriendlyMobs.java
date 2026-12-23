package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.mixin.MobAccessor;
import net.blay09.mods.balm.Balm;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;

/**
 * Summoned and converted monsters: they ignore players and hunt other monsters, and summons
 * follow the player who summoned them ({@link Summons}).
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
        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(mob, Monster.class, 10, false, false, FriendlyMobs::isValidTarget));

        var goalSelector = ((MobAccessor) mob).enchantableStaffs$getGoalSelector();
        goalSelector.removeAllGoals(goal -> goal instanceof FollowSummonerGoal);
        if (Summons.getOwner(mob) != null) {
            goalSelector.addGoal(3, new FollowSummonerGoal(mob));
        }
    }

    private static boolean isValidTarget(LivingEntity target, ServerLevel level) {
        return !(target instanceof Creeper) && !isFriendly(target);
    }
}
