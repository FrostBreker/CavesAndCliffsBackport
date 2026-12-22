package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.*;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilders;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBiomes {
    public static final DeferredRegister<Biome> BIOMES = DeferredRegister.create(ForgeRegistries.BIOMES, CavesAndCliffsMod.MOD_ID);

    public static final RegistryObject<Biome> MEADOW = BIOMES.register("meadow", () -> makeMountainBiome(0.6F, 0.08F, 0.5F, 0.8F, Cover.MEADOW, 0x83BB6D, 0x0E4ECF));
    public static final RegistryObject<Biome> GROVE = BIOMES.register("grove", () -> makeMountainBiome(0.8F, 0.15F, -0.2F, 0.8F, Cover.GROVE, 0x80B497, 0x3F76E4));
    public static final RegistryObject<Biome> SNOWY_SLOPES = BIOMES.register("snowy_slopes", () -> makeMountainBiome(1.2F, 0.35F, -0.3F, 0.9F, Cover.SNOW, 0x80B497, 0x3F76E4));
    public static final RegistryObject<Biome> JAGGED_PEAKS = BIOMES.register("jagged_peaks", () -> makeMountainBiome(1.6F, 0.65F, -0.7F, 0.9F, Cover.SNOW, 0x80B497, 0x3F76E4));
    public static final RegistryObject<Biome> STONY_PEAKS = BIOMES.register("stony_peaks", () -> makeMountainBiome(1.5F, 0.55F, 1.0F, 0.3F, Cover.STONE, 0x9ABE4B, 0x3F76E4));

    private enum Cover { MEADOW, GROVE, SNOW, STONE }

    private static Biome makeMountainBiome(float depth, float scale, float temp, float downfall, Cover cover, int grassColor, int waterColor) {
        boolean snowy = cover == Cover.GROVE || cover == Cover.SNOW;
        MobSpawnInfo.Builder spawns = new MobSpawnInfo.Builder();
        DefaultBiomeFeatures.commonSpawns(spawns);
        spawns.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.SHEEP, 8, 2, 4));
        spawns.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.RABBIT, 6, 2, 3));

        BiomeGenerationSettings.Builder gen = new BiomeGenerationSettings.Builder()
                .surfaceBuilder(cover == Cover.STONE ? ConfiguredSurfaceBuilders.STONE
                        : cover == Cover.SNOW ? ConfiguredSurfaceBuilders.MOUNTAIN : ConfiguredSurfaceBuilders.GRASS);
        DefaultBiomeFeatures.addDefaultOverworldLandStructures(gen);
        DefaultBiomeFeatures.addDefaultCarvers(gen);
        DefaultBiomeFeatures.addDefaultLakes(gen);
        DefaultBiomeFeatures.addDefaultMonsterRoom(gen);
        DefaultBiomeFeatures.addDefaultUndergroundVariety(gen);
        DefaultBiomeFeatures.addDefaultOres(gen);
        DefaultBiomeFeatures.addDefaultSoftDisks(gen);
        if (cover == Cover.GROVE) {
            DefaultBiomeFeatures.addTaigaTrees(gen);
        }
        if (cover == Cover.MEADOW) {
            DefaultBiomeFeatures.addDefaultFlowers(gen);
            DefaultBiomeFeatures.addDefaultGrass(gen);
        }
        if (snowy) {
            DefaultBiomeFeatures.addSurfaceFreezing(gen);
        }

        return new Biome.Builder()
                .precipitation(snowy ? Biome.RainType.SNOW : Biome.RainType.RAIN)
                .biomeCategory(Biome.Category.EXTREME_HILLS)
                .depth(depth)
                .scale(scale)
                .temperature(temp)
                .downfall(downfall)
                .specialEffects(new BiomeAmbience.Builder()
                        .waterColor(waterColor)
                        .waterFogColor(0x050533)
                        .fogColor(0xC0D8FF)
                        .skyColor(0x78A7FF)
                        .grassColorOverride(grassColor)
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
        registerOne("stony_peaks", BiomeManager.BiomeType.WARM, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.OVERWORLD);
    }

    private static void registerOne(String name, BiomeManager.BiomeType type, int weight, BiomeDictionary.Type... dictTypes) {
        RegistryKey<Biome> key = RegistryKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
        BiomeManager.addBiome(type, new BiomeManager.BiomeEntry(key, weight));
        BiomeDictionary.addTypes(key, dictTypes);
    }
}
