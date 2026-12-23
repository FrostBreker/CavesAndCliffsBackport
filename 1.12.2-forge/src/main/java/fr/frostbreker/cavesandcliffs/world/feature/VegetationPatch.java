package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Vanilla 1.17 {@code VegetationPatchFeature}: replaces an oval of a cave floor or ceiling and puts plants on it. */
public final class VegetationPatch {
    /** Places one plant at a position. */
    interface Plant {
        boolean place(GenWorld world, Random rand, BlockPos pos);
    }

    static final VegetationPatch MOSS = new VegetationPatch(Gen::isMossReplaceable, () -> ModBlocks.MOSS_BLOCK, LushCaves::placeMossPlant, EnumFacing.DOWN, 1, 1, 0.0F, 5, 0.8F, 4, 7, 0.3F, false);
    public static final VegetationPatch MOSS_BONEMEAL = new VegetationPatch(Gen::isMossReplaceable, () -> ModBlocks.MOSS_BLOCK, LushCaves::placeMossPlant, EnumFacing.DOWN, 1, 1, 0.0F, 5, 0.6F, 1, 2, 0.75F, false);
    static final VegetationPatch MOSS_CEILING = new VegetationPatch(Gen::isMossReplaceable, () -> ModBlocks.MOSS_BLOCK, LushCaves::placeVineInMoss, EnumFacing.UP, 1, 2, 0.0F, 5, 0.08F, 4, 7, 0.3F, false);
    static final VegetationPatch CLAY = new VegetationPatch(Gen::isLushGroundReplaceable, () -> Blocks.CLAY, LushCaves::placeDripleaf, EnumFacing.DOWN, 3, 3, 0.8F, 2, 0.05F, 4, 7, 0.7F, false);
    static final VegetationPatch CLAY_POOL = new VegetationPatch(Gen::isLushGroundReplaceable, () -> Blocks.CLAY, LushCaves::placeDripleaf, EnumFacing.DOWN, 3, 3, 0.8F, 5, 0.1F, 4, 7, 0.7F, true);

    private final Predicate<IBlockState> replaceable;
    private final Supplier<Block> ground;
    private final Plant plant;
    private final EnumFacing surface;
    private final int minDepth;
    private final int maxDepth;
    private final float extraDepthChance;
    private final int verticalRange;
    private final float plantChance;
    private final int minRadius;
    private final int maxRadius;
    private final float edgeChance;
    private final boolean pool;

    private VegetationPatch(Predicate<IBlockState> replaceable, Supplier<Block> ground, Plant plant, EnumFacing surface, int minDepth, int maxDepth, float extraDepthChance,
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

    public boolean place(GenWorld world, Random rand, BlockPos origin) {
        int radiusX = Gen.between(rand, this.minRadius, this.maxRadius) + 1;
        int radiusZ = Gen.between(rand, this.minRadius, this.maxRadius) + 1;
        Set<BlockPos> placed = this.placeGround(world, rand, origin, radiusX, radiusZ);
        if (this.pool) {
            placed = this.fillWithWater(world, placed);
        }
        for (BlockPos pos : placed) {
            if (rand.nextFloat() < this.plantChance) {
                this.plant.place(world, rand, this.pool ? pos : pos.offset(this.surface.getOpposite()));
            }
        }
        return !placed.isEmpty();
    }

    private Set<BlockPos> placeGround(GenWorld world, Random rand, BlockPos origin, int radiusX, int radiusZ) {
        Set<BlockPos> placed = new LinkedHashSet<>();
        for (int dx = -radiusX; dx <= radiusX; dx++) {
            boolean edgeX = Math.abs(dx) == radiusX;
            for (int dz = -radiusZ; dz <= radiusZ; dz++) {
                boolean edgeZ = Math.abs(dz) == radiusZ;
                if (edgeX && edgeZ || (edgeX || edgeZ) && rand.nextFloat() > this.edgeChance) {
                    continue;
                }
                BlockPos air = origin.add(dx, 0, dz);
                if (!world.canWrite(air)) {
                    continue;
                }
                for (int i = 0; i < this.verticalRange && world.isAir(air); i++) {
                    air = air.offset(this.surface);
                }
                for (int i = 0; i < this.verticalRange && !world.isAir(air); i++) {
                    air = air.offset(this.surface.getOpposite());
                }
                BlockPos soil = air.offset(this.surface);
                if (!world.isAir(air) || !world.isSturdy(soil, this.surface.getOpposite())) {
                    continue;
                }
                int depth = Gen.between(rand, this.minDepth, this.maxDepth) + (this.extraDepthChance > 0.0F && rand.nextFloat() < this.extraDepthChance ? 1 : 0);
                if (this.placeColumn(world, soil, depth)) {
                    placed.add(soil);
                }
            }
        }
        return placed;
    }

    private boolean placeColumn(GenWorld world, BlockPos from, int depth) {
        IBlockState ground = this.ground.get().getDefaultState();
        BlockPos pos = from;
        for (int i = 0; i < depth; i++) {
            IBlockState old = world.getBlockState(pos);
            if (old.getBlock() != ground.getBlock()) {
                if (!this.replaceable.test(old)) {
                    return i != 0;
                }
                world.setBlock(pos, ground);
                pos = pos.offset(this.surface);
            }
        }
        return true;
    }

    /** Only the blocks closed on every side and below become water. */
    private Set<BlockPos> fillWithWater(GenWorld world, Set<BlockPos> ground) {
        Set<BlockPos> water = new LinkedHashSet<>();
        for (BlockPos pos : ground) {
            boolean closed = true;
            for (EnumFacing direction : EnumFacing.values()) {
                if (direction != EnumFacing.UP && !world.isSturdy(pos.offset(direction), direction.getOpposite())) {
                    closed = false;
                    break;
                }
            }
            if (closed) {
                water.add(pos);
            }
        }
        for (BlockPos pos : water) {
            world.setBlock(pos, Blocks.WATER.getDefaultState());
        }
        return water;
    }
}
