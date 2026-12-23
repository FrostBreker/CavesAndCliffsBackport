package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCake;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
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
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** One to four candles in a block. Each lit candle gives three levels of light. */
public class Candle extends ShapedBlock {
    public static final PropertyInteger CANDLES = PropertyInteger.create("candles", 1, 4);
    public static final PropertyBool LIT = PropertyBool.create("lit");
    private static final Vec3d[][] FLAMES = {
            {new Vec3d(0.5, 0.5, 0.5)},
            {new Vec3d(0.375, 0.44, 0.5), new Vec3d(0.625, 0.5, 0.44)},
            {new Vec3d(0.5, 0.313, 0.625), new Vec3d(0.375, 0.44, 0.5), new Vec3d(0.56, 0.5, 0.44)},
            {new Vec3d(0.44, 0.313, 0.56), new Vec3d(0.625, 0.44, 0.56), new Vec3d(0.375, 0.44, 0.375), new Vec3d(0.56, 0.5, 0.375)}};
    private static final AxisAlignedBB[] BOXES = {box(7, 0, 7, 9, 6, 9), box(5, 0, 6, 11, 6, 9), box(5, 0, 6, 10, 6, 11), box(5, 0, 5, 11, 6, 10)};
    private final MapColor color;

    public Candle(MapColor color) {
        super(WATER_PLANT, 0.1F, ModSoundTypes.CANDLE);
        this.color = color;
        this.setDefaultState(this.blockState.getBaseState().withProperty(CANDLES, 1).withProperty(LIT, false));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, CANDLES, LIT); }
    @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(CANDLES, (meta & 3) + 1).withProperty(LIT, (meta & 4) != 0); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(CANDLES) - 1 | (state.getValue(LIT) ? 4 : 0); }
    @Override public int damageDropped(IBlockState state) { return 0; }
    @Override public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) { return this.color; }
    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return BOXES[state.getValue(CANDLES) - 1]; }
    @Override public int getLightValue(IBlockState state) { return state.getValue(LIT) ? 3 * state.getValue(CANDLES) : 0; }
    @Override public int quantityDropped(IBlockState state, int fortune, Random random) { return state.getValue(CANDLES); }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && canStay(world, pos);
    }

    private static boolean canStay(World world, BlockPos pos) {
        IBlockState below = world.getBlockState(pos.down());
        return below.isSideSolid(world, pos.down(), EnumFacing.UP) || below.getBlock().canPlaceTorchOnTop(below, world, pos.down());
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (!world.isRemote && !canStay(world, pos)) {
            popOff(world, pos);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (!state.getValue(LIT) && lightWith(stack, world, pos, player)) {
            world.setBlockState(pos, state.withProperty(LIT, true), 11);
            return true;
        }
        if (stack.getItem() == Item.getItemFromBlock(this) && !player.isSneaking() && state.getValue(CANDLES) < 4) {
            if (!player.canPlayerEdit(pos, facing, stack)) {
                return false;
            }
            world.setBlockState(pos, state.cycleProperty(CANDLES), 11);
            SoundType sound = this.getSoundType(state, world, pos, player);
            world.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
            return true;
        }
        if (stack.isEmpty() && player.isAllowEdit() && state.getValue(LIT)) {
            extinguish(world, pos, state, FLAMES[state.getValue(CANDLES) - 1]);
            return true;
        }
        return false;
    }

    /** Lights a candle or the candle of a cake. False when there is nothing to light. */
    public static boolean light(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof Candle || state.getBlock() instanceof Cake) || state.getValue(LIT)) {
            return false;
        }
        return world.setBlockState(pos, state.withProperty(LIT, true), 11);
    }

    /** A flint and steel takes one damage, and a fire charge is used up. */
    static boolean lightWith(ItemStack stack, World world, BlockPos pos, EntityPlayer player) {
        if (stack.getItem() == Items.FLINT_AND_STEEL) {
            world.playSound(player, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, world.rand.nextFloat() * 0.4F + 0.8F);
            stack.damageItem(1, player);
            return true;
        }
        if (stack.getItem() == Items.FIRE_CHARGE) {
            world.playSound(player, pos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F, (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
            return true;
        }
        return false;
    }

    static void extinguish(World world, BlockPos pos, IBlockState state, Vec3d[] flames) {
        world.setBlockState(pos, state.withProperty(LIT, false), 11);
        for (Vec3d flame : flames) {
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, pos.getX() + flame.x, pos.getY() + flame.y, pos.getZ() + flame.z, 0.0D, 0.1D, 0.0D);
        }
        if (!world.isRemote) {
            world.playSound(null, pos, ModSounds.CANDLE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void onProjectileHit(World world, BlockPos pos, IBlockState state, Entity projectile) {
        if (projectile.isBurning() && !state.getValue(LIT)) {
            world.setBlockState(pos, state.withProperty(LIT, true), 11);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (state.getValue(LIT)) {
            for (Vec3d flame : FLAMES[state.getValue(CANDLES) - 1]) {
                burn(world, pos.getX() + flame.x, pos.getY() + flame.y, pos.getZ() + flame.z, rand);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    static void burn(World world, double x, double y, double z, Random rand) {
        float chance = rand.nextFloat();
        if (chance < 0.3F) {
            world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, x, y, z, 0.0D, 0.0D, 0.0D);
            if (chance < 0.17F) {
                world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, ModSounds.CANDLE_AMBIENT, SoundCategory.BLOCKS, 1.0F + rand.nextFloat(), rand.nextFloat() * 0.7F + 0.3F, false);
            }
        }
        CaveParticle.SMALL_FLAME.spawn(world, x, y, z, 0.0D, 0.0D, 0.0D);
    }

    /** A whole cake with a candle on it. */
    public static class Cake extends ShapedBlock {
        private static final Map<Block, Cake> BY_CANDLE = new HashMap<>();
        private static final Vec3d[] FLAME = {new Vec3d(0.5D, 1.0D, 0.5D)};
        private static final AxisAlignedBB CAKE = box(1, 0, 1, 15, 8, 15);
        private static final AxisAlignedBB CANDLE = box(7, 8, 7, 9, 14, 9);
        private final Block candle;

        public Cake(Block candle) {
            super(net.minecraft.block.material.Material.CAKE, 0.5F, SoundType.CLOTH);
            this.candle = candle;
            BY_CANDLE.put(candle, this);
            this.setDefaultState(this.blockState.getBaseState().withProperty(LIT, false));
        }

        /** Puts a candle on a cake that nobody has eaten yet. */
        public static boolean addCandle(World world, BlockPos pos, IBlockState cake, EntityPlayer player, ItemStack stack) {
            Cake result = BY_CANDLE.get(Block.getBlockFromItem(stack.getItem()));
            if (result == null || cake.getBlock() != Blocks.CAKE || cake.getValue(BlockCake.BITES) != 0) {
                return false;
            }
            if (!world.isRemote) {
                world.playSound(null, pos, ModSounds.CAKE_ADD_CANDLE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                world.setBlockState(pos, result.getDefaultState());
                if (!player.capabilities.isCreativeMode) {
                    stack.shrink(1);
                }
            }
            return true;
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LIT); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(LIT, meta == 1); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(LIT) ? 1 : 0; }
        @Override public int damageDropped(IBlockState state) { return 0; }
        @Override public int getLightValue(IBlockState state) { return state.getValue(LIT) ? 3 : 0; }
        @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return CAKE.union(CANDLE); }
        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Item.getItemFromBlock(this.candle); }
        @Override protected boolean canSilkHarvest() { return false; }
        @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(Items.CAKE); }
        @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }
        @Override public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) { return 14; }

        @Override
        public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes, Entity entity, boolean actual) {
            addCollisionBoxToList(pos, entityBox, boxes, CAKE);
            addCollisionBoxToList(pos, entityBox, boxes, CANDLE);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.isRemote && !world.getBlockState(pos.down()).getMaterial().isSolid()) {
                popOff(world, pos);
            }
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            ItemStack stack = player.getHeldItem(hand);
            if (stack.getItem() == Items.FLINT_AND_STEEL || stack.getItem() == Items.FIRE_CHARGE) {
                if (state.getValue(LIT) || !lightWith(stack, world, pos, player)) {
                    return false;
                }
                world.setBlockState(pos, state.withProperty(LIT, true), 11);
                return true;
            }
            if (hitY > 0.5F && stack.isEmpty() && state.getValue(LIT)) {
                extinguish(world, pos, state, FLAME);
                return true;
            }
            if (!player.canEat(false)) {
                return false;
            }
            if (!world.isRemote) {
                player.addStat(StatList.CAKE_SLICES_EATEN);
                player.getFoodStats().addStats(2, 0.1F);
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockState(pos, Blocks.CAKE.getDefaultState().withProperty(BlockCake.BITES, 1));
            }
            return true;
        }

        @Override
        public void onProjectileHit(World world, BlockPos pos, IBlockState state, Entity projectile) {
            if (projectile.isBurning() && !state.getValue(LIT)) {
                world.setBlockState(pos, state.withProperty(LIT, true), 11);
            }
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
            if (state.getValue(LIT)) {
                burn(world, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, rand);
            }
        }
    }
}
