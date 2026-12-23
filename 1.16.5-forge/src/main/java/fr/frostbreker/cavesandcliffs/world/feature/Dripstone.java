package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.DripstoneThickness;
import fr.frostbreker.cavesandcliffs.block.PointedDripstoneBlock;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluids;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.Heightmap;

import java.util.Random;
import java.util.function.Predicate;

/** The features of the vanilla 1.18 dripstone caves: clusters, large columns and single spikes. */
public final class Dripstone {
    private static final int NONE = Integer.MIN_VALUE;

    private Dripstone() {
    }

    // --- spikes ----------------------------------------------------------------------------------

    private static void grow(ISeedReader world, BlockPos from, Direction direction, int length, boolean merge) {
        if (length <= 0 || !Gen.isDripstoneBase(world.getBlockState(from.relative(direction.getOpposite())))) {
            return;
        }
        for (int i = 0; i < length; i++) {
            int left = length - i;
            DripstoneThickness thickness = left == 1 ? merge ? DripstoneThickness.TIP_MERGE : DripstoneThickness.TIP
                    : left == 2 ? DripstoneThickness.FRUSTUM : i == 0 ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
            BlockPos pos = from.relative(direction, i);
            Gen.set(world, pos, ModBlocks.POINTED_DRIPSTONE.get().defaultBlockState().setValue(PointedDripstoneBlock.TIP_DIRECTION, direction)
                    .setValue(PointedDripstoneBlock.THICKNESS, thickness)
                    .setValue(PointedDripstoneBlock.WATERLOGGED, world.getFluidState(pos).getType() == Fluids.WATER));
        }
    }

    private static boolean replaceWithDripstone(ISeedReader world, BlockPos pos) {
        if (!world.getBlockState(pos).is(Gen.DRIPSTONE_REPLACEABLE)) {
            return false;
        }
        Gen.set(world, pos, ModBlocks.DRIPSTONE_BLOCK.get().defaultBlockState());
        return true;
    }

    /** Vanilla {@code pointed_dripstone}: 1 to 5 spikes near the same place. */
    public static void spikes(ISeedReader world, Random rand, BlockPos pos) {
        int count = Gen.between(rand, 1, 5);
        for (int i = 0; i < count; i++) {
            BlockPos near = pos.offset(Math.round(Gen.clampedNormal(rand, 0.0F, 3.0F, -10.0F, 10.0F)), Math.round(Gen.clampedNormal(rand, 0.0F, 0.6F, -2.0F, 2.0F)),
                    Math.round(Gen.clampedNormal(rand, 0.0F, 3.0F, -10.0F, 10.0F)));
            BlockPos surface = near.getY() < 2 ? null : Gen.scan(world, near, rand.nextBoolean() ? Direction.DOWN : Direction.UP, Gen::isAirOrWater);
            if (surface != null) {
                spike(world, rand, surface);
            }
        }
    }

