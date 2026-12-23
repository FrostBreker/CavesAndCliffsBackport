package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.world.CaveBiomes;
import fr.frostbreker.cavesandcliffs.world.MountainSurfaceBuilder;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.gen.feature.structure.StructureFeatures;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilders;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilder;
import net.minecraft.world.gen.surfacebuilders.SurfaceBuilderConfig;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/** The biomes of 1.17 and 1.18: six mountain biomes and two cave biomes. */
public class ModBiomes {
    public static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(ForgeRegistries.BIOMES, CavesAndCliffsMod.MOD_ID);
    public static final DeferredRegister<SurfaceBuilder<?>> SURFACES = DeferredRegister.create(ForgeRegistries.SURFACE_BUILDERS, CavesAndCliffsMod.MOD_ID);

    private static final SurfaceBuilderConfig STONE = new SurfaceBuilderConfig(Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState());
    private static final SurfaceBuilderConfig SNOW = new SurfaceBuilderConfig(Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState());
    private static final SurfaceBuilderConfig SNOWY_DIRT = new SurfaceBuilderConfig(Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.DIRT.defaultBlockState(), Blocks.GRAVEL.defaultBlockState());

    private static final Supplier<ConfiguredSurfaceBuilder<?>> GROVE_SURFACE = surface("grove", MountainSurfaceBuilder.Type.GROVE, SNOWY_DIRT);
    private static final Supplier<ConfiguredSurfaceBuilder<?>> SLOPES_SURFACE = surface("snowy_slopes", MountainSurfaceBuilder.Type.SNOWY_SLOPES, SNOW);
    private static final Supplier<ConfiguredSurfaceBuilder<?>> JAGGED_SURFACE = surface("jagged_peaks", MountainSurfaceBuilder.Type.JAGGED_PEAKS, SNOW);
    private static final Supplier<ConfiguredSurfaceBuilder<?>> FROZEN_SURFACE = surface("frozen_peaks", MountainSurfaceBuilder.Type.FROZEN_PEAKS, SNOW);
    private static final Supplier<ConfiguredSurfaceBuilder<?>> STONY_SURFACE = surface("stony_peaks", MountainSurfaceBuilder.Type.STONY_PEAKS, STONE);

    public static final RegistryObject<Biome> MEADOW = BIOMES.register("meadow", ModBiomes::meadow);
    public static final RegistryObject<Biome> GROVE = BIOMES.register("grove", ModBiomes::grove);
    public static final RegistryObject<Biome> SNOWY_SLOPES = BIOMES.register("snowy_slopes", ModBiomes::snowySlopes);
    public static final RegistryObject<Biome> JAGGED_PEAKS = BIOMES.register("jagged_peaks", () -> peaks(1.6F, 0.65F, -0.7F, 0.9F, JAGGED_SURFACE));
    public static final RegistryObject<Biome> FROZEN_PEAKS = BIOMES.register("frozen_peaks", () -> peaks(1.5F, 0.5F, -0.7F, 0.9F, FROZEN_SURFACE));
    public static final RegistryObject<Biome> STONY_PEAKS = BIOMES.register("stony_peaks", () -> peaks(1.5F, 0.55F, 1.0F, 0.3F, STONY_SURFACE));
    public static final RegistryObject<Biome> LUSH_CAVES = BIOMES.register("lush_caves", ModBiomes::lushCaves);
    public static final RegistryObject<Biome> DRIPSTONE_CAVES = BIOMES.register("dripstone_caves", ModBiomes::dripstoneCaves);

    private static Supplier<ConfiguredSurfaceBuilder<?>> surface(String name, MountainSurfaceBuilder.Type type, SurfaceBuilderConfig config) {
        RegistryObject<SurfaceBuilder<?>> builder = SURFACES.register(name, () -> new MountainSurfaceBuilder(type));
        return () -> ((MountainSurfaceBuilder) builder.get()).configured(config);
    }

