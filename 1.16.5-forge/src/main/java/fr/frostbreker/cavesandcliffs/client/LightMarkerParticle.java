package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Vanilla 1.17 {@code block_marker} particle for light blocks: the light item icon, 80 ticks, no motion. */
@OnlyIn(Dist.CLIENT)
public class LightMarkerParticle extends SpriteTexturedParticle {
    private LightMarkerParticle(ClientWorld world, double x, double y, double z, TextureAtlasSprite sprite) {
        super(world, x, y, z);
        this.setSprite(sprite);
        this.gravity = 0.0F;
        this.lifetime = 80;
        this.hasPhysics = false;
        this.quadSize = 0.5F;
        this.xd = 0.0D;
        this.yd = 0.0D;
        this.zd = 0.0D;
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.TERRAIN_SHEET;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return 0.5F;
    }

    public static void spawn(World world, BlockPos pos, int level) {
        if (!(world instanceof ClientWorld)) return;
        String name = String.format("item/light_%02d", level);
        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(AtlasTexture.LOCATION_BLOCKS)
                .getSprite(new ResourceLocation(CavesAndCliffsMod.MOD_ID, name));
        Minecraft.getInstance().particleEngine.add(new LightMarkerParticle((ClientWorld) world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, sprite));
    }
}
