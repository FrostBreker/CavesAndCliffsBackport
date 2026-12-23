package fr.frostbreker.cavesandcliffs.world;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * The world as the features see it. While a chunk generates only four chunks are loaded, and a look at another one
 * would generate it too, and so on: outside of them everything is bedrock.
 */
public final class GenWorld {
    private final World world;
    private final boolean generating;
    private final int minX;
    private final int minZ;

    private GenWorld(World world, boolean generating, int minX, int minZ) {
        this.world = world;
        this.generating = generating;
        this.minX = minX;
        this.minZ = minZ;
    }

    /** A feature that a player grows. */
    public static GenWorld live(World world) {
        return new GenWorld(world, false, 0, 0);
    }

    /** @param minX the lowest x of the chunk that generates */
    public static GenWorld generating(World world, int minX, int minZ) {
        return new GenWorld(world, true, minX, minZ);
    }

    public World world() {
        return this.world;
    }

    private boolean isInside(BlockPos pos, int margin) {
        return !this.generating || pos.getX() >= this.minX + margin && pos.getX() < this.minX + 32 - margin && pos.getZ() >= this.minZ + margin && pos.getZ() < this.minZ + 32 - margin;
    }

    /** One block less than the loaded area, so that a block can look at its neighbours. */
    public boolean canWrite(BlockPos pos) {
        return pos.getY() >= 1 && pos.getY() <= 255 && this.isInside(pos, 1);
    }

    public IBlockState getBlockState(BlockPos pos) {
        return this.isInside(pos, 0) ? this.world.getBlockState(pos) : Blocks.BEDROCK.getDefaultState();
    }

    public void setBlock(BlockPos pos, IBlockState state) {
        this.setBlock(pos, state, 2);
    }

    public void setBlock(BlockPos pos, IBlockState state, int flags) {
        if (this.canWrite(pos)) {
            this.world.setBlockState(pos, state, this.generating ? 2 | 16 : flags);
        }
    }

    public boolean isAir(BlockPos pos) {
        return isAir(this.getBlockState(pos));
    }

    public static boolean isAir(IBlockState state) {
        return state.getMaterial() == Material.AIR;
    }

    /** The side of this block can hold a plant. */
    public boolean isSturdy(BlockPos pos, EnumFacing side) {
        return this.isInside(pos, 0) && this.world.getBlockState(pos).isSideSolid(this.world, pos, side);
    }

    /** The first free block over the ground, the sea and the leaves. */
    public BlockPos surface(BlockPos pos) {
        return new BlockPos(pos.getX(), this.world.getHeight(pos.getX(), pos.getZ()), pos.getZ());
    }
}
