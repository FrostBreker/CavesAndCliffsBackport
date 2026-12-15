package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Vanilla 1.17 powder snow cauldron: 3 levels, fills during snowfall, puts out burning entities. */
public class PowderSnowCauldronBlock extends ModCauldronBlock {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 1, 3);

    public PowderSnowCauldronBlock(Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(LEVEL, 1));
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return (6.0D + state.getValue(LEVEL) * 3.0D) / 16.0D;
    }

    @Override
    protected boolean isFull(BlockState state) {
        return state.getValue(LEVEL) == 3;
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (!world.isClientSide && entity.isOnFire() && this.isEntityInsideContent(state, pos, entity)) {
            entity.clearFire();
            if (!(entity instanceof PlayerEntity) || ((PlayerEntity) entity).mayBuild()) {
                lowerFillLevel(state, world, pos);
            }
        }
    }

    public static void lowerFillLevel(BlockState state, World world, BlockPos pos) {
        int level = state.getValue(LEVEL) - 1;
        world.setBlockAndUpdate(pos, level == 0 ? Blocks.CAULDRON.defaultBlockState() : state.setValue(LEVEL, level));
    }

    /** Snowfall: one more level (vanilla {@code handlePrecipitation}). */
    public static void receiveSnow(BlockState state, World world, BlockPos pos) {
        if (state.getValue(LEVEL) < 3) {
            world.setBlockAndUpdate(pos, state.setValue(LEVEL, state.getValue(LEVEL) + 1));
        }
    }

    @Override
    protected ActionResultType takeInteraction(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack) {
        if (stack.getItem() == Items.BUCKET && this.isFull(state)) {
            return takeFull(world, pos, player, hand, stack, new ItemStack(ModItems.POWDER_SNOW_BUCKET.get()), ModSounds.ITEM_BUCKET_FILL_POWDER_SNOW.get());
        }
        return ActionResultType.PASS;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World world, BlockPos pos) {
        return state.getValue(LEVEL);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }
}
