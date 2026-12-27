package isensehostility.enchantable_staffs.compat;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.PushReaction;

/**
 * The parts of the Minecraft API that differ between the 26.x versions, for Minecraft 26.4.
 * Every version folder (common/src/mc26.*) has its own copy of this class with the same members;
 * versions/<mc>.properties picks the folder. Keep them in step.
 */
public final class Compat {
    public static final EntityType<Drowned> DROWNED = EntityTypes.DROWNED;
    public static final EntityType<LightningBolt> LIGHTNING_BOLT = EntityTypes.LIGHTNING_BOLT;
    public static final EntityType<SkeletonHorse> SKELETON_HORSE = EntityTypes.SKELETON_HORSE;
    public static final EntityType<Vex> VEX = EntityTypes.VEX;
    public static final EntityType<Villager> VILLAGER = EntityTypes.VILLAGER;
    public static final EntityType<Zombie> ZOMBIE = EntityTypes.ZOMBIE;

    private Compat() {
    }

    /** Block properties whose names changed: sounds like glass, as ice does, and pistons can't move it. */
    public static BlockBehaviour.Properties glassAndImmovable(BlockBehaviour.Properties properties) {
        return properties.sound(BlockSoundSets.GLASS).pushReaction(PushReaction.IMMOVEABLE);
    }

    /** Whether {@code container} (a waterloggable block, say) can take a source block of {@code fluid}. */
    public static boolean canPlaceLiquid(LiquidBlockContainer container, LivingEntity entity, BlockGetter level, BlockPos pos, BlockState state, FlowingFluid fluid) {
        return container.canPlaceLiquid(entity, level, pos, state, fluid.defaultFluidState());
    }

    /** Drops {@code stack} at the player's feet, as when their inventory is full. */
    public static void drop(ServerPlayer player, ItemStack stack) {
        player.drop(stack, false, Prediction.SERVER_ONLY);
    }

    /** A whole-number command argument of at least {@code min} (vanilla's wrapper: 26.4 refuses plain Brigadier argument types). */
    public static ArgumentType<Integer> integerArgument(int min) {
        return IntegerArgument.integer(min);
    }

    public static int getInteger(CommandContext<?> context, String name) {
        return IntegerArgument.getInteger(context, name);
    }
}
