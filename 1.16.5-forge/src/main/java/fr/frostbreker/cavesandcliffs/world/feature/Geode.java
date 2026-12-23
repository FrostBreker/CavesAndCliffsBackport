package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.AmethystClusterBlock;
import fr.frostbreker.cavesandcliffs.block.BuddingAmethystBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.Direction;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.MaxMinNoiseMixer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Vanilla 1.17 amethyst geode: smooth basalt, calcite, amethyst with 8.3 % budding amethyst, and a crack 95 % of the time. */
public final class Geode {
    private static final double FILLING = 1.7D, INNER = 2.2D, MIDDLE = 3.2D, OUTER = 4.2D;

    private Geode() {
    }

    public static boolean place(ISeedReader world, Random rand, BlockPos origin) {
        int points = Gen.between(rand, 3, 4);
        double spread = points / 6.0D;
        BlockPos[] centers = new BlockPos[points];
        int[] offsets = new int[points];
        double filling = 1.0D / Math.sqrt(FILLING);
        double inner = 1.0D / Math.sqrt(INNER + spread);
        double middle = 1.0D / Math.sqrt(MIDDLE + spread);
        double outer = 1.0D / Math.sqrt(OUTER + spread);
        double crackSize = 1.0D / Math.sqrt(2.0D + rand.nextDouble() / 2.0D + (points > 3 ? spread : 0.0D));
        boolean cracked = rand.nextFloat() < 0.95D;
        int invalid = 0;
        for (int i = 0; i < points; i++) {
            centers[i] = origin.offset(Gen.between(rand, 4, 6), Gen.between(rand, 4, 6), Gen.between(rand, 4, 6));
            BlockState state = world.getBlockState(centers[i]);
            if ((state.isAir() || state.is(Gen.GEODE_INVALID)) && ++invalid > 1) {
                return false;
            }
            offsets[i] = Gen.between(rand, 1, 2);
        }
        BlockPos[] crack = new BlockPos[0];
        if (cracked) {
            int side = rand.nextInt(4);
            int far = points * 2 + 1;
            int x = side == 0 || side == 2 ? far : 0;
            int z = side == 1 || side == 2 ? far : 0;
            crack = new BlockPos[]{origin.offset(x, 7, z), origin.offset(x, 5, z), origin.offset(x, 1, z)};
        }
        MaxMinNoiseMixer noise = MaxMinNoiseMixer.create(new SharedSeedRandom(world.getSeed()), -4, new DoubleArrayList(new double[]{1.0D}));

        List<BlockPos> buds = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-16, -16, -16), origin.offset(16, 16, 16))) {
            // A point farther than this cannot reach the outer layer, so skip the noise.
            double near = Double.MAX_VALUE;
            for (BlockPos center : centers) {
                near = Math.min(near, center.distSqr(pos));
            }
            if (near > 160.0D || !Gen.canWrite(world, pos)) {
                continue;
            }
            double wobble = noise.getValue(pos.getX(), pos.getY(), pos.getZ()) * 0.05D;
            double value = 0.0D;
            for (int i = 0; i < points; i++) {
                value += 1.0D / Math.sqrt(centers[i].distSqr(pos) + offsets[i]) + wobble;
            }
            if (value < outer) {
                continue;
            }
            double crackValue = 0.0D;
            for (BlockPos center : crack) {
                crackValue += 1.0D / Math.sqrt(center.distSqr(pos) + 2.0D) + wobble;
            }
            if (cracked && crackValue >= crackSize && value < filling) {
                set(world, pos, Blocks.AIR.defaultBlockState());
                for (Direction direction : Direction.values()) {
                    BlockPos side = pos.relative(direction);
                    FluidState fluid = world.getFluidState(side);
                    if (!fluid.isEmpty()) {
                        world.getLiquidTicks().scheduleTick(side, fluid.getType(), 0);
                    }
                }
            } else if (value >= filling) {
                set(world, pos, Blocks.AIR.defaultBlockState());
            } else if (value >= inner) {
                boolean budding = rand.nextFloat() < 0.083D;
                set(world, pos, (budding ? ModBlocks.BUDDING_AMETHYST : ModBlocks.AMETHYST_BLOCK).get().defaultBlockState());
                if (budding && rand.nextFloat() < 0.35D) {
                    buds.add(pos.immutable());
                }
            } else {
                set(world, pos, (value >= middle ? ModBlocks.CALCITE : ModBlocks.SMOOTH_BASALT).get().defaultBlockState());
            }
        }

        Block[] stages = {ModBlocks.SMALL_AMETHYST_BUD.get(), ModBlocks.MEDIUM_AMETHYST_BUD.get(), ModBlocks.LARGE_AMETHYST_BUD.get(), ModBlocks.AMETHYST_CLUSTER.get()};
        for (BlockPos pos : buds) {
            Block bud = stages[rand.nextInt(stages.length)];
            for (Direction direction : Direction.values()) {
                BlockPos side = pos.relative(direction);
                BlockState old = world.getBlockState(side);
                if (BuddingAmethystBlock.canClusterGrowAtState(old)) {
                    set(world, side, bud.defaultBlockState().setValue(AmethystClusterBlock.FACING, direction)
                            .setValue(AmethystClusterBlock.WATERLOGGED, old.getFluidState().isSource()));
                    break;
                }
            }
        }
        return true;
    }

    private static void set(ISeedReader world, BlockPos pos, BlockState state) {
        if (!world.getBlockState(pos).is(Gen.FEATURES_CANNOT_REPLACE)) {
            Gen.set(world, pos, state);
        }
    }
}
