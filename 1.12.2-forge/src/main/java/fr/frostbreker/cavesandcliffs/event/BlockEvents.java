package fr.frostbreker.cavesandcliffs.event;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.Amethyst;
import fr.frostbreker.cavesandcliffs.block.Candle;
import fr.frostbreker.cavesandcliffs.block.Copper;
import fr.frostbreker.cavesandcliffs.block.FilledCauldron;
import fr.frostbreker.cavesandcliffs.block.LightningRod;
import fr.frostbreker.cavesandcliffs.block.PowderSnow;
import fr.frostbreker.cavesandcliffs.block.ShapedBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.world.ModBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Iterator;
import java.util.List;

/** New uses of items on vanilla blocks, lightning, and what the vanilla blocks do since 1.17. */
@Mod.EventBusSubscriber(modid = CavesAndCliffsMod.MOD_ID)
public final class BlockEvents {
    private static final String GLOWING = CavesAndCliffsMod.MOD_ID + ":glowing";

    private BlockEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        if (use(world, pos, state, event.getEntityPlayer(), event.getHand(), event.getItemStack(), event.getFace() == null ? EnumFacing.UP : event.getFace())) {
            event.setCanceled(true);
            event.setCancellationResult(EnumActionResult.SUCCESS);
            if (world.isRemote) {
                event.getEntityPlayer().swingArm(event.getHand());
            }
        } else if (!world.isRemote && state.getBlock() == Blocks.JUKEBOX && !state.getValue(BlockJukebox.HAS_RECORD) && event.getItemStack().getItem() instanceof ItemRecord
                && world.getBiome(pos) == ModBiomes.MEADOW) {
            AdvancementEvents.grant(event.getEntityPlayer(), "adventure/play_jukebox_in_meadows");
        }
    }

    private static boolean use(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, ItemStack stack, EnumFacing face) {
        if (stack.isEmpty() || !player.canPlayerEdit(pos, face, stack)) {
            return false;
        }
        Item item = stack.getItem();
        Block block = state.getBlock();
        // A block with its own action comes first, except when the player sneaks with an item.
        if (!player.isSneaking()) {
            if (block == Blocks.CAULDRON && (item == Items.LAVA_BUCKET || item == ModItems.POWDER_SNOW_BUCKET)) {
                return FilledCauldron.fill(world, pos, player, hand, stack);
            }
            if (dyeSign(world, pos, player, stack) || pot(world, pos, block, player, stack) || Candle.Cake.addCandle(world, pos, state, player, stack)) {
                return true;
            }
        }
        if (Copper.isWax(stack) && Copper.waxed(state) != null) {
            AdvancementEvents.grant(player, "husbandry/wax_on");
        }
        if (Copper.activate(world, pos, state, player, stack)) {
            if (world.getBlockState(pos) != state && !Copper.isWax(stack) && Copper.waxed(world.getBlockState(pos)) != null && Copper.waxed(state) == null) {
                AdvancementEvents.grant(player, "husbandry/wax_off");
            }
            return true;
        }
        return till(world, pos, block, player, stack, face) || flatten(world, pos, state, player, stack, face);
    }

    public static boolean isGlowing(TileEntity sign) {
        return sign.getTileData().getBoolean(GLOWING);
    }

    /** A glow ink sac makes the text of a sign glow, an ink sac stops it. */
    private static boolean dyeSign(World world, BlockPos pos, EntityPlayer player, ItemStack stack) {
        boolean glow = stack.getItem() == ModItems.GLOW_INK_SAC;
        if (!glow && !(stack.getItem() == Items.DYE && stack.getMetadata() == 0)) {
            return false;
        }
        TileEntity sign = world.getTileEntity(pos);
        if (!(sign instanceof TileEntitySign) || isGlowing(sign) == glow) {
            return false;
        }
        if (!world.isRemote) {
            sign.getTileData().setBoolean(GLOWING, glow);
            sign.markDirty();
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
            world.playSound(null, pos, glow ? ModSounds.ITEM_GLOW_INK_SAC_USE : ModSounds.ITEM_INK_SAC_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (glow) {
                AdvancementEvents.grant(player, "husbandry/make_a_sign_glow");
            }
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return true;
    }

    private static boolean pot(World world, BlockPos pos, Block block, EntityPlayer player, ItemStack stack) {
        Block plant = Block.getBlockFromItem(stack.getItem());
        if (block != Blocks.FLOWER_POT || plant != ModBlocks.AZALEA && plant != ModBlocks.FLOWERING_AZALEA) {
            return false;
        }
        TileEntity pot = world.getTileEntity(pos);
        if (!(pot instanceof TileEntityFlowerPot) || !((TileEntityFlowerPot) pot).getFlowerItemStack().isEmpty()) {
            return false;
        }
        if (!world.isRemote) {
            world.setBlockState(pos, (plant == ModBlocks.AZALEA ? ModBlocks.POTTED_AZALEA : ModBlocks.POTTED_FLOWERING_AZALEA).getDefaultState());
            player.addStat(StatList.FLOWER_POTTED);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return true;
    }

    private static boolean isTool(ItemStack stack, Class<? extends Item> type, String toolClass) {
        return type.isInstance(stack.getItem()) || stack.getItem().getToolClasses(stack).contains(toolClass);
    }

    /** A hoe on rooted dirt leaves dirt and drops hanging roots. */
    private static boolean till(World world, BlockPos pos, Block block, EntityPlayer player, ItemStack stack, EnumFacing face) {
        if (block != ModBlocks.ROOTED_DIRT || !isTool(stack, ItemHoe.class, "hoe")) {
            return false;
        }
        world.playSound(player, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!world.isRemote) {
            world.setBlockState(pos, Blocks.DIRT.getDefaultState(), 11);
            EntityItem roots = new EntityItem(world, pos.getX() + 0.5D + face.getXOffset() * 0.65D, pos.getY() + 0.4D + face.getYOffset() * 0.65D, pos.getZ() + 0.5D + face.getZOffset() * 0.65D,
                    new ItemStack(ModBlocks.HANGING_ROOTS));
            roots.setDefaultPickupDelay();
            world.spawnEntity(roots);
            stack.damageItem(1, player);
        }
        return true;
    }

    /** Since 1.17 a shovel also makes a path of every dirt. */
    private static boolean flatten(World world, BlockPos pos, IBlockState state, EntityPlayer player, ItemStack stack, EnumFacing face) {
        Block block = state.getBlock();
        if (block != Blocks.DIRT && block != Blocks.MYCELIUM && block != ModBlocks.ROOTED_DIRT || face == EnumFacing.DOWN || !world.isAirBlock(pos.up()) || !isTool(stack, ItemSpade.class, "shovel")) {
            return false;
        }
        world.playSound(player, pos, SoundEvents.ITEM_SHOVEL_FLATTEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!world.isRemote) {
            world.setBlockState(pos, Blocks.GRASS_PATH.getDefaultState(), 11);
            stack.damageItem(1, player);
        }
        return true;
    }

    /** An empty bucket scoops powder snow. */
    @SubscribeEvent
    public static void onFillBucket(FillBucketEvent event) {
        RayTraceResult target = event.getTarget();
        if (event.getEmptyBucket().getItem() != Items.BUCKET || target == null || target.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        World world = event.getWorld();
        BlockPos pos = target.getBlockPos();
        EntityPlayer player = event.getEntityPlayer();
        if (world.getBlockState(pos).getBlock() == ModBlocks.POWDER_SNOW && world.isBlockModifiable(player, pos) && player.canPlayerEdit(pos, target.sideHit, event.getEmptyBucket())) {
            event.setFilledBucket(PowderSnow.scoop(world, pos, player));
            event.setResult(Event.Result.ALLOW);
        }
    }

    /** Natural lightning goes to the closest lightning rod. Every bolt powers the rod it hits and cleans the copper. */
    @SubscribeEvent
    public static void onLightning(EntityJoinWorldEvent event) {
        World world = event.getWorld();
        Entity bolt = event.getEntity();
        if (world.isRemote || !(bolt instanceof EntityLightningBolt)) {
            return;
        }
        if (isNaturalLightning(world, bolt)) {
            BlockPos strike = new BlockPos(bolt);
            BlockPos rod = LightningRod.findRod(world, strike);
            if (rod != null && !rod.up().equals(strike)) {
                // The constructor of the bolt has already lit fires around the first position.
                for (BlockPos pos : BlockPos.getAllInBox(strike.add(-1, -1, -1), strike.add(1, 1, 1))) {
                    IBlockState state = world.getBlockState(pos);
                    if (state.getBlock() == Blocks.FIRE && state.getValue(BlockFire.AGE) == 0) {
                        world.setBlockToAir(pos);
                    }
                }
                bolt.setPosition(rod.getX() + 0.5D, rod.getY() + 1.0D, rod.getZ() + 0.5D);
            }
        }
        BlockPos hit = new BlockPos(bolt.posX, bolt.posY - 1.0E-6D, bolt.posZ);
        IBlockState state = world.getBlockState(hit);
        if (state.getBlock() instanceof LightningRod) {
            ((LightningRod) state.getBlock()).onLightningStrike(world, hit, state);
        }
        Copper.cleanByLightning(world, hit);
        for (BlockPos pos : BlockPos.getAllInBoxMutable(hit.add(-1, 0, -1), hit.add(1, 2, 1))) {
            if (world.getBlockState(pos).getBlock() == Blocks.FIRE) {
                return;
            }
        }
        AdvancementEvents.onHarmlessBolt(world, hit.up());
    }

    /** The game creates the bolts of a storm at whole block coordinates under a rainy sky; commands do not. */
    private static boolean isNaturalLightning(World world, Entity bolt) {
        return bolt.posX == Math.floor(bolt.posX) && bolt.posY == Math.floor(bolt.posY) && bolt.posZ == Math.floor(bolt.posZ)
                && world.isThundering() && world.isRainingAt(new BlockPos(bolt));
    }

    @SubscribeEvent
    public static void onProjectile(ProjectileImpactEvent event) {
        RayTraceResult hit = event.getRayTraceResult();
        World world = event.getEntity().world;
        if (world.isRemote || event.isCanceled() || hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof ShapedBlock) {
            ((ShapedBlock) state.getBlock()).onProjectileHit(world, pos, state, event.getEntity());
        } else if (state.getBlock() instanceof Amethyst.Full) {
            Amethyst.chime(world, pos);
        }
    }

    /** Vanilla iron and gold ores drop raw metal. Fortune gives more of it. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHarvest(BlockEvent.HarvestDropsEvent event) {
        Block block = event.getState().getBlock();
        if (event.isSilkTouching() || block != Blocks.IRON_ORE && block != Blocks.GOLD_ORE) {
            return;
        }
        Item ore = Item.getItemFromBlock(block);
        List<ItemStack> drops = event.getDrops();
        for (int i = 0; i < drops.size(); i++) {
            if (drops.get(i).getItem() == ore) {
                int count = drops.get(i).getCount();
                int fortune = event.getFortuneLevel();
                if (fortune > 0) {
                    count *= Math.max(0, event.getWorld().rand.nextInt(fortune + 2) - 1) + 1;
                }
                drops.set(i, new ItemStack(block == Blocks.IRON_ORE ? ModItems.RAW_IRON : ModItems.RAW_GOLD, count));
            }
        }
    }

    /** Snow falls into the cauldrons: one column of a chunk out of 16 in each tick, and then a chance of 10 %. */
    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.world instanceof WorldServer) || !event.world.isRaining()) {
            return;
        }
        World world = event.world;
        Iterator<Chunk> chunks = ((WorldServer) world).getPlayerChunkMap().getChunkIterator();
        while (chunks.hasNext()) {
            Chunk chunk = chunks.next();
            if (world.rand.nextInt(16) != 0) {
                continue;
            }
            BlockPos top = world.getPrecipitationHeight(new BlockPos(chunk.x * 16 + world.rand.nextInt(16), 0, chunk.z * 16 + world.rand.nextInt(16)));
            BlockPos pos = top.down();
            IBlockState state = world.getBlockState(pos);
            if ((state.getBlock() == Blocks.CAULDRON || state.getBlock() == ModBlocks.POWDER_SNOW_CAULDRON) && isSnowing(world, top) && world.rand.nextFloat() < 0.1F) {
                FilledCauldron.Snow.addLayer(world, pos, state);
            }
        }
    }

    private static boolean isSnowing(World world, BlockPos pos) {
        net.minecraft.world.biome.Biome biome = world.getBiome(pos);
        return (biome.canRain() || biome.getEnableSnow()) && biome.getTemperature(pos) < 0.15F;
    }
}
