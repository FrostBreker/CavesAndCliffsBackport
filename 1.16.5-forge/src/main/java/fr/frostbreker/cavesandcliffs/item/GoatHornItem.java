package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class GoatHornItem extends Item {
    public GoatHornItem(Properties props) {
        super(props);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        world.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.GOAT_HORN_CALL.get(), SoundCategory.RECORDS, 16.0F, 1.0F);
        player.getCooldowns().addCooldown(this, 140);
        return ActionResult.sidedSuccess(stack, world.isClientSide);
    }
}
