package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A block that does not fill its space. */
public abstract class ShapedBlock extends Block {
    /** A plant that water cannot wash away: these plants also live in water, and 1.12 has no waterlogged blocks. */
    public static final Material WATER_PLANT = new Material(MapColor.FOLIAGE) {
        @Override public boolean isSolid() { return false; }
        @Override public boolean blocksLight() { return false; }
        @Override public boolean blocksMovement() { return true; }
    };

    static {
        // Pistons break the plant.
        try {
            java.lang.reflect.Method destroy = null;
            for (java.lang.reflect.Method method : Material.class.getDeclaredMethods()) {
                if (method.getName().equals("setNoPushMobility") || method.getName().equals("func_76219_n")) {
                    destroy = method;
                }
            }
            if (destroy != null) {
                destroy.setAccessible(true);
                destroy.invoke(WATER_PLANT);
            }
        } catch (ReflectiveOperationException ignored) {
            // The plant can then be pushed, which is harmless.
        }
    }

    protected ShapedBlock(Material material, float hardness, SoundType sound) {
        super(material);
        this.setHardness(hardness);
        this.setSoundType(sound);
    }

    static AxisAlignedBB box(double x0, double y0, double z0, double x1, double y1, double z1) {
        return new AxisAlignedBB(x0 / 16.0D, y0 / 16.0D, z0 / 16.0D, x1 / 16.0D, y1 / 16.0D, z1 / 16.0D);
    }

    static boolean isWaterSource(IBlockState state) {
        return state.getMaterial() == Material.WATER && state.getBlock() instanceof net.minecraft.block.BlockLiquid && state.getValue(net.minecraft.block.BlockLiquid.LEVEL) == 0;
    }

    /** Breaks the block and drops it, with the particles and the sound. */
    static void popOff(World world, BlockPos pos) {
        world.destroyBlock(pos, true);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    /** Something flew into the block (called on the server for arrows, snowballs, fireballs...). */
    public void onProjectileHit(World world, BlockPos pos, IBlockState state, Entity projectile) {
    }

    static ItemStack stack(Block block) {
        return new ItemStack(block);
    }
}
