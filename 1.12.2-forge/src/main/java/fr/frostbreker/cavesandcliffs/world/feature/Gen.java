package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.function.Predicate;

/** What the cave features share: the vanilla block tags and the random numbers. */
final class Gen {
    private Gen() {
    }

    // --- vanilla block tags ----------------------------------------------------------------------

    /** {@code base_stone_overworld}. The 1.12 stone holds the granite, the diorite and the andesite. */
    static boolean isBaseStone(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.STONE || block == ModBlocks.DEEPSLATE || block == ModBlocks.TUFF;
    }

    static boolean isDirt(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.DIRT || block == Blocks.GRASS || block == Blocks.MYCELIUM || block == ModBlocks.ROOTED_DIRT || block == ModBlocks.MOSS_BLOCK;
    }

    static boolean isMossReplaceable(IBlockState state) {
        return isBaseStone(state) || isDirt(state) || state.getBlock() == ModBlocks.CAVE_VINES || state.getBlock() == ModBlocks.CAVE_VINES_PLANT;
    }

    static boolean isLushGroundReplaceable(IBlockState state) {
        Block block = state.getBlock();
        return isMossReplaceable(state) || block == Blocks.CLAY || block == Blocks.GRAVEL || block == Blocks.SAND;
    }

    static boolean azaleaGrowsOn(IBlockState state) {
        Block block = state.getBlock();
        return isDirt(state) || block == Blocks.SAND || block == Blocks.HARDENED_CLAY || block == Blocks.STAINED_HARDENED_CLAY || block == Blocks.SNOW || block == ModBlocks.POWDER_SNOW;
    }

    static boolean isAzaleaRootReplaceable(IBlockState state) {
        Block block = state.getBlock();
        return isBaseStone(state) || azaleaGrowsOn(state) || block == Blocks.CLAY || block == Blocks.GRAVEL;
    }

    static boolean isGeodeInvalid(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.BEDROCK || state.getMaterial().isLiquid() || block == Blocks.ICE || block == Blocks.PACKED_ICE;
    }

    static boolean canReplace(IBlockState state) {
        Block block = state.getBlock();
        return block != Blocks.BEDROCK && block != Blocks.MOB_SPAWNER && block != Blocks.CHEST && block != Blocks.END_PORTAL_FRAME;
    }

    static boolean isWater(IBlockState state) {
        return state.getBlock() == Blocks.WATER || state.getBlock() == Blocks.FLOWING_WATER;
    }

    static boolean isLava(IBlockState state) {
        return state.getBlock() == Blocks.LAVA || state.getBlock() == Blocks.FLOWING_LAVA;
    }

    static boolean isAirOrWater(IBlockState state) {
        return GenWorld.isAir(state) || isWater(state);
    }

    static boolean isAirOrWater(GenWorld world, BlockPos pos) {
        return isAirOrWater(world.getBlockState(pos));
    }

    static boolean isDripstoneBase(IBlockState state) {
        return state.getBlock() == ModBlocks.DRIPSTONE_BLOCK || isBaseStone(state);
    }

    // --- random numbers --------------------------------------------------------------------------

    static int between(Random rand, int min, int max) {
        return min + rand.nextInt(max - min + 1);
    }

    static float between(Random rand, float min, float max) {
        return min + rand.nextFloat() * (max - min);
    }

    /** Vanilla {@code ClampedNormalFloat}. */
    static float clampedNormal(Random rand, float mean, float deviation, float min, float max) {
        return MathHelper.clamp(mean + (float) rand.nextGaussian() * deviation, min, max);
    }

    /**
     * Vanilla {@code EnvironmentScanPlacement}: moves through allowed blocks until a solid block, at most 12 steps.
     *
     * @return the last allowed position before the solid block, or null
     */
    @Nullable
    static BlockPos scan(GenWorld world, BlockPos from, EnumFacing direction, Predicate<IBlockState> allowed) {
        if (!allowed.test(world.getBlockState(from))) {
            return null;
        }
        BlockPos pos = from;
        for (int i = 0; i < 12; i++) {
            BlockPos last = pos;
            pos = pos.offset(direction);
            if (pos.getY() < 1 || pos.getY() > 254) {
                return null;
            }
            IBlockState state = world.getBlockState(pos);
            if (state.getMaterial().isSolid()) {
                return last;
            }
            if (!allowed.test(state)) {
                return null;
            }
        }
        return null;
    }
}
