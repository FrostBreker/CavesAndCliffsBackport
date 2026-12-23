package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The particles of 1.17, with the values of the vanilla game. */
final class CaveParticles {
    private static final int FULL_LIGHT = 15728880;
    /** The places in the vanilla sheet of particles. */
    private static final int FLAME = 48;
    private static final int DROP_FALLING = 112;
    private static final int DROP_HANGING = 113;
    private static final int DROP_LANDED = 114;
    /** Spores in the air at the same time, as in the vanilla particle limit. */
    private static final int MAX_AIR_SPORES = 1000;
    private static int airSpores;
    private static TextureAtlasSprite glow;
    private static final TextureAtlasSprite[] LIGHTS = new TextureAtlasSprite[16];

    private CaveParticles() {
    }

    static void registerSprites(TextureMap map) {
        // The block atlas needs a texture of at least 16x16 pixels.
        glow = map.registerSprite(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "particle/glow_16"));
        for (int level = 0; level < 16; level++) {
            LIGHTS[level] = map.registerSprite(new ResourceLocation(CavesAndCliffsMod.MOD_ID, String.format("item/light_%02d", level)));
        }
    }

    /** Called when the client leaves a world: its particles go away without {@code setExpired()}. */
    static void resetCounters() {
        airSpores = 0;
    }

    @Nullable
    static Particle create(CaveParticle type, World world, double x, double y, double z, double dx, double dy, double dz) {
        switch (type) {
            case GLOW:
                return Glow.glowSquid(world, x, y, z, dx, dy, dz);
            case ELECTRIC_SPARK:
                return new Glow(world, x, y, z, 0.0D, 0.0D, 0.0D).speed(dx * 0.25D, dy * 0.25D, dz * 0.25D).look(1.0F, 0.9F, 1.0F, world.rand.nextInt(2) + 2);
            case SCRAPE:
                Glow scrape = new Glow(world, x, y, z, 0.0D, 0.0D, 0.0D).speed(dx * 0.01D, dy * 0.01D, dz * 0.01D);
                int life = world.rand.nextInt(30) + 10;
                return world.rand.nextBoolean() ? scrape.look(0.29F, 0.58F, 0.51F, life) : scrape.look(0.43F, 0.77F, 0.62F, life);
            case WAX_ON:
                return new Glow(world, x, y, z, 0.0D, 0.0D, 0.0D).speed(dx * 0.005D, dy * 0.01D, dz * 0.005D).look(0.91F, 0.55F, 0.08F, world.rand.nextInt(30) + 10);
            case WAX_OFF:
                return new Glow(world, x, y, z, 0.0D, 0.0D, 0.0D).speed(dx * 0.005D, dy * 0.01D, dz * 0.005D).look(1.0F, 0.9F, 1.0F, world.rand.nextInt(30) + 10);
            case SNOWFLAKE:
                return new Snowflake(world, x, y, z, dx, dy, dz);
            case GLOW_SQUID_INK:
                return new Ink(world, x, y, z, dx, dy, dz);
            case DRIPPING_DRIPSTONE_WATER:
                return new HangingDrop(world, x, y, z, Material.WATER);
            case DRIPPING_DRIPSTONE_LAVA:
                return new HangingDrop(world, x, y, z, Material.LAVA);
            case FALLING_SPORE_BLOSSOM:
                return new FallingSpore(world, x, y, z);
            case SPORE_BLOSSOM_AIR:
                return airSpores >= MAX_AIR_SPORES ? null : new AirSpore(world, x, y, z);
            case SMALL_FLAME:
                return new SmallFlame(world, x, y, z, dx, dy, dz);
            default:
                return null;
        }
    }

    static Particle lightMarker(World world, BlockPos pos, int level) {
        return new LightMarker(world, pos, level);
    }

    private static int brighten(int light, float life) {
        int block = Math.min(240, (light & 255) + (int) (MathHelper.clamp(life, 0.0F, 1.0F) * 240.0F));
        return block | (light >> 16 & 255) << 16;
    }

    /** The picture goes from the full cloud to the small dot. */
    private static int cloud(int age, int maxAge) {
        return 7 - Math.min(7, age * 8 / Math.max(1, maxAge));
    }

    /** Glow squid, electric spark, wax and scraped copper. */
    private static final class Glow extends Particle {
        Glow(World world, double x, double y, double z, double dx, double dy, double dz) {
            super(world, x, y, z, dx, dy, dz);
            this.particleScale *= 0.75F;
            this.canCollide = false;
            this.setParticleTexture(glow);
        }

        static Particle glowSquid(World world, double x, double y, double z, double dx, double dy, double dz) {
            Glow particle = new Glow(world, x, y, z, 0.5D - world.rand.nextDouble(), dy, 0.5D - world.rand.nextDouble());
            particle.motionY *= 0.2D;
            if (dx == 0.0D && dz == 0.0D) {
                particle.motionX *= 0.1D;
                particle.motionZ *= 0.1D;
            }
            int life = (int) (8.0D / (world.rand.nextDouble() * 0.8D + 0.2D));
            return world.rand.nextBoolean() ? particle.look(0.6F, 1.0F, 0.8F, life) : particle.look(0.08F, 0.4F, 0.4F, life);
        }

        Glow speed(double dx, double dy, double dz) {
            this.motionX = dx;
            this.motionY = dy;
            this.motionZ = dz;
            return this;
        }

        Glow look(float red, float green, float blue, int life) {
            this.setRBGColorF(red, green, blue);
            this.particleMaxAge = life;
            return this;
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= this.particleMaxAge) {
                this.setExpired();
                return;
            }
            this.move(this.motionX, this.motionY, this.motionZ);
            if (this.posY == this.prevPosY) {
                this.motionX *= 1.1D;
                this.motionZ *= 1.1D;
            }
            this.motionX *= 0.96D;
            this.motionY *= 0.96D;
            this.motionZ *= 0.96D;
        }

        @Override
        public int getFXLayer() {
            return 1;
        }

        @Override
        public int getBrightnessForRender(float partialTicks) {
            return brighten(super.getBrightnessForRender(partialTicks), (this.particleAge + partialTicks) / this.particleMaxAge);
        }
    }

    private static final class Ink extends Particle {
        Ink(World world, double x, double y, double z, double dx, double dy, double dz) {
            super(world, x, y, z);
            this.particleScale = 5.0F;
            this.setRBGColorF(0.2F, 0.88F, 0.6F);
            this.particleMaxAge = (int) (6.0D / (Math.random() * 0.8D + 0.2D));
            this.canCollide = false;
            this.motionX = dx;
            this.motionY = dy;
            this.motionZ = dz;
            this.setParticleTextureIndex(7);
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= this.particleMaxAge) {
                this.setExpired();
                return;
            }
            this.setParticleTextureIndex(cloud(this.particleAge, this.particleMaxAge));
            if (this.particleAge > this.particleMaxAge / 2) {
                this.setAlphaF(1.0F - (float) (this.particleAge - this.particleMaxAge / 2) / this.particleMaxAge);
            }
            this.move(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.92D;
            this.motionY *= 0.92D;
            this.motionZ *= 0.92D;
            if (this.world.isAirBlock(new BlockPos(this.posX, this.posY, this.posZ))) {
                this.motionY -= 0.0074D;
            }
        }

        @Override
        public int getBrightnessForRender(float partialTicks) {
            return FULL_LIGHT;
        }
    }

    private static final class Snowflake extends Particle {
        Snowflake(World world, double x, double y, double z, double dx, double dy, double dz) {
            super(world, x, y, z);
            this.particleGravity = 0.225F;
            this.motionX = dx + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.motionY = dy + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.motionZ = dz + (Math.random() * 2.0D - 1.0D) * 0.05D;
            this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() + 1.0F;
            this.particleMaxAge = (int) (16.0D / (this.rand.nextFloat() * 0.8D + 0.2D)) + 2;
            this.setRBGColorF(0.923F, 0.964F, 0.999F);
            this.setParticleTextureIndex(7);
        }

        @Override
        public void onUpdate() {
            super.onUpdate();
            this.setParticleTextureIndex(cloud(this.particleAge, this.particleMaxAge));
            this.motionX *= 0.95D / 0.98D;
            this.motionY *= 0.9D / 0.98D;
            this.motionZ *= 0.95D / 0.98D;
        }
    }

    private static class Drop extends Particle {
        @Nullable
        final Material fluid;

        Drop(World world, double x, double y, double z, @Nullable Material fluid, float gravity, int life, int texture) {
            super(world, x, y, z);
            this.fluid = fluid;
            this.setSize(0.01F, 0.01F);
            this.particleGravity = gravity;
            this.particleMaxAge = life;
            this.setParticleTextureIndex(texture);
        }

        /** Runs once its time is over. */
        void onExpire() {
        }

        void afterMove() {
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleMaxAge-- <= 0) {
                this.setExpired();
                this.onExpire();
                return;
            }
            this.motionY -= this.particleGravity;
            this.move(this.motionX, this.motionY, this.motionZ);
            this.afterMove();
            if (this.isExpired) {
                return;
            }
            this.motionX *= 0.98D;
            this.motionY *= 0.98D;
            this.motionZ *= 0.98D;
            BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);
            IBlockState state = this.world.getBlockState(pos);
            if (this.fluid != null && state.getMaterial() == this.fluid && state.getBlock() instanceof BlockLiquid
                    && this.posY < pos.getY() + 1.0D - BlockLiquid.getLiquidHeightPercent(state.getValue(BlockLiquid.LEVEL))) {
                this.setExpired();
            }
        }

        void lavaOrWater() {
            if (this.fluid == Material.LAVA) {
                this.setRBGColorF(1.0F, 0.2857143F, 0.083333336F);
            } else {
                this.setRBGColorF(0.2F, 0.3F, 1.0F);
            }
        }
    }

    private static final class HangingDrop extends Drop {
        HangingDrop(World world, double x, double y, double z, Material fluid) {
            super(world, x, y, z, fluid, 0.0012F, 40, DROP_HANGING);
            this.color();
        }

        private void color() {
            this.lavaOrWater();
            if (this.fluid == Material.LAVA) {
                int done = 40 - this.particleMaxAge;
                this.setRBGColorF(1.0F, 16.0F / (done + 16), 4.0F / (done + 8));
            }
        }

        @Override
        void onExpire() {
            FallingDrop drop = new FallingDrop(this.world, this.posX, this.posY, this.posZ, this.fluid);
            Minecraft.getMinecraft().effectRenderer.addEffect(drop);
        }

        @Override
        void afterMove() {
            this.color();
            this.motionX *= 0.02D;
            this.motionY *= 0.02D;
            this.motionZ *= 0.02D;
        }
    }

    private static final class FallingDrop extends Drop {
        FallingDrop(World world, double x, double y, double z, Material fluid) {
            super(world, x, y, z, fluid, 0.06F, (int) (64.0D / (Math.random() * 0.8D + 0.2D)), DROP_FALLING);
            this.lavaOrWater();
        }

        @Override
        void afterMove() {
            if (!this.onGround) {
                return;
            }
            this.setExpired();
            boolean lava = this.fluid == Material.LAVA;
            if (lava) {
                Drop landed = new Drop(this.world, this.posX, this.posY, this.posZ, null, 0.06F, (int) (16.0D / (Math.random() * 0.8D + 0.2D)), DROP_LANDED);
                landed.setRBGColorF(1.0F, 0.2857143F, 0.083333336F);
                Minecraft.getMinecraft().effectRenderer.addEffect(landed);
            } else {
                this.world.spawnParticle(EnumParticleTypes.WATER_SPLASH, this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
            }
            this.world.playSound(this.posX, this.posY, this.posZ, lava ? ModSounds.POINTED_DRIPSTONE_DRIP_LAVA : ModSounds.POINTED_DRIPSTONE_DRIP_WATER, SoundCategory.BLOCKS,
                    0.3F + this.rand.nextFloat() * 0.7F, 1.0F, false);
        }
    }

    private static final class FallingSpore extends Drop {
        FallingSpore(World world, double x, double y, double z) {
            super(world, x, y, z, null, 0.005F, (int) (64.0F / (0.1F + world.rand.nextFloat() * 0.8F)), DROP_FALLING);
            this.setRBGColorF(0.32F, 0.5F, 0.22F);
        }

        @Override
        void afterMove() {
            if (this.onGround) {
                this.setExpired();
            }
        }
    }

    private static final class AirSpore extends Particle {
        private boolean counted = true;

        AirSpore(World world, double x, double y, double z) {
            super(world, x, y - 0.125D, z, 0.0D, -0.8D, 0.0D);
            airSpores++;
            this.setSize(0.01F, 0.01F);
            this.particleScale *= this.rand.nextFloat() * 0.6F + 0.6F;
            this.particleMaxAge = MathHelper.getInt(this.rand, 500, 1000);
            this.particleGravity = 0.01F;
            this.canCollide = false;
            this.setRBGColorF(0.32F, 0.5F, 0.22F);
            this.setParticleTextureIndex(DROP_FALLING);
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= this.particleMaxAge) {
                this.setExpired();
                return;
            }
            this.motionY -= 0.04D * this.particleGravity;
            this.move(this.motionX, this.motionY, this.motionZ);
        }

        @Override
        public void setExpired() {
            super.setExpired();
            if (this.counted) {
                this.counted = false;
                airSpores--;
            }
        }
    }

    /** The flame of a torch at half the size. */
    private static final class SmallFlame extends Particle {
        private final float size;

        SmallFlame(World world, double x, double y, double z, double dx, double dy, double dz) {
            super(world, x, y, z, dx, dy, dz);
            this.motionX = this.motionX * 0.01D + dx;
            this.motionY = this.motionY * 0.01D + dy;
            this.motionZ = this.motionZ * 0.01D + dz;
            this.posX += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
            this.posY += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
            this.posZ += (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
            this.size = this.particleScale * 0.5F;
            this.particleMaxAge = (int) (8.0D / (Math.random() * 0.8D + 0.2D)) + 4;
            this.canCollide = false;
            this.setParticleTextureIndex(FLAME);
        }

        @Override
        public void renderParticle(BufferBuilder buffer, Entity viewer, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
            float life = (this.particleAge + partialTicks) / this.particleMaxAge;
            this.particleScale = this.size * (1.0F - life * life * 0.5F);
            super.renderParticle(buffer, viewer, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
        }

        @Override
        public int getBrightnessForRender(float partialTicks) {
            return brighten(super.getBrightnessForRender(partialTicks), (this.particleAge + partialTicks) / this.particleMaxAge);
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= this.particleMaxAge) {
                this.setExpired();
                return;
            }
            this.move(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.96D;
            this.motionY *= 0.96D;
            this.motionZ *= 0.96D;
        }
    }

    private static final class LightMarker extends Particle {
        LightMarker(World world, BlockPos pos, int level) {
            super(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
            this.particleGravity = 0.0F;
            this.particleMaxAge = 80;
            this.canCollide = false;
            this.particleScale = 5.0F;
            this.setParticleTexture(LIGHTS[MathHelper.clamp(level, 0, 15)]);
        }

        @Override
        public int getFXLayer() {
            return 1;
        }
    }
}
