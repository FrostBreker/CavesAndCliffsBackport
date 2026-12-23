package fr.frostbreker.cavesandcliffs.world.feature;

import fr.frostbreker.cavesandcliffs.block.GlowLichen;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.world.GenWorld;
import fr.frostbreker.cavesandcliffs.world.OctaveNoise;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStone;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Vanilla 1.18 features of every cave: glow lichen, underwater magma and ore veins. */
public final class CaveDecoration {
    private static volatile Veins cachedVeins;

    private CaveDecoration() {
    }

    // --- glow lichen -----------------------------------------------------------------------------

    public static boolean glowLichen(GenWorld world, Random rand, BlockPos origin) {
        if (!Gen.isAirOrWater(world, origin)) {
            return false;
        }
        List<EnumFacing> directions = shuffled(rand, null);
        if (attachLichen(world, rand, origin, directions)) {
            return true;
        }
        for (EnumFacing direction : directions) {
            BlockPos next = origin.offset(direction);
            IBlockState state = world.getBlockState(next);
            if ((Gen.isAirOrWater(state) || state.getBlock() instanceof GlowLichen) && attachLichen(world, rand, next, shuffled(rand, direction.getOpposite()))) {
                return true;
            }
        }
        return false;
    }

    /** Walls and ceilings only, as in the vanilla feature. */
    private static List<EnumFacing> shuffled(Random rand, EnumFacing except) {
        List<EnumFacing> directions = new ArrayList<>(Arrays.asList(EnumFacing.UP, EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST));
        directions.remove(except);
        Collections.shuffle(directions, rand);
        return directions;
    }

