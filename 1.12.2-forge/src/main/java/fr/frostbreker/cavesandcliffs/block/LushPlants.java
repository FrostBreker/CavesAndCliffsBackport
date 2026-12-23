package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import fr.frostbreker.cavesandcliffs.world.feature.AzaleaTree;
import fr.frostbreker.cavesandcliffs.world.feature.VegetationPatch;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** The small blocks of the lush caves. */
public final class LushPlants {
    private LushPlants() {
    }

    /** Breaks when it loses its support. */
    private abstract static class Attached extends ShapedBlock {
        private final AxisAlignedBB box;

        Attached(Material material, float hardness, SoundType sound, AxisAlignedBB box) {
            super(material, hardness, sound);
            this.box = box;
        }

        protected abstract boolean canStay(World world, BlockPos pos);

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
            return this.box;
        }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && this.canStay(world, pos);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.isRemote && !this.canStay(world, pos)) {
                popOff(world, pos);
            }
        }
    }

    public static class HangingRoots extends Attached {
        public HangingRoots() {
            super(ShapedBlock.WATER_PLANT, 0.0F, ModSoundTypes.HANGING_ROOTS, ShapedBlock.box(2, 10, 2, 14, 16, 14));
        }

        @Override protected boolean canStay(World world, BlockPos pos) { return world.getBlockState(pos.up()).isSideSolid(world, pos.up(), EnumFacing.DOWN); }
        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }
        @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
        @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return true; }
        @Override public EnumOffsetType getOffsetType() { return EnumOffsetType.XZ; }
        @Override public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) { return MapColor.DIRT; }

        /** Only shears and silk touch give the roots. */
        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            EntityPlayer player = this.harvesters.get();
            if (player != null && player.getHeldItemMainhand().getItem() == Items.SHEARS) {
                drops.add(new ItemStack(this));
            }
        }

        @Override public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) { return true; }
    }

    public static class SporeBlossom extends Attached {
        public SporeBlossom() {
            super(Material.PLANTS, 0.0F, ModSoundTypes.SPORE_BLOSSOM, ShapedBlock.box(2, 13, 2, 14, 16, 14));
        }

        @Override
        protected boolean canStay(World world, BlockPos pos) {
            BlockFaceShape shape = world.getBlockState(pos.up()).getBlockFaceShape(world, pos.up(), EnumFacing.DOWN);
            return shape == BlockFaceShape.SOLID || shape == BlockFaceShape.CENTER || shape == BlockFaceShape.CENTER_BIG || shape == BlockFaceShape.MIDDLE_POLE || shape == BlockFaceShape.MIDDLE_POLE_THICK;
        }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && world.getBlockState(pos).getMaterial() != Material.WATER;
        }

        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }

        @SideOnly(Side.CLIENT)
        @Override
        public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
            CaveParticle.FALLING_SPORE_BLOSSOM.spawn(world, pos.getX() + rand.nextDouble(), pos.getY() + 0.7D, pos.getZ() + rand.nextDouble(), 0.0D, 0.0D, 0.0D);
            for (int i = 0; i < 14; i++) {
                BlockPos p = pos.add(MathHelper.getInt(rand, -10, 10), -rand.nextInt(10), MathHelper.getInt(rand, -10, 10));
                if (!world.getBlockState(p).isFullCube()) {
                    CaveParticle.SPORE_BLOSSOM_AIR.spawn(world, p.getX() + rand.nextDouble(), p.getY() + rand.nextDouble(), p.getZ() + rand.nextDouble(), 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    public static class MossCarpet extends Attached {
        public MossCarpet() {
            super(Material.PLANTS, 0.1F, ModSoundTypes.MOSS_CARPET, ShapedBlock.box(0, 0, 0, 16, 1, 16));
            this.setHarvestLevel("hoe", 0);
        }

        @Override protected boolean canStay(World world, BlockPos pos) { return !world.isAirBlock(pos.down()); }
        @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
        @Override public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) { return MapColor.GREEN; }
        @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.DESTROY; }

        @Override
        public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
            return face == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
        }
    }

    /** Bone meal covers the stone around with moss and plants. */
    public static class Moss extends Block implements IGrowable {
        public Moss() {
            super(Material.GRASS, MapColor.GREEN);
            this.setHardness(0.1F);
            this.setSoundType(ModSoundTypes.MOSS);
            this.setHarvestLevel("hoe", 0);
        }

        @Override public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) { return world.isAirBlock(pos.up()); }
        @Override public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) { return true; }
        @Override public void grow(World world, Random rand, BlockPos pos, IBlockState state) { VegetationPatch.MOSS_BONEMEAL.place(GenWorld.live(world), rand, pos.up()); }

        /** Grass, flowers and saplings grow on it. */
        @Override
        public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, IPlantable plant) {
            return direction == EnumFacing.UP && plant.getPlantType(world, pos.up()) == EnumPlantType.Plains || super.canSustainPlant(state, world, pos, direction, plant);
        }
    }

    /** Bone meal grows hanging roots under it. */
    public static class RootedDirt extends Block implements IGrowable {
        public RootedDirt() {
            super(Material.GROUND, MapColor.DIRT);
            this.setHardness(0.5F);
            this.setSoundType(ModSoundTypes.ROOTED_DIRT);
            this.setHarvestLevel("shovel", 0);
        }

        @Override public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) { return world.isAirBlock(pos.down()); }
        @Override public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) { return true; }
        @Override public void grow(World world, Random rand, BlockPos pos, IBlockState state) { world.setBlockState(pos.down(), ModBlocks.HANGING_ROOTS.getDefaultState()); }

        /** Grass, flowers and saplings grow on it. */
        @Override
        public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, IPlantable plant) {
            return direction == EnumFacing.UP && plant.getPlantType(world, pos.up()) == EnumPlantType.Plains || super.canSustainPlant(state, world, pos, direction, plant);
        }
    }

    /** Bone meal grows an azalea tree 45 % of the time. */
    public static class Azalea extends Attached implements IGrowable {
        private static final AxisAlignedBB TOP = ShapedBlock.box(0, 8, 0, 16, 16, 16);
        private static final AxisAlignedBB STEM = ShapedBlock.box(6, 0, 6, 10, 8, 10);

        public Azalea(SoundType sound) {
            super(Material.PLANTS, 0.0F, sound, FULL_BLOCK_AABB);
        }

        public static boolean canGrowOn(IBlockState state) {
            Block block = state.getBlock();
            return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND || block == Blocks.CLAY || block == ModBlocks.ROOTED_DIRT || block == ModBlocks.MOSS_BLOCK;
        }

        @Override protected boolean canStay(World world, BlockPos pos) { return canGrowOn(world.getBlockState(pos.down())); }
        @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return false; }
        @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.DESTROY; }

        @Override
        public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
            return face == EnumFacing.UP ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
        }

        @Override
        public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> boxes, @Nullable net.minecraft.entity.Entity entity, boolean actual) {
            addCollisionBoxToList(pos, entityBox, boxes, TOP);
            addCollisionBoxToList(pos, entityBox, boxes, STEM);
        }

        @Override public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) { return !world.getBlockState(pos.up()).getMaterial().isLiquid(); }
        @Override public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) { return world.rand.nextFloat() < 0.45F; }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            if (!TerrainGen.saplingGrowTree(world, rand, pos)) {
                return;
            }
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 4);
            if (!AzaleaTree.place(GenWorld.live(world), rand, pos)) {
                world.setBlockState(pos, state, 4);
            }
        }
    }

    /** Leaves that decay away from the logs. They drop an azalea (5 %) and sticks (2 %), and themselves with shears or silk touch. */
    public static class Leaves extends BlockLeaves {
        private static final float[] SAPLING_CHANCE = {0.05F, 0.0625F, 0.083333336F, 0.1F};
        private static final float[] STICK_CHANCE = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};
        private final Supplier<Block> sapling;

        public Leaves(Supplier<Block> sapling) {
            this.sapling = sapling;
            this.setHardness(0.2F);
            this.setLightOpacity(1);
            this.setSoundType(ModSoundTypes.AZALEA_LEAVES);
            this.setHarvestLevel("hoe", 0);
            this.setDefaultState(this.blockState.getBaseState().withProperty(CHECK_DECAY, true).withProperty(DECAYABLE, true));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, CHECK_DECAY, DECAYABLE); }
        @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(DECAYABLE, (meta & 4) == 0).withProperty(CHECK_DECAY, (meta & 8) > 0); }
        @Override public int getMetaFromState(IBlockState state) { return (state.getValue(DECAYABLE) ? 0 : 4) | (state.getValue(CHECK_DECAY) ? 8 : 0); }

        /** A player places leaves that never decay. */
        @Override
        public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, net.minecraft.entity.EntityLivingBase placer) {
            return this.getDefaultState().withProperty(DECAYABLE, false).withProperty(CHECK_DECAY, false);
        }

        @Override public BlockPlanks.EnumType getWoodType(int meta) { return BlockPlanks.EnumType.OAK; }
        @Override public boolean isOpaqueCube(IBlockState state) { return Blocks.LEAVES.isOpaqueCube(state); }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return Blocks.LEAVES.getRenderLayer(); }

        @SideOnly(Side.CLIENT)
        @Override
        public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
            return Blocks.LEAVES.getRenderLayer() == BlockRenderLayer.CUTOUT_MIPPED || !world.getBlockState(pos.offset(side)).doesSideBlockRendering(world, pos.offset(side), side.getOpposite());
        }

        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Item.getItemFromBlock(this.sapling.get()); }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            Random rand = world instanceof World ? ((World) world).rand : RANDOM;
            if (rand.nextFloat() < SAPLING_CHANCE[Math.min(fortune, 3)]) {
                drops.add(new ItemStack(this.sapling.get()));
            }
            if (rand.nextFloat() < STICK_CHANCE[Math.min(fortune, 4)]) {
                drops.add(new ItemStack(Items.STICK, 1 + rand.nextInt(2)));
            }
        }

        @Override protected ItemStack getSilkTouchDrop(IBlockState state) { return new ItemStack(this); }
        @Override protected boolean canSilkHarvest() { return true; }
        @Override public NonNullList<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) { return NonNullList.withSize(1, new ItemStack(this)); }
    }

    /** An azalea in a flower pot. A hand takes the azalea back. */
    public static class Potted extends ShapedBlock {
        private final Supplier<Block> plant;

        public Potted(Supplier<Block> plant) {
            super(Material.CIRCUITS, 0.0F, SoundType.STONE);
            this.plant = plant;
        }

        @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return ShapedBlock.box(5, 0, 5, 11, 6, 11); }
        @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(this.plant.get()); }
        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Items.FLOWER_POT; }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            drops.add(new ItemStack(Items.FLOWER_POT));
            drops.add(new ItemStack(this.plant.get()));
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.isRemote && !world.getBlockState(pos.down()).isTopSolid()) {
                popOff(world, pos);
            }
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            if (!world.isRemote) {
                ItemStack plant = new ItemStack(this.plant.get());
                if (player.getHeldItem(hand).isEmpty()) {
                    player.setHeldItem(hand, plant);
                } else if (!player.addItemStackToInventory(plant)) {
                    player.dropItem(plant, false);
                }
                world.setBlockState(pos, Blocks.FLOWER_POT.getDefaultState());
            }
            return true;
        }
    }
}
