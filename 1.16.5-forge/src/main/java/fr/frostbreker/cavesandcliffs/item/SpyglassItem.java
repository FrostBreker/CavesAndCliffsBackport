package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class SpyglassItem extends Item {
    public SpyglassItem(Properties props) {
        super(props);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 1200;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        world.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.SPYGLASS_USE.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, World world, LivingEntity entity, int timeLeft) {
        world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), ModSounds.SPYGLASS_STOP.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
    }
}
