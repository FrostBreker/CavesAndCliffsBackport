package fr.frostbreker.cavesandcliffs.block;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Vanilla 1.17 glow lichen ({@code MultifaceBlock} + {@code GlowLichenBlock}): one flat layer per face,
 * placeable on any sturdy face, waterloggable, light 7, bone meal spreads it to a nearby face.
 */
public class GlowLichenBlock extends Block implements IGrowable, IWaterLoggable {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = ImmutableMap.<Direction, BooleanProperty>builder()
            .put(Direction.NORTH, BlockStateProperties.NORTH)
            .put(Direction.EAST, BlockStateProperties.EAST)
            .put(Direction.SOUTH, BlockStateProperties.SOUTH)
            .put(Direction.WEST, BlockStateProperties.WEST)
            .put(Direction.UP, BlockStateProperties.UP)
            .put(Direction.DOWN, BlockStateProperties.DOWN)
            .build();
    private static final Map<Direction, VoxelShape> SHAPE_BY_DIRECTION = new EnumMap<>(Direction.class);

    static {
        SHAPE_BY_DIRECTION.put(Direction.NORTH, Block.box(0, 0, 0, 16, 16, 1));
        SHAPE_BY_DIRECTION.put(Direction.SOUTH, Block.box(0, 0, 15, 16, 16, 16));
        SHAPE_BY_DIRECTION.put(Direction.WEST, Block.box(0, 0, 0, 1, 16, 16));
        SHAPE_BY_DIRECTION.put(Direction.EAST, Block.box(15, 0, 0, 16, 16, 16));
        SHAPE_BY_DIRECTION.put(Direction.UP, Block.box(0, 15, 0, 16, 16, 16));
        SHAPE_BY_DIRECTION.put(Direction.DOWN, Block.box(0, 0, 0, 16, 1, 16));
    }

    public GlowLichenBlock(Properties props) {
        super(props);
        BlockState state = this.stateDefinition.any().setValue(WATERLOGGED, false);
        for (BooleanProperty p : PROPERTY_BY_DIRECTION.values()) {
            state = state.setValue(p, false);
        }
        this.registerDefaultState(state);
    }