    private static MobSpawnInfo.Spawners spawn(EntityType<?> type, int weight, int min, int max) {
        return new MobSpawnInfo.Spawners(type, weight, min, max);
    }

    /** Vanilla {@code globalOverworldGeneration} and the features of every mountain biome. */
    private static BiomeGenerationSettings.Builder mountainGeneration(Supplier<ConfiguredSurfaceBuilder<?>> surface) {
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder().surfaceBuilder(surface);
        DefaultBiomeFeatures.addDefaultOverworldLandStructures(gen);
        gen.addStructureStart(StructureFeatures.RUINED_PORTAL_MOUNTAIN);
        DefaultBiomeFeatures.addDefaultCarvers(gen);
        DefaultBiomeFeatures.addDefaultLakes(gen);
        DefaultBiomeFeatures.addDefaultMonsterRoom(gen);
        DefaultBiomeFeatures.addDefaultUndergroundVariety(gen);
        DefaultBiomeFeatures.addDefaultSprings(gen);
        DefaultBiomeFeatures.addSurfaceFreezing(gen);
        DefaultBiomeFeatures.addDefaultOres(gen);
        DefaultBiomeFeatures.addDefaultSoftDisks(gen);
        DefaultBiomeFeatures.addExtraEmeralds(gen);
        DefaultBiomeFeatures.addInfestedStone(gen);
        return gen;
    }

