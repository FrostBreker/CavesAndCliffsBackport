package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.BigDripleafBlock;
import fr.frostbreker.cavesandcliffs.block.BigDripleafStemBlock;
import fr.frostbreker.cavesandcliffs.block.CaveVinesBlock;
import fr.frostbreker.cavesandcliffs.block.CaveVinesPlantBlock;
import fr.frostbreker.cavesandcliffs.block.SmallDripleafBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.fluid.Fluids;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.Random;

/** The features of the vanilla 1.18 lush caves. */
public final class LushCaves {
    private LushCaves() {
    }

    public static void mossFloor(ISeedReader world, Random rand, BlockPos pos) {
        BlockPos floor = Gen.scan(world, pos, Direction.DOWN, BlockState::isAir);
        if (floor != null) {
            VegetationPatch.MOSS.place(world, rand, floor);
        }
    }

    public static void mossCeiling(ISeedReader world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, Direction.UP, BlockState::isAir);
        if (ceiling != null) {
            VegetationPatch.MOSS_CEILING.place(world, rand, ceiling);
        }
    }

    public static void clay(ISeedReader world, Random rand, BlockPos pos) {
        BlockPos floor = Gen.scan(world, pos, Direction.DOWN, BlockState::isAir);
        if (floor != null) {
            (rand.nextBoolean() ? VegetationPatch.CLAY : VegetationPatch.CLAY_POOL).place(world, rand, floor);
        }
    }

    public static void caveVines(ISeedReader world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, Direction.UP, BlockState::isAir);
        if (ceiling != null && world.getBlockState(ceiling.above()).isFaceSturdy(world, ceiling.above(), Direction.DOWN)) {
            int roll = rand.nextInt(15);
            placeVineColumn(world, rand, ceiling, roll < 2 ? rand.nextInt(20) : roll < 5 ? rand.nextInt(3) : rand.nextInt(7));
        }
    }

    public static void sporeBlossom(ISeedReader world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, Direction.UP, BlockState::isAir);
        BlockState blossom = ModBlocks.SPORE_BLOSSOM.get().defaultBlockState();
        if (ceiling != null && blossom.canSurvive(world, ceiling)) {
            Gen.set(world, ceiling, blossom);
        }
    }

    /** Vanilla {@code VinesFeature}. */
    public static void vines(ISeedReader world, Random rand, BlockPos pos) {
        if (!world.isEmptyBlock(pos)) {
            return;
        }
        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN && VineBlock.isAcceptableNeighbour(world, pos.relative(direction), direction)) {
                Gen.set(world, pos, Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(direction), true));
                return;
            }
        }
    }

    // --- plants of the patches -----------------------------------------------------------------

    static boolean placeMossPlant(ISeedReader world, Random rand, BlockPos pos) {
        int roll = rand.nextInt(96);
        BlockState state;
        if (roll < 4) {
            state = ModBlocks.FLOWERING_AZALEA.get().defaultBlockState();
        } else if (roll < 11) {
            state = ModBlocks.AZALEA.get().defaultBlockState();
        } else if (roll < 36) {
            state = ModBlocks.MOSS_CARPET.get().defaultBlockState();
        } else if (roll < 86) {
            state = Blocks.GRASS.defaultBlockState();
        } else {
            state = Blocks.TALL_GRASS.defaultBlockState();
        }
        if (!world.isEmptyBlock(pos) || !state.canSurvive(world, pos)) {
            return false;
        }
        if (state.is(Blocks.TALL_GRASS)) {
            if (!world.isEmptyBlock(pos.above())) {
                return false;
            }
            Gen.set(world, pos.above(), state.setValue(net.minecraft.block.DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
        }
        Gen.set(world, pos, state);
        return true;
    }

    static boolean placeVineInMoss(ISeedReader world, Random rand, BlockPos pos) {
        placeVineColumn(world, rand, pos, rand.nextInt(6) < 5 ? rand.nextInt(4) : 1 + rand.nextInt(7));
        return true;
    }

    /** One small dripleaf out of five, else a big dripleaf with a stem of 0 to 4 blocks. */
    static boolean placeDripleaf(ISeedReader world, Random rand, BlockPos pos) {
        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(rand);
        if (rand.nextInt(5) == 0) {
            BlockState small = ModBlocks.SMALL_DRIPLEAF.get().defaultBlockState().setValue(SmallDripleafBlock.FACING, facing);
            if (!world.isEmptyBlock(pos.above()) || !small.canSurvive(world, pos)) {
                return false;
            }
            Gen.set(world, pos, small.setValue(SmallDripleafBlock.HALF, DoubleBlockHalf.LOWER).setValue(SmallDripleafBlock.WATERLOGGED, isWater(world, pos)));
            Gen.set(world, pos.above(), small.setValue(SmallDripleafBlock.HALF, DoubleBlockHalf.UPPER).setValue(SmallDripleafBlock.WATERLOGGED, false));
            return true;
        }
        int stem = rand.nextInt(3) < 2 ? rand.nextInt(5) : 0;
        int free = 0;
        while (free <= stem && Gen.isAirOrWater(world, pos.above(free))) {
            free++;
        }
        for (int i = 0; i < free; i++) {
            BlockPos at = pos.above(i);
            BlockState state = i == free - 1
                    ? ModBlocks.BIG_DRIPLEAF.get().defaultBlockState().setValue(BigDripleafBlock.FACING, facing).setValue(BigDripleafBlock.WATERLOGGED, isWater(world, at))
                    : ModBlocks.BIG_DRIPLEAF_STEM.get().defaultBlockState().setValue(BigDripleafStemBlock.FACING, facing).setValue(BigDripleafStemBlock.WATERLOGGED, isWater(world, at));
            Gen.set(world, at, state);
        }
        return free > 0;
    }

    private static boolean isWater(ISeedReader world, BlockPos pos) {
        return world.getFluidState(pos).getType() == Fluids.WATER;
    }

    private static void placeVineColumn(ISeedReader world, Random rand, BlockPos top, int body) {
        int free = 0;
        while (free <= body && world.isEmptyBlock(top.below(free))) {
            free++;
        }
        for (int i = 0; i < free; i++) {
            boolean berries = rand.nextInt(5) == 0;
            BlockState state = i == free - 1
                    ? ModBlocks.CAVE_VINES.get().defaultBlockState().setValue(CaveVinesBlock.AGE, 23 + rand.nextInt(3)).setValue(CaveVinesBlock.BERRIES, berries)
                    : ModBlocks.CAVE_VINES_PLANT.get().defaultBlockState().setValue(CaveVinesPlantBlock.BERRIES, berries);
            Gen.set(world, top.below(i), state);
        }
    }

    // --- rooted azalea tree --------------------------------------------------------------------

    /** An azalea tree on the surface over a lush cave, with rooted dirt down to the cave ceiling. */
    public static boolean rootedAzaleaTree(ISeedReader world, Random rand, BlockPos from) {
        BlockPos ceiling = Gen.scan(world, from, Direction.UP, BlockState::isAir);
        if (ceiling == null) {
            return false;
        }
        BlockPos.Mutable cursor = ceiling.mutable();
        for (int i = 0; i < 100 && cursor.getY() < 250; i++) {
            cursor.move(Direction.UP);
            BlockState state = world.getBlockState(cursor);
            boolean free = state.isAir() || state.is(Blocks.WATER) || state.is(BlockTags.LEAVES) || state.is(Blocks.GRASS) || state.is(Blocks.FERN) || state.is(Blocks.TALL_GRASS)
                    || state.is(Blocks.LARGE_FERN) || state.is(Blocks.VINE) || state.is(Blocks.DEAD_BUSH) || state.is(ModBlocks.GLOW_LICHEN.get()) || state.is(ModBlocks.HANGING_ROOTS.get());
            if (!free || !world.getBlockState(cursor.below()).is(Gen.AZALEA_GROWS_ON) || !hasSpace(world, cursor)) {
                continue;
            }
            BlockPos ground = cursor.below();
            if (world.getFluidState(ground).is(FluidTags.LAVA) || !world.getBlockState(ground).getMaterial().isSolid()) {
                return false;
            }
            if (AzaleaTree.place(world, rand, cursor.immutable())) {
                placeRoots(world, rand, ceiling, ceiling.getY() + i);
                return true;
            }
        }
        return false;
    }

    private static boolean hasSpace(ISeedReader world, BlockPos pos) {
        for (int i = 1; i <= 3; i++) {
            BlockState state = world.getBlockState(pos.above(i));
            if (!state.isAir() && !(i + 1 <= 2 && state.getFluidState().is(FluidTags.WATER))) {
                return false;
            }
        }
        return true;
    }

    private static void placeRoots(ISeedReader world, Random rand, BlockPos ceiling, int top) {
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int y = ceiling.getY(); y < top; y++) {
            for (int i = 0; i < 20; i++) {
                cursor.set(ceiling.getX() + rand.nextInt(3) - rand.nextInt(3), y, ceiling.getZ() + rand.nextInt(3) - rand.nextInt(3));
                if (world.getBlockState(cursor).is(Gen.AZALEA_ROOT_REPLACEABLE)) {
                    Gen.set(world, cursor, ModBlocks.ROOTED_DIRT.get().defaultBlockState());
                }
            }
        }
        BlockState roots = ModBlocks.HANGING_ROOTS.get().defaultBlockState();
        for (int i = 0; i < 20; i++) {
            cursor.set(ceiling.getX() + rand.nextInt(3) - rand.nextInt(3), ceiling.getY() + rand.nextInt(2) - rand.nextInt(2), ceiling.getZ() + rand.nextInt(3) - rand.nextInt(3));
            if (world.isEmptyBlock(cursor) && roots.canSurvive(world, cursor)) {
                Gen.set(world, cursor, roots);
            }
        }
    }
}
