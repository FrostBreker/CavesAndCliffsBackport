package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.MaxMinNoiseMixer;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;

import java.util.Random;

/** The vanilla 1.18 surface rules of the mountain biomes. */
public class MountainSurfaceBuilder extends SurfaceBuilder<SurfaceBuilderConfig> {
    public enum Type { GROVE, SNOWY_SLOPES, JAGGED_PEAKS, FROZEN_PEAKS, STONY_PEAKS }

    private static volatile Noises cached;
    private final Type type;

    public MountainSurfaceBuilder(Type type) {
        super(SurfaceBuilderConfig.CODEC);
        this.type = type;
    }

    @Override
    public void apply(Random random, IChunk chunk, Biome biome, int x, int z, int startHeight, double noise, BlockState stone, BlockState water, int seaLevel, long seed, SurfaceBuilderConfig config) {
        Noises noises = cached;
        if (noises == null || noises.seed != seed) {
            noises = new Noises(seed);
            cached = noises;
        }
        int depth = (int) (noise / 3.0D + 3.0D + random.nextDouble() * 0.25D);
        boolean steep = isSteep(chunk, x & 15, z & 15);
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int inside = -1;
        boolean underWater = false;
        for (int y = startHeight; y >= 0; y--) {
            pos.set(x, y, z);
            BlockState state = chunk.getBlockState(pos);
            if (state.isAir()) {
                inside = -1;
                underWater = false;
            } else if (!state.getFluidState().isEmpty()) {
                inside = -1;
                underWater = true;
            } else if (state.is(stone.getBlock())) {
                inside++;
                if (inside > Math.max(depth, 0)) {
                    continue;
                }
                BlockState surface = this.surface(noises, x, y, z, inside == 0, steep, underWater);
                if (surface != null) {
                    chunk.setBlockState(pos, surface, false);
                }
            }
        }
    }

    /** Vanilla {@code SteepMaterialCondition}: a slope of 4 blocks to the north or to the west. */
    private static boolean isSteep(IChunk chunk, int x, int z) {
        int north = chunk.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, Math.max(z - 1, 0));
        int south = chunk.getHeight(Heightmap.Type.WORLD_SURFACE_WG, x, Math.min(z + 1, 15));
        if (south >= north + 4) {
            return true;
        }
        int west = chunk.getHeight(Heightmap.Type.WORLD_SURFACE_WG, Math.max(x - 1, 0), z);
        int east = chunk.getHeight(Heightmap.Type.WORLD_SURFACE_WG, Math.min(x + 1, 15), z);
        return west >= east + 4;
    }

    private BlockState surface(Noises noises, int x, int y, int z, boolean top, boolean steep, boolean underWater) {
        switch (this.type) {
            case GROVE:
                if (!underWater && noises.isPowderSnow(x, z, top)) {
                    return ModBlocks.POWDER_SNOW.get().defaultBlockState();
                }
                return top && !underWater ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.DIRT.defaultBlockState();
            case SNOWY_SLOPES:
                if (steep || underWater) {
                    return null;
                }
                return noises.isPowderSnow(x, z, top) ? ModBlocks.POWDER_SNOW.get().defaultBlockState() : Blocks.SNOW_BLOCK.defaultBlockState();
            case JAGGED_PEAKS:
                return top && !steep && !underWater ? Blocks.SNOW_BLOCK.defaultBlockState() : null;
            case FROZEN_PEAKS:
                double packed = noises.packedIce.getValue(x, 0.0D, z);
                if (steep || packed >= (top ? 0.0D : -0.5D) && packed <= 0.2D) {
                    return Blocks.PACKED_ICE.defaultBlockState();
                }
                double ice = noises.ice.getValue(x, 0.0D, z);
                if (ice >= (top ? 0.0D : -0.0625D) && ice <= 0.025D) {
                    return Blocks.ICE.defaultBlockState();
                }
                return underWater ? null : Blocks.SNOW_BLOCK.defaultBlockState();
            default:
                double calcite = noises.calcite.getValue(x, 0.0D, z);
                return calcite >= -0.0125D && calcite <= 0.0125D ? ModBlocks.CALCITE.get().defaultBlockState() : null;
        }
    }

    private static final class Noises {
        private final long seed;
        private final MaxMinNoiseMixer powderSnow, packedIce, ice, calcite;

        Noises(long seed) {
            this.seed = seed;
            SharedSeedRandom random = new SharedSeedRandom(seed + 1187L);
            this.powderSnow = noise(random, -6);
            this.packedIce = noise(random, -7);
            this.ice = noise(random, -4);
            this.calcite = noise(random, -9);
        }

        private static MaxMinNoiseMixer noise(SharedSeedRandom random, int octave) {
            return MaxMinNoiseMixer.create(random, octave, new DoubleArrayList(new double[]{1.0D, 1.0D, 1.0D, 1.0D}));
        }

        boolean isPowderSnow(int x, int z, boolean top) {
            double value = this.powderSnow.getValue(x, 0.0D, z);
            return top ? value >= 0.35D && value <= 0.6D : value >= 0.45D && value <= 0.58D;
        }
    }
}
