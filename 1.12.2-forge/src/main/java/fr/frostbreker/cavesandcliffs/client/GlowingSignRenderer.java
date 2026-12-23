package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.event.BlockEvents;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;

import java.util.List;

/** The text of 1.12 is black: when it glows, it has a light outline and full light, as in 1.17. */
class GlowingSignRenderer extends TileEntitySignRenderer {
    private static final int OUTLINE = 0xF0EBCC;

    @Override
    public void render(TileEntitySign sign, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        super.render(sign, x, y, z, partialTicks, destroyStage, alpha);
        if (destroyStage < 0 && BlockEvents.isGlowing(sign)) {
            this.renderGlow(sign, x, y, z);
        }
    }

    private void renderGlow(TileEntitySign sign, double x, double y, double z) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
        if (sign.getBlockType() == Blocks.STANDING_SIGN) {
            GlStateManager.rotate(-sign.getBlockMetadata() * 22.5F, 0.0F, 1.0F, 0.0F);
        } else {
            EnumFacing facing = EnumFacing.byIndex(sign.getBlockMetadata());
            GlStateManager.rotate(facing.getAxis().isHorizontal() ? -facing.getHorizontalAngle() : 0.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
        }
        GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
        GlStateManager.scale(0.010416667F, -0.010416667F, 0.010416667F);
        GlStateManager.depthMask(false);
        GlStateManager.disableLighting();
        float blockLight = OpenGlHelper.lastBrightnessX;
        float skyLight = OpenGlHelper.lastBrightnessY;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        FontRenderer font = this.getFontRenderer();
        for (int line = 0; line < sign.signText.length; line++) {
            ITextComponent component = sign.signText[line];
            if (component == null) {
                continue;
            }
            List<ITextComponent> parts = GuiUtilRenderComponents.splitText(component, 90, font, false, true);
            String text = parts.isEmpty() ? "" : parts.get(0).getFormattedText();
            if (line == sign.lineBeingEdited) {
                text = "> " + text + " <";
            }
            int left = -font.getStringWidth(text) / 2;
            int top = line * 10 - sign.signText.length * 5;
            String plain = TextFormatting.getTextWithoutFormattingCodes(text);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx != 0 || dy != 0) {
                        font.drawString(plain, left + dx, top + dy, OUTLINE);
                    }
                }
            }
            font.drawString(text, left, top, 0);
        }
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, blockLight, skyLight);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
