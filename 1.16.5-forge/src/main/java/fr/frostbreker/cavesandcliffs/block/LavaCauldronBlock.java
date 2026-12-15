package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Vanilla 1.17 lava cauldron: light 15, burns entities inside, emptied with a bucket. */
public class LavaCauldronBlock extends ModCauldronBlock {
    public LavaCauldronBlock(Properties props) {
        super(props);
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return 0.9375D;
    }

    @Override
    protected boolean isFull(BlockState state) {
        return true;
    }

    @Override
    public void entityInside(BlockState state, World world, BlockPos pos, Entity entity) {
        if (this.isEntityInsideContent(state, pos, entity) && !entity.fireImmune()) {
            // Entity.lavaHurt(): 15 seconds of fire and 4 lava damage.
            entity.setSecondsOnFire(15);
            entity.hurt(DamageSource.LAVA, 4.0F);
        }
    }

    @Override
    protected ActionResultType takeInteraction(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, ItemStack stack) {
        if (stack.getItem() == Items.BUCKET) {
            return takeFull(world, pos, player, hand, stack, new ItemStack(Items.LAVA_BUCKET), SoundEvents.BUCKET_FILL_LAVA);
        }
        return ActionResultType.PASS;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World world, BlockPos pos) {
        return 3;
    }
}
