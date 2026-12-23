package fr.frostbreker.cavesandcliffs.client.particle;

import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** The other particles that 1.17 added: glowing ink, snowflakes, spore blossom and dripstone drops. */
@OnlyIn(Dist.CLIENT)
public final class CaveParticles {
    private CaveParticles() {
    }

    // --- glow squid ink ----------------------------------------------------------------------

    private static final class Ink extends SpriteTexturedParticle {
        private final IAnimatedSprite sprites;

        Ink(ClientWorld world, double x, double y, double z, double dx, double dy, double dz, IAnimatedSprite sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.quadSize = 0.5F;
            this.setColor(0.2F, 0.88F, 0.6F);
            this.lifetime = (int) (6.0D / (Math.random() * 0.8D + 0.2D));
            this.hasPhysics = false;
            this.xd = dx;
            this.yd = dy;
            this.zd = dz;
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
                return;
            }
            this.setSpriteFromAge(this.sprites);
            if (this.age > this.lifetime / 2) {
                this.setAlpha(1.0F - (float) (this.age - this.lifetime / 2) / this.lifetime);
            }
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.92D;
            this.yd *= 0.92D;
            this.zd *= 0.92D;
            if (this.level.getBlockState(new BlockPos(this.x, this.y, this.z)).isAir()) {
                this.yd -= 0.0074D;
            }
        }

        @Override
        public IParticleRenderType getRenderType() {
            return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        public int getLightColor(float partialTicks) {
            return 15728880;
        }
    }

    public static IParticleFactory<BasicParticleType> glowInk(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> new Ink(world, x, y, z, dx, dy, dz, sprites);
    }

    // --- snowflake ---------------------------------------------------------------------------

    private static final class Snowflake extends SpriteTexturedParticle {
        private final IAnimatedSprite sprites;

        Snowflake(ClientWorld world, double x, double y, double z, double dx, double dy, double dz, IAnimatedSprite sprites) {
            super(world, x, y, z);
            this.sprites = sprites;
            this.gravity = 0.225F;
            this.xd = dx + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.yd = dy + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.zd = dz + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.quadSize = 0.1F * (this.random.nextFloat() * this.random.nextFloat() + 1.0F);
            this.lifetime = (int) (16.0D / (this.random.nextFloat() * 0.8D + 0.2D)) + 2;
            this.setColor(0.923F, 0.964F, 0.999F);
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            super.tick();
            this.setSpriteFromAge(this.sprites);
            this.xd *= 0.95D / 0.98D;
            this.yd *= 0.9D / 0.98D;
            this.zd *= 0.95D / 0.98D;
        }

        @Override
        public IParticleRenderType getRenderType() {
            return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }

    public static IParticleFactory<BasicParticleType> snowflake(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> new Snowflake(world, x, y, z, dx, dy, dz, sprites);
    }

    // --- drops -------------------------------------------------------------------------------

    private static class Drop extends SpriteTexturedParticle {
        protected final Fluid fluid;

        Drop(ClientWorld world, double x, double y, double z, Fluid fluid, float gravity, int lifetime) {
            super(world, x, y, z);
            this.fluid = fluid;
            this.setSize(0.01F, 0.01F);
            this.gravity = gravity;
            this.lifetime = lifetime;
        }

        /** Runs once its time is over. */
        protected void onExpire() {
        }

        protected void afterMove() {
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.lifetime-- <= 0) {
                this.remove();
                this.onExpire();
                return;
            }
            this.yd -= this.gravity;
            this.move(this.xd, this.yd, this.zd);
            this.afterMove();
            if (this.removed) {
                return;
            }
            this.xd *= 0.98D;
            this.yd *= 0.98D;
            this.zd *= 0.98D;
            BlockPos pos = new BlockPos(this.x, this.y, this.z);
            FluidState state = this.level.getFluidState(pos);
            if (this.fluid != Fluids.EMPTY && state.getType() == this.fluid && this.y < pos.getY() + state.getHeight(this.level, pos)) {
                this.remove();
            }
        }

        @Override
        public IParticleRenderType getRenderType() {
            return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }

    private static final class HangingDrop extends Drop {
        private final IParticleData falling;

        HangingDrop(ClientWorld world, double x, double y, double z, Fluid fluid, IParticleData falling) {
            super(world, x, y, z, fluid, 0.0012F, 40);
            this.falling = falling;
            this.color();
        }

        private void color() {
            if (this.fluid == Fluids.LAVA) {
                int done = 40 - this.lifetime;
                this.setColor(1.0F, 16.0F / (done + 16), 4.0F / (done + 8));
            } else {
                this.setColor(0.2F, 0.3F, 1.0F);
            }
        }

