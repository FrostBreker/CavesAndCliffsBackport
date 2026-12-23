package fr.frostbreker.cavesandcliffs.world.feature;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.SharedSeedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.gen.MaxMinNoiseMixer;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.Features;
import net.minecraft.world.gen.treedecorator.BeehiveTreeDecorator;

import java.util.Random;

/** The plants of the 1.18 meadow and grove. */
public final class MountainFeatures {
    private static final BlockState[] MEADOW_PLANTS = {
            Blocks.TALL_GRASS.defaultBlockState(), Blocks.ALLIUM.defaultBlockState(), Blocks.POPPY.defaultBlockState(), Blocks.AZURE_BLUET.defaultBlockState(),
            Blocks.DANDELION.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(), Blocks.OXEYE_DAISY.defaultBlockState(), Blocks.GRASS.defaultBlockState()};
    /** Vanilla uses the fixed seed 2345 for these two noises. */
    private static final MaxMinNoiseMixer SLOW = MaxMinNoiseMixer.create(new SharedSeedRandom(2345L), -10, new DoubleArrayList(new double[]{1.0D}));
    private static final MaxMinNoiseMixer FAST = MaxMinNoiseMixer.create(new SharedSeedRandom(2345L), -3, new DoubleArrayList(new double[]{1.0D}));

    private MountainFeatures() {
    }

    private static int pick(double noise, int count) {
        return MathHelper.clamp((int) ((1.0D + noise) / 2.0D * count), 0, count - 1);
    }

    /** Vanilla {@code DualNoiseProvider}: one to three plants for a region, mixed by a second noise. */
    private static BlockState meadowPlant(BlockPos pos) {
        int variety = 1 + pick(SLOW.getValue(pos.getX(), pos.getY(), pos.getZ()), 3);
        int index = pick(FAST.getValue(pos.getX(), pos.getY(), pos.getZ()), variety);
        double noise = SLOW.getValue(pos.getX() + index * 54545.0D, pos.getY(), pos.getZ() + index * 34234.0D);
        return MEADOW_PLANTS[pick(noise, MEADOW_PLANTS.length)];
    }

    public static void meadowFlowers(ISeedReader world, Random rand, BlockPos origin) {
        BlockPos top = world.getHeightmapPos(Heightmap.Type.MOTION_BLOCKING, origin);
        for (int i = 0; i < 96; i++) {
            BlockPos pos = top.offset(rand.nextInt(7) - rand.nextInt(7), rand.nextInt(3) - rand.nextInt(3), rand.nextInt(7) - rand.nextInt(7));
            BlockState state = meadowPlant(pos);
            if (!world.isEmptyBlock(pos) || !state.canSurvive(world, pos)) {
                continue;
            }
            if (state.is(Blocks.TALL_GRASS)) {
                if (!world.isEmptyBlock(pos.above())) {
                    continue;
                }
                Gen.set(world, pos.above(), state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
            }
            Gen.set(world, pos, state);
        }
    }

    /** A lone oak or birch that always carries a bee nest. */
    public static void meadowTree(ISeedReader world, ChunkGenerator generator, Random rand, BlockPos origin) {
        ConfiguredFeature<?, ?> tree;
        if (rand.nextFloat() < 0.5F) {
            tree = Feature.TREE.configured(Features.FANCY_OAK.config().withDecorators(ImmutableList.of(new BeehiveTreeDecorator(1.0F))));
        } else {
            tree = Feature.TREE.configured(Features.SUPER_BIRCH_BEES_0002.config().withDecorators(ImmutableList.of(new BeehiveTreeDecorator(1.0F))));
        }
        BlockPos top = world.getHeightmapPos(Heightmap.Type.OCEAN_FLOOR, origin);
        if (world.getFluidState(top).isEmpty()) {
            tree.place(world, generator, rand, top);
        }
    }

    /** Spruce trees that stand on the snow. The block under the trunk becomes dirt. */
    public static void groveTree(ISeedReader world, ChunkGenerator generator, Random rand, BlockPos origin) {
        BlockPos top = world.getHeightmapPos(Heightmap.Type.OCEAN_FLOOR, origin);
        BlockPos ground = top.below();
        BlockState old = world.getBlockState(ground);
        if (!old.is(Blocks.SNOW_BLOCK) && !old.is(ModBlocks.POWDER_SNOW.get()) && !old.is(Blocks.GRASS_BLOCK) && !old.is(Blocks.DIRT)) {
            return;
        }
        Gen.set(world, ground, Blocks.DIRT.defaultBlockState());
        ConfiguredFeature<?, ?> tree = rand.nextFloat() < 0.33333334F ? Features.PINE : Features.SPRUCE;
        if (!tree.place(world, generator, rand, top)) {
            Gen.set(world, ground, old);
        }
    }
}
