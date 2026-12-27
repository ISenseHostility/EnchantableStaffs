package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.spell.SpellTargets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

import java.util.EnumSet;

/**
 * A summon helps the player who summoned it, like a tamed wolf: it goes after whatever just hurt them, else after
 * what they just hit. Never after players, pets and the others in {@link FriendlyMobs#mayTarget}.
 */
public class DefendSummonerGoal extends TargetGoal {
    /** For how many ticks a hit counts. */
    private static final int MEMORY = 100;
    private static final TargetingConditions CONDITIONS = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

    private LivingEntity enemy;

    public DefendSummonerGoal(Mob mob) {
        super(mob, false);
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        if (!(Summons.findOwner(mob) instanceof ServerPlayer owner)) {
            return false;
        }
        enemy = null;
        if (isEnemy(owner, owner.getLastHurtByMob(), owner.getLastHurtByMobTimestamp())) {
            enemy = owner.getLastHurtByMob();
        } else if (isEnemy(owner, owner.getLastHurtMob(), owner.getLastHurtMobTimestamp())) {
            enemy = owner.getLastHurtMob();
        }
        return enemy != null;
    }

    private boolean isEnemy(ServerPlayer owner, LivingEntity target, int hitAt) {
        return target != null && target.isAlive() && target.level() == mob.level() && owner.tickCount - hitAt < MEMORY
                && mob.distanceToSqr(target) <= getFollowDistance() * getFollowDistance()
                && FriendlyMobs.mayTarget(target) && !SpellTargets.isProtected(owner, target) && canAttack(target, CONDITIONS);
    }

    @Override
    public void start() {
        targetMob = enemy;
        mob.setTarget(enemy);
        super.start();
    }
}
