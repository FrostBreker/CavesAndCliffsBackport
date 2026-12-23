package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.GlowLichenBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.MaxMinNoiseMixer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Vanilla 1.18 features of every cave: glow lichen, underwater magma and ore veins. */
public final class CaveDecoration {
    private static volatile Veins cachedVeins;

    private CaveDecoration() {
    }

    // --- glow lichen -----------------------------------------------------------------------------

    public static boolean glowLichen(ISeedReader world, Random rand, BlockPos origin) {
        if (!Gen.isAirOrWater(world, origin)) {
            return false;
        }
        List<Direction> directions = shuffled(rand, null);
        if (attachLichen(world, rand, origin, directions)) {
            return true;
        }
        for (Direction direction : directions) {
            BlockPos next = origin.relative(direction);
            BlockState state = world.getBlockState(next);
            if ((Gen.isAirOrWater(state) || state.is(ModBlocks.GLOW_LICHEN.get())) && attachLichen(world, rand, next, shuffled(rand, direction.getOpposite()))) {
                return true;
            }
        }
        return false;
    }

    /** Walls and ceilings only, as in the vanilla feature. */
    private static List<Direction> shuffled(Random rand, Direction except) {
        List<Direction> directions = new ArrayList<>(Arrays.asList(Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST));
        directions.remove(except);
        Collections.shuffle(directions, rand);
        return directions;
    }

    private static boolean attachLichen(ISeedReader world, Random rand, BlockPos pos, List<Direction> directions) {
        GlowLichenBlock lichen = (GlowLichenBlock) ModBlocks.GLOW_LICHEN.get();
        for (Direction direction : directions) {
            if (carriesLichen(world.getBlockState(pos.relative(direction)).getBlock())) {
                BlockState state = lichen.getStateForPlacement(world.getBlockState(pos), world, pos, direction);
                if (state == null || !Gen.canWrite(world, pos)) {
                    return false;
                }
                Gen.set(world, pos, state);
                if (rand.nextFloat() < 0.5F) {
                    lichen.spreadFromFace(world, rand, pos, state, direction);
                }
                return true;
            }
        }
        return false;
    }

    private static boolean carriesLichen(Block block) {
        return block == Blocks.STONE || block == Blocks.ANDESITE || block == Blocks.DIORITE || block == Blocks.GRANITE || block == ModBlocks.DRIPSTONE_BLOCK.get()
                || block == ModBlocks.CALCITE.get() || block == ModBlocks.TUFF.get() || block == ModBlocks.DEEPSLATE.get();
    }

    // --- magma under water -------------------------------------------------------------------------

    public static void underwaterMagma(ISeedReader world, Random rand, BlockPos origin) {
        if (!world.getBlockState(origin).is(Blocks.WATER)) {
            return;
        }
        BlockPos.Mutable floor = origin.mutable();
        for (int i = 1; i < 5 && world.getBlockState(floor).is(Blocks.WATER); i++) {
            floor.move(Direction.DOWN);
        }
        if (world.getBlockState(floor).is(Blocks.WATER) || floor.getY() < 3) {
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(floor.offset(-1, -1, -1), floor.offset(1, 1, 1))) {
            if (rand.nextFloat() < 0.5F && isClosed(world, pos)) {
                Gen.set(world, pos, Blocks.MAGMA_BLOCK.defaultBlockState());
            }
        }
    }

