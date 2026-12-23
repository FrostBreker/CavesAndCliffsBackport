package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.Amethyst;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import fr.frostbreker.cavesandcliffs.world.OctaveNoise;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Vanilla 1.17 amethyst geode. */
public final class Geode {
    private static final double FILLING = 1.7D, INNER = 2.2D, MIDDLE = 3.2D, OUTER = 4.2D;

    private Geode() {
    }

    /** The middle of the geode is 5 blocks from the origin on each axis. */
    public static boolean place(GenWorld world, Random rand, BlockPos origin) {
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
            centers[i] = origin.add(Gen.between(rand, 4, 6), Gen.between(rand, 4, 6), Gen.between(rand, 4, 6));
            IBlockState state = world.getBlockState(centers[i]);
            if ((GenWorld.isAir(state) || Gen.isGeodeInvalid(state)) && ++invalid > 1) {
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
            crack = new BlockPos[]{origin.add(x, 7, z), origin.add(x, 5, z), origin.add(x, 1, z)};
        }
        OctaveNoise noise = new OctaveNoise(new Random(world.world().getSeed()), -4, 1.0D);

        List<BlockPos> buds = new ArrayList<>();
        List<BlockPos> opened = new ArrayList<>();
        for (BlockPos pos : BlockPos.getAllInBox(origin.add(-11, -11, -11), origin.add(20, 20, 20))) {
            // A point farther than this cannot reach the outer layer, so skip the noise.
            double near = Double.MAX_VALUE;
            for (BlockPos center : centers) {
                near = Math.min(near, center.distanceSq(pos));
            }
            if (near > 160.0D || !world.canWrite(pos)) {
                continue;
            }
            double wobble = noise.getValue(pos.getX(), pos.getY(), pos.getZ()) * 0.05D;
            double value = 0.0D;
            for (int i = 0; i < points; i++) {
                value += 1.0D / Math.sqrt(centers[i].distanceSq(pos) + offsets[i]) + wobble;
            }
            if (value < outer) {
                continue;
            }
            double crackValue = 0.0D;
            for (BlockPos center : crack) {
                crackValue += 1.0D / Math.sqrt(center.distanceSq(pos) + 2.0D) + wobble;
            }
            if (cracked && crackValue >= crackSize && value < filling) {
                set(world, pos, Blocks.AIR.getDefaultState());
                opened.add(pos);
            } else if (value >= filling) {
                set(world, pos, Blocks.AIR.getDefaultState());
            } else if (value >= inner) {
                boolean budding = rand.nextFloat() < 0.083D;
                set(world, pos, (budding ? ModBlocks.BUDDING_AMETHYST : ModBlocks.AMETHYST_BLOCK).getDefaultState());
                if (budding && rand.nextFloat() < 0.35D) {
                    buds.add(pos);
                }
            } else {
                set(world, pos, (value >= middle ? ModBlocks.CALCITE : ModBlocks.SMOOTH_BASALT).getDefaultState());
            }
        }
        // The liquids around the crack run into the geode.
        for (BlockPos pos : opened) {
            for (EnumFacing direction : EnumFacing.values()) {
                BlockPos side = pos.offset(direction);
                IBlockState state = world.getBlockState(side);
                if (state.getMaterial().isLiquid()) {
                    world.world().scheduleUpdate(side, state.getBlock(), 1);
                    state.neighborChanged(world.world(), side, Blocks.AIR, pos);
                }
            }
        }

        Block[] stages = {ModBlocks.SMALL_AMETHYST_BUD, ModBlocks.MEDIUM_AMETHYST_BUD, ModBlocks.LARGE_AMETHYST_BUD, ModBlocks.AMETHYST_CLUSTER};
        for (BlockPos pos : buds) {
            Block bud = stages[rand.nextInt(stages.length)];
            for (EnumFacing direction : EnumFacing.values()) {
                BlockPos side = pos.offset(direction);
                if (Gen.isAirOrWater(world, side)) {
                    set(world, side, bud.getDefaultState().withProperty(Amethyst.Cluster.FACING, direction));
                    break;
                }
            }
        }
        return true;
    }

    private static void set(GenWorld world, BlockPos pos, IBlockState state) {
        if (Gen.canReplace(world.getBlockState(pos))) {
            world.setBlock(pos, state);
        }
    }
}
