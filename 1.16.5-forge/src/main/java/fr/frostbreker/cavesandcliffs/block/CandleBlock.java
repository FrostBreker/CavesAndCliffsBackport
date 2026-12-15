package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Random;

/** Vanilla 1.17 candle: 1 to 4 per block, waterloggable, lit by flint and steel, fire charges and burning projectiles. */
public class CandleBlock extends Block implements IWaterLoggable {
    public static final IntegerProperty CANDLES = IntegerProperty.create("candles", 1, 4);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final Vector3d[][] PARTICLE_OFFSETS = {
            {new Vector3d(0.5, 0.5, 0.5)},
            {new Vector3d(0.375, 0.44, 0.5), new Vector3d(0.625, 0.5, 0.44)},
            {new Vector3d(0.5, 0.313, 0.625), new Vector3d(0.375, 0.44, 0.5), new Vector3d(0.56, 0.5, 0.44)},
            {new Vector3d(0.44, 0.313, 0.56), new Vector3d(0.625, 0.44, 0.56), new Vector3d(0.375, 0.44, 0.375), new Vector3d(0.56, 0.5, 0.375)}};
    private static final VoxelShape[] SHAPES = {
            Block.box(7, 0, 7, 9, 6, 9), Block.box(5, 0, 6, 11, 6, 9),
            Block.box(5, 0, 6, 10, 6, 11), Block.box(5, 0, 5, 11, 6, 10)};

    public CandleBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(CANDLES, 1).setValue(LIT, false).setValue(WATERLOGGED, false));
    }

    /** Light level of a candle block: 3 per lit candle. */
    public static int lightLevel(BlockState state) {
        return state.getValue(LIT) ? 3 * state.getValue(CANDLES) : 0;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (canLight(state) && tryLightWith(stack, world, pos, player, hand)) {
            setLit(world, pos, state, true);
            return ActionResultType.sidedSuccess(world.isClientSide);
        }
        if (player.abilities.mayBuild && stack.isEmpty() && state.getValue(LIT)) {
            extinguish(player, state, world, pos, PARTICLE_OFFSETS[state.getValue(CANDLES) - 1]);
            return ActionResultType.sidedSuccess(world.isClientSide);
        }
        return ActionResultType.PASS;
    }

    /** Flint and steel (damaged by 1) or a fire charge (consumed): plays the item sound and returns true. */
    public static boolean tryLightWith(ItemStack stack, World world, BlockPos pos, PlayerEntity player, Hand hand) {
        if (stack.getItem() == Items.FLINT_AND_STEEL) {
            world.playSound(player, pos, SoundEvents.FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, world.random.nextFloat() * 0.4F + 0.8F);
            if (!world.isClientSide) stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            return true;
        }
        if (stack.getItem() == Items.FIRE_CHARGE) {
            world.playSound(player, pos, SoundEvents.FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F, (world.random.nextFloat() - world.random.nextFloat()) * 0.2F + 1.0F);
            if (!player.abilities.instabuild) stack.shrink(1);
            return true;
        }
        return false;
    }

    public static boolean canLight(BlockState state) {
        return state.hasProperty(LIT) && !state.getValue(LIT) && (!state.hasProperty(WATERLOGGED) || !state.getValue(WATERLOGGED));
    }

    public static void setLit(IWorld world, BlockPos pos, BlockState state, boolean lit) {
        world.setBlock(pos, state.setValue(LIT, lit), 11);
    }

    public static void extinguish(PlayerEntity player, BlockState state, IWorld world, BlockPos pos, Vector3d[] offsets) {
        setLit(world, pos, state, false);
        for (Vector3d o : offsets) {
            world.addParticle(ParticleTypes.SMOKE, pos.getX() + o.x, pos.getY() + o.y, pos.getZ() + o.z, 0.0D, 0.1D, 0.0D);
        }
        world.playSound(null, pos, ModSounds.CANDLE_EXTINGUISH.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        if (!world.isClientSide && projectile.isOnFire() && canLight(state)) {
            setLit(world, hit.getBlockPos(), state, true);
        }
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockItemUseContext ctx) {
        return !ctx.isSecondaryUseActive() && ctx.getItemInHand().getItem() == this.asItem() && state.getValue(CANDLES) < 4 || super.canBeReplaced(state, ctx);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        BlockState existing = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (existing.is(this)) {
            return existing.setValue(CANDLES, Math.min(4, existing.getValue(CANDLES) + 1));
        }
        boolean water = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState().setValue(WATERLOGGED, water);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        return Block.canSupportCenter(world, pos.below(), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(WATERLOGGED)) {
            world.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return dir == Direction.DOWN && !this.canSurvive(state, world, pos) ? net.minecraft.block.Blocks.AIR.defaultBlockState() : super.updateShape(state, dir, other, world, pos, otherPos);
    }

    @Override
    public boolean placeLiquid(IWorld world, BlockPos pos, BlockState state, FluidState fluid) {
        if (!state.getValue(WATERLOGGED) && fluid.getType() == Fluids.WATER) {
            BlockState next = state.setValue(WATERLOGGED, true);
            if (state.getValue(LIT)) {
                extinguish(null, next, world, pos, PARTICLE_OFFSETS[state.getValue(CANDLES) - 1]);
            } else {
                world.setBlock(pos, next, 3);
            }
            world.getLiquidTicks().scheduleTick(pos, fluid.getType(), fluid.getType().getTickDelay(world));
            return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return SHAPES[state.getValue(CANDLES) - 1];
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
        if (state.getValue(LIT)) {
            for (Vector3d o : PARTICLE_OFFSETS[state.getValue(CANDLES) - 1]) {
                flameAt(world, pos.getX() + o.x, pos.getY() + o.y, pos.getZ() + o.z, rand);
            }
        }
    }

    /** Vanilla candle flame: smoke 30 %, ambient sound 17 %, then a small flame. */
    @OnlyIn(Dist.CLIENT)
    public static void flameAt(World world, double x, double y, double z, Random rand) {
        float f = rand.nextFloat();
        if (f < 0.3F) {
            world.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
            if (f < 0.17F) {
                world.playLocalSound(x + 0.5D, y + 0.5D, z + 0.5D, ModSounds.CANDLE_AMBIENT.get(), SoundCategory.BLOCKS, 1.0F + rand.nextFloat(), rand.nextFloat() * 0.7F + 0.3F, false);
            }
        }
        world.addParticle(ModParticles.SMALL_FLAME.get(), x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(CANDLES, LIT, WATERLOGGED);
    }
}
