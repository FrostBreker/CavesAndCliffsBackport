package fr.frostbreker.cavesandcliffs.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;

public class PowderSnowBucketItem extends BlockItem {
    public PowderSnowBucketItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public ActionResultType useOn(ItemUseContext ctx) {
        ActionResultType res = super.useOn(ctx);
        PlayerEntity player = ctx.getPlayer();
        if (res.consumesAction() && player != null && !player.abilities.instabuild) {
            player.setItemInHand(ctx.getHand(), new ItemStack(Items.BUCKET));
        }
        return res;
    }
}
