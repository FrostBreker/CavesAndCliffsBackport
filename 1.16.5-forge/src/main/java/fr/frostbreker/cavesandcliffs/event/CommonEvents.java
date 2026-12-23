package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.block.CandleBlock;
import fr.frostbreker.cavesandcliffs.block.CandleCakeBlock;
import fr.frostbreker.cavesandcliffs.block.LightningRodBlock;
import fr.frostbreker.cavesandcliffs.block.ModCauldronBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.block.GlowingSign;
import fr.frostbreker.cavesandcliffs.block.WeatheringCopper;
import fr.frostbreker.cavesandcliffs.init.ModBehaviors;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.util.BlockParticles;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Interactions that 1.17 added to vanilla blocks and items. */
public final class CommonEvents {
    private CommonEvents() {
    }

    /** Since 1.17 a shovel also makes a path of the dirts without grass. */
    @SubscribeEvent
    public static void onTool(BlockEvent.BlockToolInteractEvent event) {
        BlockState state = event.getState();
        if (event.getToolType() == ToolType.SHOVEL && (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM))) {
            event.setFinalState(Blocks.GRASS_PATH.defaultBlockState());
        }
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

        if (changeCopper(world, pos, state, player, event.getHand(), stack) || dyeSign(world, pos, player, stack) || tillRootedDirt(world, pos, state, player, event)) {
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.sidedSuccess(world.isClientSide));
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

    /** A honeycomb waxes copper. An axe removes the wax or one stage of oxidation. */
    private static boolean changeCopper(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, ItemStack stack) {
        if (!(state.getBlock() instanceof WeatheringCopper) || !player.mayBuild()) {
            return false;
        }
        boolean honeycomb = stack.getItem() == Items.HONEYCOMB;
        BlockState result;
        if (honeycomb) {
            result = WeatheringCopper.waxed(state);
        } else if (stack.getToolTypes().contains(ToolType.AXE)) {
            result = ((WeatheringCopper) state.getBlock()).isWaxed() ? WeatheringCopper.unwaxed(state) : WeatheringCopper.previous(state);
        } else {
            return false;
        }
        if (result == null) {
            return false;
        }
        if (world.isClientSide) {
            return true;
        }
        if (player instanceof ServerPlayerEntity) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayerEntity) player, pos, stack);
        }
        if (honeycomb) {
            ModBehaviors.wax(world, pos, result);
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
            return true;
        }
        boolean wasWaxed = ((WeatheringCopper) state.getBlock()).isWaxed();
        world.setBlock(pos, result, 11);
        world.playSound(null, pos, (wasWaxed ? ModSounds.ITEM_AXE_WAX_OFF : ModSounds.ITEM_AXE_SCRAPE).get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        BlockParticles.onFaces(world, pos, (wasWaxed ? ModParticles.WAX_OFF : ModParticles.SCRAPE).get(), 3, 5);
        stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
        return true;
    }

    /** A glow ink sac makes the text of a sign glow, an ink sac stops it. */
    private static boolean dyeSign(World world, BlockPos pos, PlayerEntity player, ItemStack stack) {
        boolean glow = stack.getItem() == ModItems.GLOW_INK_SAC.get();
        if (!glow && stack.getItem() != Items.INK_SAC || !player.mayBuild() || player.isSecondaryUseActive()) {
            return false;
        }
        TileEntity sign = world.getBlockEntity(pos);
        if (!(sign instanceof GlowingSign) || ((GlowingSign) sign).cavesandcliffs$isGlowing() == glow) {
            return false;
        }
        if (!world.isClientSide) {
            world.playSound(null, pos, (glow ? ModSounds.ITEM_GLOW_INK_SAC_USE : ModSounds.ITEM_INK_SAC_USE).get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            ((GlowingSign) sign).cavesandcliffs$setGlowing(glow);
            if (glow && player instanceof ServerPlayerEntity) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayerEntity) player, pos, stack);
            }
            if (!player.isCreative()) {
                stack.shrink(1);
            }
        }
        return true;
    }

    /** A hoe on rooted dirt leaves dirt and drops hanging roots. */
    private static boolean tillRootedDirt(World world, BlockPos pos, BlockState state, PlayerEntity player, PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!state.is(ModBlocks.ROOTED_DIRT.get()) || !stack.getToolTypes().contains(ToolType.HOE) || !player.mayBuild()) {
            return false;
        }
        world.playSound(player, pos, SoundEvents.HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!world.isClientSide) {
            world.setBlock(pos, Blocks.DIRT.defaultBlockState(), 11);
            Direction face = event.getFace() == null ? Direction.UP : event.getFace();
            ItemEntity roots = new ItemEntity(world, pos.getX() + 0.5D + face.getStepX() * 0.65D, pos.getY() + 0.4D + face.getStepY() * 0.65D, pos.getZ() + 0.5D + face.getStepZ() * 0.65D,
                    new ItemStack(ModBlocks.HANGING_ROOTS.get()));
            roots.setDefaultPickUpDelay();
            world.addFreshEntity(roots);
            stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(event.getHand()));
        }
        return true;
    }

    /** A lightning bolt powers the lightning rod it hits and cleans the copper. */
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
        WeatheringCopper.cleanByLightning(world, pos);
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
