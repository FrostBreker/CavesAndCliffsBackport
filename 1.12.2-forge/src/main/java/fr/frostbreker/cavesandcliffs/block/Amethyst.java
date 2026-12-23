package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** The blocks of the amethyst geode. */
public final class Amethyst {
    private Amethyst() {
    }

    /** A projectile makes the amethyst ring. */
    public static void chime(World world, BlockPos pos) {
        world.playSound(null, pos, ModSounds.AMETHYST_HIT, SoundCategory.BLOCKS, 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
        world.playSound(null, pos, ModSounds.AMETHYST_CHIME, SoundCategory.BLOCKS, 1.0F, 0.5F + world.rand.nextFloat() * 1.2F);
    }

    public static class Full extends Block {
        public Full() {
            super(Material.ROCK, MapColor.PURPLE);
            this.setHardness(1.5F);
            this.setSoundType(ModSoundTypes.AMETHYST);
            this.setHarvestLevel("pickaxe", 0);
        }
    }

    public static class Budding extends Full {
        public Budding() {
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (random.nextInt(5) != 0) {
                return;
            }
            EnumFacing dir = EnumFacing.values()[random.nextInt(6)];
            BlockPos target = pos.offset(dir);
            IBlockState there = world.getBlockState(target);
            Block next = null;
            if (there.getBlock().isAir(there, world, target) || ShapedBlock.isWaterSource(there)) {
                next = ModBlocks.SMALL_AMETHYST_BUD;
            } else if (there.getBlock() instanceof Cluster && there.getValue(Cluster.FACING) == dir) {
                next = there.getBlock() == ModBlocks.SMALL_AMETHYST_BUD ? ModBlocks.MEDIUM_AMETHYST_BUD
                        : there.getBlock() == ModBlocks.MEDIUM_AMETHYST_BUD ? ModBlocks.LARGE_AMETHYST_BUD
                        : there.getBlock() == ModBlocks.LARGE_AMETHYST_BUD ? ModBlocks.AMETHYST_CLUSTER : null;
            }
            if (next != null) {
                world.setBlockState(target, next.getDefaultState().withProperty(Cluster.FACING, dir));
            }
        }

        /** Budding amethyst drops nothing, even with silk touch. */
        @Override public int quantityDropped(Random random) { return 0; }
        @Override public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) { return false; }
        @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.DESTROY; }
    }

    /** The three buds and the cluster. */
    public static class Cluster extends ShapedBlock {
        public static final PropertyDirection FACING = BlockDirectional.FACING;
        private final AxisAlignedBB[] boxes = new AxisAlignedBB[6];
        private final boolean grown;

        public Cluster(int height, int offset, int light, boolean grown, SoundType sound) {
            super(Material.GLASS, 1.5F, sound);
            this.grown = grown;
            int far = 16 - offset;
            this.boxes[EnumFacing.UP.getIndex()] = box(offset, 0, offset, far, height, far);
            this.boxes[EnumFacing.DOWN.getIndex()] = box(offset, 16 - height, offset, far, 16, far);
            this.boxes[EnumFacing.NORTH.getIndex()] = box(offset, offset, 16 - height, far, far, 16);
            this.boxes[EnumFacing.SOUTH.getIndex()] = box(offset, offset, 0, far, far, height);
            this.boxes[EnumFacing.EAST.getIndex()] = box(0, offset, offset, height, far, far);
            this.boxes[EnumFacing.WEST.getIndex()] = box(16 - height, offset, offset, 16, far, far);
            this.setLightLevel(light / 15.0F);
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(FACING, EnumFacing.byIndex(meta)); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getIndex(); }
        @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return this.boxes[state.getValue(FACING).getIndex()]; }
        @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.DESTROY; }
        @Override public IBlockState withRotation(IBlockState state, Rotation rotation) { return state.withProperty(FACING, rotation.rotate(state.getValue(FACING))); }
        @Override public IBlockState withMirror(IBlockState state, Mirror mirror) { return state.withRotation(mirror.toRotation(state.getValue(FACING))); }
        @Override public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) { return true; }

        @Override
        public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side) {
            BlockPos support = pos.offset(side.getOpposite());
            return super.canPlaceBlockAt(world, pos) && world.getBlockState(support).isSideSolid(world, support, side);
        }

        @Override
        public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
            return this.getDefaultState().withProperty(FACING, facing);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            EnumFacing facing = state.getValue(FACING);
            BlockPos support = pos.offset(facing.getOpposite());
            if (!world.isRemote && !world.getBlockState(support).isSideSolid(world, support, facing)) {
                popOff(world, pos);
            }
        }

        /** Buds only drop with silk touch. A cluster gives 4 shards to a pickaxe, and 2 to anything else. */
        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            if (!this.grown) {
                return;
            }
            EntityPlayer player = this.harvesters.get();
            int count = 2;
            if (player != null && player.getHeldItemMainhand().getItem() instanceof ItemPickaxe) {
                Random rand = world instanceof World ? ((World) world).rand : RANDOM;
                count = 4 * (fortune > 0 ? Math.max(rand.nextInt(fortune + 2) - 1, 0) + 1 : 1);
            }
            drops.add(new ItemStack(ModItems.AMETHYST_SHARD, count));
        }
    }

    /** Tinted glass stops the light and always drops itself. */
    public static class TintedGlass extends BlockGlass {
        public TintedGlass() {
            super(Material.GLASS, false);
            this.setHardness(0.3F);
            this.setSoundType(SoundType.GLASS);
        }

        @Override public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) { return MapColor.GRAY; }
        @Override public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) { return 255; }
        @Override public int getLightOpacity(IBlockState state) { return 255; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.TRANSLUCENT; }
        @Override public int quantityDropped(Random random) { return 1; }
        @Override protected boolean canSilkHarvest() { return true; }
    }
}
