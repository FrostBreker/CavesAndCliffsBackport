package fr.frostbreker.cavesandcliffs.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkPrimer;

import java.util.Random;

/**
 * The 1.18 caves for the 1.12.2 terrain: cheese caves, spaghetti tunnels, noodle tunnels, cave entrances and
 * flooded caves. The noises have the vanilla 1.18 parameters. The heights fit in y 5 to the surface.
 */
public final class NoiseCaves {
    private static final int CELL = 4;
    private static final int MIN_Y = 5;
    private static final int LAVA_Y = 11;
    private static final int LAYERS = 40;
    private static final int[] WATER_LEVELS = {16, 24, 32, 40};
    private static final int CHEESE = 0, TUNNEL = 1, ENTRANCE = 2, PILLAR = 3, NOODLE = 4, NOODLE_WIDTH = 5, RIDGE_A = 6, RIDGE_B = 7, FIELDS = 8;

    private static final IBlockState AIR = Blocks.AIR.getDefaultState();
    private static final IBlockState WATER = Blocks.WATER.getDefaultState();
    private static final IBlockState LAVA = Blocks.LAVA.getDefaultState();

    private static volatile NoiseCaves cached;

    private final long seed;
    private final OctaveNoise cheese, layer, pillar, pillarRareness, pillarThickness;
    private final OctaveNoise spaghetti2d, elevation2d, modulator2d, thickness2d;
    private final OctaveNoise spaghetti3dA, spaghetti3dB, rarity3d, thickness3d, roughness, roughnessModulator, entrance;
    private final OctaveNoise noodle, noodleThickness, ridgeA, ridgeB, flood, waterLevel;

    private NoiseCaves(long seed) {
        this.seed = seed;
        Random random = new Random(seed + 118L);
        this.cheese = noise(random, -8, 0.5D, 1.0D, 2.0D, 1.0D, 2.0D, 1.0D, 0.0D, 2.0D, 0.0D);
        this.layer = noise(random, -8, 1.0D);
        this.pillar = noise(random, -7, 1.0D, 1.0D);
        this.pillarRareness = noise(random, -8, 1.0D);
        this.pillarThickness = noise(random, -8, 1.0D);
        this.spaghetti2d = noise(random, -7, 1.0D);
        this.elevation2d = noise(random, -8, 1.0D);
        this.modulator2d = noise(random, -11, 1.0D);
        this.thickness2d = noise(random, -11, 1.0D);
        this.spaghetti3dA = noise(random, -7, 1.0D);
        this.spaghetti3dB = noise(random, -7, 1.0D);
        this.rarity3d = noise(random, -11, 1.0D);
        this.thickness3d = noise(random, -8, 1.0D);
        this.roughness = noise(random, -5, 1.0D);
        this.roughnessModulator = noise(random, -8, 1.0D);
        this.entrance = noise(random, -7, 0.4D, 0.5D, 1.0D);
        this.noodle = noise(random, -8, 1.0D);
        this.noodleThickness = noise(random, -8, 1.0D);
        this.ridgeA = noise(random, -7, 1.0D);
        this.ridgeB = noise(random, -7, 1.0D);
        this.flood = noise(random, -7, 1.0D);
        this.waterLevel = noise(random, -7, 1.0D);
    }

    private static OctaveNoise noise(Random random, int firstOctave, double... amplitudes) {
        return new OctaveNoise(random, firstOctave, amplitudes);
    }

    public static void carve(long seed, int chunkX, int chunkZ, ChunkPrimer chunk) {
        NoiseCaves caves = cached;
        if (caves == null || caves.seed != seed) {
            caves = new NoiseCaves(seed);
            cached = caves;
        }
        caves.carve(chunkX << 4, chunkZ << 4, chunk);
    }

    /** Maps a noise value from -1..1 to low..high. */
    private static double map(double value, double low, double high) {
        return (low + high) * 0.5D + value * (high - low) * 0.5D;
    }

