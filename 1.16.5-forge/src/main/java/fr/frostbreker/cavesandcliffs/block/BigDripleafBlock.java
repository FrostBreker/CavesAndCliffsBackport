package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tags.ITag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/** Vanilla 1.17 big dripleaf: tilts under entities, resets on redstone, grows taller with bone meal. */
public class BigDripleafBlock extends HorizontalBlock implements IGrowable, IWaterLoggable {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Tilt> TILT = EnumProperty.create("tilt", Tilt.class);
    public static final ITag.INamedTag<Block> PLACEABLE = BlockTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "big_dripleaf_placeable"));
    private static final Map<Tilt, VoxelShape> LEAF_SHAPES = new EnumMap<>(Tilt.class);
    private static final VoxelShape STEM_SLICER = Block.box(0, 13, 0, 16, 16, 16);

    static {
        LEAF_SHAPES.put(Tilt.NONE, Block.box(0, 11, 0, 16, 15, 16));
        LEAF_SHAPES.put(Tilt.UNSTABLE, Block.box(0, 11, 0, 16, 15, 16));
        LEAF_SHAPES.put(Tilt.PARTIAL, Block.box(0, 11, 0, 16, 13, 16));
        LEAF_SHAPES.put(Tilt.FULL, VoxelShapes.empty());
    }

    public BigDripleafBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH).setValue(TILT, Tilt.NONE));
    }

    /** Vanilla {@code placeWithRandomHeight}: a stem of 0 to 4 blocks below a leaf, stopped by obstacles. */
    public static void placeWithRandomHeight(IWorld world, Random rand, BlockPos pos, Direction dir) {
        int height = 2 + rand.nextInt(4); // UniformInt 2..5
        BlockPos.Mutable m = pos.mutable();
        int free = 0;
        while (free < height && canPlaceAt(world, m, world.getBlockState(m))) {
            free++;
            m.move(Direction.UP);
        }
        int top = pos.getY() + free - 1;
        m.setY(pos.getY());
        while (m.getY() < top) {
            BigDripleafStemBlock.place(world, m, world.getFluidState(m), dir);
            m.move(Direction.UP);
        }
        place(world, m, world.getFluidState(m), dir);
    }

    private static boolean canReplace(BlockState state) {
        return state.isAir() || state.is(net.minecraft.block.Blocks.WATER) || state.is(ModBlocks.SMALL_DRIPLEAF.get());
    }

    static boolean canPlaceAt(IBlockReader world, BlockPos pos, BlockState state) {
        return !World.isOutsideBuildHeight(pos) && canReplace(state);
    }

    private static boolean place(IWorld world, BlockPos pos, FluidState fluid, Direction dir) {
        BlockState state = ModBlocks.BIG_DRIPLEAF.get().defaultBlockState()
                .setValue(WATERLOGGED, fluid.getType() == Fluids.WATER && fluid.isSource()).setValue(FACING, dir);
        return world.setBlock(pos, state, 3);
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        this.setTiltAndScheduleTick(state, world, hit.getBlockPos(), Tilt.FULL, ModSounds.BIG_DRIPLEAF_TILT_DOWN.get());
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.below());
        return below.is(this) || below.is(ModBlocks.BIG_DRIPLEAF_STEM.get()) || below.is(PLACEABLE);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        if (dir == Direction.DOWN && !state.canSurvive(world, pos)) {
            return net.minecraft.block.Blocks.AIR.defaultBlockState();
        }
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return dir == Direction.UP && other.is(this)
                ? ModBlocks.BIG_DRIPLEAF_STEM.get().defaultBlockState().setValue(BigDripleafStemBlock.WATERLOGGED, state.getValue(WATERLOGGED)).setValue(BigDripleafStemBlock.FACING, state.getValue(FACING))
                : super.updateShape(state, dir, other, world, pos, otherPos);
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean client) {
        BlockState above = world.getBlockState(pos.above());
        return canReplace(above);
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        BlockPos above = pos.above();
        BlockState aboveState = world.getBlockState(above);
        if (canPlaceAt(world, above, aboveState)) {
            Direction dir = state.getValue(FACING);
            BigDripleafStemBlock.place(world, pos, state.getFluidState(), dir);
            place(world, above, aboveState.getFluidState(), dir);
        }
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClientSide && state.getValue(TILT) == Tilt.NONE && canEntityTilt(pos, entity) && !world.hasNeighborSignal(pos)) {
            this.setTiltAndScheduleTick(state, world, pos, Tilt.UNSTABLE, null);
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (world.hasNeighborSignal(pos)) {
            resetTilt(state, world, pos);
            return;
        }
        Tilt tilt = state.getValue(TILT);
        if (tilt == Tilt.UNSTABLE) {
            this.setTiltAndScheduleTick(state, world, pos, Tilt.PARTIAL, ModSounds.BIG_DRIPLEAF_TILT_DOWN.get());
        } else if (tilt == Tilt.PARTIAL) {
            this.setTiltAndScheduleTick(state, world, pos, Tilt.FULL, ModSounds.BIG_DRIPLEAF_TILT_DOWN.get());
        } else if (tilt == Tilt.FULL) {
            resetTilt(state, world, pos);
        }
    }

    @Override
    public void neighborChanged(BlockState state, World world, BlockPos pos, Block block, BlockPos fromPos, boolean moving) {
        if (world.hasNeighborSignal(pos)) {
            resetTilt(state, world, pos);
        }
    }

    private static void playTiltSound(World world, BlockPos pos, SoundEvent sound) {
        float pitch = 0.8F + world.random.nextFloat() * 0.4F; // UniformFloat 0.8..1.2
        world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, pitch);
    }

    private static boolean canEntityTilt(BlockPos pos, Entity entity) {
        return entity.isOnGround() && entity.position().y > pos.getY() + 0.6875F;
    }

    private void setTiltAndScheduleTick(BlockState state, World world, BlockPos pos, Tilt tilt, SoundEvent sound) {
        setTilt(state, world, pos, tilt);
        if (sound != null) {
            playTiltSound(world, pos, sound);
        }
        int delay = tilt == Tilt.UNSTABLE || tilt == Tilt.PARTIAL ? 10 : tilt == Tilt.FULL ? 100 : -1;
        if (delay != -1) {
            world.getBlockTicks().scheduleTick(pos, this, delay);
        }
    }

    private static void resetTilt(BlockState state, World world, BlockPos pos) {
        setTilt(state, world, pos, Tilt.NONE);
        if (state.getValue(TILT) != Tilt.NONE) {
            playTiltSound(world, pos, ModSounds.BIG_DRIPLEAF_TILT_UP.get());
        }
    }

    private static void setTilt(BlockState state, World world, BlockPos pos, Tilt tilt) {
        world.setBlock(pos, state.setValue(TILT, tilt), 2);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return LEAF_SHAPES.get(state.getValue(TILT));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        VoxelShape stem = VoxelShapes.join(BigDripleafStemBlock.shapeFor(state.getValue(FACING)), STEM_SLICER, net.minecraft.util.math.shapes.IBooleanFunction.ONLY_FIRST);
        return VoxelShapes.or(LEAF_SHAPES.get(state.getValue(TILT)), stem);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        BlockState below = ctx.getLevel().getBlockState(ctx.getClickedPos().below());
        FluidState fluid = ctx.getLevel().getFluidState(ctx.getClickedPos());
        boolean continues = below.is(this) || below.is(ModBlocks.BIG_DRIPLEAF_STEM.get());
        return this.defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER)
                .setValue(FACING, continues ? below.getValue(FACING) : ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, FACING, TILT);
    }
}
