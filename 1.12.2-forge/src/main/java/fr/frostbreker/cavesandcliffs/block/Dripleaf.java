package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/** The big dripleaf, its stem and the small dripleaf. */
public abstract class Dripleaf extends ShapedBlock implements IGrowable {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    protected Dripleaf(float hardness, SoundType sound) {
        super(WATER_PLANT, hardness, sound);
        this.setHarvestLevel("axe", 0);
    }

    /** Vanilla tag {@code big_dripleaf_placeable}. */
    public static boolean canHoldBig(Block block) {
        return canHoldSmall(block) || block == Blocks.DIRT || block == Blocks.GRASS || block == Blocks.MYCELIUM || block == Blocks.FARMLAND || block == ModBlocks.ROOTED_DIRT;
    }

    /** Vanilla tag {@code small_dripleaf_placeable}. */
    public static boolean canHoldSmall(Block block) {
        return block == Blocks.CLAY || block == ModBlocks.MOSS_BLOCK;
    }

    private static boolean isFree(IBlockState state) {
        return state.getMaterial() == net.minecraft.block.material.Material.AIR || isWaterSource(state) || state.getBlock() == ModBlocks.SMALL_DRIPLEAF;
    }

    /** A stem of 1 to 4 blocks and a leaf, or less when something is in the way (vanilla {@code placeWithRandomHeight}). */
    public static void placeBig(GenWorld world, Random rand, BlockPos pos, EnumFacing facing) {
        int height = 2 + rand.nextInt(4);
        int free = 0;
        while (free < height && pos.getY() + free < 256 && isFree(world.getBlockState(pos.up(free)))) {
            free++;
        }
        for (int i = 0; i < free - 1; i++) {
            world.setBlock(pos.up(i), ModBlocks.BIG_DRIPLEAF_STEM.getDefaultState().withProperty(FACING, facing), 3);
        }
        if (free > 0) {
            world.setBlock(pos.up(free - 1), ModBlocks.BIG_DRIPLEAF.getDefaultState().withProperty(FACING, facing), 3);
        }
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) {
        return true;
    }

    public enum Tilt implements IStringSerializable {
        NONE("none", 15), UNSTABLE("unstable", 15), PARTIAL("partial", 13), FULL("full", 0);

        private final String name;
        @Nullable
        private final AxisAlignedBB leaf;

