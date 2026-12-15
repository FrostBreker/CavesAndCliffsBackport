package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Optional;
import java.util.Random;

/** Vanilla 1.17 big dripleaf stem. */
public class BigDripleafStemBlock extends HorizontalBlock implements IGrowable, IWaterLoggable {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    static final VoxelShape NORTH_SHAPE = Block.box(5, 0, 9, 11, 16, 15);
    static final VoxelShape SOUTH_SHAPE = Block.box(5, 0, 1, 11, 16, 7);
    static final VoxelShape EAST_SHAPE = Block.box(1, 0, 5, 7, 16, 11);
    static final VoxelShape WEST_SHAPE = Block.box(9, 0, 5, 15, 16, 11);

    public BigDripleafStemBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH));
    }

    static VoxelShape shapeFor(Direction dir) {
        switch (dir) {
            case SOUTH: return SOUTH_SHAPE;
            case EAST: return EAST_SHAPE;
            case WEST: return WEST_SHAPE;
            default: return NORTH_SHAPE;
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return shapeFor(state.getValue(FACING));
    }

    public static boolean place(IWorld world, BlockPos pos, FluidState fluid, Direction dir) {
        BlockState state = ModBlocks.BIG_DRIPLEAF_STEM.get().defaultBlockState()
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER && fluid.isSource()).setValue(FACING, dir);
        return world.setBlock(pos, state, 3);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.below());
        BlockState above = world.getBlockState(pos.above());
        return (below.is(this) || below.is(BigDripleafBlock.PLACEABLE)) && (above.is(this) || above.is(ModBlocks.BIG_DRIPLEAF.get()));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        if ((dir == Direction.DOWN || dir == Direction.UP) && !state.canSurvive(world, pos)) {
            world.getBlockTicks().scheduleTick(pos, this, 1);
        }
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, dir, other, world, pos, otherPos);
    }

    @Override
    public void tick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (!state.canSurvive(world, pos)) {
            world.destroyBlock(pos, true);
        }
    }

    private static Optional<BlockPos> leafPos(IBlockReader world, BlockPos pos) {
        BlockPos.Mutable m = pos.mutable();
        BlockState s;
        do {
            m.move(Direction.UP);
            s = world.getBlockState(m);
        } while (s.is(ModBlocks.BIG_DRIPLEAF_STEM.get()));
        return s.is(ModBlocks.BIG_DRIPLEAF.get()) ? Optional.of(m.immutable()) : Optional.empty();
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean client) {
        Optional<BlockPos> leaf = leafPos(world, pos);
        if (!leaf.isPresent()) return false;
        BlockPos above = leaf.get().above();
        return BigDripleafBlock.canPlaceAt(world, above, world.getBlockState(above));
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        leafPos(world, pos).ifPresent(leaf -> {
            BlockState leafState = world.getBlockState(leaf);
            ((BigDripleafBlock) leafState.getBlock()).performBonemeal(world, rand, leaf, leafState);
        });
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader world, BlockPos pos, BlockState state) {
        return new ItemStack(ModBlocks.BIG_DRIPLEAF.get());
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, FACING);
    }
}
