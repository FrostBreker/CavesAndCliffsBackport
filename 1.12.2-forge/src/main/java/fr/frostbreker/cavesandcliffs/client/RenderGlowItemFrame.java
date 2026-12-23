package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderItemFrame;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.common.MinecraftForge;

/** The frame has at least 5 of light, and its item is always at full light. */
class RenderGlowItemFrame extends RenderItemFrame {
    private static final ResourceLocation MAP_BACKGROUND = new ResourceLocation("textures/map/map_background.png");
    /** A block state file without a block: there is no item model of this name, so the game reads the file. */
    static final ModelResourceLocation FRAME = new ModelResourceLocation(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "glow_item_frame_entity"), "normal");
    static final ModelResourceLocation MAP_FRAME = new ModelResourceLocation(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "glow_item_frame_entity"), "map");
    private final Minecraft mc = Minecraft.getMinecraft();
    private final RenderItem items;

    RenderGlowItemFrame(RenderManager manager) {
        super(manager, Minecraft.getMinecraft().getRenderItem());
        this.items = Minecraft.getMinecraft().getRenderItem();
    }

    @Override
    public void doRender(EntityItemFrame frame, double x, double y, double z, float yaw, float partialTicks) {
        int light = frame.getBrightnessForRender();
        int block = Math.max(80, light & 0xFFFF);
        int sky = light >> 16 & 0xFFFF;
        ItemStack stack = frame.getDisplayedItem();
        boolean map = stack.getItem() instanceof ItemMap;
        BlockPos pos = frame.getHangingPosition();

        GlStateManager.pushMatrix();
        GlStateManager.translate(pos.getX() - frame.posX + x + 0.5D, pos.getY() - frame.posY + y + 0.5D, pos.getZ() - frame.posZ + z + 0.5D);
        GlStateManager.rotate(180.0F - frame.rotationYaw, 0.0F, 1.0F, 0.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, block, sky);
        this.renderManager.renderEngine.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        BlockRendererDispatcher blocks = this.mc.getBlockRendererDispatcher();
        IBakedModel model = blocks.getBlockModelShapes().getModelManager().getModel(map ? MAP_FRAME : FRAME);
        GlStateManager.pushMatrix();
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        if (this.renderOutlines) {
            GlStateManager.enableColorMaterial();
            GlStateManager.enableOutlineMode(this.getTeamColor(frame));
        }
        blocks.getBlockModelRenderer().renderModelBrightnessColor(model, 1.0F, 1.0F, 1.0F, 1.0F);
        if (this.renderOutlines) {
            GlStateManager.disableOutlineMode();
            GlStateManager.disableColorMaterial();
        }
        GlStateManager.popMatrix();

        if (!stack.isEmpty()) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GlStateManager.translate(0.0F, 0.0F, 0.4375F);
            this.drawItem(frame, stack, map);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light & 0xFFFF, sky);
        }
        GlStateManager.popMatrix();
        this.renderName(frame, x + frame.facingDirection.getXOffset() * 0.3F, y - 0.25D, z + frame.facingDirection.getZOffset() * 0.3F);
    }

    private void drawItem(EntityItemFrame frame, ItemStack stack, boolean map) {
        GlStateManager.disableLighting();
        int rotation = map ? frame.getRotation() % 4 * 2 : frame.getRotation();
        GlStateManager.rotate(rotation * 45.0F, 0.0F, 0.0F, 1.0F);
        if (!MinecraftForge.EVENT_BUS.post(new RenderItemInFrameEvent(frame, this))) {
            if (map) {
                this.renderManager.renderEngine.bindTexture(MAP_BACKGROUND);
                GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.scale(0.0078125F, 0.0078125F, 0.0078125F);
                GlStateManager.translate(-64.0F, -64.0F, -1.0F);
                MapData data = ((ItemMap) stack.getItem()).getMapData(stack, frame.world);
                if (data != null) {
                    this.mc.entityRenderer.getMapItemRenderer().renderMap(data, true);
                }
            } else {
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
                GlStateManager.pushAttrib();
                RenderHelper.enableStandardItemLighting();
                this.items.renderItem(stack, ItemCameraTransforms.TransformType.FIXED);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.popAttrib();
            }
        }
        GlStateManager.enableLighting();
    }
}
