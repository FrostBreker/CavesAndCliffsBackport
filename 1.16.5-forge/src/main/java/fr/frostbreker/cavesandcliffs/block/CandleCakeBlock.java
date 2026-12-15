package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Vanilla 1.17 candle cake: a full cake with one candle, made by using a candle on an uneaten cake. */
public class CandleCakeBlock extends Block {
    public static final BooleanProperty LIT = CandleBlock.LIT;
    private static final Map<Block, CandleCakeBlock> BY_CANDLE = new HashMap<>();
    private static final Vector3d[] OFFSETS = {new Vector3d(0.5D, 1.0D, 0.5D)};
    private static final VoxelShape SHAPE = VoxelShapes.or(Block.box(1, 0, 1, 15, 8, 15), Block.box(7, 8, 7, 9, 14, 9));
    private final Block candle;

    public CandleCakeBlock(Block candle, Properties props) {
        super(props);
        this.candle = candle;
        BY_CANDLE.put(candle, this);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    public static CandleCakeBlock byCandle(Block candle) {
        return BY_CANDLE.get(candle);
    }

    public Block getCandle() {
        return this.candle;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() == Items.FLINT_AND_STEEL || stack.getItem() == Items.FIRE_CHARGE) {
            if (CandleBlock.canLight(state) && CandleBlock.tryLightWith(stack, world, pos, player, hand)) {
                CandleBlock.setLit(world, pos, state, true);
                return ActionResultType.sidedSuccess(world.isClientSide);
            }
            return ActionResultType.PASS;
        }
        if (candleHit(hit) && stack.isEmpty() && state.getValue(LIT)) {
            CandleBlock.extinguish(player, state, world, pos, OFFSETS);
            return ActionResultType.sidedSuccess(world.isClientSide);
        }
        ActionResultType result = eat(world, pos, player);
        if (result.consumesAction()) {
            Block.dropResources(state, world, pos);
        }
        return result;
    }

    /** {@code CakeBlock.eat} on a full cake: one slice eaten, the cake keeps 6 slices. */
    private static ActionResultType eat(World world, BlockPos pos, PlayerEntity player) {
        if (!player.canEat(false)) {
            return ActionResultType.PASS;
        }
        if (!world.isClientSide) {
            player.awardStat(Stats.EAT_CAKE_SLICE);
            player.getFoodData().eat(2, 0.1F);
            world.setBlock(pos, Blocks.CAKE.defaultBlockState().setValue(CakeBlock.BITES, 1), 3);
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    private static boolean candleHit(BlockRayTraceResult hit) {
        return hit.getLocation().y - hit.getBlockPos().getY() > 0.5D;
    }

    @Override
    public void onProjectileHit(World world, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        if (!world.isClientSide && projectile.isOnFire() && CandleBlock.canLight(state)) {
            CandleBlock.setLit(world, hit.getBlockPos(), state, true);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader world, BlockPos pos, BlockState state) {
        return new ItemStack(Blocks.CAKE);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        return dir == Direction.DOWN && !state.canSurvive(world, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, dir, other, world, pos, otherPos);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        return world.getBlockState(pos.below()).getMaterial().isSolid();
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World world, BlockPos pos) {
        return 14;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader world, BlockPos pos, PathType type) {
        return false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
        if (state.getValue(LIT)) {
            CandleBlock.flameAt(world, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, rand);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
