package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.mixin.BiomeContainerAccessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeContainer;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.provider.BiomeProvider;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.NoiseChunkGenerator;
import net.minecraft.world.gen.SimplexNoiseGenerator;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * Underground biomes for 1.16.5. The chunk already stores biomes in 4x4x4 cells, but the overworld only
 * reads the lowest layer. Cave biomes are written in the higher layers, under the ground, and
 * {@code BiomeManagerMixin} returns them for the positions they cover.
 */
public final class CaveBiomes {
    /** No biome of a real terrain has this depth. It marks a cave biome, and the client receives it. */
    public static final float CAVE_DEPTH = -7.25F;
    public static final ResourceLocation LUSH_CAVES = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "lush_caves");
    public static final ResourceLocation DRIPSTONE_CAVES = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "dripstone_caves");

    /** The layer 0 holds the surface biome. */
    public static final int MIN_QUART_Y = 1;
    /** First layer that never holds a cave biome: y 52. */
    public static final int MAX_QUART_Y = 13;
    /** Same limit under an ocean: y 28. */
    public static final int MAX_QUART_Y_OCEAN = 7;

    private static final double THRESHOLD = 0.46D;
    private static volatile Regions cached;

    private CaveBiomes() {
    }

    public static boolean isCaveBiome(Biome biome) {
        return biome != null && biome.getDepth() == CAVE_DEPTH;
    }

    public enum Kind {
        NONE, LUSH, DRIPSTONE;

        public ResourceLocation id() {
            return this == LUSH ? LUSH_CAVES : DRIPSTONE_CAVES;
        }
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

    /** True for a normal terrain that has the plains: the overworld, and not the nether, the end or a flat world. */
    public static boolean isOverworld(ChunkGenerator generator) {
        if (!(generator instanceof NoiseChunkGenerator)) {
            return false;
        }
        BiomeProvider provider = generator.getBiomeSource();
        Boolean known = OVERWORLDS.get(provider);
        if (known == null) {
            known = false;
            for (Biome biome : provider.possibleBiomes()) {
                if (Biomes.PLAINS.location().equals(biome.getRegistryName())) {
                    known = true;
                    break;
                }
            }
            OVERWORLDS.put(provider, known);
        }
        return known;
    }

    /** Writes the cave biomes in the biome cells of a new chunk. */
    public static void fill(long seed, Registry<Biome> registry, IChunk chunk) {
        BiomeContainer container = chunk.getBiomes();
        Biome lush = registry.get(LUSH_CAVES);
        Biome dripstone = registry.get(DRIPSTONE_CAVES);
        if (container == null || lush == null || dripstone == null) {
            return;
        }
        Biome[] biomes = ((BiomeContainerAccessor) container).cavesandcliffs$getBiomes();
        int quartX = chunk.getPos().getMinBlockX() >> 2;
        int quartZ = chunk.getPos().getMinBlockZ() >> 2;
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                // The top of the world: another mod may have filled the bottom with its own cave biome.
                float depth = biomes[(biomes.length >> 4) - 1 << 4 | z << 2 | x].getDepth();
                int top = depth <= -0.9F ? MAX_QUART_Y_OCEAN : depth <= -0.4F ? MAX_QUART_Y - 3 : MAX_QUART_Y;
                for (int y = MIN_QUART_Y; y < top; y++) {
                    int cell = y << 4 | z << 2 | x;
                    Kind kind = biomes[cell].getDepth() == CAVE_DEPTH ? Kind.NONE : at(seed, quartX + x, y, quartZ + z);
                    if (kind != Kind.NONE) {
                        biomes[cell] = kind == Kind.LUSH ? lush : dripstone;
                    }
                }
            }
        }
    }

    /** The closest cave biome of a kind, for the locatebiome command. */
    @Nullable
    public static BlockPos locate(long seed, BiomeProvider surface, ResourceLocation biome, BlockPos from, int radius) {
        Kind wanted = LUSH_CAVES.equals(biome) ? Kind.LUSH : Kind.DRIPSTONE;
        int y = 6;
        for (int ring = 0; ring <= radius >> 2; ring += 2) {
            for (int dx = -ring; dx <= ring; dx += 2) {
                for (int dz = -ring; dz <= ring; dz += Math.abs(dx) == ring || ring == 0 ? 2 : ring * 2) {
                    int x = (from.getX() >> 2) + dx;
                    int z = (from.getZ() >> 2) + dz;
                    if (at(seed, x, y, z) == wanted && surface.getNoiseBiome(x, 0, z).getDepth() > -0.9F) {
                        return new BlockPos(x << 2, y << 2, z << 2);
                    }
                }
            }
        }
        return null;
    }

    private static final Map<BiomeProvider, Boolean> OVERWORLDS = Collections.synchronizedMap(new WeakHashMap<>());

    private static final class Regions {
        private final long seed;
        private final SimplexNoiseGenerator lush;
        private final SimplexNoiseGenerator dripstone;
        private final SimplexNoiseGenerator detail;

        Regions(long seed) {
            this.seed = seed;
            Random random = new Random(seed ^ 0x5DEECE66DL * 31L + 1718L);
            this.lush = new SimplexNoiseGenerator(random);
            this.dripstone = new SimplexNoiseGenerator(random);
            this.detail = new SimplexNoiseGenerator(random);
        }

        Kind at(int x, int y, int z) {
            double edge = this.detail.getValue(x / 11.0D, y / 6.0D, z / 11.0D) * 0.1D;
            if (region(this.lush, x, z) + edge > THRESHOLD) {
                return Kind.LUSH;
            }
            return region(this.dripstone, x, z) + edge > THRESHOLD ? Kind.DRIPSTONE : Kind.NONE;
        }

        private static double region(SimplexNoiseGenerator noise, int x, int z) {
            return noise.getValue(x / 70.0D, z / 70.0D) * 0.8D + noise.getValue(x / 23.0D + 500.0D, z / 23.0D - 500.0D) * 0.2D;
        }
    }
}
