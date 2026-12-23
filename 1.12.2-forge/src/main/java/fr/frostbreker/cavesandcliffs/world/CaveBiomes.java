package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.CaveConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorSimplex;

import java.util.Random;

/**
 * The regions of the lush caves and of the dripstone caves. A 1.12 world has one biome for each column, so these
 * regions are not real biomes: the seed gives them.
 */
public final class CaveBiomes {
    private static final int MIN_Y = 4;
    /** First height that never holds a cave biome. */
    private static final int MAX_Y = 52;
    private static final int MAX_Y_RIVER = 40;
    private static final int MAX_Y_OCEAN = 28;
    private static final double THRESHOLD = 0.46D;

    private static volatile Regions cached;

    private CaveBiomes() {
    }

    public enum Kind {
        NONE, LUSH, DRIPSTONE
    }

    /** The cave biome at a position of the overworld. */
    public static Kind at(World world, BlockPos pos) {
        if (!CaveConfig.caveBiomes || world.provider.getDimension() != 0 || pos.getY() < MIN_Y || pos.getY() >= MAX_Y) {
            return Kind.NONE;
        }
        float base = world.getBiome(pos).getBaseHeight();
        if (pos.getY() >= (base <= -0.9F ? MAX_Y_OCEAN : base <= -0.4F ? MAX_Y_RIVER : MAX_Y)) {
            return Kind.NONE;
        }
        return at(world.getSeed(), pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2);
    }

    /** The cave biome of a 4x4x4 cell, without a look at the surface. */
    public static Kind at(long seed, int quartX, int quartY, int quartZ) {
        Regions regions = cached;
        if (regions == null || regions.seed != seed) {
            regions = new Regions(seed);
            cached = regions;
        }
        return regions.at(quartX, quartY, quartZ);
    }

    private static final class Regions {
        private final long seed;
        private final NoiseGeneratorSimplex lush;
        private final NoiseGeneratorSimplex dripstone;
        private final NoiseGeneratorSimplex detail;

        Regions(long seed) {
            this.seed = seed;
            Random random = new Random(seed ^ 0x5DEECE66DL * 31L + 1718L);
            this.lush = new NoiseGeneratorSimplex(random);
            this.dripstone = new NoiseGeneratorSimplex(random);
            this.detail = new NoiseGeneratorSimplex(random);
        }

        Kind at(int x, int y, int z) {
            // The height moves the edge, so that the regions do not end in straight walls.
            double edge = this.detail.getValue(x / 11.0D + y / 6.0D, z / 11.0D - y / 6.0D) * 0.1D;
            if (region(this.lush, x, z) + edge > THRESHOLD) {
                return Kind.LUSH;
            }
            return region(this.dripstone, x, z) + edge > THRESHOLD ? Kind.DRIPSTONE : Kind.NONE;
        }

        private static double region(NoiseGeneratorSimplex noise, int x, int z) {
            return noise.getValue(x / 70.0D, z / 70.0D) * 0.8D + noise.getValue(x / 23.0D + 500.0D, z / 23.0D - 500.0D) * 0.2D;
        }
    }
}
