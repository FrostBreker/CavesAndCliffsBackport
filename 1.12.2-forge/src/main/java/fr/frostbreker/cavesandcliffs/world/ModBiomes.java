package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.entity.passive.EntityDonkey;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenBirchTree;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenTaiga1;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.registries.IForgeRegistry;

import javax.annotation.Nullable;
import java.util.Random;

/** The six mountain biomes of 1.18. */
public final class ModBiomes {
    public static final Biome MEADOW = new Meadow().setRegistryName(CavesAndCliffsMod.MOD_ID, "meadow");
    public static final Biome GROVE = new Grove().setRegistryName(CavesAndCliffsMod.MOD_ID, "grove");
    public static final Biome SNOWY_SLOPES = new Slopes().setRegistryName(CavesAndCliffsMod.MOD_ID, "snowy_slopes");
    public static final Biome JAGGED_PEAKS = new Peaks("Jagged Peaks", 1.6F, 0.65F, -0.7F, 0.9F, MountainSurface.JAGGED_PEAKS).setRegistryName(CavesAndCliffsMod.MOD_ID, "jagged_peaks");
    public static final Biome FROZEN_PEAKS = new Peaks("Frozen Peaks", 1.5F, 0.5F, -0.7F, 0.9F, MountainSurface.FROZEN_PEAKS).setRegistryName(CavesAndCliffsMod.MOD_ID, "frozen_peaks");
    public static final Biome STONY_PEAKS = new Peaks("Stony Peaks", 1.5F, 0.55F, 1.0F, 0.3F, MountainSurface.STONY_PEAKS).setRegistryName(CavesAndCliffsMod.MOD_ID, "stony_peaks");

    private ModBiomes() {
    }

    public static void register(IForgeRegistry<Biome> registry) {
        registry.registerAll(MEADOW, GROVE, SNOWY_SLOPES, JAGGED_PEAKS, FROZEN_PEAKS, STONY_PEAKS);
    }

    public static void addToWorld() {
        add(MEADOW, BiomeManager.BiomeType.COOL, 4, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.PLAINS);
        add(GROVE, BiomeManager.BiomeType.ICY, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY, BiomeDictionary.Type.CONIFEROUS);
        add(SNOWY_SLOPES, BiomeManager.BiomeType.ICY, 3, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY);
        add(JAGGED_PEAKS, BiomeManager.BiomeType.ICY, 2, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY);
        add(FROZEN_PEAKS, BiomeManager.BiomeType.ICY, 2, BiomeDictionary.Type.MOUNTAIN, BiomeDictionary.Type.SNOWY);
        add(STONY_PEAKS, BiomeManager.BiomeType.WARM, 3, BiomeDictionary.Type.MOUNTAIN);
        BiomeManager.addVillageBiome(MEADOW, true);
    }

    private static void add(Biome biome, BiomeManager.BiomeType climate, int weight, BiomeDictionary.Type... types) {
        BiomeDictionary.addTypes(biome, types);
        BiomeManager.addBiome(climate, new BiomeManager.BiomeEntry(biome, weight));
        BiomeManager.addStrongholdBiome(biome);
    }

    private abstract static class Mountain extends Biome {
        private static final WorldGenerator INFESTED = new WorldGenMinable(Blocks.MONSTER_EGG.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish.EnumType.STONE), 9);
        @Nullable
        private final MountainSurface surface;

        Mountain(String name, float depth, float scale, float temperature, float downfall, @Nullable MountainSurface surface) {
            super(properties(name, depth, scale, temperature, downfall));
            this.surface = surface;
            this.spawnableCreatureList.clear();
            this.decorator.treesPerChunk = -999;
            this.decorator.flowersPerChunk = 0;
            this.decorator.grassPerChunk = 0;
        }

        private static BiomeProperties properties(String name, float depth, float scale, float temperature, float downfall) {
            BiomeProperties properties = new BiomeProperties(name).setBaseHeight(depth).setHeightVariation(scale).setTemperature(temperature).setRainfall(downfall);
            return temperature < 0.15F ? properties.setSnowEnabled() : properties;
        }

