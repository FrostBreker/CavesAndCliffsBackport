package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.PushReaction;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

public class BuddingAmethystBlock extends Block {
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
        if (rand.nextInt(5) == 0) {
            Direction dir = DIRECTIONS[rand.nextInt(DIRECTIONS.length)];
            BlockPos targetPos = pos.relative(dir);
            BlockState targetState = world.getBlockState(targetPos);
            Block next = null;
            if (targetState.isAir()) {
                next = ModBlocks.SMALL_AMETHYST_BUD.get();
            } else if (targetState.is(ModBlocks.SMALL_AMETHYST_BUD.get()) && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
                next = ModBlocks.MEDIUM_AMETHYST_BUD.get();
            } else if (targetState.is(ModBlocks.MEDIUM_AMETHYST_BUD.get()) && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
                next = ModBlocks.LARGE_AMETHYST_BUD.get();
            } else if (targetState.is(ModBlocks.LARGE_AMETHYST_BUD.get()) && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
                next = ModBlocks.AMETHYST_CLUSTER.get();
            }
            if (next != null) {
                world.setBlockAndUpdate(targetPos, next.defaultBlockState().setValue(AmethystClusterBlock.FACING, dir));
            }
        }
    }
}
