package fr.frostbreker.cavesandcliffs.client;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

/**
 * Renders 1.7.10 Candles (1-4 per block) using Mojang's official candle.png UV layout
 * (pixels 0..2, 6..16) so candles are properly textured instead of sampling transparent pixels.
 */
public class CandleRenderer implements ISimpleBlockRenderingHandler {
    private final int renderId;

    // Vanilla 1.17 candle positions [xMin, zMin, height] in 1/16ths for counts 1..4
    private static final float[][][] LAYOUTS = {
            {{7, 7, 6}},
            {{5, 7, 6}, {9, 6, 5}},
            {{5, 6, 5}, {8, 6, 6}, {7, 9, 3}},
            {{5, 5, 5}, {9, 5, 6}, {5, 8, 3}, {8, 8, 5}}
    };

    public CandleRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        IIcon icon = block.getIcon(0, 0);
        if (icon == null) return;
        Tessellator t = Tessellator.instance;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        GL11.glScalef(1.8F, 1.8F, 1.8F);
        GL11.glTranslatef(-0.22F, -0.15F, -0.22F);
        t.startDrawingQuads();
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);
        drawCandle(t, icon, 0, 0, 0, 7, 7, 6);
        t.draw();
        GL11.glPopMatrix();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        int meta = world.getBlockMetadata(x, y, z);
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, meta);
        if (icon == null) return false;

        Tessellator t = Tessellator.instance;
        t.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);

        int countIdx = Math.max(0, Math.min(3, meta & 3));
        for (float[] c : LAYOUTS[countIdx]) {
            drawCandle(t, icon, x, y, z, c[0], c[1], c[2]);
        }
        return true;
    }

    private static void drawCandle(Tessellator t, IIcon icon, double bx, double by, double bz,
                                   float x0Px, float z0Px, float hPx) {
        double x0 = bx + x0Px / 16.0D;
        double x1 = bx + (x0Px + 2.0D) / 16.0D;
        double y0 = by;
        double y1 = by + hPx / 16.0D;
        double z0 = bz + z0Px / 16.0D;
        double z1 = bz + (z0Px + 2.0D) / 16.0D;

        // Body side UV: (0..2, 14-h..14)
        double u0 = icon.getInterpolatedU(0.0D);
        double u2 = icon.getInterpolatedU(2.0D);
        double vTop = icon.getInterpolatedV(14.0D - hPx);
        double vBot = icon.getInterpolatedV(14.0D);

        // North (-Z)
        t.setNormal(0, 0, -1);
        t.addVertexWithUV(x1, y0, z0, u0, vBot);
        t.addVertexWithUV(x0, y0, z0, u2, vBot);
        t.addVertexWithUV(x0, y1, z0, u2, vTop);
        t.addVertexWithUV(x1, y1, z0, u0, vTop);
        // South (+Z)
        t.setNormal(0, 0, 1);
        t.addVertexWithUV(x0, y0, z1, u0, vBot);
        t.addVertexWithUV(x1, y0, z1, u2, vBot);
        t.addVertexWithUV(x1, y1, z1, u2, vTop);
        t.addVertexWithUV(x0, y1, z1, u0, vTop);
        // West (-X)
        t.setNormal(-1, 0, 0);
        t.addVertexWithUV(x0, y0, z0, u0, vBot);
        t.addVertexWithUV(x0, y0, z1, u2, vBot);
        t.addVertexWithUV(x0, y1, z1, u2, vTop);
        t.addVertexWithUV(x0, y1, z0, u0, vTop);
        // East (+X)
        t.setNormal(1, 0, 0);
        t.addVertexWithUV(x1, y0, z1, u0, vBot);
        t.addVertexWithUV(x1, y0, z0, u2, vBot);
        t.addVertexWithUV(x1, y1, z0, u2, vTop);
        t.addVertexWithUV(x1, y1, z1, u0, vTop);

        // Top face UV: (0..2, 6..8)
        double vt0 = icon.getInterpolatedV(6.0D);
        double vt2 = icon.getInterpolatedV(8.0D);
        t.setNormal(0, 1, 0);
        t.addVertexWithUV(x0, y1, z1, u0, vt2);
        t.addVertexWithUV(x1, y1, z1, u2, vt2);
        t.addVertexWithUV(x1, y1, z0, u2, vt0);
        t.addVertexWithUV(x0, y1, z0, u0, vt0);

        // Bottom face UV: (0..2, 14..16)
        double vb0 = icon.getInterpolatedV(14.0D);
        double vb2 = icon.getInterpolatedV(16.0D);
        t.setNormal(0, -1, 0);
        t.addVertexWithUV(x0, y0, z0, u0, vb0);
        t.addVertexWithUV(x1, y0, z0, u2, vb0);
        t.addVertexWithUV(x1, y0, z1, u2, vb2);
        t.addVertexWithUV(x0, y0, z1, u0, vb2);

        // Wick cross (1px tall at center, UV 0..1, 5..6)
        double wx0 = (x0 + x1) * 0.5D - 0.5D / 16.0D;
        double wx1 = (x0 + x1) * 0.5D + 0.5D / 16.0D;
        double wz0 = (z0 + z1) * 0.5D - 0.5D / 16.0D;
        double wz1 = (z0 + z1) * 0.5D + 0.5D / 16.0D;
        double wy1 = y1 + 1.0D / 16.0D;
        double wu1 = icon.getInterpolatedU(1.0D);
        double wv0 = icon.getInterpolatedV(5.0D);
        double wv1 = icon.getInterpolatedV(6.0D);
        // Diagonal 1 (double-sided)
        t.addVertexWithUV(wx0, y1, wz0, u0, wv1);
        t.addVertexWithUV(wx1, y1, wz1, wu1, wv1);
        t.addVertexWithUV(wx1, wy1, wz1, wu1, wv0);
        t.addVertexWithUV(wx0, wy1, wz0, u0, wv0);
        t.addVertexWithUV(wx0, wy1, wz0, u0, wv0);
        t.addVertexWithUV(wx1, wy1, wz1, wu1, wv0);
        t.addVertexWithUV(wx1, y1, wz1, wu1, wv1);
        t.addVertexWithUV(wx0, y1, wz0, u0, wv1);
        // Diagonal 2 (double-sided)
        t.addVertexWithUV(wx0, y1, wz1, u0, wv1);
        t.addVertexWithUV(wx1, y1, wz0, wu1, wv1);
        t.addVertexWithUV(wx1, wy1, wz0, wu1, wv0);
        t.addVertexWithUV(wx0, wy1, wz1, u0, wv0);
        t.addVertexWithUV(wx0, wy1, wz1, u0, wv0);
        t.addVertexWithUV(wx1, wy1, wz0, wu1, wv0);
        t.addVertexWithUV(wx1, y1, wz0, wu1, wv1);
        t.addVertexWithUV(wx0, y1, wz1, u0, wv1);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