        /** The two horizontal coordinates of this method are exchanged in the game: the chunk is right, the place in it is mirrored. */
        @Override
        public void genTerrainBlocks(World world, Random rand, ChunkPrimer chunk, int x, int z, double noise) {
            if (this.surface == null) {
                super.genTerrainBlocks(world, rand, chunk, x, z, noise);
            } else {
                this.surface.apply(world.getSeed(), rand, chunk, x >> 4, z >> 4, z & 15, x & 15, noise);
            }
        }

        @Override
        public void decorate(World world, Random rand, BlockPos corner) {
            super.decorate(world, rand, corner);
            for (int i = 3 + rand.nextInt(6); i > 0; i--) {
                BlockPos pos = corner.add(rand.nextInt(16) + 8, 4 + rand.nextInt(28), rand.nextInt(16) + 8);
                IBlockState state = world.getBlockState(pos);
                if (state.getBlock().isReplaceableOreGen(state, world, pos, BlockMatcher.forBlock(Blocks.STONE))) {
                    world.setBlockState(pos, Blocks.EMERALD_ORE.getDefaultState(), 18);
                }
            }
            for (int i = 0; i < 7; i++) {
                INFESTED.generate(world, rand, corner.add(rand.nextInt(16), rand.nextInt(64), rand.nextInt(16)));
            }
        }

