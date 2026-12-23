package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ITag;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.WorldGenRegion;

import javax.annotation.Nullable;
import java.util.Random;
import java.util.function.Predicate;

/** Small tools shared by the cave features. */
final class Gen {
    static final ITag.INamedTag<Block> MOSS_REPLACEABLE = tag("moss_replaceable");
    static final ITag.INamedTag<Block> LUSH_GROUND_REPLACEABLE = tag("lush_ground_replaceable");
    static final ITag.INamedTag<Block> AZALEA_ROOT_REPLACEABLE = tag("azalea_root_replaceable");
    static final ITag.INamedTag<Block> AZALEA_GROWS_ON = tag("azalea_grows_on");
    static final ITag.INamedTag<Block> DRIPSTONE_REPLACEABLE = tag("dripstone_replaceable_blocks");
    static final ITag.INamedTag<Block> GEODE_INVALID = tag("geode_invalid_blocks");
    static final ITag.INamedTag<Block> FEATURES_CANNOT_REPLACE = tag("features_cannot_replace");

    private Gen() {
    }

    private static ITag.INamedTag<Block> tag(String name) {
        return BlockTags.createOptional(new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
    }

    /** Sets a block, but never farther than the chunks next to the one that generates. */
    static void set(ISeedReader world, BlockPos pos, BlockState state) {
        if (canWrite(world, pos)) {
            world.setBlock(pos, state, 2);
        }
    }

    static boolean canWrite(ISeedReader world, BlockPos pos) {
        if (pos.getY() < 1 || pos.getY() > 255) {
            return false;
        }
        if (world instanceof WorldGenRegion) {
            WorldGenRegion region = (WorldGenRegion) world;
            return Math.abs((pos.getX() >> 4) - region.getCenterX()) <= 1 && Math.abs((pos.getZ() >> 4) - region.getCenterZ()) <= 1;
        }
        return true;
    }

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

    static boolean isAirOrWater(BlockState state) {
        return state.isAir() || state.is(Blocks.WATER);
    }

    static boolean isAirOrWater(ISeedReader world, BlockPos pos) {
        return isAirOrWater(world.getBlockState(pos));
    }

    static boolean isDripstoneBase(BlockState state) {
        return state.is(ModBlocks.DRIPSTONE_BLOCK.get()) || state.is(DRIPSTONE_REPLACEABLE);
    }

    /**
     * Vanilla {@code EnvironmentScanPlacement}: moves through allowed blocks until a solid block, at most 12 steps.
     *
     * @return the last allowed position before the solid block, or null
     */
    @Nullable
    static BlockPos scan(ISeedReader world, BlockPos from, Direction direction, Predicate<BlockState> allowed) {
        if (!allowed.test(world.getBlockState(from))) {
            return null;
        }
        BlockPos.Mutable pos = from.mutable();
        for (int i = 0; i < 12; i++) {
            pos.move(direction);
            if (pos.getY() < 1 || pos.getY() > 254) {
                return null;
            }
            BlockState state = world.getBlockState(pos);
            if (state.getMaterial().isSolid()) {
                return pos.relative(direction.getOpposite()).immutable();
            }
            if (!allowed.test(state)) {
                return null;
            }
        }
        return null;
    }
}
