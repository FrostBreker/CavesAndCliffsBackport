package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.function.Supplier;

public class OxidizableCopperBlock extends Block {
    @Nullable private final Supplier<Block> nextStage;
    @Nullable private final Supplier<Block> waxedBlock;
    @Nullable private final Supplier<Block> prevBlock;
    private final boolean waxed;

    public OxidizableCopperBlock(Properties props, @Nullable Supplier<Block> nextStage, @Nullable Supplier<Block> waxedBlock, @Nullable Supplier<Block> prevBlock, boolean waxed) {
        super(props);
        this.nextStage = nextStage;
        this.waxedBlock = waxedBlock;
        this.prevBlock = prevBlock;
        this.waxed = waxed;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (!waxed && nextStage != null && rand.nextFloat() < 0.05688889F) {
            world.setBlockAndUpdate(pos, nextStage.get().defaultBlockState());
        }
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (!waxed && waxedBlock != null && stack.getItem() == Items.HONEYCOMB) {
            if (!world.isClientSide) {
                world.setBlockAndUpdate(pos, waxedBlock.get().defaultBlockState());
                if (!player.abilities.instabuild) stack.shrink(1);
                world.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.sidedSuccess(world.isClientSide);
        }
        if (prevBlock != null && stack.getItem() instanceof AxeItem) {
            if (!world.isClientSide) {
                world.setBlockAndUpdate(pos, prevBlock.get().defaultBlockState());
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                world.playSound(null, pos, SoundEvents.AXE_STRIP, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return ActionResultType.sidedSuccess(world.isClientSide);
        }
        return super.use(state, world, pos, player, hand, hit);
    }
}
