package fr.frostbreker.cavesandcliffs.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.item.ItemFrameEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.common.MinecraftForge;

/** The 1.16.5 item frame renderer with the 1.17 glow frame models and lighting. */
public class GlowItemFrameRenderer extends ItemFrameRenderer {
    public static final ResourceLocation FRAME_MODEL = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "block/glow_item_frame");
    public static final ResourceLocation MAP_FRAME_MODEL = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "block/glow_item_frame_map");
    /** Vanilla 1.17 light for the framed item of a glow frame. */
    private static final int GLOW_LIGHT = 15728850;
    private final Minecraft minecraft = Minecraft.getInstance();
    private final ItemRenderer itemRenderer;

    public GlowItemFrameRenderer(EntityRendererManager manager) {
        super(manager, Minecraft.getInstance().getItemRenderer());
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
    }

    @Override
    protected int getBlockLightLevel(ItemFrameEntity entity, BlockPos pos) {
        return Math.max(5, super.getBlockLightLevel(entity, pos));
    }

    @Override
    public void render(ItemFrameEntity entity, float yaw, float partialTicks, MatrixStack ms, IRenderTypeBuffer buffer, int light) {
        if (this.shouldShowName(entity)) {
            this.renderNameTag(entity, entity.getDisplayName(), ms, buffer, light);
        }
        ms.pushPose();
        Direction direction = entity.getDirection();
        Vector3d offset = this.getRenderOffset(entity, partialTicks);
        ms.translate(-offset.x(), -offset.y(), -offset.z());
        ms.translate(direction.getStepX() * 0.46875D, direction.getStepY() * 0.46875D, direction.getStepZ() * 0.46875D);
        ms.mulPose(Vector3f.XP.rotationDegrees(entity.xRot));
        ms.mulPose(Vector3f.YP.rotationDegrees(180.0F - entity.yRot));
        boolean invisible = entity.isInvisible();
        ItemStack stack = entity.getItem();
        if (!invisible) {
            BlockRendererDispatcher blocks = this.minecraft.getBlockRenderer();
            ResourceLocation model = stack.getItem() instanceof FilledMapItem ? MAP_FRAME_MODEL : FRAME_MODEL;
            ms.pushPose();
            ms.translate(-0.5D, -0.5D, -0.5D);
            blocks.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(Atlases.solidBlockSheet()), null,
                    blocks.getBlockModelShaper().getModelManager().getModel(model), 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY);
            ms.popPose();
        }
        if (!stack.isEmpty()) {
            boolean map = stack.getItem() instanceof FilledMapItem;
            ms.translate(0.0D, 0.0D, invisible ? 0.5D : 0.4375D);
            int rotation = map ? entity.getRotation() % 4 * 2 : entity.getRotation();
            ms.mulPose(Vector3f.ZP.rotationDegrees(rotation * 360.0F / 8.0F));
            if (!MinecraftForge.EVENT_BUS.post(new RenderItemInFrameEvent(entity, this, ms, buffer, GLOW_LIGHT))) {
                if (map) {
                    ms.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
                    ms.scale(0.0078125F, 0.0078125F, 0.0078125F);
                    ms.translate(-64.0D, -64.0D, 0.0D);
                    MapData data = FilledMapItem.getOrCreateSavedData(stack, entity.level);
                    ms.translate(0.0D, 0.0D, -1.0D);
                    if (data != null) {
                        this.minecraft.gameRenderer.getMapRenderer().render(ms, buffer, data, true, GLOW_LIGHT);
                    }
                } else {
                    ms.scale(0.5F, 0.5F, 0.5F);
                    this.itemRenderer.renderStatic(stack, ItemCameraTransforms.TransformType.FIXED, GLOW_LIGHT, OverlayTexture.NO_OVERLAY, ms, buffer);
                }
            }
        }
        ms.popPose();
    }
}
