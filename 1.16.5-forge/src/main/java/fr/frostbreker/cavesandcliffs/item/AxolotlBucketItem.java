package fr.frostbreker.cavesandcliffs.item;

import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.BucketItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** Pours water and the axolotl that is in it, with its color, age and name. */
public class AxolotlBucketItem extends BucketItem {
    public AxolotlBucketItem(Supplier<? extends Fluid> fluid, Properties props) {
        super(fluid, props);
    }

    @Override
    public void checkExtraContent(World world, ItemStack stack, BlockPos pos) {
        if (!(world instanceof ServerWorld)) {
            return;
        }
        Entity entity = ModEntities.AXOLOTL.get().spawn((ServerWorld) world, stack, null, pos, SpawnReason.BUCKET, true, false);
        if (entity instanceof AxolotlEntity) {
            ((AxolotlEntity) entity).loadFromBucket(stack.getOrCreateTag());
            ((AxolotlEntity) entity).setFromBucket(true);
        }
    }

    @Override
    protected void playEmptySound(@Nullable PlayerEntity player, IWorld world, BlockPos pos) {
        world.playSound(player, pos, ModSounds.ITEM_BUCKET_EMPTY_AXOLOTL.get(), SoundCategory.NEUTRAL, 1.0F, 1.0F);
    }
}
