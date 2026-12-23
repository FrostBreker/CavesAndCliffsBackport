package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.mixin.TridentEntityAccessor;
import fr.frostbreker.cavesandcliffs.util.BlockParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DirectionalBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

public class LightningRodBlock extends DirectionalBlock implements IWaterLoggable {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final int ACTIVATION_TICKS = 8;
    private static final int ATTRACTION_RANGE = 128;
    private static final VoxelShape Y_SHAPE = Block.box(6.0D, 0.0D, 6.0D, 10.0D, 16.0D, 10.0D);
    private static final VoxelShape Z_SHAPE = Block.box(6.0D, 6.0D, 0.0D, 10.0D, 10.0D, 16.0D);
    private static final VoxelShape X_SHAPE = Block.box(0.0D, 6.0D, 6.0D, 16.0D, 10.0D, 10.0D);

    public LightningRodBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(POWERED, false).setValue(WATERLOGGED, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getClickedFace())
                .setValue(WATERLOGGED, ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER);
    }

    @SuppressWarnings("deprecation")
    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, dir, other, world, pos, otherPos);
    }

    @SuppressWarnings("deprecation")
    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        switch (state.getValue(FACING).getAxis()) {
            case X: return X_SHAPE;
            case Z: return Z_SHAPE;
            default: return Y_SHAPE;
        }
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, IBlockReader world, BlockPos pos, Direction dir) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    /** The block the rod is attached to gets a strong signal. */
    @Override
    public int getDirectSignal(BlockState state, IBlockReader world, BlockPos pos, Direction dir) {
        return state.getValue(POWERED) && state.getValue(FACING) == dir ? 15 : 0;
    }

    /** Lightning powers the rod for 8 ticks. */
    public void onLightningStrike(BlockState state, World world, BlockPos pos) {
        world.setBlock(pos, state.setValue(POWERED, true), 3);
        this.updateNeighbours(state, world, pos);
        world.getBlockTicks().scheduleTick(pos, this, ACTIVATION_TICKS);
        BlockParticles.alongAxis(world, pos, state.getValue(FACING).getAxis(), 0.125D, ModParticles.ELECTRIC_SPARK.get(), 10, 19);
    }

    @Override
    public void tick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        if (state.getValue(POWERED)) {
            world.setBlock(pos, state.setValue(POWERED, false), 3);
            this.updateNeighbours(state, world, pos);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(BlockState state, World world, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            if (state.getValue(POWERED)) {
                this.updateNeighbours(state, world, pos);
            }
            super.onRemove(state, world, pos, newState, moving);
        }
    }

    /** A rod that comes from a piston or a structure must not stay powered. */
    @Override
    public void onPlace(BlockState state, World world, BlockPos pos, BlockState old, boolean moving) {
        if (!state.is(old.getBlock()) && state.getValue(POWERED) && !world.getBlockTicks().hasScheduledTick(pos, this)) {
            world.setBlock(pos, state.setValue(POWERED, false), 18);
        }
    }

    /** Sparks on the highest rod during a thunderstorm. */
    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
        if (world.isThundering() && world.random.nextInt(200) <= world.getGameTime() % 200L && pos.getY() == world.getHeight(Heightmap.Type.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1) {
            BlockParticles.alongAxis(world, pos, state.getValue(FACING).getAxis(), 0.125D, ModParticles.ELECTRIC_SPARK.get(), 1, 2);
        }
    }

    /** A trident with Channeling calls the lightning on the rod. */
    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        if (world.isClientSide || !world.isThundering() || !(projectile instanceof TridentEntity)
                || !EnchantmentHelper.hasChanneling(((TridentEntityAccessor) projectile).cavesandcliffs$getTridentItem())) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        if (world.canSeeSky(pos)) {
            LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
            bolt.moveTo(Vector3d.atBottomCenterOf(pos.above()));
            Entity owner = projectile.getOwner();
            bolt.setCause(owner instanceof ServerPlayerEntity ? (ServerPlayerEntity) owner : null);
            world.addFreshEntity(bolt);
            world.playSound(null, pos, SoundEvents.TRIDENT_THUNDER, SoundCategory.WEATHER, 5.0F, 1.0F);
        }
    }

    private void updateNeighbours(BlockState state, World world, BlockPos pos) {
        world.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }

    /**
     * Finds the closest rod that is the highest block of its column, in the loaded chunks around a strike.
     * Vanilla 1.17 uses a point of interest for this. Lightning is rare enough for a scan of the heightmaps.
     */
    @Nullable
    public static BlockPos findRod(ServerWorld world, BlockPos strike) {
        BlockPos best = null;
        double bestDistance = (double) ATTRACTION_RANGE * ATTRACTION_RANGE;
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int cx = (strike.getX() - ATTRACTION_RANGE) >> 4; cx <= (strike.getX() + ATTRACTION_RANGE) >> 4; cx++) {
            for (int cz = (strike.getZ() - ATTRACTION_RANGE) >> 4; cz <= (strike.getZ() + ATTRACTION_RANGE) >> 4; cz++) {
                Chunk chunk = world.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int i = 0; i < 256; i++) {
                    int x = (cx << 4) + (i & 15);
                    int z = (cz << 4) + (i >> 4);
                    cursor.set(x, chunk.getHeight(Heightmap.Type.WORLD_SURFACE, x, z), z);
                    double distance = cursor.distSqr(strike);
                    if (distance <= bestDistance && chunk.getBlockState(cursor).getBlock() instanceof LightningRodBlock) {
                        best = cursor.immutable();
                        bestDistance = distance;
                    }
                }
            }
        }
        return best;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, WATERLOGGED);
    }
}
