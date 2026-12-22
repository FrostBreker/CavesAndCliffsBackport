package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.block.CaveBlocks;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public class ModWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) return;
        int cx = chunkX * 16;
        int cz = chunkZ * 16;
        // Only the 2x2 chunk area starting at this chunk is loaded. Blocks are placed around its middle (+8 to +23):
        // touching any other chunk would generate it in cascade, up to a StackOverflowError on new worlds.
        // WorldGenMinable adds this +8 offset itself.

        // 1. Copper Ore (Y=4..96)
        WorldGenMinable copperGen = new WorldGenMinable(ModBlocks.COPPER_ORE.getDefaultState(), 10);
        for (int i = 0; i < 14; i++) {
            copperGen.generate(world, rand, new BlockPos(cx + rand.nextInt(16), 4 + rand.nextInt(92), cz + rand.nextInt(16)));
        }

        // 2. Tuff blobs (Y=2..24)
        WorldGenMinable tuffGen = new WorldGenMinable(ModBlocks.TUFF.getDefaultState(), 24);
        for (int i = 0; i < 4; i++) {
            tuffGen.generate(world, rand, new BlockPos(cx + rand.nextInt(16), 2 + rand.nextInt(22), cz + rand.nextInt(16)));
        }

        // 3. Deepslate layer (Y=1..15) + Deepslate ores
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int maxY = 8 + rand.nextInt(8);
                for (int y = 1; y <= maxY; y++) {
                    BlockPos p = new BlockPos(cx + 8 + x, y, cz + 8 + z);
                    Block b = world.getBlockState(p).getBlock();
                    if (b == Blocks.STONE) world.setBlockState(p, ModBlocks.DEEPSLATE.getDefaultState(), 2);
                    else if (b == Blocks.COAL_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_COAL_ORE.getDefaultState(), 2);
                    else if (b == Blocks.IRON_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_IRON_ORE.getDefaultState(), 2);
                    else if (b == Blocks.GOLD_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_GOLD_ORE.getDefaultState(), 2);
                    else if (b == Blocks.LAPIS_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_LAPIS_ORE.getDefaultState(), 2);
                    else if (b == Blocks.REDSTONE_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_REDSTONE_ORE.getDefaultState(), 2);
                    else if (b == Blocks.DIAMOND_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_DIAMOND_ORE.getDefaultState(), 2);
                    else if (b == Blocks.EMERALD_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_EMERALD_ORE.getDefaultState(), 2);
                    else if (b == ModBlocks.COPPER_ORE) world.setBlockState(p, ModBlocks.DEEPSLATE_COPPER_ORE.getDefaultState(), 2);
                }
            }
        }

        // 4. Amethyst Geode (1 in 24 chunks)
        if (rand.nextInt(24) == 0) {
            generateGeode(world, rand, new BlockPos(cx + 16, 14 + rand.nextInt(30), cz + 16));
        }

        // 5. Lush Cave pocket (1 in 12 chunks)
        if (rand.nextInt(12) == 0) {
            generateLushPocket(world, rand, new BlockPos(cx + 16, 20 + rand.nextInt(28), cz + 16));
        }

        // 6. Dripstone Cave pocket (1 in 12 chunks)
        if (rand.nextInt(12) == 0) {
            generateDripstonePocket(world, rand, new BlockPos(cx + 16, 16 + rand.nextInt(30), cz + 16));
        }
    }

    private void generateGeode(World world, Random rand, BlockPos center) {
        int r = 5;
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    BlockPos p = center.add(dx, dy, dz);
                    if (p.getY() < 4 || p.getY() > 55) continue;
                    if (dist <= r - 2.3) world.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                    // Vanilla geode: 8.3 % of the inner layer is budding amethyst
                    else if (dist <= r - 1.3) world.setBlockState(p, (rand.nextFloat() < 0.083F ? ModBlocks.BUDDING_AMETHYST : ModBlocks.AMETHYST_BLOCK).getDefaultState(), 2);
                    else if (dist <= r - 0.5) world.setBlockState(p, ModBlocks.CALCITE.getDefaultState(), 2);
                    else if (dist <= r) world.setBlockState(p, ModBlocks.SMOOTH_BASALT.getDefaultState(), 2);
                }
            }
        }
        // Vanilla geode: each free face of a budding block gets a bud or cluster (35 %), pointing away from it
        Block[] buds = {ModBlocks.SMALL_AMETHYST_BUD, ModBlocks.MEDIUM_AMETHYST_BUD, ModBlocks.LARGE_AMETHYST_BUD, ModBlocks.AMETHYST_CLUSTER};
        for (BlockPos p : BlockPos.getAllInBox(center.add(-r, -r, -r), center.add(r, r, r))) {
            if (world.getBlockState(p).getBlock() != ModBlocks.BUDDING_AMETHYST) continue;
            for (EnumFacing face : EnumFacing.values()) {
                BlockPos t = p.offset(face);
                if (world.isAirBlock(t) && rand.nextFloat() < 0.35F) {
                    world.setBlockState(t, buds[rand.nextInt(buds.length)].getDefaultState()
                            .withProperty(CaveBlocks.AmethystCluster.FACING, face), 2);
                }
            }
        }
    }

    private void generateLushPocket(World world, Random rand, BlockPos center) {
        int rx = 6, ry = 4, rz = 6;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double n = (dx * dx) / 36.0 + (dy * dy) / 16.0 + (dz * dz) / 36.0;
                    BlockPos p = center.add(dx, dy, dz);
                    if (n < 0.72) world.setBlockState(p, dy <= -ry + 1 ? Blocks.WATER.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
                    else if (n <= 1.0) world.setBlockState(p, ModBlocks.MOSS_BLOCK.getDefaultState(), 2);
                }
            }
        }
        for (int dx = -rx + 1; dx <= rx - 1; dx++) {
            for (int dz = -rz + 1; dz <= rz - 1; dz++) {
                for (int dy = -ry + 1; dy <= ry - 1; dy++) {
                    BlockPos p = center.add(dx, dy, dz);
                    if (!world.isAirBlock(p)) continue;
                    if (world.getBlockState(p.down()).getBlock() == ModBlocks.MOSS_BLOCK) {
                        int r = rand.nextInt(8);
                        if (r < 2) world.setBlockState(p, ModBlocks.MOSS_CARPET.getDefaultState(), 2);
                        else if (r == 2) world.setBlockState(p, ModBlocks.AZALEA.getDefaultState(), 2);
                        else if (r == 3) world.setBlockState(p, ModBlocks.FLOWERING_AZALEA.getDefaultState(), 2);
                    } else if (world.getBlockState(p.up()).getBlock() == ModBlocks.MOSS_BLOCK && rand.nextInt(5) == 0) {
                        world.setBlockState(p, ModBlocks.CAVE_VINES.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    private void generateDripstonePocket(World world, Random rand, BlockPos center) {
        int rx = 6, ry = 5, rz = 6;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double n = (dx * dx) / 36.0 + (dy * dy) / 25.0 + (dz * dz) / 36.0;
                    BlockPos p = center.add(dx, dy, dz);
                    if (n < 0.72) world.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                    else if (n <= 1.0) world.setBlockState(p, ModBlocks.DRIPSTONE_BLOCK.getDefaultState(), 2);
                }
            }
        }
        for (int dx = -rx + 1; dx <= rx - 1; dx++) {
            for (int dz = -rz + 1; dz <= rz - 1; dz++) {
                for (int dy = -ry + 1; dy <= ry - 1; dy++) {
                    BlockPos p = center.add(dx, dy, dz);
                    if (world.isAirBlock(p) && (world.getBlockState(p.down()).getBlock() == ModBlocks.DRIPSTONE_BLOCK || world.getBlockState(p.up()).getBlock() == ModBlocks.DRIPSTONE_BLOCK) && rand.nextInt(4) == 0) {
                        world.setBlockState(p, ModBlocks.POINTED_DRIPSTONE.getDefaultState(), 2);
                    }
                }
            }
        }
    }
}
