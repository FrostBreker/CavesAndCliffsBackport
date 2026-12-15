package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

public class AzaleaBlock extends BushBlock implements IGrowable {
    private static final VoxelShape SHAPE = VoxelShapes.or(
            Block.box(0, 8, 0, 16, 16, 16),
            Block.box(6, 0, 6, 10, 8, 10)
    );

    public AzaleaBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader world, BlockPos pos) {
        return state.is(Blocks.CLAY) || state.is(ModBlocks.MOSS_BLOCK.get()) || state.is(ModBlocks.ROOTED_DIRT.get()) || super.mayPlaceOn(state, world, pos);
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return rand.nextFloat() < 0.45F;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        growAzaleaTree(world, rand, pos);
    }

    public static void growAzaleaTree(ServerWorld world, Random rand, BlockPos pos) {
        int height = 4 + rand.nextInt(2);
        world.setBlockAndUpdate(pos.below(), ModBlocks.ROOTED_DIRT.get().defaultBlockState());
        for (int y = 0; y < height; y++) {
            world.setBlockAndUpdate(pos.above(y), Blocks.OAK_LOG.defaultBlockState());
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = height - 1; dy <= height + 1; dy++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2 && rand.nextBoolean()) continue;
                    if (dy == height + 1 && (Math.abs(dx) > 1 || Math.abs(dz) > 1)) continue;
                    BlockPos lp = pos.offset(dx, dy, dz);
                    if (world.getBlockState(lp).isAir()) {
                        Block leaf = rand.nextInt(4) == 0 ? ModBlocks.FLOWERING_AZALEA_LEAVES.get() : ModBlocks.AZALEA_LEAVES.get();
                        world.setBlockAndUpdate(lp, leaf.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false));
                    }
                }
            }
        }
    }
}
