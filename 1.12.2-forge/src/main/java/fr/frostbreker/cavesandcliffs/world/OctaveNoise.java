package fr.frostbreker.cavesandcliffs.world;

import net.minecraft.util.math.MathHelper;

import java.util.Random;

/**
 * Gradient noise with the parameters of modern Minecraft: a list of amplitudes that starts at an octave, sampled two
 * times with a small shift and scaled to a known deviation. 1.12.2 has no class with these parameters.
 */
public final class OctaveNoise {
    private static final double SHIFT = 1.0181268882175227D;

    private final Octaves first;
    private final Octaves second;
    private final double factor;

    public OctaveNoise(Random random, int firstOctave, double... amplitudes) {
        this.first = new Octaves(random, firstOctave, amplitudes);
        this.second = new Octaves(random, firstOctave, amplitudes);
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int i = 0; i < amplitudes.length; i++) {
            if (amplitudes[i] != 0.0D) {
                low = Math.min(low, i);
                high = Math.max(high, i);
            }
        }
        this.factor = 0.16666666666666666D / (0.1D * (1.0D + 1.0D / (high - low + 1)));
    }

    public double getValue(double x, double y, double z) {
        return (this.first.getValue(x, y, z) + this.second.getValue(x * SHIFT, y * SHIFT, z * SHIFT)) * this.factor;
    }

    private static final class Octaves {
        private final Gradient[] levels;
        private final double[] amplitudes;
        private final double inputFactor;
        private final double valueFactor;

        Octaves(Random random, int firstOctave, double[] amplitudes) {
            this.amplitudes = amplitudes;
            this.levels = new Gradient[amplitudes.length];
            for (int i = amplitudes.length - 1; i >= 0; i--) {
                Gradient level = new Gradient(random);
                if (amplitudes[i] != 0.0D) {
                    this.levels[i] = level;
                }
            }
            this.inputFactor = Math.pow(2.0D, firstOctave);
            this.valueFactor = Math.pow(2.0D, amplitudes.length - 1) / (Math.pow(2.0D, amplitudes.length) - 1.0D);
        }

        double getValue(double x, double y, double z) {
            double sum = 0.0D;
            double input = this.inputFactor;
            double value = this.valueFactor;
            for (int i = 0; i < this.levels.length; i++) {
                if (this.levels[i] != null) {
                    sum += this.amplitudes[i] * value * this.levels[i].getValue(x * input, y * input, z * input);
                }
                input *= 2.0D;
                value /= 2.0D;
            }
            return sum;
        }
    }

    private static final class Gradient {
        private final byte[] table = new byte[256];
        private final double offsetX;
        private final double offsetY;
        private final double offsetZ;

        Gradient(Random random) {
            this.offsetX = random.nextDouble() * 256.0D;
            this.offsetY = random.nextDouble() * 256.0D;
            this.offsetZ = random.nextDouble() * 256.0D;
            for (int i = 0; i < 256; i++) {
                this.table[i] = (byte) i;
            }
            for (int i = 0; i < 256; i++) {
                int other = i + random.nextInt(256 - i);
                byte swap = this.table[i];
                this.table[i] = this.table[other];
                this.table[other] = swap;
            }
        }

        private int hash(int index) {
            return this.table[index & 255] & 255;
        }

        /** Dot product with one of the 12 directions to the edges of a cube. */
        private static double dot(int hash, double x, double y, double z) {
            int side = hash & 15;
            double a = side < 8 ? x : y;
            double b = side < 4 ? y : side == 12 || side == 14 ? x : z;
            return ((side & 1) == 0 ? a : -a) + ((side & 2) == 0 ? b : -b);
        }

        private static double fade(double t) {
            return t * t * t * (t * (t * 6.0D - 15.0D) + 10.0D);
        }

        private static double lerp(double part, double from, double to) {
            return from + part * (to - from);
        }

        double getValue(double px, double py, double pz) {
            double x = px + this.offsetX;
            double y = py + this.offsetY;
            double z = pz + this.offsetZ;
            int cellX = MathHelper.floor(x);
            int cellY = MathHelper.floor(y);
            int cellZ = MathHelper.floor(z);
            x -= cellX;
            y -= cellY;
            z -= cellZ;
            int west = this.hash(cellX);
            int east = this.hash(cellX + 1);
            int westLow = this.hash(west + cellY);
            int westHigh = this.hash(west + cellY + 1);
            int eastLow = this.hash(east + cellY);
            int eastHigh = this.hash(east + cellY + 1);
            double u = fade(x);
            double v = fade(y);
            double near = lerp(v,
                    lerp(u, dot(this.hash(westLow + cellZ), x, y, z), dot(this.hash(eastLow + cellZ), x - 1.0D, y, z)),
                    lerp(u, dot(this.hash(westHigh + cellZ), x, y - 1.0D, z), dot(this.hash(eastHigh + cellZ), x - 1.0D, y - 1.0D, z)));
            double far = lerp(v,
                    lerp(u, dot(this.hash(westLow + cellZ + 1), x, y, z - 1.0D), dot(this.hash(eastLow + cellZ + 1), x - 1.0D, y, z - 1.0D)),
                    lerp(u, dot(this.hash(westHigh + cellZ + 1), x, y - 1.0D, z - 1.0D), dot(this.hash(eastHigh + cellZ + 1), x - 1.0D, y - 1.0D, z - 1.0D)));
            return lerp(fade(z), near, far);
        }
    }
}
