package fr.frostbreker.cavesandcliffs.client;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Renders 1.7.10 Amethyst Buds and Clusters as two intersecting diagonal planes oriented
 * along the block's ForgeDirection metadata (UP, DOWN, NORTH, SOUTH, WEST, EAST).
 */
public class OrientedCrossRenderer implements ISimpleBlockRenderingHandler {
    private final int renderId;

    public OrientedCrossRenderer(int renderId) {
        this.renderId = renderId;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        // Rendered as 2D item sprite in inventory (shouldRender3DInInventory = false).
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
        IIcon icon = renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(0, world.getBlockMetadata(x, y, z));
        if (icon == null) return false;

        Tessellator t = Tessellator.instance;
        t.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        t.setColorOpaque_F(1.0F, 1.0F, 1.0F);

        double uMin = icon.getMinU();
        double uMax = icon.getMaxU();
        double vMin = icon.getMinV();
        double vMax = icon.getMaxV();

        ForgeDirection dir = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
        double cx = x + 0.5D;
        double cy = y + 0.5D;
        double cz = z + 0.5D;

        // Two diagonal planes in local space where -Y is base (0.0 -> -0.5) and +Y is tip (1.0 -> +0.5)
        double r = 0.45D;
        drawPlane(t, dir, cx, cy, cz, -r, -0.5D, -r,  r, -0.5D,  r,  r, 0.5D,  r, -r, 0.5D, -r, uMin, uMax, vMin, vMax);
        drawPlane(t, dir, cx, cy, cz, -r, -0.5D,  r,  r, -0.5D, -r,  r, 0.5D, -r, -r, 0.5D,  r, uMin, uMax, vMin, vMax);
        return true;
    }

    private static void drawPlane(Tessellator t, ForgeDirection dir, double cx, double cy, double cz,
                                  double x0, double y0, double z0,
                                  double x1, double y1, double z1,
                                  double x2, double y2, double z2,
                                  double x3, double y3, double z3,
                                  double uMin, double uMax, double vMin, double vMax) {
        // Front face
        addVertex(t, dir, cx, cy, cz, x0, y0, z0, uMin, vMax);
        addVertex(t, dir, cx, cy, cz, x1, y1, z1, uMax, vMax);
        addVertex(t, dir, cx, cy, cz, x2, y2, z2, uMax, vMin);
        addVertex(t, dir, cx, cy, cz, x3, y3, z3, uMin, vMin);
        // Back face (double-sided)
        addVertex(t, dir, cx, cy, cz, x3, y3, z3, uMin, vMin);
        addVertex(t, dir, cx, cy, cz, x2, y2, z2, uMax, vMin);
        addVertex(t, dir, cx, cy, cz, x1, y1, z1, uMax, vMax);
        addVertex(t, dir, cx, cy, cz, x0, y0, z0, uMin, vMax);
    }

    private static void addVertex(Tessellator t, ForgeDirection dir, double cx, double cy, double cz,
                                  double lx, double ly, double lz, double u, double v) {
        double rx, ry, rz;
        switch (dir) {
            case DOWN:  rx = lx;  ry = -ly; rz = -lz; break;
            case NORTH: rx = lx;  ry = lz;  rz = -ly; break;
            case SOUTH: rx = lx;  ry = -lz; rz = ly;  break;
            case WEST:  rx = -ly; ry = lx;  rz = lz;  break;
            case EAST:  rx = ly;  ry = -lx; rz = lz;  break;
            default:    rx = lx;  ry = ly;  rz = lz;  break; // UP
        }
        t.addVertexWithUV(cx + rx, cy + ry, cz + rz, u, v);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
