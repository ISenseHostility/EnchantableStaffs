package isensehostility.enchantable_staffs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What Ice Wall is made of. It melts without a trace after {@link #DURATION} ticks and drops nothing.
 * <p>
 * The melting is a scheduled block tick, which the chunk saves: a wall also melts when its chunk was
 * unloaded or the server restarted in between.
 */
public class ConjuredIceBlock extends Block {
    public static final int DURATION = 200;
    /** Blocks melt up to this many ticks apart, so a wall crumbles instead of blinking out. */
    private static final int SPREAD = 10;

    public ConjuredIceBlock(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, DURATION + level.getRandom().nextInt(SPREAD));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
        level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4, 0.3D, 0.3D, 0.3D, 0.02D);
    }

    /** For ice that was put there without onPlace (by a world editor, say) and so has no melting scheduled. */
    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, DURATION);
        }
    }
}
