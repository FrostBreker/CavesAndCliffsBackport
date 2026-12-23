package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.PushReaction;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Grows amethyst buds on its faces, one stage at a time. */
public class BuddingAmethystBlock extends AmethystBlock {
    private static final Direction[] DIRECTIONS = Direction.values();

    public BuddingAmethystBlock(Properties props) {
        super(props);
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.DESTROY;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (rand.nextInt(5) != 0) {
            return;
        }
        Direction dir = DIRECTIONS[rand.nextInt(DIRECTIONS.length)];
        BlockPos target = pos.relative(dir);
        BlockState old = world.getBlockState(target);
        Block next = null;
        if (canClusterGrowAtState(old)) {
            next = ModBlocks.SMALL_AMETHYST_BUD.get();
        } else if (old.getBlock() instanceof AmethystClusterBlock && old.getValue(AmethystClusterBlock.FACING) == dir) {
            if (old.is(ModBlocks.SMALL_AMETHYST_BUD.get())) {
                next = ModBlocks.MEDIUM_AMETHYST_BUD.get();
            } else if (old.is(ModBlocks.MEDIUM_AMETHYST_BUD.get())) {
                next = ModBlocks.LARGE_AMETHYST_BUD.get();
            } else if (old.is(ModBlocks.LARGE_AMETHYST_BUD.get())) {
                next = ModBlocks.AMETHYST_CLUSTER.get();
            }
        }
        if (next != null) {
            world.setBlockAndUpdate(target, next.defaultBlockState().setValue(AmethystClusterBlock.FACING, dir)
                    .setValue(AmethystClusterBlock.WATERLOGGED, old.getFluidState().getType() == Fluids.WATER));
        }
    }

    public static boolean canClusterGrowAtState(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8;
    }
}
