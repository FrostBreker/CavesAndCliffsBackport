package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.CaveVines;
import fr.frostbreker.cavesandcliffs.block.Dripleaf;
import fr.frostbreker.cavesandcliffs.block.LushPlants;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Vanilla 1.17 features of the lush caves. */
public final class LushCaves {
    private LushCaves() {
    }

    public static void mossFloor(GenWorld world, Random rand, BlockPos pos) {
        BlockPos floor = Gen.scan(world, pos, EnumFacing.DOWN, GenWorld::isAir);
        if (floor != null) {
            VegetationPatch.MOSS.place(world, rand, floor);
        }
    }

    public static void mossCeiling(GenWorld world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, EnumFacing.UP, GenWorld::isAir);
        if (ceiling != null) {
            VegetationPatch.MOSS_CEILING.place(world, rand, ceiling);
        }
    }

    public static void clay(GenWorld world, Random rand, BlockPos pos) {
        BlockPos floor = Gen.scan(world, pos, EnumFacing.DOWN, GenWorld::isAir);
        if (floor != null) {
            (rand.nextBoolean() ? VegetationPatch.CLAY : VegetationPatch.CLAY_POOL).place(world, rand, floor);
        }
    }

    public static void caveVines(GenWorld world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, EnumFacing.UP, GenWorld::isAir);
        if (ceiling != null && world.isSturdy(ceiling.up(), EnumFacing.DOWN)) {
            int roll = rand.nextInt(15);
            placeVineColumn(world, rand, ceiling, roll < 2 ? rand.nextInt(20) : roll < 5 ? rand.nextInt(3) : rand.nextInt(7));
        }
    }

    public static void sporeBlossom(GenWorld world, Random rand, BlockPos pos) {
        BlockPos ceiling = Gen.scan(world, pos, EnumFacing.UP, GenWorld::isAir);
        if (ceiling != null && world.isSturdy(ceiling.up(), EnumFacing.DOWN)) {
            world.setBlock(ceiling, ModBlocks.SPORE_BLOSSOM.getDefaultState());
        }
    }

    /** Vanilla {@code VinesFeature}. A 1.12 vine needs a wall. */
    public static void vines(GenWorld world, Random rand, BlockPos pos) {
        if (!world.isAir(pos) || !world.canWrite(pos)) {
            return;
        }
        for (EnumFacing direction : EnumFacing.HORIZONTALS) {
            BlockPos wall = pos.offset(direction);
            if (world.getBlockState(wall).getBlockFaceShape(world.world(), wall, direction.getOpposite()) == BlockFaceShape.SOLID) {
                world.setBlock(pos, Blocks.VINE.getDefaultState().withProperty(BlockVine.getPropertyFor(direction), true));
                return;
            }
        }
    }

    // --- plants of the patches -----------------------------------------------------------------

    static boolean placeMossPlant(GenWorld world, Random rand, BlockPos pos) {
        if (!world.isAir(pos)) {
            return false;
        }
        IBlockState below = world.getBlockState(pos.down());
        int roll = rand.nextInt(96);
        if (roll < 36) {
            Block block = roll < 4 ? ModBlocks.FLOWERING_AZALEA : roll < 11 ? ModBlocks.AZALEA : ModBlocks.MOSS_CARPET;
            if (block == ModBlocks.MOSS_CARPET ? GenWorld.isAir(below) : !LushPlants.Azalea.canGrowOn(below)) {
                return false;
            }
            world.setBlock(pos, block.getDefaultState());
            return true;
        }
        if (!Gen.isDirt(below)) {
            return false;
        }
        if (roll < 86) {
            world.setBlock(pos, Blocks.TALLGRASS.getDefaultState().withProperty(BlockTallGrass.TYPE, BlockTallGrass.EnumType.GRASS));
        } else if (world.isAir(pos.up())) {
            IBlockState tall = Blocks.DOUBLE_PLANT.getDefaultState().withProperty(BlockDoublePlant.VARIANT, BlockDoublePlant.EnumPlantType.GRASS);
            world.setBlock(pos, tall.withProperty(BlockDoublePlant.HALF, BlockDoublePlant.EnumBlockHalf.LOWER), 2);
            world.setBlock(pos.up(), Blocks.DOUBLE_PLANT.getDefaultState().withProperty(BlockDoublePlant.HALF, BlockDoublePlant.EnumBlockHalf.UPPER), 2);
        } else {
            return false;
        }
        return true;
    }

    static boolean placeVineInMoss(GenWorld world, Random rand, BlockPos pos) {
        placeVineColumn(world, rand, pos, rand.nextInt(6) < 5 ? rand.nextInt(4) : 1 + rand.nextInt(7));
        return true;
    }

    /** One small dripleaf out of five, else a big dripleaf with a stem of 0 to 4 blocks. */
    static boolean placeDripleaf(GenWorld world, Random rand, BlockPos pos) {
        EnumFacing facing = EnumFacing.Plane.HORIZONTAL.random(rand);
        Block below = world.getBlockState(pos.down()).getBlock();
        if (rand.nextInt(5) == 0) {
            if (!world.isAir(pos.up()) || !Dripleaf.canHoldSmall(below)) {
                return false;
            }
            IBlockState small = ModBlocks.SMALL_DRIPLEAF.getDefaultState().withProperty(Dripleaf.FACING, facing);
            world.setBlock(pos, small);
            world.setBlock(pos.up(), small.withProperty(Dripleaf.Small.UPPER, true));
            return true;
        }
        if (!Dripleaf.canHoldBig(below)) {
            return false;
        }
        int stem = rand.nextInt(3) < 2 ? rand.nextInt(5) : 0;
        int free = 0;
        while (free <= stem && Gen.isAirOrWater(world, pos.up(free))) {
            free++;
        }
        for (int i = 0; i < free; i++) {
            Block part = i == free - 1 ? ModBlocks.BIG_DRIPLEAF : ModBlocks.BIG_DRIPLEAF_STEM;
            world.setBlock(pos.up(i), part.getDefaultState().withProperty(Dripleaf.FACING, facing));
        }
        return free > 0;
    }

    private static void placeVineColumn(GenWorld world, Random rand, BlockPos top, int body) {
        int free = 0;
        while (free <= body && world.isAir(top.down(free))) {
            free++;
        }
        for (int i = 0; i < free; i++) {
            boolean berries = rand.nextInt(5) == 0;
            IBlockState state = i == free - 1
                    ? ModBlocks.CAVE_VINES.getDefaultState().withProperty(CaveVines.Head.AGE, rand.nextInt(3) == 0 ? 7 : 6)
                    : ModBlocks.CAVE_VINES_PLANT.getDefaultState();
            world.setBlock(top.down(i), state.withProperty(CaveVines.BERRIES, berries));
        }
    }

    // --- rooted azalea tree --------------------------------------------------------------------

    /** An azalea tree on the surface over a lush cave, with rooted dirt down to the cave ceiling. */
    public static boolean rootedAzaleaTree(GenWorld world, Random rand, BlockPos from) {
        BlockPos ceiling = Gen.scan(world, from, EnumFacing.UP, GenWorld::isAir);
        if (ceiling == null) {
            return false;
        }
        BlockPos cursor = ceiling;
        for (int i = 0; i < 100 && cursor.getY() < 250; i++) {
            cursor = cursor.up();
            IBlockState ground = world.getBlockState(cursor.down());
            if (!isFree(world.getBlockState(cursor)) || !Gen.azaleaGrowsOn(ground) || !hasSpace(world, cursor)) {
                continue;
            }
            if (!ground.getMaterial().isSolid()) {
                return false;
            }
            if (AzaleaTree.place(world, rand, cursor)) {
                placeRoots(world, rand, ceiling, ceiling.getY() + i);
                return true;
            }
        }
        return false;
    }

    private static boolean isFree(IBlockState state) {
        Block block = state.getBlock();
        return Gen.isAirOrWater(state) || state.getMaterial() == Material.LEAVES || block == Blocks.TALLGRASS || block == Blocks.DOUBLE_PLANT || block == Blocks.VINE || block == Blocks.DEADBUSH
                || block == ModBlocks.GLOW_LICHEN || block == ModBlocks.HANGING_ROOTS;
    }

    private static boolean hasSpace(GenWorld world, BlockPos pos) {
        for (int i = 1; i <= 3; i++) {
            IBlockState state = world.getBlockState(pos.up(i));
            if (!GenWorld.isAir(state) && !(i == 1 && Gen.isWater(state))) {
                return false;
            }
        }
        return true;
    }

    private static void placeRoots(GenWorld world, Random rand, BlockPos ceiling, int top) {
        for (int y = ceiling.getY(); y < top; y++) {
            for (int i = 0; i < 20; i++) {
                BlockPos pos = new BlockPos(ceiling.getX() + rand.nextInt(3) - rand.nextInt(3), y, ceiling.getZ() + rand.nextInt(3) - rand.nextInt(3));
                if (Gen.isAzaleaRootReplaceable(world.getBlockState(pos))) {
                    world.setBlock(pos, ModBlocks.ROOTED_DIRT.getDefaultState());
                }
            }
        }
        for (int i = 0; i < 20; i++) {
            BlockPos pos = ceiling.add(rand.nextInt(3) - rand.nextInt(3), rand.nextInt(2) - rand.nextInt(2), rand.nextInt(3) - rand.nextInt(3));
            if (world.isAir(pos) && world.isSturdy(pos.up(), EnumFacing.DOWN)) {
                world.setBlock(pos, ModBlocks.HANGING_ROOTS.getDefaultState());
            }
        }
    }
}
