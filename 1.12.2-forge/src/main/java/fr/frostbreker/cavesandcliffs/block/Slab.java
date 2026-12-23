package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** A slab with its three forms in one block, as in the modern versions. */
public class Slab extends Block {
    public enum Type implements IStringSerializable {
        BOTTOM("bottom"), TOP("top"), DOUBLE("double");

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    public static final PropertyEnum<Type> TYPE = PropertyEnum.create("type", Type.class);
    private static final AxisAlignedBB BOTTOM_AABB = new AxisAlignedBB(0, 0, 0, 1, 0.5, 1);
    private static final AxisAlignedBB TOP_AABB = new AxisAlignedBB(0, 0.5, 0, 1, 1, 1);

    public Slab(Material material, float hardness, float resistance, int harvestLevel, SoundType sound) {
        super(material);
        this.setHardness(hardness);
        // 1.12 stores three times the value and divides it by five.
        this.setResistance(resistance * 5.0F / 3.0F);
        this.setHarvestLevel("pickaxe", harvestLevel);
        this.setSoundType(sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, Type.BOTTOM));
        this.setLightOpacity(255);
        this.useNeighborBrightness = true;
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return state.getValue(TYPE) == Type.DOUBLE; }
    @Override public boolean isFullCube(IBlockState state) { return state.getValue(TYPE) == Type.DOUBLE; }
    @Override public boolean isFullBlock(IBlockState state) { return state.getValue(TYPE) == Type.DOUBLE; }
    @Override public boolean isTopSolid(IBlockState state) { return state.getValue(TYPE) != Type.BOTTOM; }
    @Override protected boolean canSilkHarvest() { return false; }
    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, TYPE); }
    @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(TYPE, Type.values()[meta % 3]); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(TYPE).ordinal(); }
    @Override public int quantityDropped(IBlockState state, int fortune, Random random) { return state.getValue(TYPE) == Type.DOUBLE ? 2 : 1; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        Type type = state.getValue(TYPE);
        return type == Type.DOUBLE || type == Type.TOP && face == EnumFacing.UP || type == Type.BOTTOM && face == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean doesSideBlockRendering(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing face) {
        return this.getBlockFaceShape(world, state, pos, face) == BlockFaceShape.SOLID;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return side.getAxis() != EnumFacing.Axis.Y && !this.isOpaqueCube(state) || super.shouldSideBeRendered(state, world, pos, side);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        Type type = state.getValue(TYPE);
        return type == Type.DOUBLE ? FULL_BLOCK_AABB : type == Type.TOP ? TOP_AABB : BOTTOM_AABB;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        boolean top = facing == EnumFacing.DOWN || facing != EnumFacing.UP && hitY > 0.5F;
        return this.getDefaultState().withProperty(TYPE, top ? Type.TOP : Type.BOTTOM);
    }

    /** Merges two halves into a double slab, when the clicked block or the one in front of it holds the other half. */
    public static class SlabItem extends ItemBlock {
        public SlabItem(Slab slab) {
            super(slab);
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            ItemStack stack = player.getHeldItem(hand);
            if (!stack.isEmpty() && player.canPlayerEdit(pos.offset(facing), facing, stack)) {
                IBlockState state = world.getBlockState(pos);
                boolean inFront = state.getBlock() == this.block && (state.getValue(TYPE) == Type.BOTTOM && facing == EnumFacing.UP || state.getValue(TYPE) == Type.TOP && facing == EnumFacing.DOWN);
                if (inFront && this.merge(player, stack, world, pos, state) || this.merge(player, stack, world, pos.offset(facing), world.getBlockState(pos.offset(facing)))) {
                    return EnumActionResult.SUCCESS;
                }
            }
            return super.onItemUse(player, world, pos, hand, facing, hitX, hitY, hitZ);
        }

        private boolean merge(EntityPlayer player, ItemStack stack, World world, BlockPos pos, IBlockState state) {
            if (state.getBlock() != this.block || state.getValue(TYPE) == Type.DOUBLE) {
                return false;
            }
            IBlockState full = state.withProperty(TYPE, Type.DOUBLE);
            if (!world.checkNoEntityCollision(FULL_BLOCK_AABB.offset(pos)) || !world.setBlockState(pos, full, 11)) {
                return false;
            }
            SoundType sound = this.block.getSoundType(full, world, pos, player);
            world.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            stack.shrink(1);
            return true;
        }

        @SideOnly(Side.CLIENT)
        @Override
        public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() == this.block && (state.getValue(TYPE) == Type.BOTTOM && side == EnumFacing.UP || state.getValue(TYPE) == Type.TOP && side == EnumFacing.DOWN)) {
                return true;
            }
            IBlockState front = world.getBlockState(pos.offset(side));
            return front.getBlock() == this.block && front.getValue(TYPE) != Type.DOUBLE || super.canPlaceBlockOnSide(world, pos, side, player, stack);
        }
    }
}
