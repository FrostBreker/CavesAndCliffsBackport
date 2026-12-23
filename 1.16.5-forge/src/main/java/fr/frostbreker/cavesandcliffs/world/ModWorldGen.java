package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBiomes;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.world.feature.CaveDecoration;
import fr.frostbreker.cavesandcliffs.world.feature.Dripstone;
import fr.frostbreker.cavesandcliffs.world.feature.Geode;
import fr.frostbreker.cavesandcliffs.world.feature.LushCaves;
import fr.frostbreker.cavesandcliffs.world.feature.MountainFeatures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Puts the 1.17 and 1.18 generation in the overworld biomes. */
public class ModWorldGen {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CavesAndCliffsMod.MOD_ID);

    /**
     * The cave features have vanilla counts for a height of 320 blocks. The cave biomes of this mod fill the
     * heights 4 to 51, so the counts are scaled to keep the vanilla density.
     */
    private static final int CAVE_MIN_Y = 4;
    private static final int CAVE_HEIGHT = 50;

    /** A feature that receives the lowest corner of the chunk. */
    private interface ChunkPlacer {
        void place(ISeedReader world, ChunkGenerator generator, Random rand, BlockPos corner);
    }

    private interface Placer {
        void place(ISeedReader world, Random rand, BlockPos pos);
    }

    private static RegistryObject<Feature<NoFeatureConfig>> feature(String name, ChunkPlacer placer) {
        return FEATURES.register(name, () -> new Feature<NoFeatureConfig>(NoFeatureConfig.CODEC) {
            @Override
            public boolean place(ISeedReader world, ChunkGenerator generator, Random rand, BlockPos origin, NoFeatureConfig config) {
                placer.place(world, generator, rand, new BlockPos(origin.getX() & ~15, 0, origin.getZ() & ~15));
                return true;
            }
        });
    }

    private static final RegistryObject<Feature<NoFeatureConfig>> GEODES = feature("amethyst_geode", (world, generator, rand, corner) -> {
        if (rand.nextInt(24) == 0) {
            Geode.place(world, rand, corner.offset(rand.nextInt(16), 6 + rand.nextInt(25), rand.nextInt(16)));
        }
    });
    private static final RegistryObject<Feature<NoFeatureConfig>> ORES = feature("ore_veins", (world, generator, rand, corner) ->
            CaveDecoration.oreVeins(world, rand, corner.getX(), corner.getZ()));
    private static final RegistryObject<Feature<NoFeatureConfig>> CAVES = feature("cave_decoration", ModWorldGen::decorateCaves);
    private static final RegistryObject<Feature<NoFeatureConfig>> MEADOW_PLANTS = feature("meadow_plants", (world, generator, rand, corner) -> {
        MountainFeatures.meadowFlowers(world, rand, corner.offset(rand.nextInt(16), 0, rand.nextInt(16)));
        if (rand.nextInt(100) == 0) {
            MountainFeatures.meadowTree(world, generator, rand, corner.offset(rand.nextInt(16), 0, rand.nextInt(16)));
        }
    });
    private static final RegistryObject<Feature<NoFeatureConfig>> GROVE_TREES = feature("grove_trees", (world, generator, rand, corner) -> {
        int count = rand.nextFloat() < 0.1F ? 11 : 10;
        for (int i = 0; i < count; i++) {
            MountainFeatures.groveTree(world, generator, rand, corner.offset(rand.nextInt(16), 0, rand.nextInt(16)));
        }
    });

    private static void decorateCaves(ISeedReader world, ChunkGenerator generator, Random rand, BlockPos corner) {
        placeDeepslate(world, rand, corner);

        for (int i = 8 + rand.nextInt(2); i > 0; i--) {
            CaveDecoration.underwaterMagma(world, rand, corner.offset(rand.nextInt(16), CAVE_MIN_Y + rand.nextInt(CAVE_HEIGHT), rand.nextInt(16)));
        }

        boolean lush = false;
        boolean dripstone = false;
        for (int x = 2; x < 16; x += 4) {
            for (int z = 2; z < 16; z += 4) {
                for (int y = 6; y < 52; y += 12) {
                    ResourceLocation biome = caveBiome(world, corner.offset(x, y, z));
                    lush |= CaveBiomes.LUSH_CAVES.equals(biome);
                    dripstone |= CaveBiomes.DRIPSTONE_CAVES.equals(biome);
                }
            }
        }
        if (dripstone) {
            scatter(world, rand, corner, 3 + rand.nextInt(6), CaveBiomes.DRIPSTONE_CAVES, Dripstone::large);
            scatter(world, rand, corner, 8 + rand.nextInt(8), CaveBiomes.DRIPSTONE_CAVES, Dripstone::cluster);
            scatter(world, rand, corner, 32 + rand.nextInt(11), CaveBiomes.DRIPSTONE_CAVES, Dripstone::spikes);
        }
        for (int i = 17 + rand.nextInt(10); i > 0; i--) {
            BlockPos pos = corner.offset(rand.nextInt(16), 1 + rand.nextInt(60), rand.nextInt(16));
            if (pos.getY() <= world.getHeight(Heightmap.Type.OCEAN_FLOOR, pos.getX(), pos.getZ()) - 13) {
                CaveDecoration.glowLichen(world, rand, pos);
            }
        }
        if (lush) {
            scatter(world, rand, corner, 20, CaveBiomes.LUSH_CAVES, LushCaves::mossCeiling);
            scatter(world, rand, corner, 30, CaveBiomes.LUSH_CAVES, LushCaves::caveVines);
            scatter(world, rand, corner, 10, CaveBiomes.LUSH_CAVES, LushCaves::clay);
            scatter(world, rand, corner, 20, CaveBiomes.LUSH_CAVES, LushCaves::mossFloor);
            if (rand.nextInt(2) == 0) {
                scatter(world, rand, corner, 1, CaveBiomes.LUSH_CAVES, (w, r, p) -> LushCaves.rootedAzaleaTree(w, r, p));
            }
            scatter(world, rand, corner, 4, CaveBiomes.LUSH_CAVES, LushCaves::sporeBlossom);
            scatter(world, rand, corner, 40, CaveBiomes.LUSH_CAVES, LushCaves::vines);
        }
    }

    private static ResourceLocation caveBiome(ISeedReader world, BlockPos pos) {
        Biome biome = world.getBiome(pos);
        return CaveBiomes.isCaveBiome(biome) ? biome.getRegistryName() : null;
    }

    private static void scatter(ISeedReader world, Random rand, BlockPos corner, int count, ResourceLocation biome, Placer placer) {
        for (int i = 0; i < count; i++) {
            BlockPos pos = corner.offset(rand.nextInt(16), CAVE_MIN_Y + rand.nextInt(CAVE_HEIGHT), rand.nextInt(16));
            if (biome.equals(caveBiome(world, pos))) {
                placer.place(world, rand, pos);
            }
        }
    }

    /** Deepslate replaces the stone and the ores from the bottom of the world to y 8 to 15. */
    private static void placeDeepslate(ISeedReader world, Random rand, BlockPos corner) {
        Map<Block, BlockState> deep = deepslateBlocks();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 1; y <= 15; y++) {
                    // Vanilla mixes the two stones over 8 blocks.
                    if (y > 8 && rand.nextInt(8) < y - 8) {
                        continue;
                    }
                    pos.set(corner.getX() + x, y, corner.getZ() + z);
                    BlockState state = deep.get(world.getBlockState(pos).getBlock());
                    if (state != null) {
                        world.setBlock(pos, state, 2);
                    }
                }
            }
        }
    }

    private static Map<Block, BlockState> deepslateBlocks() {
        if (deepslate == null) {
            Map<Block, BlockState> map = new IdentityHashMap<>();
            map.put(Blocks.STONE, ModBlocks.DEEPSLATE.get().defaultBlockState());
            map.put(Blocks.INFESTED_STONE, ModBlocks.INFESTED_DEEPSLATE.get().defaultBlockState());
            map.put(Blocks.COAL_ORE, ModBlocks.DEEPSLATE_COAL_ORE.get().defaultBlockState());
            map.put(Blocks.IRON_ORE, ModBlocks.DEEPSLATE_IRON_ORE.get().defaultBlockState());
            map.put(Blocks.GOLD_ORE, ModBlocks.DEEPSLATE_GOLD_ORE.get().defaultBlockState());
            map.put(Blocks.LAPIS_ORE, ModBlocks.DEEPSLATE_LAPIS_ORE.get().defaultBlockState());
            map.put(Blocks.REDSTONE_ORE, ModBlocks.DEEPSLATE_REDSTONE_ORE.get().defaultBlockState());
            map.put(Blocks.DIAMOND_ORE, ModBlocks.DEEPSLATE_DIAMOND_ORE.get().defaultBlockState());
            map.put(Blocks.EMERALD_ORE, ModBlocks.DEEPSLATE_EMERALD_ORE.get().defaultBlockState());
            map.put(ModBlocks.COPPER_ORE.get(), ModBlocks.DEEPSLATE_COPPER_ORE.get().defaultBlockState());
            deepslate = map;
        }
        return deepslate;
    }

    private static Map<Block, BlockState> deepslate;

    private static ConfiguredFeature<?, ?> ore(Block block, int size, int range, int count) {
        return Feature.ORE.configured(new OreFeatureConfig(OreFeatureConfig.FillerBlockType.NATURAL_STONE, block.defaultBlockState(), size)).range(range).squared().count(count);
    }

    /** Low priority: the deepslate also has to replace the ores that other mods add. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        Biome.Category category = event.getCategory();
        if (category == Biome.Category.NETHER || category == Biome.Category.THEEND || category == Biome.Category.NONE || event.getName() == null) {
            return;
        }
        event.getGeneration().addFeature(GenerationStage.Decoration.LOCAL_MODIFICATIONS, GEODES.get().configured(NoFeatureConfig.INSTANCE));
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, ore(ModBlocks.COPPER_ORE.get(), 10, 96, 14));
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, ore(ModBlocks.TUFF.get(), 33, 24, 4));
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, ORES.get().configured(NoFeatureConfig.INSTANCE));
        event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_DECORATION, CAVES.get().configured(NoFeatureConfig.INSTANCE));
        addSpawn(event, ModEntities.UNDERGROUND_WATER_CREATURE, new MobSpawnInfo.Spawners(ModEntities.GLOW_SQUID.get(), 10, 4, 6));

        ResourceLocation name = event.getName();
        if (name.equals(ModBiomes.MEADOW.getId())) {
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, MEADOW_PLANTS.get().configured(NoFeatureConfig.INSTANCE));
        } else if (name.equals(ModBiomes.GROVE.getId())) {
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, GROVE_TREES.get().configured(NoFeatureConfig.INSTANCE));
        } else if (name.equals(ModBiomes.SNOWY_SLOPES.getId()) || name.equals(ModBiomes.JAGGED_PEAKS.getId()) || name.equals(ModBiomes.FROZEN_PEAKS.getId())) {
            addSpawn(event, EntityClassification.CREATURE, new MobSpawnInfo.Spawners(ModEntities.GOAT.get(), 5, 1, 3));
        }
    }

    private static void addSpawn(BiomeLoadingEvent event, EntityClassification category, MobSpawnInfo.Spawners spawner) {
        List<MobSpawnInfo.Spawners> spawners = event.getSpawns().getSpawner(category);
        if (spawners != null) {
            spawners.add(spawner);
        }
    }
}
