package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CauldronBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.pathfinding.PathType;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;

/** Shared parts of the 1.17 lava and powder snow cauldrons (vanilla {@code AbstractCauldronBlock}). */
public abstract class ModCauldronBlock extends Block {
    protected ModCauldronBlock(Properties props) {
        super(props);
    }

    protected abstract double getContentHeight(BlockState state);

    protected abstract boolean isFull(BlockState state);

    /** Vanilla {@code isEntityInsideContent}. */
    protected boolean isEntityInsideContent(BlockState state, BlockPos pos, Entity entity) {
        return entity.getY() < pos.getY() + this.getContentHeight(state) && entity.getBoundingBox().maxY > pos.getY() + 0.25D;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        ActionResultType fill = fillInteraction(world, pos, player, hand, stack);
        if (fill != ActionResultType.PASS) return fill;
        return this.takeInteraction(state, world, pos, player, hand, stack);
    }

    protected abstract ActionResultType takeInteraction(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack);

    /** Vanilla FILL_WATER / FILL_LAVA / FILL_POWDER_SNOW, shared by every cauldron. */
    public static ActionResultType fillInteraction(World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.WATER_BUCKET) {
            return empty(world, pos, player, hand, stack, Blocks.CAULDRON.defaultBlockState().setValue(CauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY);
        }
        if (item == Items.LAVA_BUCKET) {
            return empty(world, pos, player, hand, stack, ModBlocks.LAVA_CAULDRON.get().defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA);
        }
        if (item == ModItems.POWDER_SNOW_BUCKET.get()) {
            return empty(world, pos, player, hand, stack, ModBlocks.POWDER_SNOW_CAULDRON.get().defaultBlockState().setValue(PowderSnowCauldronBlock.LEVEL, 3), ModSounds.ITEM_BUCKET_EMPTY_POWDER_SNOW.get());
        }
        return ActionResultType.PASS;
    }

    private static ActionResultType empty(World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack, BlockState result, SoundEvent sound) {
        if (!world.isClientSide) {
            Item item = stack.getItem();
            player.setItemInHand(hand, emptyBucket(stack, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlockAndUpdate(pos, result);
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    /** Vanilla {@code ItemUtils.createFilledResult}: swaps the held stack, or adds the result to the inventory. */
    public static ItemStack emptyBucket(ItemStack held, PlayerEntity player, ItemStack result) {
        if (player.abilities.instabuild) {
            if (!player.inventory.contains(result)) player.inventory.add(result);
            return held;
        }
        held.shrink(1);
        if (held.isEmpty()) return result;
        if (!player.inventory.add(result)) player.drop(result, false);
        return held;
    }

    /** Vanilla {@code fillBucket}: a full cauldron becomes empty and the bucket becomes {@code filled}. */
    protected static ActionResultType takeFull(World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack, ItemStack filled, SoundEvent sound) {
        if (!world.isClientSide) {
            Item item = stack.getItem();
            player.setItemInHand(hand, emptyBucket(stack, player, filled));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(item));
            world.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return Blocks.CAULDRON.defaultBlockState().getShape(world, pos, ctx);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, IBlockReader world, BlockPos pos) {
        return Blocks.CAULDRON.defaultBlockState().getInteractionShape(world, pos);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader world, BlockPos pos, PathType type) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader world, BlockPos pos, BlockState state) {
        return new ItemStack(Items.CAULDRON);
    }
}