        static BlockPos column(Random rand, BlockPos corner) {
            return corner.add(rand.nextInt(16) + 8, 0, rand.nextInt(16) + 8);
        }
    }

    private static final class Peaks extends Mountain {
        Peaks(String name, float depth, float scale, float temperature, float downfall, MountainSurface surface) {
            super(name, depth, scale, temperature, downfall, surface);
            if (surface != MountainSurface.STONY_PEAKS) {
                this.spawnableCreatureList.add(new SpawnListEntry(EntityGoat.class, 5, 1, 3));
            }
        }
    }

    private static final class Slopes extends Mountain {
        Slopes() {
            super("Snowy Slopes", 1.2F, 0.35F, -0.3F, 0.9F, MountainSurface.SNOWY_SLOPES);
            this.spawnableCreatureList.add(new SpawnListEntry(EntityRabbit.class, 4, 2, 3));
            this.spawnableCreatureList.add(new SpawnListEntry(EntityGoat.class, 5, 1, 3));
        }
    }

    /** Spruce trees that stand on the snow. The block under the trunk becomes dirt. */
    private static final class Grove extends Mountain {
        private static final WorldGenAbstractTree PINE = new WorldGenTaiga1();
        private static final WorldGenAbstractTree SPRUCE = new WorldGenTaiga2(false);

        Grove() {
            super("Grove", 0.8F, 0.15F, -0.2F, 0.8F, MountainSurface.GROVE);
            this.spawnableCreatureList.add(new SpawnListEntry(EntitySheep.class, 12, 4, 4));
            this.spawnableCreatureList.add(new SpawnListEntry(net.minecraft.entity.passive.EntityPig.class, 10, 4, 4));
            this.spawnableCreatureList.add(new SpawnListEntry(net.minecraft.entity.passive.EntityChicken.class, 10, 4, 4));
            this.spawnableCreatureList.add(new SpawnListEntry(net.minecraft.entity.passive.EntityCow.class, 8, 4, 4));
            this.spawnableCreatureList.add(new SpawnListEntry(EntityWolf.class, 8, 4, 4));
            this.spawnableCreatureList.add(new SpawnListEntry(EntityRabbit.class, 4, 2, 3));
        }

        @Override
        public WorldGenAbstractTree getRandomTreeFeature(Random rand) {
            return rand.nextInt(3) == 0 ? PINE : SPRUCE;
        }

        @Override
        public void decorate(World world, Random rand, BlockPos corner) {
            super.decorate(world, rand, corner);
            int count = rand.nextFloat() < 0.1F ? 11 : 10;
            for (int i = 0; i < count; i++) {
                BlockPos ground = world.getTopSolidOrLiquidBlock(column(rand, corner)).down();
                IBlockState old = world.getBlockState(ground);
                Block block = old.getBlock();
                if (block != Blocks.SNOW && block != ModBlocks.POWDER_SNOW && block != Blocks.GRASS && block != Blocks.DIRT) {
                    continue;
                }
                world.setBlockState(ground, Blocks.DIRT.getDefaultState(), 2 | 16);
                if (!this.getRandomTreeFeature(rand).generate(world, rand, ground.up())) {
                    world.setBlockState(ground, old, 2 | 16);
                }
            }
        }
    }

    /** A flat grass land full of flowers, with a lone tree from time to time. */
    private static final class Meadow extends Mountain {
        /** Vanilla uses the fixed seed 2345 for these two noises. */
        private static final OctaveNoise SLOW = new OctaveNoise(new Random(2345L), -10, 1.0D);
        private static final OctaveNoise FAST = new OctaveNoise(new Random(2345L), -3, 1.0D);
        private static final BlockFlower.EnumFlowerType[] FLOWERS = {
                BlockFlower.EnumFlowerType.ALLIUM, BlockFlower.EnumFlowerType.POPPY, BlockFlower.EnumFlowerType.HOUSTONIA, BlockFlower.EnumFlowerType.DANDELION,
                BlockFlower.EnumFlowerType.BLUE_ORCHID, BlockFlower.EnumFlowerType.OXEYE_DAISY};

        Meadow() {
            super("Meadow", 0.6F, 0.08F, 0.5F, 0.8F, null);
            this.decorator.grassPerChunk = 10;
            this.spawnableCreatureList.add(new SpawnListEntry(EntityDonkey.class, 1, 1, 2));
            this.spawnableCreatureList.add(new SpawnListEntry(EntityRabbit.class, 2, 2, 6));
            this.spawnableCreatureList.add(new SpawnListEntry(EntitySheep.class, 2, 2, 4));
        }

        private static int pick(double noise, int count) {
            return MathHelper.clamp((int) ((1.0D + noise) / 2.0D * count), 0, count - 1);
        }

        /** Vanilla {@code DualNoiseProvider}: one to three plants for a region, mixed by a second noise. 0 is tall grass, 7 is grass. */
        private static int plant(BlockPos pos) {
            int variety = 1 + pick(SLOW.getValue(pos.getX(), pos.getY(), pos.getZ()), 3);
            int index = pick(FAST.getValue(pos.getX(), pos.getY(), pos.getZ()), variety);
            return pick(SLOW.getValue(pos.getX() + index * 54545.0D, pos.getY(), pos.getZ() + index * 34234.0D), 8);
        }

        @Override
        public void decorate(World world, Random rand, BlockPos corner) {
            super.decorate(world, rand, corner);
            BlockPos top = world.getHeight(column(rand, corner));
            for (int i = 0; i < 96; i++) {
                BlockPos pos = top.add(rand.nextInt(7) - rand.nextInt(7), rand.nextInt(3) - rand.nextInt(3), rand.nextInt(7) - rand.nextInt(7));
                Block ground = world.getBlockState(pos.down()).getBlock();
                if (!world.isAirBlock(pos) || ground != Blocks.GRASS && ground != Blocks.DIRT) {
                    continue;
                }
                int plant = plant(pos);
                if (plant == 0) {
                    if (world.isAirBlock(pos.up())) {
                        Blocks.DOUBLE_PLANT.placeAt(world, pos, BlockDoublePlant.EnumPlantType.GRASS, 2 | 16);
                    }
                } else if (plant == 7) {
                    world.setBlockState(pos, Blocks.TALLGRASS.getDefaultState().withProperty(BlockTallGrass.TYPE, BlockTallGrass.EnumType.GRASS), 2 | 16);
                } else {
                    BlockFlower.EnumFlowerType type = FLOWERS[plant - 1];
                    BlockFlower flower = type.getBlockType() == BlockFlower.EnumFlowerColor.YELLOW ? Blocks.YELLOW_FLOWER : Blocks.RED_FLOWER;
                    world.setBlockState(pos, flower.getDefaultState().withProperty(flower.getTypeProperty(), type), 2 | 16);
                }
            }
            if (rand.nextInt(100) == 0) {
                WorldGenerator tree = rand.nextBoolean() ? new WorldGenBigTree(false) : new WorldGenBirchTree(false, true);
                tree.generate(world, rand, world.getHeight(column(rand, corner)));
            }
        }
    }
}
