package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class GoatRenderer extends MobRenderer<GoatEntity, GoatModel> {
    private static final ResourceLocation TEX = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/goat/goat.png");

    public GoatRenderer(EntityRendererManager mgr) {
        super(mgr, new GoatModel(), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(GoatEntity entity) {
        return TEX;
    }
}