    private void sample(double[] out, int x, int y, int z) {
        double rough = map(this.roughnessModulator.getValue(x, y, z), 0.0D, -0.1D) * (Math.abs(this.roughness.getValue(x, y, z)) - 0.4D);

        double layers = this.layer.getValue(x, y * 8.0D, z);
        out[CHEESE] = 4.0D * layers * layers + MathHelper.clamp(0.27D + this.cheese.getValue(x, y * 0.6666666666666666D, z), -1.0D, 1.0D);

        double rarity = this.rarity3d.getValue(x * 2.0D, y, z * 2.0D);
        rarity = rarity < -0.5D ? 0.75D : rarity < 0.0D ? 1.0D : rarity < 0.5D ? 1.5D : 2.0D;
        double tunnel3d = Math.max(rarity * Math.abs(this.spaghetti3dA.getValue(x / rarity, y / rarity, z / rarity)),
                rarity * Math.abs(this.spaghetti3dB.getValue(x / rarity, y / rarity, z / rarity)));
        tunnel3d = MathHelper.clamp(tunnel3d + map(this.thickness3d.getValue(x, y, z), -0.065D, -0.088D), -1.0D, 1.0D);
        double opening = this.entrance.getValue(x * 0.75D, y * 0.5D, z * 0.75D) + 0.37D + MathHelper.clamp((40.0D - y) / 40.0D, 0.0D, 1.0D) * 0.3D;
        out[ENTRANCE] = Math.min(opening, rough + tunnel3d);

        double rarity2 = this.modulator2d.getValue(x * 2.0D, y, z * 2.0D);
        rarity2 = rarity2 < -0.75D ? 0.5D : rarity2 < -0.5D ? 0.75D : rarity2 < 0.5D ? 1.0D : rarity2 < 0.75D ? 2.0D : 3.0D;
        double thickness = map(this.thickness2d.getValue(x * 2.0D, y, z * 2.0D), -0.6D, -1.3D);
        // Vanilla puts these tunnels at y -64 to 64. Here their height is y 0 to 64.
        double height = Math.abs(this.elevation2d.getValue(x, 0.0D, z) * 4.0D - (y - 32) / 8.0D) + thickness;
        double tunnel2d = rarity2 * Math.abs(this.spaghetti2d.getValue(x / rarity2, y / rarity2, z / rarity2)) + 0.083D * thickness;
        tunnel2d = MathHelper.clamp(Math.max(tunnel2d, height * height * height), -1.0D, 1.0D);
        out[TUNNEL] = Math.min(out[ENTRANCE], tunnel2d + rough);

        double thick = map(this.pillarThickness.getValue(x, y, z), 0.0D, 1.1D);
        out[PILLAR] = (this.pillar.getValue(x * 25.0D, y * 0.3D, z * 25.0D) * 2.0D + map(this.pillarRareness.getValue(x, y, z), 0.0D, -2.0D)) * thick * thick * thick;

        out[NOODLE] = this.noodle.getValue(x, y, z);
        out[NOODLE_WIDTH] = map(this.noodleThickness.getValue(x, y, z), -0.05D, -0.1D);
        out[RIDGE_A] = this.ridgeA.getValue(x * 2.6666666666666665D, y * 2.6666666666666665D, z * 2.6666666666666665D);
        out[RIDGE_B] = this.ridgeB.getValue(x * 2.6666666666666665D, y * 2.6666666666666665D, z * 2.6666666666666665D);
    }