        @Override
        protected void onExpire() {
            this.level.addParticle(this.falling, this.x, this.y, this.z, this.xd, this.yd, this.zd);
        }

        @Override
        protected void afterMove() {
            this.color();
            this.xd *= 0.02D;
            this.yd *= 0.02D;
            this.zd *= 0.02D;
        }
    }

    private static final class FallingDrop extends Drop {
        private final IParticleData landing;

        FallingDrop(ClientWorld world, double x, double y, double z, Fluid fluid, IParticleData landing) {
            super(world, x, y, z, fluid, 0.06F, (int) (64.0D / (Math.random() * 0.8D + 0.2D)));
            this.landing = landing;
            if (fluid == Fluids.LAVA) {
                this.setColor(1.0F, 0.2857143F, 0.083333336F);
            } else {
                this.setColor(0.2F, 0.3F, 1.0F);
            }
        }

        @Override
        protected void afterMove() {
            if (this.onGround) {
                this.remove();
                this.level.addParticle(this.landing, this.x, this.y, this.z, 0.0D, 0.0D, 0.0D);
                SoundEvent sound = this.fluid == Fluids.LAVA ? ModSounds.POINTED_DRIPSTONE_DRIP_LAVA.get() : ModSounds.POINTED_DRIPSTONE_DRIP_WATER.get();
                this.level.playLocalSound(this.x, this.y, this.z, sound, SoundCategory.BLOCKS, MathHelper.nextFloat(this.random, 0.3F, 1.0F), 1.0F, false);
            }
        }
    }

    public static IParticleFactory<BasicParticleType> dripping(IAnimatedSprite sprites, boolean lava) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            HangingDrop drop = new HangingDrop(world, x, y, z, lava ? Fluids.LAVA : Fluids.WATER,
                    lava ? ModParticles.FALLING_DRIPSTONE_LAVA.get() : ModParticles.FALLING_DRIPSTONE_WATER.get());
            drop.pickSprite(sprites);
            return drop;
        };
    }

    public static IParticleFactory<BasicParticleType> falling(IAnimatedSprite sprites, boolean lava) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            FallingDrop drop = new FallingDrop(world, x, y, z, lava ? Fluids.LAVA : Fluids.WATER, lava ? ParticleTypes.LANDING_LAVA : ParticleTypes.SPLASH);
            drop.pickSprite(sprites);
            return drop;
        };
    }

    // --- spore blossom -----------------------------------------------------------------------

    /** Spores in the air at the same time, as in the vanilla particle limit. */
    private static final int MAX_AIR_SPORES = 1000;
    private static int airSpores;

    private static final class AirSpore extends SpriteTexturedParticle {
        private boolean counted = true;

        AirSpore(ClientWorld world, double x, double y, double z) {
            super(world, x, y - 0.125D, z, 0.0D, -0.8D, 0.0D);
            airSpores++;
            this.setSize(0.01F, 0.01F);
            this.quadSize *= this.random.nextFloat() * 0.6F + 0.6F;
            this.lifetime = MathHelper.nextInt(this.random, 500, 1000);
            this.gravity = 0.01F;
            this.hasPhysics = false;
            this.setColor(0.32F, 0.5F, 0.22F);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
                return;
            }
            this.yd -= 0.04D * this.gravity;
            this.move(this.xd, this.yd, this.zd);
        }

        @Override
        public void remove() {
            super.remove();
            if (this.counted) {
                this.counted = false;
                airSpores--;
            }
        }

        @Override
        public IParticleRenderType getRenderType() {
            return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
        }
    }

    /** Called when the client leaves a world: its particles go away without {@code remove()}. */
    public static void resetCounters() {
        airSpores = 0;
    }

    public static IParticleFactory<BasicParticleType> airSpore(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            if (airSpores >= MAX_AIR_SPORES) {
                return null;
            }
            AirSpore spore = new AirSpore(world, x, y, z);
            spore.pickSprite(sprites);
            return spore;
        };
    }

    public static IParticleFactory<BasicParticleType> fallingSpore(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            Drop drop = new Drop(world, x, y, z, Fluids.EMPTY, 0.005F, (int) (64.0F / MathHelper.nextFloat(world.random, 0.1F, 0.9F))) {
                @Override
                protected void afterMove() {
                    if (this.onGround) {
                        this.remove();
                    }
                }
            };
            drop.setColor(0.32F, 0.5F, 0.22F);
            drop.pickSprite(sprites);
            return drop;
        };
    }
}
