package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class AxolotlRenderer extends MobRenderer<AxolotlEntity, AxolotlModel> {
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_lucy.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_wild.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_gold.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_cyan.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_blue.png")
    };

    public AxolotlRenderer(EntityRendererManager mgr) {
        super(mgr, new AxolotlModel(), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(AxolotlEntity entity) {
        return TEXTURES[Math.max(0, Math.min(4, entity.getVariant()))];
    }
}
