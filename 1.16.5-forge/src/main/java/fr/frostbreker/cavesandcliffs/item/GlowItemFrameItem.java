package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.entity.GlowItemFrameEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** {@code HangingEntityItem.useOn} for the glow item frame (1.16.5 only knows paintings and item frames). */
public class GlowItemFrameItem extends Item {
    public GlowItemFrameItem(Properties props) {
        super(props);
    }

    @Override
    public ActionResultType useOn(ItemUseContext ctx) {
        BlockPos clicked = ctx.getClickedPos();
        Direction face = ctx.getClickedFace();
        BlockPos pos = clicked.relative(face);
        PlayerEntity player = ctx.getPlayer();
        ItemStack stack = ctx.getItemInHand();
        if (player != null && (World.isOutsideBuildHeight(pos) || !player.mayUseItemAt(pos, face, stack))) {
            return ActionResultType.FAIL;
        }
        World world = ctx.getLevel();
        GlowItemFrameEntity frame = new GlowItemFrameEntity(world, pos, face);
        CompoundNBT tag = stack.getTag();
        if (tag != null) {
            EntityType.updateCustomEntityTag(world, player, frame, tag);
        }
        if (!frame.survives()) {
            return ActionResultType.CONSUME;
        }
        if (!world.isClientSide) {
            frame.playPlacementSound();
            world.addFreshEntity(frame);
        }
        stack.shrink(1);
        return ActionResultType.sidedSuccess(world.isClientSide);
    }
}
