package fr.frostbreker.cavesandcliffs.world;

import fr.frostbreker.cavesandcliffs.CaveConfig;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.feature.CaveDecoration;
import fr.frostbreker.cavesandcliffs.world.feature.Dripstone;
import fr.frostbreker.cavesandcliffs.world.feature.Geode;
import fr.frostbreker.cavesandcliffs.world.feature.LushCaves;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/**
 * While a chunk generates only the 2x2 chunks that start at it are loaded. The features start around the middle of
 * them (+8 to +23), and {@link GenWorld} cuts what goes too far: another chunk would generate in cascade.
 */
public class ModWorldGen implements IWorldGenerator {
    /**
     * The cave features have vanilla counts for a height of 320 blocks. The cave biomes of this mod fill the
     * heights 4 to 51, so the counts are scaled to keep the vanilla density.
     */
    private static final int CAVE_MIN_Y = 4;
    private static final int CAVE_HEIGHT = 50;
    private static final WorldGenMinable COPPER = new WorldGenMinable(ModBlocks.COPPER_ORE.getDefaultState(), 10);
    private static final WorldGenMinable TUFF = new WorldGenMinable(ModBlocks.TUFF.getDefaultState(), 33);

    private static Map<Block, IBlockState> deepslate;

    private interface Placer {
        void place(GenWorld world, Random rand, BlockPos pos);
    }

    /** Adds the 1.18 caves to the vanilla caves (terrain generation event bus). */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInitCaves(InitMapGenEvent event) {
        if (CaveConfig.noiseCaves && event.getType() == InitMapGenEvent.EventType.CAVE) {
            event.setNewGen(new Caves(event.getNewGen()));
        }
    }

    private static final class Caves extends MapGenBase {
        private final MapGenBase vanilla;

        Caves(MapGenBase vanilla) {
            this.vanilla = vanilla;
        }