    private static void spike(ISeedReader world, Random rand, BlockPos pos) {
        boolean above = Gen.isDripstoneBase(world.getBlockState(pos.above()));
        boolean below = Gen.isDripstoneBase(world.getBlockState(pos.below()));
        if (!above && !below) {
            return;
        }
        Direction direction = above && below ? rand.nextBoolean() ? Direction.DOWN : Direction.UP : above ? Direction.DOWN : Direction.UP;
        BlockPos base = pos.relative(direction.getOpposite());
        replaceWithDripstone(world, base);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (rand.nextFloat() > 0.7F) continue;
            BlockPos first = base.relative(side);
            replaceWithDripstone(world, first);
            if (rand.nextFloat() > 0.5F) continue;
            BlockPos second = first.relative(Direction.getRandom(rand));
            replaceWithDripstone(world, second);
            if (rand.nextFloat() > 0.5F) continue;
            replaceWithDripstone(world, second.relative(Direction.getRandom(rand)));
        }
        grow(world, pos, direction, rand.nextFloat() < 0.2F && Gen.isAirOrWater(world, pos.relative(direction)) ? 2 : 1, false);
    }

    // --- clusters --------------------------------------------------------------------------------

    private static int scanY(ISeedReader world, BlockPos from, int range, Direction direction, Predicate<BlockState> end) {
        BlockPos.Mutable pos = from.mutable();
        for (int i = 1; i < range && Gen.isAirOrWater(world, pos) && pos.getY() > 0 && pos.getY() < 255; i++) {
            pos.move(direction);
        }
        return end.test(world.getBlockState(pos)) ? pos.getY() : NONE;
    }

    public static void cluster(ISeedReader world, Random rand, BlockPos origin) {
        if (!Gen.isAirOrWater(world, origin)) {
            return;
        }
        int height = Gen.between(rand, 3, 6);
        float wetness = Gen.clampedNormal(rand, 0.1F, 0.3F, 0.1F, 0.9F);
        float density = Gen.between(rand, 0.3F, 0.7F);
        int radiusX = Gen.between(rand, 2, 8);
        int radiusZ = Gen.between(rand, 2, 8);
        for (int dx = -radiusX; dx <= radiusX; dx++) {
            for (int dz = -radiusZ; dz <= radiusZ; dz++) {
                int edge = Math.min(radiusX - Math.abs(dx), radiusZ - Math.abs(dz));
                double chance = MathHelper.clampedLerp(0.1D, 1.0D, edge / 3.0D);
                clusterColumn(world, rand, origin.offset(dx, 0, dz), Math.abs(dx) + Math.abs(dz), wetness, chance, height, density);
            }
        }
    }

    private static BlockPos atY(BlockPos pos, int y) {
        return new BlockPos(pos.getX(), y, pos.getZ());
    }

    private static void clusterColumn(ISeedReader world, Random rand, BlockPos pos, int distance, float wetness, double chance, int height, float density) {
        if (!Gen.isAirOrWater(world, pos)) {
            return;
        }
        Predicate<BlockState> end = state -> !Gen.isAirOrWater(state);
        int ceiling = scanY(world, pos, 12, Direction.UP, end);
        int floor = scanY(world, pos, 12, Direction.DOWN, end);
        if (ceiling == NONE && floor == NONE) {
            return;
        }
        if (rand.nextFloat() < wetness && floor != NONE && canPlacePool(world, atY(pos, floor))) {
            Gen.set(world, atY(pos, floor), Blocks.WATER.defaultBlockState());
            floor--;
        }
        int down = 0;
        if (ceiling != NONE && rand.nextDouble() < chance && !world.getBlockState(atY(pos, ceiling)).is(Blocks.LAVA)) {
            thicken(world, atY(pos, ceiling), Gen.between(rand, 2, 4), Direction.UP);
            down = spikeHeight(rand, distance, density, floor != NONE ? Math.min(height, ceiling - floor) : height);
        }
        int up = 0;
        if (floor != NONE && rand.nextDouble() < chance && !world.getBlockState(atY(pos, floor)).is(Blocks.LAVA)) {
            thicken(world, atY(pos, floor), Gen.between(rand, 2, 4), Direction.DOWN);
            up = ceiling != NONE ? Math.max(0, down + Gen.between(rand, -1, 1)) : spikeHeight(rand, distance, density, height);
        }
        if (ceiling != NONE && floor != NONE && ceiling - down <= floor + up) {
            int low = Math.max(ceiling - down, floor + 1);
            int high = Math.min(floor + up, ceiling - 1);
            int meet = Gen.between(rand, low, high + 1);
            down = ceiling - meet;
            up = meet - 1 - floor;
        }
        boolean merge = rand.nextBoolean() && down > 0 && up > 0 && ceiling != NONE && floor != NONE && down + up == ceiling - floor - 1;
        if (ceiling != NONE) {
            grow(world, atY(pos, ceiling - 1), Direction.DOWN, down, merge);
        }
        if (floor != NONE) {
            grow(world, atY(pos, floor + 1), Direction.UP, up, merge);
        }
    }

    private static void thicken(ISeedReader world, BlockPos from, int layers, Direction direction) {
        for (int i = 0; i < layers; i++) {
            if (!replaceWithDripstone(world, from.relative(direction, i))) {
                return;
            }
        }
    }

    private static int spikeHeight(Random rand, int distance, float density, int max) {
        if (rand.nextFloat() > density) {
            return 0;
        }
        float mean = (float) MathHelper.clampedLerp(max / 2.0D, 0.0D, distance / 8.0D);
        return (int) Gen.clampedNormal(rand, mean, 3.0F, 0.0F, max);
    }

    private static boolean canPlacePool(ISeedReader world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.is(Blocks.WATER) || state.is(ModBlocks.DRIPSTONE_BLOCK.get()) || state.is(ModBlocks.POINTED_DRIPSTONE.get()) || world.getFluidState(pos.above()).is(FluidTags.WATER)) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!holdsWater(world, pos.relative(side))) {
                return false;
            }
        }
        return holdsWater(world, pos.below());
    }

    private static boolean holdsWater(ISeedReader world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.getFluidState().is(FluidTags.WATER);
    }

    // --- large dripstone -------------------------------------------------------------------------

    public static void large(ISeedReader world, Random rand, BlockPos origin) {
        if (!Gen.isAirOrWater(world, origin)) {
            return;
        }
        Predicate<BlockState> end = state -> Gen.isDripstoneBase(state) || state.is(Blocks.LAVA);
        int ceiling = scanY(world, origin, 30, Direction.UP, end);
        int floor = scanY(world, origin, 30, Direction.DOWN, end);
        if (ceiling == NONE || floor == NONE || ceiling - floor - 1 < 4) {
            return;
        }
        int radius = Gen.between(rand, 3, MathHelper.clamp((int) ((ceiling - floor - 1) * 0.33F), 3, 19));
        Column stalactite = new Column(atY(origin, ceiling - 1), false, radius, Gen.between(rand, 0.3F, 0.9F), Gen.between(rand, 0.4F, 2.0F));
        Column stalagmite = new Column(atY(origin, floor + 1), true, radius, Gen.between(rand, 0.4F, 1.0F), Gen.between(rand, 0.4F, 2.0F));
        double windX = 0.0D;
        double windZ = 0.0D;
        if (radius >= 4 && stalactite.bluntness >= 0.6D && stalagmite.bluntness >= 0.6D) {
            float speed = Gen.between(rand, 0.0F, 0.3F);
            float angle = Gen.between(rand, 0.0F, (float) Math.PI);
            windX = MathHelper.cos(angle) * speed;
            windZ = MathHelper.sin(angle) * speed;
        }
        boolean top = stalactite.settle(world, origin.getY(), windX, windZ);
        boolean bottom = stalagmite.settle(world, origin.getY(), windX, windZ);
        if (top) {
            stalactite.place(world, rand, origin.getY(), windX, windZ);
        }
        if (bottom) {
            stalagmite.place(world, rand, origin.getY(), windX, windZ);
        }
    }

    private static BlockPos lean(BlockPos pos, int originY, double windX, double windZ) {
        int dy = originY - pos.getY();
        return windX == 0.0D && windZ == 0.0D ? pos : new BlockPos(pos.getX() + windX * dy, pos.getY(), pos.getZ() + windZ * dy);
    }

    private static boolean isOpen(ISeedReader world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return Gen.isAirOrWater(state) || state.is(Blocks.LAVA);
    }

    private static final class Column {
        private BlockPos root;
        private final boolean up;
        private int radius;
        private final double bluntness;
        private final double scale;

        Column(BlockPos root, boolean up, int radius, double bluntness, double scale) {
            this.root = root;
            this.up = up;
            this.radius = radius;
            this.bluntness = bluntness;
            this.scale = scale;
        }

        /** Vanilla profile: high in the middle, zero at the radius. */
        private int heightAt(double distance) {
            double part = Math.max(distance, this.bluntness) / this.radius * 0.384D;
            double height = this.scale * (0.75D * Math.pow(part, 4.0D / 3.0D) - Math.pow(part, 2.0D / 3.0D) - Math.log(part) / 3.0D);
            return (int) (Math.max(height, 0.0D) / 0.384D * this.radius);
        }

        /** Moves the base into the stone. Makes the column thinner when there is not enough stone. */
        boolean settle(ISeedReader world, int originY, double windX, double windZ) {
            while (this.radius > 1) {
                BlockPos.Mutable pos = this.root.mutable();
                int steps = Math.min(10, this.heightAt(0.0D));
                for (int i = 0; i < steps; i++) {
                    if (world.getBlockState(pos).is(Blocks.LAVA)) {
                        return false;
                    }
                    if (this.isInStone(world, lean(pos, originY, windX, windZ))) {
                        this.root = pos.immutable();
                        return true;
                    }
                    pos.move(this.up ? Direction.DOWN : Direction.UP);
                }
                this.radius /= 2;
            }
            return false;
        }

        private boolean isInStone(ISeedReader world, BlockPos center) {
            if (isOpen(world, center)) {
                return false;
            }
            for (float angle = 0.0F; angle < (float) Math.PI * 2.0F; angle += 6.0F / this.radius) {
                if (isOpen(world, center.offset((int) (MathHelper.cos(angle) * this.radius), 0, (int) (MathHelper.sin(angle) * this.radius)))) {
                    return false;
                }
            }
            return true;
        }

        void place(ISeedReader world, Random rand, int originY, double windX, double windZ) {
            for (int dx = -this.radius; dx <= this.radius; dx++) {
                for (int dz = -this.radius; dz <= this.radius; dz++) {
                    float distance = MathHelper.sqrt((float) (dx * dx + dz * dz));
                    int height = distance > this.radius ? 0 : this.heightAt(distance);
                    if (height <= 0) {
                        continue;
                    }
                    if (rand.nextFloat() < 0.2D) {
                        height = (int) (height * Gen.between(rand, 0.8F, 1.0F));
                    }
                    BlockPos.Mutable pos = this.root.offset(dx, 0, dz).mutable();
                    if (!Gen.canWrite(world, pos)) {
                        continue;
                    }
                    int limit = this.up ? world.getHeight(Heightmap.Type.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) : 255;
                    boolean started = false;
                    for (int i = 0; i < height && pos.getY() < limit && pos.getY() > 0; i++) {
                        BlockPos leaning = lean(pos, originY, windX, windZ);
                        if (isOpen(world, leaning)) {
                            started = true;
                            Gen.set(world, leaning, ModBlocks.DRIPSTONE_BLOCK.get().defaultBlockState());
                        } else if (started && world.getBlockState(leaning).is(BlockTags.BASE_STONE_OVERWORLD)) {
                            break;
                        }
                        pos.move(this.up ? Direction.UP : Direction.DOWN);
                    }
                }
            }
        }
    }
}