    /** Light level 7 when at least one face is present (vanilla {@code GlowLichenBlock.emission(7)}). */
    public static int lightLevel(BlockState state) {
        return hasAnyFace(state) ? 7 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
        PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    public static boolean hasFace(BlockState state, Direction dir) {
        BooleanProperty p = PROPERTY_BY_DIRECTION.get(dir);
        return state.hasProperty(p) && state.getValue(p);
    }

    private static boolean hasAnyFace(BlockState state) {
        for (Direction d : Direction.values()) {
            if (hasFace(state, d)) return true;
        }
        return false;
    }

    public static boolean canAttachTo(IBlockReader world, Direction dir, BlockPos pos, BlockState state) {
        return Block.isFaceFull(state.getCollisionShape(world, pos), dir.getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        VoxelShape shape = VoxelShapes.empty();
        for (Direction d : Direction.values()) {
            if (hasFace(state, d)) {
                shape = VoxelShapes.or(shape, SHAPE_BY_DIRECTION.get(d));
            }
        }
        return shape.isEmpty() ? VoxelShapes.block() : shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        boolean any = false;
        for (Direction d : Direction.values()) {
            if (hasFace(state, d)) {
                BlockPos adj = pos.relative(d);
                if (!canAttachTo(world, d, adj, world.getBlockState(adj))) {
                    return false;
                }
                any = true;
            }
        }
        return any;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbour, IWorld world, BlockPos pos, BlockPos neighbourPos) {
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        if (!hasAnyFace(state)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (hasFace(state, dir) && !canAttachTo(world, dir, neighbourPos, neighbour)) {
            BlockState removed = state.setValue(PROPERTY_BY_DIRECTION.get(dir), false);
            return hasAnyFace(removed) ? removed : removed.getFluidState().createLegacyBlock();
        }
        return state;
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockItemUseContext ctx) {
        if (ctx.getItemInHand().getItem() == this.asItem()) {
            for (Direction d : Direction.values()) {
                if (!hasFace(state, d)) return true;
            }
            return false;
        }
        return !hasAnyFace(state) || super.canBeReplaced(state, ctx);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        World world = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState existing = world.getBlockState(pos);
        for (Direction d : ctx.getNearestLookingDirections()) {
            BlockState placed = getStateForPlacement(existing, world, pos, d);
            if (placed != null) {
                return placed;
            }
        }
        return null;
    }

    public BlockState getStateForPlacement(BlockState existing, IBlockReader world, BlockPos pos, Direction dir) {
        if (!isValidStateForPlacement(world, existing, pos, dir)) {
            return null;
        }
        BlockState base;
        if (existing.is(this)) {
            base = existing;
        } else if (existing.getFluidState().getType() == Fluids.WATER && existing.getFluidState().isSource()) {
            base = this.defaultBlockState().setValue(WATERLOGGED, true);
        } else {
            base = this.defaultBlockState();
        }
        return base.setValue(PROPERTY_BY_DIRECTION.get(dir), true);
    }

    public boolean isValidStateForPlacement(IBlockReader world, BlockState existing, BlockPos pos, Direction dir) {
        if (hasFace(existing, dir)) {
            return false;
        }
        if (!existing.is(this) && !existing.isAir() && !(existing.is(Blocks.WATER) && existing.getFluidState().isSource())) {
            return false;
        }
        BlockPos adj = pos.relative(dir);
        return canAttachTo(world, dir, adj, world.getBlockState(adj));
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockReader world, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        BlockState out = state;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            out = out.setValue(PROPERTY_BY_DIRECTION.get(rot.rotate(d)), state.getValue(PROPERTY_BY_DIRECTION.get(d)));
        }
        return out;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState out = state;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            out = out.setValue(PROPERTY_BY_DIRECTION.get(mirror.mirror(d)), state.getValue(PROPERTY_BY_DIRECTION.get(d)));
        }
        return out;
    }

    // ---- bone meal spreading (vanilla MultifaceSpreader, default config) ----

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean client) {
        for (Direction face : Direction.values()) {
            if (hasFace(state, face) && !getSpreadTargets(world, pos, state, face).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        List<Direction> faces = new ArrayList<>();
        for (Direction d : Direction.values()) {
            if (hasFace(state, d)) faces.add(d);
        }
        Collections.shuffle(faces, rand);
        for (Direction face : faces) {
            if (this.spreadFromFace(world, rand, pos, state, face)) {
                return;
            }
        }
    }

    /** Adds one lichen face next to the given one. */
    public boolean spreadFromFace(ISeedReader world, Random rand, BlockPos pos, BlockState state, Direction face) {
        List<BlockPos[]> targets = this.getSpreadTargets(world, pos, state, face);
        if (targets.isEmpty()) {
            return false;
        }
        BlockPos[] target = targets.get(rand.nextInt(targets.size()));
        BlockState placed = this.getStateForPlacement(world.getBlockState(target[0]), world, target[0], Direction.from3DDataValue(target[1].getX()));
        return placed != null && world.setBlock(target[0], placed, 2);
    }

    /**
     * Spread targets for one existing face: same block other face (wrap inside), the neighbouring block
     * on the same plane, and the block around the corner (wrap around). Each entry is {pos, (faceId,0,0)}.
     */
    private List<BlockPos[]> getSpreadTargets(IBlockReader world, BlockPos pos, BlockState state, Direction face) {
        List<BlockPos[]> out = new ArrayList<>();
        for (Direction spread : Direction.values()) {
            if (spread.getAxis() == face.getAxis()) continue;
            // same position, the face we spread towards
            tryAdd(world, pos, spread, out);
            // neighbouring position, same face
            tryAdd(world, pos.relative(spread), face, out);
            // around the corner
            tryAdd(world, pos.relative(spread).relative(face), spread.getOpposite(), out);
        }
        return out;
    }

    private void tryAdd(IBlockReader world, BlockPos pos, Direction face, List<BlockPos[]> out) {
        BlockState existing = world.getBlockState(pos);
        if (isValidStateForPlacement(world, existing, pos, face)) {
            out.add(new BlockPos[]{pos, new BlockPos(face.get3DDataValue(), 0, 0)});
        }
    }
}
