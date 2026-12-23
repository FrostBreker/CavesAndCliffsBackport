package fr.frostbreker.cavesandcliffs.util;

import net.minecraft.particles.IParticleData;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Vanilla 1.17 {@code ParticleUtils}. Works on both sides: a server world sends the particles to the players. */
public final class BlockParticles {
    private BlockParticles() {
    }

    public static void onFaces(World world, BlockPos pos, IParticleData particle, int min, int max) {
        Random rand = world.random;
        for (Direction face : Direction.values()) {
            int count = MathHelper.nextInt(rand, min, max);
            int fx = face.getStepX();
            int fy = face.getStepY();
            int fz = face.getStepZ();
            for (int i = 0; i < count; i++) {
                add(world, particle,
                        pos.getX() + 0.5D + (fx == 0 ? spread(rand, 0.5D) : fx * 0.55D),
                        pos.getY() + 0.5D + (fy == 0 ? spread(rand, 0.5D) : fy * 0.55D),
                        pos.getZ() + 0.5D + (fz == 0 ? spread(rand, 0.5D) : fz * 0.55D),
                        fx == 0 ? spread(rand, 1.0D) : 0.0D, fy == 0 ? spread(rand, 1.0D) : 0.0D, fz == 0 ? spread(rand, 1.0D) : 0.0D);
            }
        }
    }

    public static void alongAxis(World world, BlockPos pos, Direction.Axis axis, double width, IParticleData particle, int min, int max) {
        Random rand = world.random;
        int count = MathHelper.nextInt(rand, min, max);
        for (int i = 0; i < count; i++) {
            add(world, particle,
                    pos.getX() + 0.5D + spread(rand, axis == Direction.Axis.X ? 0.5D : width),
                    pos.getY() + 0.5D + spread(rand, axis == Direction.Axis.Y ? 0.5D : width),
                    pos.getZ() + 0.5D + spread(rand, axis == Direction.Axis.Z ? 0.5D : width),
                    axis == Direction.Axis.X ? spread(rand, 1.0D) : 0.0D, axis == Direction.Axis.Y ? spread(rand, 1.0D) : 0.0D, axis == Direction.Axis.Z ? spread(rand, 1.0D) : 0.0D);
        }
    }

    private static double spread(Random rand, double range) {
        return MathHelper.nextDouble(rand, -range, range);
    }

    private static void add(World world, IParticleData particle, double x, double y, double z, double dx, double dy, double dz) {
        if (world instanceof ServerWorld) {
            ((ServerWorld) world).sendParticles(particle, x, y, z, 0, dx, dy, dz, 1.0D);
        } else {
            world.addParticle(particle, x, y, z, dx, dy, dz);
        }
    }
}