    private void carve(int minX, int minZ, ChunkPrimer chunk) {
        int highest = 0;
        int[] floors = new int[256];
        boolean[] seas = new boolean[256];
        for (int i = 0; i < 256; i++) {
            int y = 250;
            while (y > 0 && !chunk.getBlockState(i & 15, y, i >> 4).getMaterial().isSolid()) {
                seas[i] |= chunk.getBlockState(i & 15, y, i >> 4).getMaterial() == Material.WATER;
                y--;
            }
            floors[i] = y;
            highest = Math.max(highest, y);
        }
        int layers = Math.min(LAYERS, highest / CELL + 2);
        double[][] corners = new double[5 * 5 * layers][FIELDS];
        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                for (int cy = 0; cy < layers; cy++) {
                    this.sample(corners[(cx * 5 + cz) * layers + cy], minX + cx * CELL, cy * CELL, minZ + cz * CELL);
                }
            }
        }
        double[] low = new double[FIELDS];
        double[] high = new double[FIELDS];
        double[] point = new double[FIELDS];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int floor = floors[x | z << 4];
                boolean submerged = seas[x | z << 4];
                double flooded = this.flood.getValue(minX + x, 0.0D, minZ + z) - 0.3D;
                double step = (this.waterLevel.getValue(minX + x + 5000.0D, 0.0D, minZ + z) + 1.0D) * 2.0D;
                int level = WATER_LEVELS[MathHelper.clamp(MathHelper.floor(step), 0, 3)];
                boolean wall = Math.abs(flooded) < 0.035D || flooded > 0.0D && Math.abs(step - Math.round(step)) < 0.06D;
                int cellAbove = -1;
                for (int y = Math.min(floor, layers * CELL - CELL - 1); y >= MIN_Y; y--) {
                    int cy = y / CELL;
                    if (cy != cellAbove) {
                        if (cy + 1 == cellAbove) {
                            double[] swap = high;
                            high = low;
                            low = swap;
                        } else {
                            blend(corners, layers, x, cy + 1, z, high);
                        }
                        blend(corners, layers, x, cy, z, low);
                        cellAbove = cy;
                    }
                    double part = (y % CELL) / (double) CELL;
                    for (int i = 0; i < FIELDS; i++) {
                        point[i] = low[i] + (high[i] - low[i]) * part;
                    }
                    if (!isCave(point, floor - y, submerged, y)) {
                        continue;
                    }
                    // Sand and gravel above would fall into the cave.
                    if (!canCarve(chunk.getBlockState(x, y, z)) || chunk.getBlockState(x, y + 1, z).getBlock() instanceof BlockFalling) {
                        continue;
                    }
                    if (wall && y <= WATER_LEVELS[3]) {
                        continue;
                    }
                    boolean water = flooded > 0.0D && y <= level;
                    if (touches(chunk, x, y, z, water)) {
                        continue;
                    }
                    chunk.setBlockState(x, y, z, water ? WATER : y < LAVA_Y ? LAVA : AIR);
                }
            }
        }
    }

    private static void blend(double[][] corners, int layers, int x, int cy, int z, double[] out) {
        int cx = x / CELL;
        int cz = z / CELL;
        double px = (x % CELL) / (double) CELL;
        double pz = (z % CELL) / (double) CELL;
        double[] a = corners[(cx * 5 + cz) * layers + cy];
        double[] b = corners[((cx + 1) * 5 + cz) * layers + cy];
        double[] c = corners[(cx * 5 + cz + 1) * layers + cy];
        double[] d = corners[((cx + 1) * 5 + cz + 1) * layers + cy];
        for (int i = 0; i < FIELDS; i++) {
            double north = a[i] + (b[i] - a[i]) * px;
            double south = c[i] + (d[i] - c[i]) * px;
            out[i] = north + (south - north) * pz;
        }
    }

    /** @param depth the number of blocks under the first solid block of the column */
    private static boolean isCave(double[] point, int depth, boolean submerged, int y) {
        if (submerged && depth < 12) {
            return false;
        }
        // 0.156 per block is the density gradient of an average 1.18 land.
        double density = depth * 0.156D;
        if (density < 1.5625D) {
            return y >= 64 && point[ENTRANCE] * 5.0D < -0.05D;
        }
        double cave = Math.min(point[CHEESE] + MathHelper.clamp(1.5D - 0.64D * density, 0.0D, 0.5D), point[TUNNEL]);
        if (point[PILLAR] >= 0.03D) {
            cave = Math.max(cave, point[PILLAR]);
        }
        if (point[NOODLE] > 0.0D) {
            cave = Math.min(cave, point[NOODLE_WIDTH] + 1.5D * Math.max(Math.abs(point[RIDGE_A]), Math.abs(point[RIDGE_B])));
        }
        return cave < 0.0D;
    }

    private static boolean canCarve(IBlockState state) {
        Block block = state.getBlock();
        Material material = state.getMaterial();
        return block != Blocks.BEDROCK && (material == Material.ROCK || material == Material.GROUND || material == Material.GRASS || material == Material.SNOW || material == Material.CRAFTED_SNOW);
    }

    /** True when a carved block would open a liquid, or when its own water would run away. */
    private static boolean touches(ChunkPrimer chunk, int x, int y, int z, boolean water) {
        return x > 0 && touches(chunk.getBlockState(x - 1, y, z), 0, water) || x < 15 && touches(chunk.getBlockState(x + 1, y, z), 0, water)
                || z > 0 && touches(chunk.getBlockState(x, y, z - 1), 0, water) || z < 15 && touches(chunk.getBlockState(x, y, z + 1), 0, water)
                || touches(chunk.getBlockState(x, y - 1, z), -1, water) || touches(chunk.getBlockState(x, y + 1, z), 1, water);
    }

    /** @param side 1 for the block above, -1 for the block below, 0 for a horizontal one */
    private static boolean touches(IBlockState state, int side, boolean water) {
        Material material = state.getMaterial();
        return water ? side != 1 && material == Material.AIR || material == Material.LAVA : material == Material.WATER && side != -1;
    }
}
