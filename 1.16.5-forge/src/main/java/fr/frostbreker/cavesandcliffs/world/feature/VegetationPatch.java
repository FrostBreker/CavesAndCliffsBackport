package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tags.ITag;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

/** Vanilla 1.17 {@code VegetationPatchFeature}: replaces an oval of a cave floor or ceiling and puts plants on it. */
public final class VegetationPatch {
    /** Places one plant at a position. */
    interface Plant {
        boolean place(ISeedReader world, Random rand, BlockPos pos);
    }

    static final VegetationPatch MOSS = new VegetationPatch(Gen.MOSS_REPLACEABLE, ModBlocks.MOSS_BLOCK, LushCaves::placeMossPlant, Direction.DOWN, 1, 1, 0.0F, 5, 0.8F, 4, 7, 0.3F, false);
    public static final VegetationPatch MOSS_BONEMEAL = new VegetationPatch(Gen.MOSS_REPLACEABLE, ModBlocks.MOSS_BLOCK, LushCaves::placeMossPlant, Direction.DOWN, 1, 1, 0.0F, 5, 0.6F, 1, 2, 0.75F, false);
    static final VegetationPatch MOSS_CEILING = new VegetationPatch(Gen.MOSS_REPLACEABLE, ModBlocks.MOSS_BLOCK, LushCaves::placeVineInMoss, Direction.UP, 1, 2, 0.0F, 5, 0.08F, 4, 7, 0.3F, false);
    static final VegetationPatch CLAY = new VegetationPatch(Gen.LUSH_GROUND_REPLACEABLE, () -> Blocks.CLAY, LushCaves::placeDripleaf, Direction.DOWN, 3, 3, 0.8F, 2, 0.05F, 4, 7, 0.7F, false);
    static final VegetationPatch CLAY_POOL = new VegetationPatch(Gen.LUSH_GROUND_REPLACEABLE, () -> Blocks.CLAY, LushCaves::placeDripleaf, Direction.DOWN, 3, 3, 0.8F, 5, 0.1F, 4, 7, 0.7F, true);

    private final ITag<Block> replaceable;
    private final Supplier<? extends Block> ground;
    private final Plant plant;
    private final Direction surface;
    private final int minDepth;
    private final int maxDepth;
    private final float extraDepthChance;
    private final int verticalRange;
    private final float plantChance;
    private final int minRadius;
    private final int maxRadius;
    private final float edgeChance;
    private final boolean pool;

    private VegetationPatch(ITag<Block> replaceable, Supplier<? extends Block> ground, Plant plant, Direction surface, int minDepth, int maxDepth, float extraDepthChance,
                            int verticalRange, float plantChance, int minRadius, int maxRadius, float edgeChance, boolean pool) {
        this.replaceable = replaceable;
        this.ground = ground;
        this.plant = plant;
        this.surface = surface;
        this.minDepth = minDepth;
        this.maxDepth = maxDepth;
        this.extraDepthChance = extraDepthChance;
        this.verticalRange = verticalRange;
        this.plantChance = plantChance;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.edgeChance = edgeChance;
        this.pool = pool;
    }

    public boolean place(ISeedReader world, Random rand, BlockPos origin) {
        int radiusX = Gen.between(rand, this.minRadius, this.maxRadius) + 1;
        int radiusZ = Gen.between(rand, this.minRadius, this.maxRadius) + 1;
        Set<BlockPos> placed = this.placeGround(world, rand, origin, radiusX, radiusZ);
        if (this.pool) {
            placed = this.fillWithWater(world, placed);
        }
        for (BlockPos pos : placed) {
            if (rand.nextFloat() < this.plantChance) {
                if (!this.pool) {
                    this.plant.place(world, rand, pos.relative(this.surface.getOpposite()));
                } else if (this.plant.place(world, rand, pos)) {
                    BlockState state = world.getBlockState(pos);
                    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && !state.getValue(BlockStateProperties.WATERLOGGED)) {
                        Gen.set(world, pos, state.setValue(BlockStateProperties.WATERLOGGED, true));
                    }
                }
            }
        }
        return !placed.isEmpty();
    }

    private Set<BlockPos> placeGround(ISeedReader world, Random rand, BlockPos origin, int radiusX, int radiusZ) {
        Set<BlockPos> placed = new LinkedHashSet<>();
        BlockPos.Mutable air = new BlockPos.Mutable();
        BlockPos.Mutable soil = new BlockPos.Mutable();
        for (int dx = -radiusX; dx <= radiusX; dx++) {
            boolean edgeX = Math.abs(dx) == radiusX;
            for (int dz = -radiusZ; dz <= radiusZ; dz++) {
                boolean edgeZ = Math.abs(dz) == radiusZ;
                if (edgeX && edgeZ || (edgeX || edgeZ) && rand.nextFloat() > this.edgeChance) {
                    continue;
                }
                air.setWithOffset(origin, dx, 0, dz);
                for (int i = 0; i < this.verticalRange && world.getBlockState(air).isAir(); i++) {
                    air.move(this.surface);
                }
                for (int i = 0; i < this.verticalRange && !world.getBlockState(air).isAir(); i++) {
                    air.move(this.surface.getOpposite());
                }
                soil.setWithOffset(air, this.surface);
                if (!world.getBlockState(air).isAir() || !world.getBlockState(soil).isFaceSturdy(world, soil, this.surface.getOpposite())) {
                    continue;
                }
                int depth = Gen.between(rand, this.minDepth, this.maxDepth) + (this.extraDepthChance > 0.0F && rand.nextFloat() < this.extraDepthChance ? 1 : 0);
                BlockPos top = soil.immutable();
                if (this.placeColumn(world, soil, depth)) {
                    placed.add(top);
                }
            }
        }
        return placed;
    }

    private boolean placeColumn(ISeedReader world, BlockPos.Mutable pos, int depth) {
        BlockState ground = this.ground.get().defaultBlockState();
        for (int i = 0; i < depth; i++) {
            BlockState old = world.getBlockState(pos);
            if (!old.is(ground.getBlock())) {
                if (!old.is(this.replaceable)) {
                    return i != 0;
                }
                Gen.set(world, pos, ground);
                pos.move(this.surface);
            }
        }
        return true;
    }

    /** Only the blocks closed on every side and below become water. */
    private Set<BlockPos> fillWithWater(ISeedReader world, Set<BlockPos> ground) {
        Set<BlockPos> water = new LinkedHashSet<>();
        for (BlockPos pos : ground) {
            boolean closed = true;
            for (Direction direction : Direction.values()) {
                BlockPos side = pos.relative(direction);
                if (direction != Direction.UP && !world.getBlockState(side).isFaceSturdy(world, side, direction.getOpposite())) {
                    closed = false;
                    break;
                }
            }
            if (closed) {
                water.add(pos);
            }
        }
        for (BlockPos pos : water) {
            Gen.set(world, pos, Blocks.WATER.defaultBlockState());
        }
        return water;
    }
}
