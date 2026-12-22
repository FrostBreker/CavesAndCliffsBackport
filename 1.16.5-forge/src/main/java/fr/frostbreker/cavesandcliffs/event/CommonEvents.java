package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.block.CandleBlock;
import fr.frostbreker.cavesandcliffs.block.CandleCakeBlock;
import fr.frostbreker.cavesandcliffs.block.LightningRodBlock;
import fr.frostbreker.cavesandcliffs.block.ModCauldronBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Interactions that 1.17 added to vanilla blocks and items. */
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        BlockState state = world.getBlockState(pos);
        PlayerEntity player = event.getPlayer();
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();

        // Lava and powder snow buckets fill any cauldron (vanilla 1.17 CauldronInteraction).
        if (state.is(Blocks.CAULDRON) && (item == Items.LAVA_BUCKET || item == ModItems.POWDER_SNOW_BUCKET.get())) {
            ActionResultType result = ModCauldronBlock.fillInteraction(world, pos, player, event.getHand(), stack);
            event.setCanceled(true);
            event.setCancellationResult(result);
            return;
        }

        // A candle used on an untouched cake makes a candle cake (vanilla 1.17 CakeBlock.use).
        if (state.is(Blocks.CAKE) && state.getValue(CakeBlock.BITES) == 0 && item instanceof BlockItem) {
            Block block = ((BlockItem) item).getBlock();
            CandleCakeBlock cake = block instanceof CandleBlock ? CandleCakeBlock.byCandle(block) : null;
            if (cake != null && !player.isSecondaryUseActive()) {
                if (!player.abilities.instabuild) {
                    stack.shrink(1);
                }
                world.playSound(null, pos, ModSounds.CAKE_ADD_CANDLE.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                world.setBlockAndUpdate(pos, cake.defaultBlockState());
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.sidedSuccess(world.isClientSide));
            }
        }
    }

    /** A lightning bolt powers the lightning rod it hits. */
    @SubscribeEvent
    public static void onLightning(EntityJoinWorldEvent event) {
        World world = event.getWorld();
        Entity bolt = event.getEntity();
        if (world.isClientSide || !(bolt instanceof LightningBoltEntity)) {
            return;
        }
        BlockPos pos = new BlockPos(bolt.getX(), bolt.getY() - 1.0E-6D, bolt.getZ());
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof LightningRodBlock) {
            ((LightningRodBlock) state.getBlock()).onLightningStrike(state, world, pos);
        }
    }

    /** An empty bucket scoops powder snow (vanilla 1.17 {@code BucketPickup} on powder snow). */
    @SubscribeEvent
    public static void onFillBucket(FillBucketEvent event) {
        RayTraceResult target = event.getTarget();
        if (event.getEmptyBucket().getItem() != Items.BUCKET || !(target instanceof BlockRayTraceResult) || target.getType() != RayTraceResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = ((BlockRayTraceResult) target).getBlockPos();
        World world = event.getWorld();
        if (world.getBlockState(pos).is(ModBlocks.POWDER_SNOW.get())) {
            if (!world.isClientSide) {
                world.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
            }
            event.getPlayer().playSound(ModSounds.ITEM_BUCKET_FILL_POWDER_SNOW.get(), 1.0F, 1.0F);
            event.setFilledBucket(new ItemStack(ModItems.POWDER_SNOW_BUCKET.get()));
            event.setResult(Event.Result.ALLOW);
        }
    }
}