    private static boolean attachLichen(GenWorld world, Random rand, BlockPos pos, List<EnumFacing> directions) {
        for (EnumFacing direction : directions) {
            if (carriesLichen(world.getBlockState(pos.offset(direction)).getBlock())) {
                IBlockState state = world.canWrite(pos) ? GlowLichen.withFace(world.world(), pos, direction) : null;
                if (state == null) {
                    return false;
                }
                world.setBlock(pos, state);
                if (rand.nextFloat() < 0.5F && world.canWrite(pos.add(2, 0, 2)) && world.canWrite(pos.add(-2, 0, -2))) {
                    GlowLichen.Target target = GlowLichen.randomTarget(world.world(), rand, pos, direction);
                    if (target != null) {
                        world.setBlock(target.pos, target.state);
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static boolean carriesLichen(Block block) {
        return block == Blocks.STONE || block == ModBlocks.DRIPSTONE_BLOCK
                || block == ModBlocks.CALCITE || block == ModBlocks.TUFF || block == ModBlocks.DEEPSLATE;
    }

    // --- magma under water -------------------------------------------------------------------------

    public static void underwaterMagma(GenWorld world, Random rand, BlockPos origin) {
        if (!Gen.isWater(world.getBlockState(origin))) {
            return;
        }
        BlockPos.MutableBlockPos floor = new BlockPos.MutableBlockPos(origin);
        for (int i = 1; i < 5 && Gen.isWater(world.getBlockState(floor)); i++) {
            floor.move(EnumFacing.DOWN);
        }
        if (Gen.isWater(world.getBlockState(floor)) || floor.getY() < 3) {
            return;
        }
        for (BlockPos pos : BlockPos.getAllInBox(floor.add(-1, -1, -1), floor.add(1, 1, 1))) {
            if (rand.nextFloat() < 0.5F && isClosed(world, pos)) {
                world.setBlock(pos, Blocks.MAGMA.getDefaultState());
            }
        }
    }

    private static boolean isClosed(GenWorld world, BlockPos pos) {
        if (Gen.isAirOrWater(world, pos) || world.getBlockState(pos).getBlock() == Blocks.BEDROCK || Gen.isAirOrWater(world, pos.down())) {
            return false;
        }
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            if (Gen.isAirOrWater(world, pos.offset(side))) {
                return false;
            }
        }
        return true;
    }

    // --- large ore veins -----------------------------------------------------------------------------

    /**
     * Copper veins in granite over y 16 and iron veins in tuff under it. Vanilla 1.18 has them at y 0 to 50 and
     * y -60 to -8, under a world that is 64 blocks deeper.
     */
    public static void oreVeins(GenWorld world, Random rand, int minX, int minZ) {
        Veins veins = cachedVeins;
        if (veins == null || veins.seed != world.world().getSeed()) {
            veins = new Veins(world.world().getSeed());
            cachedVeins = veins;
        }
        // The noise is smooth: skip the chunk when no corner is near a vein.
        double strongest = 0.0D;
        for (int x = 0; x <= 16; x += 8) {
            for (int z = 0; z <= 16; z += 8) {
                for (int y = 4; y <= 52; y += 8) {
                    strongest = Math.max(strongest, Math.abs(veins.toggle(minX + x, y, minZ + z)));
                }
            }
        }
        if (strongest < 0.34D) {
            return;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 4; y <= 50; y++) {
                    double toggle = veins.toggle(minX + x, y, minZ + z);
                    boolean copper = toggle > 0.0D;
                    if (copper ? y < 16 : y > 24) {
                        continue;
                    }
                    int edge = copper ? Math.min(50 - y, y - 16) : Math.min(24 - y, y - 4);
                    double strength = Math.abs(toggle);
                    if (strength + MathHelper.clampedLerp(-0.2D, 0.0D, edge / 10.0D) < 0.4D || rand.nextFloat() > 0.7F || veins.ridge(minX + x, y, minZ + z) >= 0.0D) {
                        continue;
                    }
                    pos.setPos(minX + x, y, minZ + z);
                    IBlockState old = world.getBlockState(pos);
                    boolean deep = old.getBlock() == ModBlocks.DEEPSLATE;
                    if (!Gen.isBaseStone(old)) {
                        continue;
                    }
                    double richness = MathHelper.clampedLerp(0.1D, 0.3D, (strength - 0.4D) / 0.2D);
                    IBlockState state;
                    if (rand.nextFloat() < richness && veins.gap(minX + x, y, minZ + z) > -0.3D) {
                        if (rand.nextFloat() < 0.02F) {
                            state = (copper ? ModBlocks.RAW_COPPER_BLOCK : ModBlocks.RAW_IRON_BLOCK).getDefaultState();
                        } else if (copper) {
                            state = (deep ? ModBlocks.DEEPSLATE_COPPER_ORE : ModBlocks.COPPER_ORE).getDefaultState();
                        } else {
                            state = deep ? ModBlocks.DEEPSLATE_IRON_ORE.getDefaultState() : Blocks.IRON_ORE.getDefaultState();
                        }
                    } else {
                        state = copper ? Blocks.STONE.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.GRANITE) : ModBlocks.TUFF.getDefaultState();
                    }
                    world.setBlock(pos, state);
                }
            }
        }
    }

    private static final class Veins {
        private final long seed;
        private final OctaveNoise toggle, ridgeA, ridgeB, gap;

        Veins(long seed) {
            this.seed = seed;
            Random random = new Random(seed + 1180L);
            this.toggle = noise(random, -8);
            this.ridgeA = noise(random, -7);
            this.ridgeB = noise(random, -7);
            this.gap = noise(random, -5);
        }

        private static OctaveNoise noise(Random random, int octave) {
            return new OctaveNoise(random, octave, 1.0D);
        }

        double toggle(int x, int y, int z) {
            return this.toggle.getValue(x * 1.5D, y * 1.5D, z * 1.5D);
        }

        double ridge(int x, int y, int z) {
            return Math.max(Math.abs(this.ridgeA.getValue(x * 4.0D, y * 4.0D, z * 4.0D)), Math.abs(this.ridgeB.getValue(x * 4.0D, y * 4.0D, z * 4.0D))) - 0.08D;
        }

        double gap(int x, int y, int z) {
            return this.gap.getValue(x, y, z);
        }
    }
}
