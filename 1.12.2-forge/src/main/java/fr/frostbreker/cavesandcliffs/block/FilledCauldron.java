package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/** The cauldrons with lava and with powder snow. */
public abstract class FilledCauldron extends ShapedBlock {
    protected FilledCauldron() {
        super(Material.IRON, 2.0F, SoundType.METAL);
        this.setHarvestLevel("pickaxe", 0);
    }

    protected abstract double contentHeight(IBlockState state);

    /** What an empty bucket takes, or an empty stack when the cauldron is not full. */
    protected abstract ItemStack fullBucket(IBlockState state);

    protected abstract SoundEvent bucketSound();

    protected boolean isInContent(IBlockState state, BlockPos pos, Entity entity) {
        return entity.posY < pos.getY() + this.contentHeight(state) && entity.getEntityBoundingBox().maxY > pos.getY() + 0.25D;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (fill(world, pos, player, hand, stack)) {
            return true;
        }
        ItemStack filled = stack.getItem() == Items.BUCKET ? this.fullBucket(state) : ItemStack.EMPTY;
        if (filled.isEmpty()) {
            return false;
        }
        if (!world.isRemote) {
            exchange(player, hand, stack, filled);
            player.addStat(StatList.CAULDRON_USED);
            world.setBlockState(pos, Blocks.CAULDRON.getDefaultState());
            world.playSound(null, pos, this.bucketSound(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }

    /** A bucket of water, lava or powder snow fills any cauldron and replaces what is in it. */
    public static boolean fill(World world, BlockPos pos, EntityPlayer player, EnumHand hand, ItemStack stack) {
        IBlockState result;
        SoundEvent sound;
        if (stack.getItem() == Items.WATER_BUCKET) {
            result = Blocks.CAULDRON.getDefaultState().withProperty(BlockCauldron.LEVEL, 3);
            sound = SoundEvents.ITEM_BUCKET_EMPTY;
        } else if (stack.getItem() == Items.LAVA_BUCKET) {
            result = ModBlocks.LAVA_CAULDRON.getDefaultState();
            sound = SoundEvents.ITEM_BUCKET_EMPTY_LAVA;
        } else if (stack.getItem() == ModItems.POWDER_SNOW_BUCKET) {
            result = ModBlocks.POWDER_SNOW_CAULDRON.getDefaultState().withProperty(Snow.LEVEL, 3);
            sound = ModSounds.ITEM_BUCKET_EMPTY_POWDER_SNOW;
        } else {
            return false;
        }
        if (!world.isRemote) {
            exchange(player, hand, stack, new ItemStack(Items.BUCKET));
            player.addStat(StatList.CAULDRON_FILLED);
            world.setBlockState(pos, result);
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }

    private static void exchange(EntityPlayer player, EnumHand hand, ItemStack held, ItemStack result) {
        if (player.capabilities.isCreativeMode) {
            if (!player.inventory.hasItemStack(result)) {
                player.inventory.addItemStackToInventory(result);
            }
            return;
        }
        held.shrink(1);
        if (held.isEmpty()) {
            player.setHeldItem(hand, result);
        } else if (!player.inventory.addItemStackToInventory(result)) {
            player.dropItem(result, false);
        }
    }

    @Override public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) { return MapColor.STONE; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return FULL_BLOCK_AABB; }
    @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Items.CAULDRON; }
    @Override public int damageDropped(IBlockState state) { return 0; }
    @Override protected boolean canSilkHarvest() { return false; }
    @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(Items.CAULDRON); }
    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }

    @Override
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes, @Nullable Entity entity, boolean actual) {
        Blocks.CAULDRON.addCollisionBoxToList(Blocks.CAULDRON.getDefaultState(), world, pos, entityBox, boxes, entity, actual);
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return Blocks.CAULDRON.getBlockFaceShape(world, Blocks.CAULDRON.getDefaultState(), pos, face);
    }

    /** Burns what falls in it. */
    public static class Lava extends FilledCauldron {
        public Lava() {
            this.setLightLevel(1.0F);
        }

        @Override protected double contentHeight(IBlockState state) { return 0.9375D; }
        @Override protected ItemStack fullBucket(IBlockState state) { return new ItemStack(Items.LAVA_BUCKET); }
        @Override protected SoundEvent bucketSound() { return SoundEvents.ITEM_BUCKET_FILL_LAVA; }
        @Override public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) { return 3; }

        @Override
        public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
            if (this.isInContent(state, pos, entity) && !entity.isImmuneToFire()) {
                entity.attackEntityFrom(DamageSource.LAVA, 4.0F);
                entity.setFire(15);
            }
        }
    }

    /** One to three layers of powder snow. The snowfall fills it. */
    public static class Snow extends FilledCauldron {
        public static final PropertyInteger LEVEL = PropertyInteger.create("level", 1, 3);

        public Snow() {
            this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 1));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LEVEL); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(LEVEL, Math.min(meta, 2) + 1); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(LEVEL) - 1; }
        @Override protected double contentHeight(IBlockState state) { return (6.0D + state.getValue(LEVEL) * 3.0D) / 16.0D; }
        @Override protected ItemStack fullBucket(IBlockState state) { return state.getValue(LEVEL) == 3 ? new ItemStack(ModItems.POWDER_SNOW_BUCKET) : ItemStack.EMPTY; }
        @Override protected SoundEvent bucketSound() { return ModSounds.ITEM_BUCKET_FILL_POWDER_SNOW; }
        @Override public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) { return state.getValue(LEVEL); }

        /** The snow puts out the fire, and it loses a layer. */
        @Override
        public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
            if (!world.isRemote && entity.isBurning() && this.isInContent(state, pos, entity)) {
                entity.extinguish();
                if (!(entity instanceof EntityPlayer) || ((EntityPlayer) entity).isAllowEdit()) {
                    int level = state.getValue(LEVEL) - 1;
                    world.setBlockState(pos, level == 0 ? Blocks.CAULDRON.getDefaultState() : state.withProperty(LEVEL, level));
                }
            }
        }

        /** One layer more in a cauldron that is empty or has powder snow. */
        public static void addLayer(World world, BlockPos pos, IBlockState state) {
            if (state.getBlock() == Blocks.CAULDRON && state.getValue(BlockCauldron.LEVEL) == 0) {
                world.setBlockState(pos, ModBlocks.POWDER_SNOW_CAULDRON.getDefaultState());
            } else if (state.getBlock() instanceof Snow && state.getValue(LEVEL) < 3) {
                world.setBlockState(pos, state.cycleProperty(LEVEL));
            }
        }
    }
}
