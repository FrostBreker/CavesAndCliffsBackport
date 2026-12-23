package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Vanilla 1.17 azalea tree: a bent oak trunk, 50 leaf tries around each branch block, one leaf out of four in flower. */
public final class AzaleaTree {
    private AzaleaTree() {
    }

    /** @param pos the block over the ground, where the trunk starts */
    public static boolean place(GenWorld world, Random rand, BlockPos pos) {
        int height = 4 + rand.nextInt(3);
        if (pos.getY() < 1 || pos.getY() + height + 1 > 255) {
            return false;
        }
        for (int y = 0; y <= height + 1; y++) {
            int radius = y < 1 ? 0 : 1;
            for (BlockPos near : BlockPos.getAllInBox(pos.add(-radius, y, -radius), pos.add(radius, y, radius))) {
                IBlockState state = world.getBlockState(near);
                if (!canReplace(state) && !isLog(state.getBlock()) && !near.equals(pos)) {
                    return false;
                }
            }
        }

        world.setBlock(pos.down(), ModBlocks.ROOTED_DIRT.getDefaultState(), 3);
        EnumFacing bend = EnumFacing.Plane.HORIZONTAL.random(rand);
        List<BlockPos> foliage = new ArrayList<>();
        BlockPos cursor = pos;
        int top = height - 1;
        for (int y = 0; y <= top; y++) {
            if (y + 1 >= top + rand.nextInt(2)) {
                cursor = cursor.offset(bend);
            }
            placeLog(world, cursor);
            if (y >= 3) {
                foliage.add(cursor);
            }
            cursor = cursor.up();
        }
        int length = 1 + rand.nextInt(2);
        for (int i = 0; i <= length; i++) {
            placeLog(world, cursor);
            foliage.add(cursor);
            cursor = cursor.offset(bend);
        }

        for (BlockPos center : foliage) {
            for (int i = 0; i < 50; i++) {
                BlockPos leaf = center.add(rand.nextInt(3) - rand.nextInt(3), rand.nextInt(2) - rand.nextInt(2), rand.nextInt(3) - rand.nextInt(3));
                if (canReplace(world.getBlockState(leaf))) {
                    Block leaves = rand.nextInt(4) == 0 ? ModBlocks.FLOWERING_AZALEA_LEAVES : ModBlocks.AZALEA_LEAVES;
                    world.setBlock(leaf, leaves.getDefaultState().withProperty(net.minecraft.block.BlockLeaves.CHECK_DECAY, false), 3);
                }
            }
        }
        return true;
    }

    private static boolean isLog(Block block) {
        return block == Blocks.LOG || block == Blocks.LOG2;
    }

    /** Vanilla {@code TreeFeature.validTreePos}: air, water, leaves and small plants. */
    private static boolean canReplace(IBlockState state) {
        Material material = state.getMaterial();
        return material == Material.AIR || material == Material.LEAVES || material == Material.WATER || material == Material.VINE || state.getBlock() == Blocks.DEADBUSH
                || state.getBlock() == Blocks.TALLGRASS || state.getBlock() == Blocks.DOUBLE_PLANT || state.getBlock() == ModBlocks.HANGING_ROOTS || state.getBlock() == ModBlocks.GLOW_LICHEN;
    }

    private static void placeLog(GenWorld world, BlockPos pos) {
        if (canReplace(world.getBlockState(pos))) {
            world.setBlock(pos, Blocks.LOG.getDefaultState(), 3);
        }
    }
}
