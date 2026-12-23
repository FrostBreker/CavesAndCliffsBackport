package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.GlowSquidEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class GlowSquidRenderer extends SquidRenderer {
    private static final ResourceLocation TEX = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/glow_squid.png");

    public GlowSquidRenderer(EntityRendererManager mgr) {
        super(mgr);
    }

    @Override
    public ResourceLocation getTextureLocation(SquidEntity entity) {
        return TEX;
    }

    @Override
    protected int getBlockLightLevel(SquidEntity entity, BlockPos pos) {
        int dark = entity instanceof GlowSquidEntity ? ((GlowSquidEntity) entity).getDarkTicksRemaining() : 0;
        int glow = (int) MathHelper.clampedLerp(0.0D, 15.0D, 1.0D - dark / 10.0D);
        return glow == 15 ? 15 : Math.max(glow, super.getBlockLightLevel(entity, pos));
    }
}
