package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.world.feature.AzaleaTree;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.Random;

/** Vanilla 1.17 azalea: bone meal makes an azalea tree 45 % of the time. */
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
        return state.is(Blocks.CLAY) || super.mayPlaceOn(state, world, pos);
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean isClient) {
        return world.getFluidState(pos.above()).isEmpty();
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return world.random.nextFloat() < 0.45D;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        if (!ForgeEventFactory.saplingGrowTree(world, rand, pos)) {
            return;
        }
        world.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
        if (!AzaleaTree.place(world, rand, pos)) {
            world.setBlock(pos, state, 4);
        }
    }
}