        Tilt(String name, int top) {
            this.name = name;
            this.leaf = top == 0 ? null : box(0, 11, 0, 16, top, 16);
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    /** The leaf holds an entity for one second, then it tilts. A redstone signal keeps it flat. */
    public static class Big extends Dripleaf {
        public static final PropertyEnum<Tilt> TILT = PropertyEnum.create("tilt", Tilt.class);

        public Big() {
            super(0.1F, ModSoundTypes.BIG_DRIPLEAF);
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.SOUTH).withProperty(TILT, Tilt.NONE));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, TILT); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta)).withProperty(TILT, Tilt.values()[meta >> 2]); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getHorizontalIndex() | state.getValue(TILT).ordinal() << 2; }
        @Override public int damageDropped(IBlockState state) { return 0; }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
            Tilt tilt = state.getValue(TILT);
            return tilt.leaf == null ? Stem.boxFor(state.getValue(FACING)).setMaxY(13.0D / 16.0D) : new AxisAlignedBB(0, 0, 0, 1, tilt.leaf.maxY, 1);
        }

        @Nullable
        @Override
        public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
            return state.getValue(TILT).leaf;
        }

        @Override
        public boolean isPassable(IBlockAccess world, BlockPos pos) {
            return false;
        }

        private static boolean canStay(IBlockAccess world, BlockPos pos) {
            Block below = world.getBlockState(pos.down()).getBlock();
            return below == ModBlocks.BIG_DRIPLEAF || below == ModBlocks.BIG_DRIPLEAF_STEM || canHoldBig(below);
        }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && canStay(world, pos);
        }

        @Override
        public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
            IBlockState below = world.getBlockState(pos.down());
            boolean longer = below.getBlock() == this || below.getBlock() == ModBlocks.BIG_DRIPLEAF_STEM;
            return this.getDefaultState().withProperty(FACING, longer ? below.getValue(FACING) : placer.getHorizontalFacing().getOpposite());
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (world.isRemote) {
                return;
            }
            if (!canStay(world, pos)) {
                popOff(world, pos);
            } else if (world.getBlockState(pos.up()).getBlock() == this) {
                world.setBlockState(pos, ModBlocks.BIG_DRIPLEAF_STEM.getDefaultState().withProperty(FACING, state.getValue(FACING)));
            } else if (state.getValue(TILT) != Tilt.NONE && world.isBlockPowered(pos)) {
                this.reset(world, pos, state);
            }
        }

        @Override
        public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
            if (!world.isRemote && state.getValue(TILT) == Tilt.NONE && entity.onGround && entity.posY > pos.getY() + 0.6875D && !world.isBlockPowered(pos)) {
                this.tilt(world, pos, state, Tilt.UNSTABLE, null);
            }
        }

        @Override
        public void onProjectileHit(World world, BlockPos pos, IBlockState state, Entity projectile) {
            this.tilt(world, pos, state, Tilt.FULL, ModSounds.BIG_DRIPLEAF_TILT_DOWN);
        }

        @Override
        public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (world.isRemote) {
                return;
            }
            Tilt tilt = state.getValue(TILT);
            if (tilt == Tilt.FULL || world.isBlockPowered(pos)) {
                this.reset(world, pos, state);
            } else if (tilt != Tilt.NONE) {
                this.tilt(world, pos, state, tilt == Tilt.UNSTABLE ? Tilt.PARTIAL : Tilt.FULL, ModSounds.BIG_DRIPLEAF_TILT_DOWN);
            }
        }

        private void tilt(World world, BlockPos pos, IBlockState state, Tilt tilt, @Nullable SoundEvent sound) {
            world.setBlockState(pos, state.withProperty(TILT, tilt), 2);
            if (sound != null) {
                playSound(world, pos, sound);
            }
            world.scheduleUpdate(pos, this, tilt == Tilt.FULL ? 100 : 10);
        }

        private void reset(World world, BlockPos pos, IBlockState state) {
            if (state.getValue(TILT) != Tilt.NONE) {
                world.setBlockState(pos, state.withProperty(TILT, Tilt.NONE), 2);
                playSound(world, pos, ModSounds.BIG_DRIPLEAF_TILT_UP);
            }
        }

        private static void playSound(World world, BlockPos pos, SoundEvent sound) {
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
        }

        @Override
        public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
            return pos.getY() < 255 && isFree(world.getBlockState(pos.up()));
        }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            if (this.canGrow(world, pos, state, false)) {
                world.setBlockState(pos, ModBlocks.BIG_DRIPLEAF_STEM.getDefaultState().withProperty(FACING, state.getValue(FACING)));
                world.setBlockState(pos.up(), this.getDefaultState().withProperty(FACING, state.getValue(FACING)));
            }
        }
    }

    public static class Stem extends Dripleaf {
        public Stem() {
            super(0.1F, ModSoundTypes.BIG_DRIPLEAF);
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.SOUTH));
        }

        static AxisAlignedBB boxFor(EnumFacing facing) {
            switch (facing) {
                case SOUTH: return box(5, 0, 1, 11, 16, 7);
                case EAST: return box(1, 0, 5, 7, 16, 11);
                case WEST: return box(9, 0, 5, 15, 16, 11);
                default: return box(5, 0, 9, 11, 16, 15);
            }
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta)); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getHorizontalIndex(); }
        @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return boxFor(state.getValue(FACING)); }
        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }
        @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
        @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(ModBlocks.BIG_DRIPLEAF); }
        @Override public net.minecraft.item.Item getItemDropped(IBlockState state, Random rand, int fortune) { return net.minecraft.item.Item.getItemFromBlock(ModBlocks.BIG_DRIPLEAF); }

        private boolean canStay(World world, BlockPos pos) {
            Block below = world.getBlockState(pos.down()).getBlock();
            Block above = world.getBlockState(pos.up()).getBlock();
            return (below == this || canHoldBig(below)) && (above == this || above == ModBlocks.BIG_DRIPLEAF);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.isRemote && !this.canStay(world, pos)) {
                world.scheduleUpdate(pos, this, 1);
            }
        }

        @Override
        public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (!world.isRemote && !this.canStay(world, pos)) {
                popOff(world, pos);
            }
        }

        private BlockPos leaf(World world, BlockPos pos) {
            BlockPos p = pos.up();
            while (world.getBlockState(p).getBlock() == this) {
                p = p.up();
            }
            return p;
        }

        @Override
        public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
            BlockPos leaf = this.leaf(world, pos);
            IBlockState leafState = world.getBlockState(leaf);
            return leafState.getBlock() instanceof Big && ((Big) leafState.getBlock()).canGrow(world, leaf, leafState, isClient);
        }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            BlockPos leaf = this.leaf(world, pos);
            ((Big) ModBlocks.BIG_DRIPLEAF).grow(world, rand, leaf, world.getBlockState(leaf));
        }
    }

    /** Two blocks high. It grows on clay and moss, or on dirt under water. */
    public static class Small extends Dripleaf {
        public static final PropertyBool UPPER = PropertyBool.create("upper");
        private static final AxisAlignedBB AABB = box(2, 0, 2, 14, 13, 14);

        public Small() {
            super(0.0F, ModSoundTypes.SMALL_DRIPLEAF);
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.SOUTH).withProperty(UPPER, false));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, UPPER); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta)).withProperty(UPPER, (meta & 4) != 0); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getHorizontalIndex() | (state.getValue(UPPER) ? 4 : 0); }
        @Override public int damageDropped(IBlockState state) { return 0; }
        @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return AABB.offset(state.getOffset(world, pos)); }
        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }
        @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
        @Override public EnumOffsetType getOffsetType() { return EnumOffsetType.XYZ; }

        /** The plant hides the water in 1.12, so a plant that already stands on dirt stays there. */
        private static boolean canStandOn(Block below, boolean water) {
            return canHoldSmall(below) || water && (below == Blocks.DIRT || below == Blocks.GRASS || below == Blocks.FARMLAND);
        }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && pos.getY() < 255 && world.getBlockState(pos.up()).getBlock().isReplaceable(world, pos.up())
                    && canStandOn(world.getBlockState(pos.down()).getBlock(), isWaterSource(world.getBlockState(pos)));
        }

        @Override
        public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
            return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
        }

        @Override
        public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
            world.setBlockState(pos.up(), state.withProperty(UPPER, true), 3);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (world.isRemote) {
                return;
            }
            boolean upper = state.getValue(UPPER);
            IBlockState other = world.getBlockState(upper ? pos.down() : pos.up());
            boolean whole = other.getBlock() == this && other.getValue(UPPER) != upper;
            if (!whole || !upper && !canStandOn(world.getBlockState(pos.down()).getBlock(), true)) {
                world.setBlockToAir(pos);
            }
        }

        /** Only shears give the plant. */
        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            EntityPlayer player = this.harvesters.get();
            if (player != null && player.getHeldItemMainhand().getItem() == Items.SHEARS) {
                drops.add(new ItemStack(this));
            }
        }

        @Override protected boolean canSilkHarvest() { return false; }

        @Override
        public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
            return true;
        }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            BlockPos lower = state.getValue(UPPER) ? pos.down() : pos;
            world.setBlockState(lower.up(), Blocks.AIR.getDefaultState(), 18);
            placeBig(GenWorld.live(world), rand, lower, state.getValue(FACING));
        }
    }
}
