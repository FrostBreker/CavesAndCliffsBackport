package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.feature.TreeFeature;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** Vanilla 1.17 azalea tree: a bent oak trunk, 50 leaf tries around each branch block, one leaf out of four in flower. */
public final class AzaleaTree {
    private AzaleaTree() {
    }

    /** @param pos the block over the ground, where the trunk starts */
    public static boolean place(ISeedReader world, Random rand, BlockPos pos) {
        int height = 4 + rand.nextInt(3);
        if (pos.getY() < 1 || pos.getY() + height + 1 > 255) {
            return false;
        }
        for (int y = 0; y <= height + 1; y++) {
            int radius = y < 1 ? 0 : 1;
            for (BlockPos near : BlockPos.betweenClosed(pos.offset(-radius, y, -radius), pos.offset(radius, y, radius))) {
                if (!TreeFeature.isFree(world, near) && !near.equals(pos)) {
                    return false;
                }
            }
        }

        Gen.set(world, pos.below(), ModBlocks.ROOTED_DIRT.get().defaultBlockState());
        Direction bend = Direction.Plane.HORIZONTAL.getRandomDirection(rand);
        List<BlockPos> logs = new ArrayList<>();
        List<BlockPos> foliage = new ArrayList<>();
        BlockPos.Mutable cursor = pos.mutable();
        int top = height - 1;
        for (int y = 0; y <= top; y++) {
            if (y + 1 >= top + rand.nextInt(2)) {
                cursor.move(bend);
            }
            placeLog(world, cursor, logs);
            if (y >= 3) {
                foliage.add(cursor.immutable());
            }
            cursor.move(Direction.UP);
        }
        int length = 1 + rand.nextInt(2);
        for (int i = 0; i <= length; i++) {
            placeLog(world, cursor, logs);
            foliage.add(cursor.immutable());
            cursor.move(bend);
        }

        for (BlockPos center : foliage) {
            for (int i = 0; i < 50; i++) {
                cursor.set(center.getX() + rand.nextInt(3) - rand.nextInt(3), center.getY() + rand.nextInt(2) - rand.nextInt(2), center.getZ() + rand.nextInt(3) - rand.nextInt(3));
                if (TreeFeature.validTreePos(world, cursor)) {
                    BlockState leaves = (rand.nextInt(4) == 0 ? ModBlocks.FLOWERING_AZALEA_LEAVES : ModBlocks.AZALEA_LEAVES).get().defaultBlockState();
                    setWithNeighbours(world, cursor, leaves);
                }
            }
        }
        updateLeafDistances(world, logs);
        return true;
    }

    private static void placeLog(ISeedReader world, BlockPos pos, List<BlockPos> logs) {
        if (TreeFeature.validTreePos(world, pos)) {
            setWithNeighbours(world, pos, Blocks.OAK_LOG.defaultBlockState());
            logs.add(pos.immutable());
        }
    }

    private static void setWithNeighbours(ISeedReader world, BlockPos pos, BlockState state) {
        if (Gen.canWrite(world, pos)) {
            world.setBlock(pos, state, 19);
        }
    }

    /** Without the right distance the leaves decay. */
    private static void updateLeafDistances(ISeedReader world, List<BlockPos> logs) {
        Deque<BlockPos> queue = new ArrayDeque<>(logs);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            BlockState state = world.getBlockState(pos);
            int distance = state.hasProperty(LeavesBlock.DISTANCE) ? state.getValue(LeavesBlock.DISTANCE) : 0;
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                BlockState leaves = world.getBlockState(next);
                if (leaves.hasProperty(LeavesBlock.DISTANCE) && leaves.getValue(LeavesBlock.DISTANCE) > distance + 1) {
                    setWithNeighbours(world, next, leaves.setValue(LeavesBlock.DISTANCE, distance + 1));
                    queue.add(next);
                }
            }
        }
    }
}
