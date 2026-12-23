package fr.frostbreker.cavesandcliffs.client.particle;

import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Vanilla 1.17 glow particle: glow squid, waxing, scraping and electric sparks. It gets brighter with age. */
@OnlyIn(Dist.CLIENT)
public class GlowParticle extends SpriteTexturedParticle {
    private final IAnimatedSprite sprites;

    private GlowParticle(ClientWorld world, double x, double y, double z, double dx, double dy, double dz, IAnimatedSprite sprites) {
        super(world, x, y, z, dx, dy, dz);
        this.sprites = sprites;
        this.quadSize *= 0.75F;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    private GlowParticle speed(double dx, double dy, double dz) {
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
        return this;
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
        this.move(this.xd, this.yd, this.zd);
        if (this.y == this.yo) {
            this.xd *= 1.1D;
            this.zd *= 1.1D;
        }
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public int getLightColor(float partialTicks) {
        float life = MathHelper.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
        int light = super.getLightColor(partialTicks);
        int block = Math.min(240, (light & 255) + (int) (life * 240.0F));
        return block | (light >> 16 & 255) << 16;
    }

    public static IParticleFactory<BasicParticleType> glowSquid(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            GlowParticle particle = new GlowParticle(world, x, y, z, 0.5D - world.random.nextDouble(), dy, 0.5D - world.random.nextDouble(), sprites);
            if (world.random.nextBoolean()) {
                particle.setColor(0.6F, 1.0F, 0.8F);
            } else {
                particle.setColor(0.08F, 0.4F, 0.4F);
            }
            particle.yd *= 0.2D;
            if (dx == 0.0D && dz == 0.0D) {
                particle.xd *= 0.1D;
                particle.zd *= 0.1D;
            }
            particle.setLifetime((int) (8.0D / (world.random.nextDouble() * 0.8D + 0.2D)));
            return particle;
        };
    }

    public static IParticleFactory<BasicParticleType> electricSpark(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            GlowParticle particle = new GlowParticle(world, x, y, z, 0.0D, 0.0D, 0.0D, sprites).speed(dx * 0.25D, dy * 0.25D, dz * 0.25D);
            particle.setColor(1.0F, 0.9F, 1.0F);
            particle.setLifetime(world.random.nextInt(2) + 2);
            return particle;
        };
    }

    public static IParticleFactory<BasicParticleType> scrape(IAnimatedSprite sprites) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            GlowParticle particle = new GlowParticle(world, x, y, z, 0.0D, 0.0D, 0.0D, sprites).speed(dx * 0.01D, dy * 0.01D, dz * 0.01D);
            if (world.random.nextBoolean()) {
                particle.setColor(0.29F, 0.58F, 0.51F);
            } else {
                particle.setColor(0.43F, 0.77F, 0.62F);
            }
            particle.setLifetime(world.random.nextInt(30) + 10);
            return particle;
        };
    }

    public static IParticleFactory<BasicParticleType> wax(IAnimatedSprite sprites, float r, float g, float b) {
        return (type, world, x, y, z, dx, dy, dz) -> {
            GlowParticle particle = new GlowParticle(world, x, y, z, 0.0D, 0.0D, 0.0D, sprites).speed(dx * 0.005D, dy * 0.01D, dz * 0.005D);
            particle.setColor(r, g, b);
            particle.setLifetime(world.random.nextInt(30) + 10);
            return particle;
        };
    }
}
