package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.block.AbstractTopPlantBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ForgeHooks;

import java.util.Random;

/** Vanilla 1.17 cave vines head: age 0-25, grows down (10 % per random tick), new pieces get berries 11 % of the time. */
public class CaveVinesBlock extends AbstractTopPlantBlock {
    public static final BooleanProperty BERRIES = CaveVines.BERRIES;

    public CaveVinesBlock(Properties props) {
        super(props, Direction.DOWN, CaveVines.SHAPE, false, 0.1D);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BERRIES, false));
    }

    @Override
    protected int getBlocksToGrowWhenBonemealed(Random rand) {
        return 1;
    }

    @Override
    protected boolean canGrowInto(BlockState state) {
        return state.isAir();
    }

    @Override
    protected Block getBodyBlock() {
        return ModBlocks.CAVE_VINES_PLANT.get();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (state.getValue(AGE) < 25 && ForgeHooks.onCropsGrowPre(world, pos.below(), world.getBlockState(pos.below()), rand.nextDouble() < 0.1D)) {
            BlockPos next = pos.below();
            if (this.canGrowInto(world.getBlockState(next))) {
                world.setBlockAndUpdate(next, state.cycle(AGE).setValue(BERRIES, rand.nextFloat() < 0.11F));
                ForgeHooks.onCropsGrowPost(world, next, world.getBlockState(next));
            }
        }
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, IWorld world, BlockPos pos, BlockPos otherPos) {
        BlockState result = super.updateShape(state, dir, other, world, pos, otherPos);
        if (result.is(ModBlocks.CAVE_VINES_PLANT.get())) {
            return result.setValue(BERRIES, state.getValue(BERRIES));
        }
        return result;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        return CaveVines.use(state, world, pos);
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader world, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.GLOW_BERRIES.get());
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean client) {
        return !state.getValue(BERRIES);
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        world.setBlock(pos, state.setValue(BERRIES, true), 2);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BERRIES);
    }
}
