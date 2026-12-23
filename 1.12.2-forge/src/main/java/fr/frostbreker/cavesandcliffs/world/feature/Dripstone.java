package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.PointedDripstone;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.Random;
import java.util.function.Predicate;

/** The features of the vanilla 1.18 dripstone caves: clusters, large columns and single spikes. */
public final class Dripstone {
    private static final int NONE = Integer.MIN_VALUE;

    private Dripstone() {
    }

    // --- spikes ----------------------------------------------------------------------------------

    private static void grow(GenWorld world, BlockPos from, EnumFacing direction, int length, boolean merge) {
        if (length <= 0 || !Gen.isDripstoneBase(world.getBlockState(from.offset(direction.getOpposite())))) {
            return;
        }
        for (int i = 0; i < length; i++) {
            int left = length - i;
            PointedDripstone.Thickness thickness = left == 1 ? merge ? PointedDripstone.Thickness.TIP_MERGE : PointedDripstone.Thickness.TIP
                    : left == 2 ? PointedDripstone.Thickness.FRUSTUM : i == 0 ? PointedDripstone.Thickness.BASE : PointedDripstone.Thickness.MIDDLE;
            BlockPos pos = from.offset(direction, i);
            world.setBlock(pos, ModBlocks.POINTED_DRIPSTONE.getDefaultState().withProperty(PointedDripstone.DIRECTION, direction)
                    .withProperty(PointedDripstone.THICKNESS, thickness));
        }
    }

    private static boolean replaceWithDripstone(GenWorld world, BlockPos pos) {
        if (!Gen.isBaseStone(world.getBlockState(pos))) {
            return false;
        }
        world.setBlock(pos, ModBlocks.DRIPSTONE_BLOCK.getDefaultState());
        return true;
    }

    /** Vanilla {@code pointed_dripstone}: 1 to 5 spikes near the same place. */
    public static void spikes(GenWorld world, Random rand, BlockPos pos) {
        int count = Gen.between(rand, 1, 5);
        for (int i = 0; i < count; i++) {
            BlockPos near = pos.add(Math.round(Gen.clampedNormal(rand, 0.0F, 3.0F, -10.0F, 10.0F)), Math.round(Gen.clampedNormal(rand, 0.0F, 0.6F, -2.0F, 2.0F)),
                    Math.round(Gen.clampedNormal(rand, 0.0F, 3.0F, -10.0F, 10.0F)));
            BlockPos surface = near.getY() < 2 ? null : Gen.scan(world, near, rand.nextBoolean() ? EnumFacing.DOWN : EnumFacing.UP, Gen::isAirOrWater);
            if (surface != null) {
                spike(world, rand, surface);
            }
        }
    }