        @Override
        public void generate(World world, int chunkX, int chunkZ, ChunkPrimer chunk) {
            this.vanilla.generate(world, chunkX, chunkZ, chunk);
            if (world.provider.getDimension() == 0) {
                NoiseCaves.carve(world.getSeed(), chunkX, chunkZ, chunk);
            }
        }
    }

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World realWorld, IChunkGenerator generator, IChunkProvider provider) {
        if (realWorld.provider.getDimension() != 0 || realWorld.getWorldType() == WorldType.FLAT || realWorld.getWorldType() == WorldType.DEBUG_ALL_BLOCK_STATES) {
            return;
        }
        GenWorld world = GenWorld.generating(realWorld, chunkX << 4, chunkZ << 4);
        // WorldGenMinable adds 8 itself.
        BlockPos chunkCorner = new BlockPos(chunkX << 4, 0, chunkZ << 4);
        BlockPos corner = chunkCorner.add(8, 0, 8);

        if (rand.nextInt(24) == 0) {
            // The middle of a geode is 5 blocks from here: it fits in the loaded chunks.
            Geode.place(world, rand, chunkCorner.add(9 + rand.nextInt(5), 6 + rand.nextInt(25), 9 + rand.nextInt(5)));
        }
        for (int i = 0; i < 14; i++) {
            COPPER.generate(realWorld, rand, chunkCorner.add(rand.nextInt(16), rand.nextInt(96), rand.nextInt(16)));
        }
        for (int i = 0; i < 4; i++) {
            TUFF.generate(realWorld, rand, chunkCorner.add(rand.nextInt(16), rand.nextInt(24), rand.nextInt(16)));
        }
        CaveDecoration.oreVeins(world, rand, corner.getX(), corner.getZ());
        placeDeepslate(world, rand, chunkCorner);
        decorateCaves(world, rand, corner);
    }

    private static BlockPos randomIn(Random rand, BlockPos corner, int minY, int height) {
        return corner.add(rand.nextInt(16), minY + rand.nextInt(height), rand.nextInt(16));
    }

    private static void decorateCaves(GenWorld world, Random rand, BlockPos corner) {
        for (int i = 8 + rand.nextInt(2); i > 0; i--) {
            CaveDecoration.underwaterMagma(world, rand, randomIn(rand, corner, CAVE_MIN_Y, CAVE_HEIGHT));
        }
        boolean lush = false;
        boolean dripstone = false;
        for (int x = 2; x < 16; x += 4) {
            for (int z = 2; z < 16; z += 4) {
                for (int y = 6; y < 52; y += 12) {
                    CaveBiomes.Kind biome = CaveBiomes.at(world.world(), corner.add(x, y, z));
                    lush |= biome == CaveBiomes.Kind.LUSH;
                    dripstone |= biome == CaveBiomes.Kind.DRIPSTONE;
                }
            }
        }
        if (dripstone) {
            scatter(world, rand, corner, 3 + rand.nextInt(6), CaveBiomes.Kind.DRIPSTONE, Dripstone::large);
            scatter(world, rand, corner, 8 + rand.nextInt(8), CaveBiomes.Kind.DRIPSTONE, Dripstone::cluster);
            scatter(world, rand, corner, 32 + rand.nextInt(11), CaveBiomes.Kind.DRIPSTONE, Dripstone::spikes);
        }
        for (int i = 17 + rand.nextInt(10); i > 0; i--) {
            BlockPos pos = randomIn(rand, corner, 1, 60);
            if (pos.getY() <= world.world().getTopSolidOrLiquidBlock(pos).getY() - 13) {
                CaveDecoration.glowLichen(world, rand, pos);
            }
        }
        if (lush) {
            scatter(world, rand, corner, 20, CaveBiomes.Kind.LUSH, LushCaves::mossCeiling);
            scatter(world, rand, corner, 30, CaveBiomes.Kind.LUSH, LushCaves::caveVines);
            scatter(world, rand, corner, 10, CaveBiomes.Kind.LUSH, LushCaves::clay);
            scatter(world, rand, corner, 20, CaveBiomes.Kind.LUSH, LushCaves::mossFloor);
            if (rand.nextInt(2) == 0) {
                scatter(world, rand, corner, 1, CaveBiomes.Kind.LUSH, LushCaves::rootedAzaleaTree);
            }
            scatter(world, rand, corner, 4, CaveBiomes.Kind.LUSH, LushCaves::sporeBlossom);
            scatter(world, rand, corner, 40, CaveBiomes.Kind.LUSH, LushCaves::vines);
        }
    }

    private static void scatter(GenWorld world, Random rand, BlockPos corner, int count, CaveBiomes.Kind biome, Placer placer) {
        for (int i = 0; i < count; i++) {
            BlockPos pos = randomIn(rand, corner, CAVE_MIN_Y, CAVE_HEIGHT);
            if (CaveBiomes.at(world.world(), pos) == biome) {
                placer.place(world, rand, pos);
            }
        }
    }

    /** Deepslate replaces the stone and the ores from the bottom of the world to y 8 to 15. */
    private static void placeDeepslate(GenWorld world, Random rand, BlockPos corner) {
        Map<Block, IBlockState> deep = deepslateBlocks();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 1; x < 31; x++) {
            for (int z = 1; z < 31; z++) {
                boolean own = x >= 8 && x < 24 && z >= 8 && z < 24;
                for (int y = 1; y <= 15; y++) {
                    pos.setPos(corner.getX() + x, y, corner.getZ() + z);
                    IBlockState old = world.getBlockState(pos);
                    IBlockState state = deep.get(old.getBlock());
                    if (state == null || old.getBlock() == Blocks.MONSTER_EGG && old.getValue(BlockSilverfish.VARIANT) != BlockSilverfish.EnumType.STONE) {
                        continue;
                    }
                    // Vanilla mixes the two stones over 8 blocks. The ores of this chunk also go into the deepslate of its neighbours.
                    if (own ? y <= 8 || rand.nextInt(8) >= y - 8 : old.getBlock() != Blocks.STONE && touchesDeepslate(world, pos)) {
                        world.setBlock(pos, state);
                    }
                }
            }
        }
    }

    private static boolean touchesDeepslate(GenWorld world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.values()) {
            if (world.getBlockState(pos.offset(side)).getBlock() == ModBlocks.DEEPSLATE) {
                return true;
            }
        }
        return false;
    }

    private static Map<Block, IBlockState> deepslateBlocks() {
        if (deepslate == null) {
            Map<Block, IBlockState> map = new IdentityHashMap<>();
            map.put(Blocks.STONE, ModBlocks.DEEPSLATE.getDefaultState());
            map.put(Blocks.MONSTER_EGG, ModBlocks.INFESTED_DEEPSLATE.getDefaultState());
            map.put(Blocks.COAL_ORE, ModBlocks.DEEPSLATE_COAL_ORE.getDefaultState());
            map.put(Blocks.IRON_ORE, ModBlocks.DEEPSLATE_IRON_ORE.getDefaultState());
            map.put(Blocks.GOLD_ORE, ModBlocks.DEEPSLATE_GOLD_ORE.getDefaultState());
            map.put(Blocks.LAPIS_ORE, ModBlocks.DEEPSLATE_LAPIS_ORE.getDefaultState());
            map.put(Blocks.REDSTONE_ORE, ModBlocks.DEEPSLATE_REDSTONE_ORE.getDefaultState());
            map.put(Blocks.DIAMOND_ORE, ModBlocks.DEEPSLATE_DIAMOND_ORE.getDefaultState());
            map.put(Blocks.EMERALD_ORE, ModBlocks.DEEPSLATE_EMERALD_ORE.getDefaultState());
            map.put(ModBlocks.COPPER_ORE, ModBlocks.DEEPSLATE_COPPER_ORE.getDefaultState());
            deepslate = map;
        }
        return deepslate;
    }
}