    private static boolean isClosed(ISeedReader world, BlockPos pos) {
        if (Gen.isAirOrWater(world, pos) || world.getBlockState(pos).is(Blocks.BEDROCK) || Gen.isAirOrWater(world, pos.below())) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (Gen.isAirOrWater(world, pos.relative(side))) {
                return false;
            }
        }
        return true;
    }

    // --- large ore veins -----------------------------------------------------------------------------

    /**
     * Copper veins in granite over y 16 and iron veins in tuff under it. Vanilla 1.18 has them at y 0 to 50 and
     * y -60 to -8, under a world that is 64 blocks deeper.
     */
    public static void oreVeins(ISeedReader world, Random rand, int minX, int minZ) {
        Veins veins = cachedVeins;
        if (veins == null || veins.seed != world.getSeed()) {
            veins = new Veins(world.getSeed());
            cachedVeins = veins;
        }
        // The noise is smooth: skip the chunk when no corner is near a vein.
        double strongest = 0.0D;
        for (int x = 0; x <= 16; x += 8) {
            for (int z = 0; z <= 16; z += 8) {
                for (int y = 4; y <= 52; y += 8) {
                    strongest = Math.max(strongest, Math.abs(veins.toggle(minX + x, y, minZ + z)));
                }
            }
        }
        if (strongest < 0.34D) {
            return;
        }
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 4; y <= 50; y++) {
                    double toggle = veins.toggle(minX + x, y, minZ + z);
                    boolean copper = toggle > 0.0D;
                    if (copper ? y < 16 : y > 24) {
                        continue;
                    }
                    int edge = copper ? Math.min(50 - y, y - 16) : Math.min(24 - y, y - 4);
                    double strength = Math.abs(toggle);
                    if (strength + MathHelper.clampedLerp(-0.2D, 0.0D, edge / 10.0D) < 0.4D || rand.nextFloat() > 0.7F || veins.ridge(minX + x, y, minZ + z) >= 0.0D) {
                        continue;
                    }
                    pos.set(minX + x, y, minZ + z);
                    BlockState old = world.getBlockState(pos);
                    boolean deep = old.is(ModBlocks.DEEPSLATE.get());
                    if (!deep && !old.is(Blocks.STONE) && !old.is(Blocks.GRANITE) && !old.is(Blocks.DIORITE) && !old.is(Blocks.ANDESITE) && !old.is(ModBlocks.TUFF.get())) {
                        continue;
                    }
                    double richness = MathHelper.clampedLerp(0.1D, 0.3D, (strength - 0.4D) / 0.2D);
                    BlockState state;
                    if (rand.nextFloat() < richness && veins.gap(minX + x, y, minZ + z) > -0.3D) {
                        if (rand.nextFloat() < 0.02F) {
                            state = (copper ? ModBlocks.RAW_COPPER_BLOCK : ModBlocks.RAW_IRON_BLOCK).get().defaultBlockState();
                        } else if (copper) {
                            state = (deep ? ModBlocks.DEEPSLATE_COPPER_ORE : ModBlocks.COPPER_ORE).get().defaultBlockState();
                        } else {
                            state = deep ? ModBlocks.DEEPSLATE_IRON_ORE.get().defaultBlockState() : Blocks.IRON_ORE.defaultBlockState();
                        }
                    } else {
                        state = copper ? Blocks.GRANITE.defaultBlockState() : ModBlocks.TUFF.get().defaultBlockState();
                    }
                    Gen.set(world, pos, state);
                }
            }
        }
    }

    private static final class Veins {
        private final long seed;
        private final MaxMinNoiseMixer toggle, ridgeA, ridgeB, gap;

        Veins(long seed) {
            this.seed = seed;
            SharedSeedRandom random = new SharedSeedRandom(seed + 1180L);
            this.toggle = noise(random, -8);
            this.ridgeA = noise(random, -7);
            this.ridgeB = noise(random, -7);
            this.gap = noise(random, -5);
        }

        private static MaxMinNoiseMixer noise(SharedSeedRandom random, int octave) {
            return MaxMinNoiseMixer.create(random, octave, new DoubleArrayList(new double[]{1.0D}));
        }

        double toggle(int x, int y, int z) {
            return this.toggle.getValue(x * 1.5D, y * 1.5D, z * 1.5D);
        }

        double ridge(int x, int y, int z) {
            return Math.max(Math.abs(this.ridgeA.getValue(x * 4.0D, y * 4.0D, z * 4.0D)), Math.abs(this.ridgeB.getValue(x * 4.0D, y * 4.0D, z * 4.0D))) - 0.08D;
        }

        double gap(int x, int y, int z) {
            return this.gap.getValue(x, y, z);
        }
    }
}