    private static void spike(GenWorld world, Random rand, BlockPos pos) {
        boolean above = Gen.isDripstoneBase(world.getBlockState(pos.up()));
        boolean below = Gen.isDripstoneBase(world.getBlockState(pos.down()));
        if (!above && !below) {
            return;
        }
        EnumFacing direction = above && below ? rand.nextBoolean() ? EnumFacing.DOWN : EnumFacing.UP : above ? EnumFacing.DOWN : EnumFacing.UP;
        BlockPos base = pos.offset(direction.getOpposite());
        replaceWithDripstone(world, base);
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (rand.nextFloat() > 0.7F) continue;
            BlockPos first = base.offset(side);
            replaceWithDripstone(world, first);
            if (rand.nextFloat() > 0.5F) continue;
            BlockPos second = first.offset(EnumFacing.random(rand));
            replaceWithDripstone(world, second);
            if (rand.nextFloat() > 0.5F) continue;
            replaceWithDripstone(world, second.offset(EnumFacing.random(rand)));
        }
        grow(world, pos, direction, rand.nextFloat() < 0.2F && Gen.isAirOrWater(world, pos.offset(direction)) ? 2 : 1, false);
    }

    // --- clusters --------------------------------------------------------------------------------

    private static int scanY(GenWorld world, BlockPos from, int range, EnumFacing direction, Predicate<IBlockState> end) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(from);
        for (int i = 1; i < range && Gen.isAirOrWater(world, pos) && pos.getY() > 0 && pos.getY() < 255; i++) {
            pos.move(direction);
        }
        return end.test(world.getBlockState(pos)) ? pos.getY() : NONE;
    }

    public static void cluster(GenWorld world, Random rand, BlockPos origin) {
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
                clusterColumn(world, rand, origin.add(dx, 0, dz), Math.abs(dx) + Math.abs(dz), wetness, chance, height, density);
            }
        }
    }

    private static BlockPos atY(BlockPos pos, int y) {
        return new BlockPos(pos.getX(), y, pos.getZ());
    }

    private static void clusterColumn(GenWorld world, Random rand, BlockPos pos, int distance, float wetness, double chance, int height, float density) {
        if (!Gen.isAirOrWater(world, pos)) {
            return;
        }
        Predicate<IBlockState> end = state -> !Gen.isAirOrWater(state);
        int ceiling = scanY(world, pos, 12, EnumFacing.UP, end);
        int floor = scanY(world, pos, 12, EnumFacing.DOWN, end);
        if (ceiling == NONE && floor == NONE) {
            return;
        }
        if (rand.nextFloat() < wetness && floor != NONE && canPlacePool(world, atY(pos, floor))) {
            world.setBlock(atY(pos, floor), Blocks.WATER.getDefaultState());
            floor--;
        }
        int down = 0;
        if (ceiling != NONE && rand.nextDouble() < chance && !Gen.isLava(world.getBlockState(atY(pos, ceiling)))) {
            thicken(world, atY(pos, ceiling), Gen.between(rand, 2, 4), EnumFacing.UP);
            down = spikeHeight(rand, distance, density, floor != NONE ? Math.min(height, ceiling - floor) : height);
        }
        int up = 0;
        if (floor != NONE && rand.nextDouble() < chance && !Gen.isLava(world.getBlockState(atY(pos, floor)))) {
            thicken(world, atY(pos, floor), Gen.between(rand, 2, 4), EnumFacing.DOWN);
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
            grow(world, atY(pos, ceiling - 1), EnumFacing.DOWN, down, merge);
        }
        if (floor != NONE) {
            grow(world, atY(pos, floor + 1), EnumFacing.UP, up, merge);
        }
    }

    private static void thicken(GenWorld world, BlockPos from, int layers, EnumFacing direction) {
        for (int i = 0; i < layers; i++) {
            if (!replaceWithDripstone(world, from.offset(direction, i))) {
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

    private static boolean canPlacePool(GenWorld world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (Gen.isWater(state) || state.getBlock() == ModBlocks.DRIPSTONE_BLOCK || state.getBlock() == ModBlocks.POINTED_DRIPSTONE || Gen.isWater(world.getBlockState(pos.up()))) {
            return false;
        }
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (!holdsWater(world, pos.offset(side))) {
                return false;
            }
        }
        return holdsWater(world, pos.down());
    }

    private static boolean holdsWater(GenWorld world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return Gen.isBaseStone(state) || Gen.isWater(state);
    }

    // --- large dripstone -------------------------------------------------------------------------

    public static void large(GenWorld world, Random rand, BlockPos origin) {
        if (!Gen.isAirOrWater(world, origin)) {
            return;
        }
        Predicate<IBlockState> end = state -> Gen.isDripstoneBase(state) || Gen.isLava(state);
        int ceiling = scanY(world, origin, 30, EnumFacing.UP, end);
        int floor = scanY(world, origin, 30, EnumFacing.DOWN, end);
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

    private static boolean isOpen(GenWorld world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return Gen.isAirOrWater(state) || Gen.isLava(state);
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
        boolean settle(GenWorld world, int originY, double windX, double windZ) {
            while (this.radius > 1) {
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(this.root);
                int steps = Math.min(10, this.heightAt(0.0D));
                for (int i = 0; i < steps; i++) {
                    if (Gen.isLava(world.getBlockState(pos))) {
                        return false;
                    }
                    if (this.isInStone(world, lean(pos, originY, windX, windZ))) {
                        this.root = pos.toImmutable();
                        return true;
                    }
                    pos.move(this.up ? EnumFacing.DOWN : EnumFacing.UP);
                }
                this.radius /= 2;
            }
            return false;
        }

        private boolean isInStone(GenWorld world, BlockPos center) {
            if (isOpen(world, center)) {
                return false;
            }
            for (float angle = 0.0F; angle < (float) Math.PI * 2.0F; angle += 6.0F / this.radius) {
                if (isOpen(world, center.add((int) (MathHelper.cos(angle) * this.radius), 0, (int) (MathHelper.sin(angle) * this.radius)))) {
                    return false;
                }
            }
            return true;
        }

        void place(GenWorld world, Random rand, int originY, double windX, double windZ) {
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
                    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(this.root.add(dx, 0, dz));
                    if (!world.canWrite(pos)) {
                        continue;
                    }
                    int limit = this.up ? world.surface(pos).getY() : 255;
                    boolean started = false;
                    for (int i = 0; i < height && pos.getY() < limit && pos.getY() > 0; i++) {
                        BlockPos leaning = lean(pos, originY, windX, windZ);
                        if (isOpen(world, leaning)) {
                            started = true;
                            world.setBlock(leaning, ModBlocks.DRIPSTONE_BLOCK.getDefaultState());
                        } else if (started && Gen.isBaseStone(world.getBlockState(leaning))) {
                            break;
                        }
                        pos.move(this.up ? EnumFacing.UP : EnumFacing.DOWN);
                    }
                }
            }
        }
    }
}
