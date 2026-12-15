package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AxolotlBucketItem extends Item {
    public AxolotlBucketItem(Properties props) {
        super(props);
    }

    @Override
    public ActionResultType useOn(ItemUseContext ctx) {
        World world = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos().relative(ctx.getClickedFace());
        if (!world.isClientSide) {
            if (world.getBlockState(pos).isAir()) {
                world.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            }
            AxolotlEntity ax = ModEntities.AXOLOTL.get().create(world);
            if (ax != null) {
                ax.moveTo(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 0, 0);
                ItemStack stack = ctx.getItemInHand();
                if (stack.hasTag() && stack.getTag().contains("Variant")) {
                    ax.setVariant(stack.getTag().getInt("Variant"));
                }
                world.addFreshEntity(ax);
            }
            world.playSound(null, pos, fr.frostbreker.cavesandcliffs.init.ModSounds.ITEM_BUCKET_EMPTY_AXOLOTL.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
            PlayerEntity player = ctx.getPlayer();
            if (player != null && !player.abilities.instabuild) {
                player.setItemInHand(ctx.getHand(), new ItemStack(Items.BUCKET));
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }
}