    private static Biome meadow() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.DONKEY, 1, 1, 2));
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.RABBIT, 2, 2, 6));
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.SHEEP, 2, 2, 4));
        DefaultBiomeFeatures.commonSpawns(spawns);
        BiomeGenerationSettings.Builder gen = mountainGeneration(() -> ConfiguredSurfaceBuilders.GRASS);
        gen.addStructureStart(StructureFeatures.VILLAGE_PLAINS);
        gen.addStructureStart(StructureFeatures.PILLAGER_OUTPOST);
        DefaultBiomeFeatures.addPlainGrass(gen);
        return biome(Biome.RainType.RAIN, Biome.Category.EXTREME_HILLS, 0.6F, 0.08F, 0.5F, 0.8F, 0x0E4ECF, spawns, gen);
    }

    private static Biome grove() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        DefaultBiomeFeatures.farmAnimals(spawns);
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.WOLF, 8, 4, 4));
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.RABBIT, 4, 2, 3));
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.FOX, 8, 2, 4));
        DefaultBiomeFeatures.commonSpawns(spawns);
        BiomeGenerationSettings.Builder gen = mountainGeneration(GROVE_SURFACE);
        gen.addStructureStart(StructureFeatures.PILLAGER_OUTPOST);
        return biome(Biome.RainType.SNOW, Biome.Category.FOREST, 0.8F, 0.15F, -0.2F, 0.8F, 0x3F76E4, spawns, gen);
    }

    private static Biome snowySlopes() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        spawns.addSpawn(EntityClassification.CREATURE, spawn(EntityType.RABBIT, 4, 2, 3));
        DefaultBiomeFeatures.commonSpawns(spawns);
        BiomeGenerationSettings.Builder gen = mountainGeneration(SLOPES_SURFACE);
        gen.addStructureStart(StructureFeatures.PILLAGER_OUTPOST);
        gen.addStructureStart(StructureFeatures.IGLOO);
        return biome(Biome.RainType.SNOW, Biome.Category.EXTREME_HILLS, 1.2F, 0.35F, -0.3F, 0.9F, 0x3F76E4, spawns, gen);
    }

    private static Biome peaks(float depth, float scale, float temperature, float downfall, Supplier<ConfiguredSurfaceBuilder<?>> surface) {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        DefaultBiomeFeatures.commonSpawns(spawns);
        BiomeGenerationSettings.Builder gen = mountainGeneration(surface);
        gen.addStructureStart(StructureFeatures.PILLAGER_OUTPOST);
        return biome(temperature < 0.15F ? Biome.RainType.SNOW : Biome.RainType.RAIN, Biome.Category.EXTREME_HILLS, depth, scale, temperature, downfall, 0x3F76E4, spawns, gen);
    }

    /** The cave biomes only give the spawns and the climate. {@code ModWorldGen} places their features. */
    private static Biome lushCaves() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        spawns.addSpawn(ModEntities.AXOLOTLS, spawn(ModEntities.AXOLOTL.get(), 10, 4, 6));
        spawns.addSpawn(EntityClassification.WATER_AMBIENT, spawn(EntityType.TROPICAL_FISH, 25, 8, 8));
        DefaultBiomeFeatures.commonSpawns(spawns);
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder().surfaceBuilder(ConfiguredSurfaceBuilders.GRASS);
        return biome(Biome.RainType.RAIN, Biome.Category.NONE, CaveBiomes.CAVE_DEPTH, 0.0F, 0.5F, 0.5F, 0x3F76E4, spawns, gen);
    }

    private static Biome dripstoneCaves() {
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        DefaultBiomeFeatures.commonSpawns(spawns);
        spawns.addSpawn(EntityClassification.MONSTER, spawn(EntityType.DROWNED, 95, 4, 4));
        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder().surfaceBuilder(ConfiguredSurfaceBuilders.GRASS);
        return biome(Biome.RainType.RAIN, Biome.Category.NONE, CaveBiomes.CAVE_DEPTH, 0.0F, 0.8F, 0.4F, 0x3F76E4, spawns, gen);
    }

    private static Biome biome(Biome.RainType rain, Biome.Category category, float depth, float scale, float temperature, float downfall, int waterColor,
                               MobSpawnInfo.Builder spawns, BiomeGenerationSettings.Builder gen) {
        float sky = MathHelper.clamp(temperature / 3.0F, -1.0F, 1.0F);
        return new Biome.Builder()
                .precipitation(rain)
                .biomeCategory(category)
                .depth(depth)
                .scale(scale)
                .temperature(temperature)
                .downfall(downfall)
                .specialEffects(new BiomeAmbience.Builder()
                        .waterColor(waterColor)
                        .waterFogColor(0x050533)
                        .fogColor(0xC0D8FF)
                        .skyColor(MathHelper.hsvToRgb(0.62222224F - sky * 0.05F, 0.5F + sky * 0.1F, 1.0F))
                        .ambientMoodSound(MoodSoundAmbience.LEGACY_CAVE_SETTINGS)
                        .build())
                .mobSpawnSettings(spawns.build())
                .generationSettings(gen.build())
                .build();
    }

    public static void registerBiomeManagers() {
        registerOne("meadow", BiomeManager.BiomeType.COOL, 4, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.PLAINS, BiomeDictionary.Type.OVERWORLD);
        registerOne("grove", BiomeManager.BiomeType.ICY, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.CONIFEROUS, BiomeDictionary.Type.OVERWORLD);
        registerOne("snowy_slopes", BiomeManager.BiomeType.ICY, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.OVERWORLD);
        registerOne("jagged_peaks", BiomeManager.BiomeType.ICY, 2, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.OVERWORLD);
        registerOne("frozen_peaks", BiomeManager.BiomeType.ICY, 2, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.OVERWORLD);
        registerOne("stony_peaks", BiomeManager.BiomeType.WARM, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.OVERWORLD);
        BiomeDictionary.addTypes(key("lush_caves"), BiomeDictionary.Type.LUSH, BiomeDictionary.Type.WET, BiomeDictionary.Type.OVERWORLD);
        BiomeDictionary.addTypes(key("dripstone_caves"), BiomeDictionary.Type.SPARSE, BiomeDictionary.Type.OVERWORLD);
    }

    private static RegistryKey<Biome> key(String name) {
        return RegistryKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
    }

    private static void registerOne(String name, BiomeManager.BiomeType type, int weight, BiomeDictionary.Type... dictTypes) {
        BiomeManager.addBiome(type, new BiomeManager.BiomeEntry(key(name), weight));
        BiomeDictionary.addTypes(key(name), dictTypes);
    }
}
