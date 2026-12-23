package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/** The 1.18 surfaces of the mountain biomes. */
public enum MountainSurface {
    GROVE, SNOWY_SLOPES, JAGGED_PEAKS, FROZEN_PEAKS, STONY_PEAKS;

    private static final IBlockState SNOW = Blocks.SNOW.getDefaultState();
    private static volatile Noises cached;

    /**
     * @param x the position in the chunk
     * @param z the position in the chunk
     */
    public void apply(long seed, Random random, ChunkPrimer chunk, int chunkX, int chunkZ, int x, int z, double noise) {
        Noises noises = cached;
        if (noises == null || noises.seed != seed) {
            noises = new Noises(seed);
            cached = noises;
        }
        int depth = (int) (noise / 3.0D + 3.0D + random.nextDouble() * 0.25D);
        boolean steep = isSteep(chunk, x, z);
        int inside = -1;
        boolean underWater = false;
        for (int y = 255; y >= 0; y--) {
            if (y <= random.nextInt(5)) {
                chunk.setBlockState(x, y, z, Blocks.BEDROCK.getDefaultState());
                continue;
            }
            IBlockState state = chunk.getBlockState(x, y, z);
            if (state.getMaterial() == Material.AIR) {
                inside = -1;
                underWater = false;
            } else if (state.getMaterial().isLiquid()) {
                inside = -1;
                underWater = true;
            } else if (state.getBlock() == Blocks.STONE) {
                inside++;
                if (inside > Math.max(depth, 0)) {
                    continue;
                }
                IBlockState surface = this.surface(noises, (chunkX << 4) + x, (chunkZ << 4) + z, inside == 0, steep, underWater);
                if (surface != null) {
                    chunk.setBlockState(x, y, z, surface);
                }
            }
        }
    }

    private static int height(ChunkPrimer chunk, int x, int z) {
        // findGroundBlockIdx() of the game reads out of its array in the last column of a chunk.
        for (int y = 255; y > 0; y--) {
            if (chunk.getBlockState(x, y, z).getBlock() != Blocks.AIR) {
                return y;
            }
        }
        return 0;
    }

    /** Vanilla {@code SteepMaterialCondition}: a slope of 4 blocks to the north or to the west. */
    private static boolean isSteep(ChunkPrimer chunk, int x, int z) {
        return height(chunk, x, Math.min(z + 1, 15)) >= height(chunk, x, Math.max(z - 1, 0)) + 4
                || height(chunk, Math.max(x - 1, 0), z) >= height(chunk, Math.min(x + 1, 15), z) + 4;
    }

    private IBlockState surface(Noises noises, int x, int z, boolean top, boolean steep, boolean underWater) {
        switch (this) {
            case GROVE:
                if (!underWater && noises.isPowderSnow(x, z, top)) {
                    return ModBlocks.POWDER_SNOW.getDefaultState();
                }
                return top && !underWater ? SNOW : Blocks.DIRT.getDefaultState();
            case SNOWY_SLOPES:
                if (steep || underWater) {
                    return null;
                }
                return noises.isPowderSnow(x, z, top) ? ModBlocks.POWDER_SNOW.getDefaultState() : SNOW;
            case JAGGED_PEAKS:
                return top && !steep && !underWater ? SNOW : null;
            case FROZEN_PEAKS:
                double packed = noises.packedIce.getValue(x, 0.0D, z);
                if (steep || packed >= (top ? 0.0D : -0.5D) && packed <= 0.2D) {
                    return Blocks.PACKED_ICE.getDefaultState();
                }
                double ice = noises.ice.getValue(x, 0.0D, z);
                if (ice >= (top ? 0.0D : -0.0625D) && ice <= 0.025D) {
                    return Blocks.ICE.getDefaultState();
                }
                return underWater ? null : SNOW;
            default:
                double calcite = noises.calcite.getValue(x, 0.0D, z);
                return calcite >= -0.0125D && calcite <= 0.0125D ? ModBlocks.CALCITE.getDefaultState() : null;
        }
    }

    private static final class Noises {
        private final long seed;
        private final OctaveNoise powderSnow, packedIce, ice, calcite;

        Noises(long seed) {
            this.seed = seed;
            Random random = new Random(seed + 1187L);
            this.powderSnow = noise(random, -6);
            this.packedIce = noise(random, -7);
            this.ice = noise(random, -4);
            this.calcite = noise(random, -9);
        }

        private static OctaveNoise noise(Random random, int octave) {
            return new OctaveNoise(random, octave, 1.0D, 1.0D, 1.0D, 1.0D);
        }

        boolean isPowderSnow(int x, int z, boolean top) {
            double value = this.powderSnow.getValue(x, 0.0D, z);
            return top ? value >= 0.35D && value <= 0.6D : value >= 0.45D && value <= 0.58D;
        }
    }
}
