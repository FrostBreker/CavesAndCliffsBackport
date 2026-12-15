package fr.frostbreker.cavesandcliffs.world;

import cpw.mods.fml.common.IWorldGenerator;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;

import java.util.Random;

public class ModWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != 0) return;
        int cx = chunkX * 16;
        int cz = chunkZ * 16;

        // Copper Ore (Y=4..96)
        WorldGenMinable copper = new WorldGenMinable(ModBlocks.COPPER_ORE, 10);
        for (int i = 0; i < 14; i++) {
            copper.generate(world, rand, cx + rand.nextInt(16), 4 + rand.nextInt(92), cz + rand.nextInt(16));
        }

        // Tuff blobs (Y=2..24)
        WorldGenMinable tuff = new WorldGenMinable(ModBlocks.TUFF, 24);
        for (int i = 0; i < 4; i++) {
            tuff.generate(world, rand, cx + rand.nextInt(16), 2 + rand.nextInt(22), cz + rand.nextInt(16));
        }

        // Deepslate layer (Y=1..15) + Deepslate ores
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int maxY = 8 + rand.nextInt(8);
                for (int y = 1; y <= maxY; y++) {
                    Block b = world.getBlock(cx + x, y, cz + z);
                    if (b == Blocks.stone) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE, 0, 2);
                    else if (b == Blocks.coal_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_COAL_ORE, 0, 2);
                    else if (b == Blocks.iron_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_IRON_ORE, 0, 2);
                    else if (b == Blocks.gold_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_GOLD_ORE, 0, 2);
                    else if (b == Blocks.lapis_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_LAPIS_ORE, 0, 2);
                    else if (b == Blocks.redstone_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_REDSTONE_ORE, 0, 2);
                    else if (b == Blocks.diamond_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_DIAMOND_ORE, 0, 2);
                    else if (b == Blocks.emerald_ore) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_EMERALD_ORE, 0, 2);
                    else if (b == ModBlocks.COPPER_ORE) world.setBlock(cx + x, y, cz + z, ModBlocks.DEEPSLATE_COPPER_ORE, 0, 2);
                }
            }
        }

        // Amethyst Geode (1 in 24 chunks)
        if (rand.nextInt(24) == 0) {
            int ox = cx + 8, oy = 14 + rand.nextInt(30), oz = cz + 8;
            int r = 5;
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        int py = oy + dy;
                        if (py < 4 || py > 55) continue;
                        if (d <= r - 2.3) world.setBlock(ox + dx, py, oz + dz, Blocks.air, 0, 2);
                        // Vanilla geode: 8.3 % of the inner layer is budding amethyst
                        else if (d <= r - 1.3) world.setBlock(ox + dx, py, oz + dz, rand.nextFloat() < 0.083F ? ModBlocks.BUDDING_AMETHYST : ModBlocks.AMETHYST_BLOCK, 0, 2);
                        else if (d <= r - 0.5) world.setBlock(ox + dx, py, oz + dz, ModBlocks.CALCITE, 0, 2);
                        else if (d <= r) world.setBlock(ox + dx, py, oz + dz, ModBlocks.SMOOTH_BASALT, 0, 2);
                    }
                }
            }
            // Vanilla geode: each free face of a budding block gets a bud or cluster (35 %), pointing away from it
            net.minecraft.block.Block[] buds = {ModBlocks.SMALL_AMETHYST_BUD, ModBlocks.MEDIUM_AMETHYST_BUD, ModBlocks.LARGE_AMETHYST_BUD, ModBlocks.AMETHYST_CLUSTER};
            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    for (int dz = -r; dz <= r; dz++) {
                        int bx = ox + dx, by = oy + dy, bz = oz + dz;
                        if (world.getBlock(bx, by, bz) != ModBlocks.BUDDING_AMETHYST) continue;
                        for (net.minecraftforge.common.util.ForgeDirection f : net.minecraftforge.common.util.ForgeDirection.VALID_DIRECTIONS) {
                            if (world.isAirBlock(bx + f.offsetX, by + f.offsetY, bz + f.offsetZ) && rand.nextFloat() < 0.35F) {
                                world.setBlock(bx + f.offsetX, by + f.offsetY, bz + f.offsetZ, buds[rand.nextInt(buds.length)], f.ordinal(), 2);
                            }
                        }
                    }
                }
            }
        }

        // Lush Cave pocket (1 in 12 chunks)
        if (rand.nextInt(12) == 0) {
            int ox = cx + 8, oy = 20 + rand.nextInt(28), oz = cz + 8;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dy = -4; dy <= 4; dy++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        double n = (dx * dx) / 36.0 + (dy * dy) / 16.0 + (dz * dz) / 36.0;
                        if (n < 0.72) world.setBlock(ox + dx, oy + dy, oz + dz, dy <= -3 ? Blocks.water : Blocks.air, 0, 2);
                        else if (n <= 1.0) world.setBlock(ox + dx, oy + dy, oz + dz, ModBlocks.MOSS_BLOCK, 0, 2);
                    }
                }
            }
        }

        // Dripstone Cave pocket (1 in 12 chunks)
        if (rand.nextInt(12) == 0) {
            int ox = cx + 8, oy = 16 + rand.nextInt(30), oz = cz + 8;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -6; dz <= 6; dz++) {
                        double n = (dx * dx) / 36.0 + (dy * dy) / 25.0 + (dz * dz) / 36.0;
                        if (n < 0.72) world.setBlock(ox + dx, oy + dy, oz + dz, Blocks.air, 0, 2);
                        else if (n <= 1.0) world.setBlock(ox + dx, oy + dy, oz + dz, ModBlocks.DRIPSTONE_BLOCK, 0, 2);
                    }
                }
            }
        }
    }
}
