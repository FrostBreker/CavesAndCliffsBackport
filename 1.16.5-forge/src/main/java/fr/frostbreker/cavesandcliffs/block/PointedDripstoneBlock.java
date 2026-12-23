package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.mixin.FallingBlockEntityAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

/**
 * Vanilla 1.17 pointed dripstone: thickness from neighbours, stalactites fall when unsupported,
 * grow under a dripstone block with water above, drip and fill cauldrons below.
 */
public class PointedDripstoneBlock extends Block implements IWaterLoggable {
    public static final DamageSource FALLING_STALACTITE = new DamageSource("fallingStalactite");
    public static final DamageSource STALAGMITE = new DamageSource("stalagmite").bypassArmor();
    private static final ThreadLocal<Entity> IMPALED = new ThreadLocal<>();
    public static final DirectionProperty TIP_DIRECTION = DirectionProperty.create("vertical_direction", Direction.UP, Direction.DOWN);
    public static final EnumProperty<DripstoneThickness> THICKNESS = EnumProperty.create("thickness", DripstoneThickness.class);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final float WATER_CAULDRON_CHANCE = 0.17578125F;
    private static final float LAVA_CAULDRON_CHANCE = 0.05859375F;
    private static final float GROWTH_CHANCE = 0.011F;
    private static final int MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE = 11;
    private static final int MAX_GROWTH_LENGTH = 7;
    private static final int MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING = 10;
    private static final VoxelShape TIP_MERGE_SHAPE = Block.box(5, 0, 5, 11, 16, 11);
    private static final VoxelShape TIP_SHAPE_UP = Block.box(5, 0, 5, 11, 11, 11);
    private static final VoxelShape TIP_SHAPE_DOWN = Block.box(5, 5, 5, 11, 16, 11);
    private static final VoxelShape FRUSTUM_SHAPE = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape MIDDLE_SHAPE = Block.box(3, 0, 3, 13, 16, 13);
    private static final VoxelShape BASE_SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public PointedDripstoneBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(TIP_DIRECTION, Direction.UP).setValue(THICKNESS, DripstoneThickness.TIP).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(TIP_DIRECTION, THICKNESS, WATERLOGGED);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        return isValidPlacement(world, pos, state.getValue(TIP_DIRECTION));
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        if (dir != Direction.UP && dir != Direction.DOWN) {
            return state;
        }
        Direction tip = state.getValue(TIP_DIRECTION);
        if (tip == Direction.DOWN && world.getBlockTicks().hasScheduledTick(pos, this)) {
            return state;
        }
        if (dir == tip.getOpposite() && !this.canSurvive(state, world, pos)) {
            world.getBlockTicks().scheduleTick(pos, this, tip == Direction.DOWN ? 2 : 1);
            return state;
        }
        boolean merge = state.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE;
        return state.setValue(THICKNESS, calculateThickness(world, pos, tip, merge));
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!world.isClientSide && projectile instanceof TridentEntity && projectile.getDeltaMovement().length() > 0.6D) {
            world.destroyBlock(pos, true);
        }
    }

    @Override
    public void fallOn(World world, BlockPos pos, Entity entity, float distance) {
        BlockState state = world.getBlockState(pos);
        if (state.is(this) && state.getValue(TIP_DIRECTION) == Direction.UP && state.getValue(THICKNESS) == DripstoneThickness.TIP) {
            IMPALED.set(entity);
            try {
                entity.causeFallDamage(distance + 2.0F, 2.0F);
            } finally {
                IMPALED.remove();
            }
        } else {
            super.fallOn(world, pos, entity, distance);
        }
    }

    public static boolean isFallingOnStalagmite(Entity entity) {
        return IMPALED.get() == entity;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
        if (canDrip(state) && rand.nextFloat() <= 0.12F) {
            Fluid fluid = dripFluid(world, fluidAboveStalactite(world, pos, state));
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 1 - 0.6875D - 0.0625D;
            double z = pos.getZ() + 0.5D;
            world.addParticle(fluid == Fluids.LAVA ? ModParticles.DRIPPING_DRIPSTONE_LAVA.get() : ModParticles.DRIPPING_DRIPSTONE_WATER.get(), x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (isStalagmite(state) && !this.canSurvive(state, world, pos)) {
            world.destroyBlock(pos, true);
        } else {
            spawnFallingStalactite(state, world, pos);
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        maybeFillCauldron(state, world, pos, rand.nextFloat());
        if (rand.nextFloat() < GROWTH_CHANCE && isStalactiteStartPos(state, world, pos)) {
            growStalactiteOrStalagmiteIfPossible(state, world, pos, rand);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        World world = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        PlayerEntity player = ctx.getPlayer();
        Direction looking = player == null || player.getViewXRot(1.0F) >= 0.0F ? Direction.DOWN : Direction.UP;
        Direction tip = calculateTipDirection(world, pos, looking.getOpposite());
        if (tip == null) {
            return null;
        }
        boolean merge = !ctx.isSecondaryUseActive();
        return this.defaultBlockState().setValue(TIP_DIRECTION, tip)
                .setValue(THICKNESS, calculateThickness(world, pos, tip, merge))
                .setValue(WATERLOGGED, world.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, IBlockReader world, BlockPos pos) {
        return net.minecraft.util.math.shapes.VoxelShapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        switch (state.getValue(THICKNESS)) {
            case TIP_MERGE: return TIP_MERGE_SHAPE;
            case TIP: return state.getValue(TIP_DIRECTION) == Direction.DOWN ? TIP_SHAPE_DOWN : TIP_SHAPE_UP;
            case FRUSTUM: return FRUSTUM_SHAPE;
            case MIDDLE: return MIDDLE_SHAPE;
            default: return BASE_SHAPE;
        }
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader world, BlockPos pos, PathType type) {
        return false;
    }

    private static void spawnFallingStalactite(BlockState state, ServerWorld world, BlockPos pos) {
        BlockPos.Mutable m = pos.mutable();
        BlockState current = state;
        while (isStalactite(current)) {
            FallingBlockEntity falling = new FallingBlockEntity(world, m.getX() + 0.5D, m.getY(), m.getZ() + 0.5D, current);
            if (isTip(current, true)) {
                falling.setHurtsEntities(true);
                // A longer stalactite hurts more: 6 damage or more for each block it falls, up to 40.
                ((FallingBlockEntityAccessor) falling).cavesandcliffs$setFallDamageAmount(Math.max(1 + pos.getY() - m.getY(), 6));
            }
            world.setBlock(m, current.getFluidState().createLegacyBlock(), 3);
            // With a time of 0 the entity expects its block at this place, and it disappears without it.
            falling.time = 1;
            world.addFreshEntity(falling);
            if (isTip(current, true)) {
                break;
            }
            m.move(Direction.DOWN);
            current = world.getBlockState(m);
        }
    }

    public static void growStalactiteOrStalagmiteIfPossible(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        BlockState above = world.getBlockState(pos.above(1));
        BlockState above2 = world.getBlockState(pos.above(2));
        if (canGrow(above, above2)) {
            BlockPos tip = findTip(state, world, pos, MAX_GROWTH_LENGTH, false);
            if (tip != null) {
                BlockState tipState = world.getBlockState(tip);
                if (canDrip(tipState) && canTipGrow(tipState, world, tip)) {
                    if (rand.nextBoolean()) {
                        grow(world, tip, Direction.DOWN);
                    } else {
                        growStalagmiteBelow(world, tip);
                    }
                }
            }
        }
    }

    private static void growStalagmiteBelow(ServerWorld world, BlockPos pos) {
        BlockPos.Mutable m = pos.mutable();
        for (int i = 0; i < MAX_STALAGMITE_SEARCH_RANGE_WHEN_GROWING; i++) {
            m.move(Direction.DOWN);
            BlockState state = world.getBlockState(m);
            if (!state.getFluidState().isEmpty()) {
                return;
            }
            if (isUnmergedTipWithDirection(state, Direction.UP) && canTipGrow(state, world, m)) {
                grow(world, m, Direction.UP);
                return;
            }
            if (isValidPlacement(world, m, Direction.UP) && !world.isWaterAt(m.below())) {
                grow(world, m.below(), Direction.UP);
                return;
            }
        }
    }

    private static void grow(ServerWorld world, BlockPos pos, Direction dir) {
        BlockPos next = pos.relative(dir);
        BlockState state = world.getBlockState(next);
        if (isUnmergedTipWithDirection(state, dir.getOpposite())) {
            createMergedTips(state, world, next);
        } else if (state.isAir() || state.is(Blocks.WATER)) {
            createDripstone(world, next, dir, DripstoneThickness.TIP);
        }
    }

    private static void createDripstone(IWorld world, BlockPos pos, Direction dir, DripstoneThickness thickness) {
        BlockState state = ModBlocks.POINTED_DRIPSTONE.get().defaultBlockState().setValue(TIP_DIRECTION, dir).setValue(THICKNESS, thickness)
                .setValue(WATERLOGGED, world.getFluidState(pos).getType() == Fluids.WATER);
        world.setBlock(pos, state, 3);
    }

    private static void createMergedTips(BlockState state, IWorld world, BlockPos pos) {
        BlockPos up;
        BlockPos down;
        if (state.getValue(TIP_DIRECTION) == Direction.UP) {
            up = pos;
            down = pos.above();
        } else {
            down = pos;
            up = pos.below();
        }
        createDripstone(world, down, Direction.DOWN, DripstoneThickness.TIP_MERGE);
        createDripstone(world, up, Direction.UP, DripstoneThickness.TIP_MERGE);
    }

    private static BlockPos findTip(BlockState state, IWorld world, BlockPos pos, int max, boolean includeMerged) {
        if (isTip(state, includeMerged)) {
            return pos;
        }
        Direction dir = state.getValue(TIP_DIRECTION);
        BlockPos.Mutable m = pos.mutable();
        for (int i = 0; i < max; i++) {
            m.move(dir);
            BlockState next = world.getBlockState(m);
            if (!isPointedDripstoneWithDirection(next, dir)) {
                return null;
            }
            if (isTip(next, includeMerged)) {
                return m.immutable();
            }
        }
        return null;
    }

    private static Direction calculateTipDirection(IWorldReader world, BlockPos pos, Direction dir) {
        if (isValidPlacement(world, pos, dir)) return dir;
        if (isValidPlacement(world, pos, dir.getOpposite())) return dir.getOpposite();
        return null;
    }

    private static DripstoneThickness calculateThickness(IWorldReader world, BlockPos pos, Direction dir, boolean merge) {
        Direction opposite = dir.getOpposite();
        BlockState front = world.getBlockState(pos.relative(dir));
        if (isPointedDripstoneWithDirection(front, opposite)) {
            return !merge && front.getValue(THICKNESS) != DripstoneThickness.TIP_MERGE ? DripstoneThickness.TIP : DripstoneThickness.TIP_MERGE;
        }
        if (!isPointedDripstoneWithDirection(front, dir)) {
            return DripstoneThickness.TIP;
        }
        DripstoneThickness frontThickness = front.getValue(THICKNESS);
        if (frontThickness != DripstoneThickness.TIP && frontThickness != DripstoneThickness.TIP_MERGE) {
            BlockState back = world.getBlockState(pos.relative(opposite));
            return !isPointedDripstoneWithDirection(back, dir) ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
        }
        return DripstoneThickness.FRUSTUM;
    }

    public static boolean canDrip(BlockState state) {
        return isStalactite(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP && !state.getValue(WATERLOGGED);
    }

    private static boolean canTipGrow(BlockState state, ServerWorld world, BlockPos pos) {
        Direction dir = state.getValue(TIP_DIRECTION);
        BlockPos next = pos.relative(dir);
        BlockState nextState = world.getBlockState(next);
        if (!nextState.getFluidState().isEmpty()) {
            return false;
        }
        return nextState.isAir() || isUnmergedTipWithDirection(nextState, dir.getOpposite());
    }

    private static boolean isValidPlacement(IWorldReader world, BlockPos pos, Direction dir) {
        BlockPos behind = pos.relative(dir.getOpposite());
        BlockState state = world.getBlockState(behind);
        return state.isFaceSturdy(world, behind, dir) || isPointedDripstoneWithDirection(state, dir);
    }

    private static boolean isTip(BlockState state, boolean includeMerged) {
        if (!state.is(ModBlocks.POINTED_DRIPSTONE.get())) return false;
        DripstoneThickness t = state.getValue(THICKNESS);
        return t == DripstoneThickness.TIP || includeMerged && t == DripstoneThickness.TIP_MERGE;
    }

    private static boolean isUnmergedTipWithDirection(BlockState state, Direction dir) {
        return isTip(state, false) && state.getValue(TIP_DIRECTION) == dir;
    }

    private static boolean isStalactite(BlockState state) {
        return isPointedDripstoneWithDirection(state, Direction.DOWN);
    }

    private static boolean isStalagmite(BlockState state) {
        return isPointedDripstoneWithDirection(state, Direction.UP);
    }

    private static boolean isStalactiteStartPos(BlockState state, IWorldReader world, BlockPos pos) {
        return isStalactite(state) && !world.getBlockState(pos.above()).is(state.getBlock());
    }

    private static boolean isPointedDripstoneWithDirection(BlockState state, Direction dir) {
        return state.is(ModBlocks.POINTED_DRIPSTONE.get()) && state.getValue(TIP_DIRECTION) == dir;
    }

    private static boolean canGrow(BlockState dripstone, BlockState water) {
        return dripstone.is(ModBlocks.DRIPSTONE_BLOCK.get()) && water.is(Blocks.WATER) && water.getFluidState().isSource();
    }

    /** The fluid above the block that holds the stalactite column. */
    private static Fluid fluidAboveStalactite(World world, BlockPos pos, BlockState state) {
        if (!isStalactite(state)) return Fluids.EMPTY;
        BlockPos.Mutable m = pos.mutable();
        for (int i = 0; i < MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE; i++) {
            m.move(Direction.UP);
            if (!isStalactite(world.getBlockState(m))) {
                return world.getFluidState(m.above()).getType();
            }
        }
        return Fluids.EMPTY;
    }

    private static Fluid dripFluid(World world, Fluid fluid) {
        if (fluid == Fluids.EMPTY) {
            return world.dimensionType().ultraWarm() ? Fluids.LAVA : Fluids.WATER;
        }
        return fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA ? Fluids.LAVA : Fluids.WATER;
    }

    /** Vanilla {@code maybeFillCauldron}: 17.6 % for water, 5.9 % for lava, per random tick of the column start. */
    private static void maybeFillCauldron(BlockState state, ServerWorld world, BlockPos pos, float roll) {
        if (roll > WATER_CAULDRON_CHANCE && roll > LAVA_CAULDRON_CHANCE) return;
        if (!isStalactiteStartPos(state, world, pos)) return;
        Fluid fluid = fluidAboveStalactite(world, pos, state);
        float chance;
        if (fluid == Fluids.WATER) {
            chance = WATER_CAULDRON_CHANCE;
        } else if (fluid == Fluids.LAVA) {
            chance = LAVA_CAULDRON_CHANCE;
        } else {
            return;
        }
        if (roll >= chance) return;
        BlockPos tip = findTip(state, world, pos, MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE, false);
        if (tip == null) return;
        BlockPos cauldron = findFillableCauldronBelow(world, tip, fluid);
        if (cauldron == null) return;
        BlockState cauldronState = world.getBlockState(cauldron);
        if (fluid == Fluids.WATER) {
            int level = cauldronState.getValue(CauldronBlock.LEVEL);
            world.setBlockAndUpdate(cauldron, cauldronState.setValue(CauldronBlock.LEVEL, level + 1));
            world.playSound(null, cauldron, ModSounds.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON.get(), SoundCategory.BLOCKS, 2.0F, 0.9F + world.random.nextFloat() * 0.2F);
        } else {
            world.setBlockAndUpdate(cauldron, ModBlocks.LAVA_CAULDRON.get().defaultBlockState());
            world.playSound(null, cauldron, ModSounds.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON.get(), SoundCategory.BLOCKS, 2.0F, 0.9F + world.random.nextFloat() * 0.2F);
        }
    }

    private static BlockPos findFillableCauldronBelow(World world, BlockPos tip, Fluid fluid) {
        BlockPos.Mutable m = tip.mutable();
        for (int i = 0; i < MAX_SEARCH_LENGTH_WHEN_CHECKING_DRIP_TYPE; i++) {
            m.move(Direction.DOWN);
            BlockState state = world.getBlockState(m);
            if (state.is(Blocks.CAULDRON)) {
                int level = state.getValue(CauldronBlock.LEVEL);
                boolean fillable = fluid == Fluids.WATER ? level < 3 : level == 0;
                return fillable ? m.immutable() : null;
            }
            if (!state.isAir() && !state.getCollisionShape(world, m).isEmpty()) {
                return null;
            }
            if (!state.getFluidState().isEmpty()) {
                return null;
            }
        }
        return null;
    }
}
