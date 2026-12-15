package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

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
        return 15;
    }
}
