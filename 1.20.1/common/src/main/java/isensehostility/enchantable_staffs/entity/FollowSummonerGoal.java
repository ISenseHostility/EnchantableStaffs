package isensehostility.enchantable_staffs.entity;

import isensehostility.enchantable_staffs.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/**
 * Keeps a summon near the player who summoned it, like a tamed wolf: it walks (or flies) back
 * when it strays too far and has nothing to fight, and catches up by teleporting when it's far behind.
 */
public class FollowSummonerGoal extends Goal {
    private static final double START_DISTANCE = 10.0D;
    private static final double STOP_DISTANCE = 4.0D;
    private static final double TELEPORT_DISTANCE = 24.0D;
    private static final int[] TELEPORT_HEIGHTS = {0, 1, -1};

    private final Mob mob;
    private Player owner;
    private int timeToRecalcPath;

    public FollowSummonerGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!ModConfig.get().summons.follow || mob.getTarget() != null || mob.isPassenger() || mob.isLeashed()) {
            return false;
        }
        Player player = Summons.findOwner(mob);
        if (player == null || mob.distanceToSqr(player) < START_DISTANCE * START_DISTANCE) {
            return false;
        }
        owner = player;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return owner != null && owner.isAlive() && owner.level() == mob.level() && mob.getTarget() == null
                && mob.distanceToSqr(owner) > STOP_DISTANCE * STOP_DISTANCE
                && (mob instanceof Vex || !mob.getNavigation().isDone());
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
    }

    @Override
    public void stop() {
        owner = null;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        mob.getLookControl().setLookAt(owner, 10.0F, mob.getMaxHeadXRot());
        if (--timeToRecalcPath > 0) {
            return;
        }
        timeToRecalcPath = adjustedTickDelay(10);
        if (mob.distanceToSqr(owner) > TELEPORT_DISTANCE * TELEPORT_DISTANCE && teleportNear(owner)) {
            return;
        }
        if (mob instanceof Vex vex) {
            vex.setBoundOrigin(owner.blockPosition());
            vex.getMoveControl().setWantedPosition(owner.getX(), owner.getEyeY(), owner.getZ(), 1.0D);
        } else {
            mob.getNavigation().moveTo(owner, 1.2D);
        }
    }

    /**
     * Tries a few spots around the owner with room for the mob and (unless it flies) ground under it,
     * each at the owner's height, one block up and one block down.
     */
    private boolean teleportNear(Player owner) {
        RandomSource random = mob.getRandom();
        BlockPos center = owner.blockPosition();
        for (int attempt = 0; attempt < 10; attempt++) {
            int dx = random.nextIntBetweenInclusive(-3, 3);
            int dz = random.nextIntBetweenInclusive(-3, 3);
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
                continue; // not on top of the owner
            }
            for (int dy : TELEPORT_HEIGHTS) {
                if (tryTeleport(center.offset(dx, dy, dz))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryTeleport(BlockPos pos) {
        BlockPos below = pos.below();
        boolean ground = mob instanceof Vex || !mob.level().getBlockState(below).getCollisionShape(mob.level(), below).isEmpty();
        double x = pos.getX() + 0.5D;
        double z = pos.getZ() + 0.5D;
        if (!ground || !mob.level().noCollision(mob, mob.getBoundingBox().move(x - mob.getX(), pos.getY() - mob.getY(), z - mob.getZ()))) {
            return false;
        }
        mob.moveTo(x, pos.getY(), z, mob.getYRot(), mob.getXRot());
        mob.getNavigation().stop();
        return true;
    }
}
