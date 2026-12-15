package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.block.AmethystClusterBlock;
import fr.frostbreker.cavesandcliffs.block.BigDripleafBlock;
import fr.frostbreker.cavesandcliffs.block.CaveVinesBlock;
import fr.frostbreker.cavesandcliffs.block.SmallDripleafBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import fr.frostbreker.cavesandcliffs.block.GlowLichenBlock;
import fr.frostbreker.cavesandcliffs.block.PointedDripstoneBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Random;

public class ModWorldGen {
    private static ConfiguredFeature<?, ?> COPPER_ORE_FEATURE;
    private static ConfiguredFeature<?, ?> TUFF_FEATURE;
    private static ConfiguredFeature<?, ?> UNDERGROUND_FEATURE;

    private static void initFeatures() {
        if (COPPER_ORE_FEATURE != null) return;
        COPPER_ORE_FEATURE = Feature.ORE.configured(new OreFeatureConfig(OreFeatureConfig.FillerBlockType.NATURAL_STONE, ModBlocks.COPPER_ORE.get().defaultBlockState(), 10))
                .range(96).squared().count(14);
        TUFF_FEATURE = Feature.ORE.configured(new OreFeatureConfig(OreFeatureConfig.FillerBlockType.NATURAL_STONE, ModBlocks.TUFF.get().defaultBlockState(), 33))
                .range(24).squared().count(4);

        Feature<NoFeatureConfig> customUnderground = new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
            @Override
            public boolean place(ISeedReader world, ChunkGenerator gen, Random rand, BlockPos origin, NoFeatureConfig cfg) {
                int cx = (origin.getX() >> 4) << 4;
                int cz = (origin.getZ() >> 4) << 4;

                // 1. Deepslate layer (Y=1..15) + Deepslate ore conversion
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int maxY = 8 + rand.nextInt(8);
                        for (int y = 1; y <= maxY; y++) {
                            BlockPos p = new BlockPos(cx + x, y, cz + z);
                            Block b = world.getBlockState(p).getBlock();
                            if (b == Blocks.STONE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.COAL_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_COAL_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.IRON_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_IRON_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.GOLD_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_GOLD_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.LAPIS_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_LAPIS_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.REDSTONE_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_REDSTONE_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.DIAMOND_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_DIAMOND_ORE.get().defaultBlockState(), 2);
                            } else if (b == Blocks.EMERALD_ORE) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_EMERALD_ORE.get().defaultBlockState(), 2);
                            } else if (b == ModBlocks.COPPER_ORE.get()) {
                                world.setBlock(p, ModBlocks.DEEPSLATE_COPPER_ORE.get().defaultBlockState(), 2);
                            }
                        }
                    }
                }

                // 2. Amethyst Geode (1 in 24 chunks)
                if (rand.nextInt(24) == 0) {
                    BlockPos center = new BlockPos(cx + 8, 14 + rand.nextInt(30), cz + 8);
                    generateGeode(world, rand, center);
                }

                // 3. Underground Lush Cave pocket (1 in 12 chunks)
                if (rand.nextInt(12) == 0) {
                    BlockPos center = new BlockPos(cx + 8, 20 + rand.nextInt(28), cz + 8);
                    generateLushPocket(world, rand, center);
                }

                // 4. Underground Dripstone Cave pocket (1 in 12 chunks)
                if (rand.nextInt(12) == 0) {
                    BlockPos center = new BlockPos(cx + 8, 16 + rand.nextInt(30), cz + 8);
                    generateDripstonePocket(world, rand, center);
                }

                // 5. Glow lichen on cave walls (vanilla glow_lichen: ~20 attempts per chunk, underground only)
                for (int i = 0; i < 20; i++) {
                    BlockPos p = new BlockPos(cx + rand.nextInt(16), 1 + rand.nextInt(54), cz + rand.nextInt(16));
                    placeGlowLichen(world, rand, p);
                }

                return true;
            }
        };
        UNDERGROUND_FEATURE = customUnderground.configured(NoFeatureConfig.INSTANCE);
    }

    private static void generateGeode(ISeedReader world, Random rand, BlockPos center) {
        int radius = 5 + rand.nextInt(2);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    BlockPos p = center.offset(dx, dy, dz);
                    if (p.getY() < 4 || p.getY() > 55) continue;
                    if (dist <= radius - 2.3) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    } else if (dist <= radius - 1.3) {
                        boolean budding = rand.nextInt(6) == 0;
                        world.setBlock(p, (budding ? ModBlocks.BUDDING_AMETHYST.get() : ModBlocks.AMETHYST_BLOCK.get()).defaultBlockState(), 2);
                        if (budding) {
                            for (Direction dir : Direction.values()) {
                                BlockPos adj = p.relative(dir);
                                if (adj.distSqr(center) < p.distSqr(center) && rand.nextInt(2) == 0) {
                                    world.setBlock(adj, ModBlocks.AMETHYST_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, dir), 2);
                                }
                            }
                        }
                    } else if (dist <= radius - 0.5) {
                        world.setBlock(p, ModBlocks.CALCITE.get().defaultBlockState(), 2);
                    } else if (dist <= radius) {
                        world.setBlock(p, ModBlocks.SMOOTH_BASALT.get().defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    private static void generateLushPocket(ISeedReader world, Random rand, BlockPos center) {
        int rx = 6, ry = 4, rz = 6;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double norm = (dx * dx) / (double) (rx * rx) + (dy * dy) / (double) (ry * ry) + (dz * dz) / (double) (rz * rz);
                    BlockPos p = center.offset(dx, dy, dz);
                    if (norm < 0.72) {
                        world.setBlock(p, dy <= -ry + 1 ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                    } else if (norm <= 1.0) {
                        world.setBlock(p, ModBlocks.MOSS_BLOCK.get().defaultBlockState(), 2);
                    }
                }
            }
        }
        for (int dx = -rx + 1; dx <= rx - 1; dx++) {
            for (int dz = -rz + 1; dz <= rz - 1; dz++) {
                for (int dy = -ry + 1; dy <= ry - 1; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!world.getBlockState(p).isAir()) continue;
                    if (world.getBlockState(p.below()).is(ModBlocks.MOSS_BLOCK.get())) {
                        int r = rand.nextInt(8);
                        if (r < 2) world.setBlock(p, ModBlocks.MOSS_CARPET.get().defaultBlockState(), 2);
                        else if (r == 2) world.setBlock(p, ModBlocks.AZALEA.get().defaultBlockState(), 2);
                        else if (r == 3) world.setBlock(p, ModBlocks.FLOWERING_AZALEA.get().defaultBlockState(), 2);
                        else if (r == 4) {
                            Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(rand);
                            if (rand.nextBoolean()) {
                                BigDripleafBlock.placeWithRandomHeight(world, rand, p, facing);
                            } else if (world.getBlockState(p.above()).isAir()) {
                                BlockState small = ModBlocks.SMALL_DRIPLEAF.get().defaultBlockState().setValue(SmallDripleafBlock.FACING, facing);
                                world.setBlock(p, small.setValue(SmallDripleafBlock.HALF, DoubleBlockHalf.LOWER), 2);
                                world.setBlock(p.above(), small.setValue(SmallDripleafBlock.HALF, DoubleBlockHalf.UPPER), 2);
                            }
                        }
                    } else if (world.getBlockState(p.above()).is(ModBlocks.MOSS_BLOCK.get())) {
                        if (rand.nextInt(5) == 0) {
                            placeCaveVines(world, rand, p);
                        } else if (rand.nextInt(14) == 0) {
                            world.setBlock(p, ModBlocks.SPORE_BLOSSOM.get().defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
    }

    /** A hanging cave vine column: body blocks then a head, berries on 11 % of the blocks (vanilla 1.17). */
    private static void placeCaveVines(ISeedReader world, Random rand, BlockPos top) {
        int length = 1 + rand.nextInt(rand.nextInt(19) + 1);
        BlockPos.Mutable m = top.mutable();
        int placed = 0;
        while (placed < length && world.getBlockState(m).isAir()) {
            placed++;
            m.move(Direction.DOWN);
        }
        m.set(top);
        for (int i = 0; i < placed; i++) {
            boolean head = i == placed - 1;
            BlockState state = head
                    ? ModBlocks.CAVE_VINES.get().defaultBlockState().setValue(CaveVinesBlock.AGE, rand.nextInt(25))
                    : ModBlocks.CAVE_VINES_PLANT.get().defaultBlockState();
            world.setBlock(m, state.setValue(CaveVinesBlock.BERRIES, rand.nextFloat() < 0.11F), 2);
            m.move(Direction.DOWN);
        }
    }

    private static void placeGlowLichen(ISeedReader world, Random rand, BlockPos pos) {
        GlowLichenBlock lichen = (GlowLichenBlock) ModBlocks.GLOW_LICHEN.get();
        if (!world.isEmptyBlock(pos) || world.canSeeSkyFromBelowWater(pos)) {
            return;
        }
        java.util.List<Direction> dirs = new java.util.ArrayList<>(java.util.Arrays.asList(Direction.values()));
        java.util.Collections.shuffle(dirs, rand);
        for (Direction d : dirs) {
            BlockState placed = lichen.getStateForPlacement(world.getBlockState(pos), world, pos, d);
            if (placed != null) {
                world.setBlock(pos, placed, 2);
                // Vanilla spreads each patch a few times along the same wall.
                for (int s = 0; s < 3; s++) {
                    BlockPos next = pos.relative(dirs.get(rand.nextInt(dirs.size())));
                    BlockState n = lichen.getStateForPlacement(world.getBlockState(next), world, next, d);
                    if (n != null) {
                        world.setBlock(next, n, 2);
                    }
                }
                return;
            }
        }
    }

    private static void generateDripstonePocket(ISeedReader world, Random rand, BlockPos center) {
        int rx = 6, ry = 5, rz = 6;
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dy = -ry; dy <= ry; dy++) {
                for (int dz = -rz; dz <= rz; dz++) {
                    double norm = (dx * dx) / (double) (rx * rx) + (dy * dy) / (double) (ry * ry) + (dz * dz) / (double) (rz * rz);
                    BlockPos p = center.offset(dx, dy, dz);
                    if (norm < 0.72) {
                        world.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    } else if (norm <= 1.0) {
                        world.setBlock(p, ModBlocks.DRIPSTONE_BLOCK.get().defaultBlockState(), 2);
                    }
                }
            }
        }
        for (int dx = -rx + 1; dx <= rx - 1; dx++) {
            for (int dz = -rz + 1; dz <= rz - 1; dz++) {
                for (int dy = -ry + 1; dy <= ry - 1; dy++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!world.getBlockState(p).isAir()) continue;
                    if (world.getBlockState(p.below()).is(ModBlocks.DRIPSTONE_BLOCK.get()) && rand.nextInt(4) == 0) {
                        world.setBlock(p, ModBlocks.POINTED_DRIPSTONE.get().defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.UP), 2);
                    } else if (world.getBlockState(p.above()).is(ModBlocks.DRIPSTONE_BLOCK.get()) && rand.nextInt(4) == 0) {
                        world.setBlock(p, ModBlocks.POINTED_DRIPSTONE.get().defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN), 2);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        if (event.getCategory() == Biome.Category.NETHER || event.getCategory() == Biome.Category.THEEND) return;
        initFeatures();
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, COPPER_ORE_FEATURE);
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, TUFF_FEATURE);
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_DECORATION, UNDERGROUND_FEATURE);

        event.getSpawns().getSpawner(EntityClassification.WATER_CREATURE).add(new MobSpawnInfo.Spawners(ModEntities.AXOLOTL.get(), 8, 2, 4));
        event.getSpawns().getSpawner(EntityClassification.WATER_CREATURE).add(new MobSpawnInfo.Spawners(ModEntities.GLOW_SQUID.get(), 6, 2, 4));

        if (event.getCategory() == Biome.Category.EXTREME_HILLS || event.getCategory() == Biome.Category.ICY) {
            event.getSpawns().getSpawner(EntityClassification.CREATURE).add(new MobSpawnInfo.Spawners(ModEntities.GOAT.get(), 8, 2, 4));
        }
    }
}
