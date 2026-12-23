package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/** Vanilla 1.17 copper: a block turns to the next stage faster when its copper neighbours are older. */
public interface WeatheringCopper {
    int SCAN_DISTANCE = 4;

    /** 0 is new copper and 3 is oxidized copper. */
    int getWeatherStage();

    boolean isWaxed();

    default boolean weathers() {
        return !this.isWaxed() && this.getWeatherStage() < 3;
    }

    /** Vanilla {@code ChangeOverTimeBlock.onRandomTick}. */
    static void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (rand.nextFloat() >= 0.05688889F) {
            return;
        }
        int stage = ((WeatheringCopper) state.getBlock()).getWeatherStage();
        int same = 0;
        int older = 0;
        for (BlockPos near : BlockPos.withinManhattan(pos, SCAN_DISTANCE, SCAN_DISTANCE, SCAN_DISTANCE)) {
            if (near.distManhattan(pos) > SCAN_DISTANCE) {
                break;
            }
            if (near.equals(pos)) {
                continue;
            }
            Block block = world.getBlockState(near).getBlock();
            if (block instanceof WeatheringCopper && !((WeatheringCopper) block).isWaxed()) {
                int other = ((WeatheringCopper) block).getWeatherStage();
                if (other < stage) {
                    return;
                }
                if (other > stage) {
                    older++;
                } else {
                    same++;
                }
            }
        }
        float share = (float) (older + 1) / (float) (older + same + 1);
        float chance = share * share * (stage == 0 ? 0.75F : 1.0F);
        if (rand.nextFloat() < chance) {
            BlockState next = next(state);
            if (next != null) {
                world.setBlockAndUpdate(pos, next);
            }
        }
    }

    @Nullable
    static BlockState next(BlockState state) {
        return Family.convert(state, 1, false);
    }

    /** The state after one scrape with an axe, or null when there is nothing to scrape. */
    @Nullable
    static BlockState previous(BlockState state) {
        return Family.convert(state, -1, false);
    }

    @Nullable
    static BlockState waxed(BlockState state) {
        return state.getBlock() instanceof WeatheringCopper && !((WeatheringCopper) state.getBlock()).isWaxed() ? Family.convert(state, 0, true) : null;
    }

    @Nullable
    static BlockState unwaxed(BlockState state) {
        Family family = Family.of(state.getBlock());
        if (family == null || !((WeatheringCopper) state.getBlock()).isWaxed()) {
            return null;
        }
        return Family.copy(state, family.plain[((WeatheringCopper) state.getBlock()).getWeatherStage()].get());
    }

    /** Cleans the copper that a lightning bolt hits, then random copper around it (vanilla 1.17). */
    static void cleanByLightning(World world, BlockPos hit) {
        BlockState state = world.getBlockState(hit);
        BlockPos copper = hit;
        if (state.getBlock() instanceof LightningRodBlock) {
            copper = hit.relative(state.getValue(LightningRodBlock.FACING).getOpposite());
            state = world.getBlockState(copper);
        }
        if (!(state.getBlock() instanceof WeatheringCopper) || ((WeatheringCopper) state.getBlock()).isWaxed()) {
            return;
        }
        for (BlockState previous = previous(state); previous != null; previous = previous(previous)) {
            state = previous;
        }
        world.setBlockAndUpdate(copper, state);
        int walks = (world.random.nextInt(3) + 3) * 2;
        int length = 0;
        for (int i = 0; i < walks; i++) {
            if (i % 2 == 0) {
                length = world.random.nextInt(8) + 1;
            }
            BlockPos cursor = copper;
            for (int step = 0; step < length && cursor != null; step++) {
                cursor = cleanNear(world, cursor);
            }
        }
    }

    @Nullable
    static BlockPos cleanNear(World world, BlockPos center) {
        for (int i = 0; i < 10; i++) {
            BlockPos pos = center.offset(world.random.nextInt(3) - 1, world.random.nextInt(3) - 1, world.random.nextInt(3) - 1);
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof WeatheringCopper && !((WeatheringCopper) state.getBlock()).isWaxed()) {
                BlockState previous = previous(state);
                if (previous != null) {
                    world.setBlockAndUpdate(pos, previous);
                }
                fr.frostbreker.cavesandcliffs.util.BlockParticles.onFaces(world, pos, fr.frostbreker.cavesandcliffs.init.ModParticles.ELECTRIC_SPARK.get(), 3, 5);
                return pos;
            }
        }
        return null;
    }

    /** The four stages of one shape, plain and waxed. */
    final class Family {
        private static final Map<Block, Family> BY_BLOCK = new HashMap<>();
        private final Supplier<Block>[] plain;
        private final Supplier<Block>[] waxed;

        @SafeVarargs
        private Family(Supplier<Block>... blocks) {
            this.plain = java.util.Arrays.copyOfRange(blocks, 0, 4);
            this.waxed = java.util.Arrays.copyOfRange(blocks, 4, 8);
            for (Supplier<Block> block : blocks) {
                BY_BLOCK.put(block.get(), this);
            }
        }

        @Nullable
        private static Family of(Block block) {
            if (!(block instanceof WeatheringCopper)) {
                return null;
            }
            if (BY_BLOCK.isEmpty()) {
                new Family(ModBlocks.COPPER_BLOCK, ModBlocks.EXPOSED_COPPER, ModBlocks.WEATHERED_COPPER, ModBlocks.OXIDIZED_COPPER,
                        ModBlocks.WAXED_COPPER_BLOCK, ModBlocks.WAXED_EXPOSED_COPPER, ModBlocks.WAXED_WEATHERED_COPPER, ModBlocks.WAXED_OXIDIZED_COPPER);
                new Family(ModBlocks.CUT_COPPER, ModBlocks.EXPOSED_CUT_COPPER, ModBlocks.WEATHERED_CUT_COPPER, ModBlocks.OXIDIZED_CUT_COPPER,
                        ModBlocks.WAXED_CUT_COPPER, ModBlocks.WAXED_EXPOSED_CUT_COPPER, ModBlocks.WAXED_WEATHERED_CUT_COPPER, ModBlocks.WAXED_OXIDIZED_CUT_COPPER);
                new Family(ModBlocks.CUT_COPPER_STAIRS, ModBlocks.EXPOSED_CUT_COPPER_STAIRS, ModBlocks.WEATHERED_CUT_COPPER_STAIRS, ModBlocks.OXIDIZED_CUT_COPPER_STAIRS,
                        ModBlocks.WAXED_CUT_COPPER_STAIRS, ModBlocks.WAXED_EXPOSED_CUT_COPPER_STAIRS, ModBlocks.WAXED_WEATHERED_CUT_COPPER_STAIRS, ModBlocks.WAXED_OXIDIZED_CUT_COPPER_STAIRS);
                new Family(ModBlocks.CUT_COPPER_SLAB, ModBlocks.EXPOSED_CUT_COPPER_SLAB, ModBlocks.WEATHERED_CUT_COPPER_SLAB, ModBlocks.OXIDIZED_CUT_COPPER_SLAB,
                        ModBlocks.WAXED_CUT_COPPER_SLAB, ModBlocks.WAXED_EXPOSED_CUT_COPPER_SLAB, ModBlocks.WAXED_WEATHERED_CUT_COPPER_SLAB, ModBlocks.WAXED_OXIDIZED_CUT_COPPER_SLAB);
            }
            return BY_BLOCK.get(block);
        }

        @Nullable
        private static BlockState convert(BlockState state, int step, boolean waxed) {
            Family family = of(state.getBlock());
            if (family == null || ((WeatheringCopper) state.getBlock()).isWaxed()) {
                return null;
            }
            int stage = ((WeatheringCopper) state.getBlock()).getWeatherStage() + step;
            return stage < 0 || stage > 3 ? null : copy(state, (waxed ? family.waxed : family.plain)[stage].get());
        }

        /** Keeps the facing, half, slab type and water of the old state. */
        private static BlockState copy(BlockState from, Block to) {
            BlockState result = to.defaultBlockState();
            for (Property<?> property : from.getProperties()) {
                result = copyProperty(from, result, property);
            }
            return result;
        }

        private static <T extends Comparable<T>> BlockState copyProperty(BlockState from, BlockState to, Property<T> property) {
            return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
        }
    }
}
