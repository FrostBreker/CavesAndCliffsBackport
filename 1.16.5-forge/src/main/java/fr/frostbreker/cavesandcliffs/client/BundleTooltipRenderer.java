package fr.frostbreker.cavesandcliffs.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * Vanilla 1.17 {@code ClientBundleTooltip}: a grid of the bundle's items under the tooltip text.
 * Space is reserved with blank tooltip lines, then the grid is drawn after the text.
 */
public final class BundleTooltipRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/gui/container/bundle.png");
    private static final int SLOT_W = 18;
    private static final int SLOT_H = 20;
    private static final int LINE_H = 10;

    private BundleTooltipRenderer() {
    }

    private static int gridX(int count) {
        return Math.max(2, (int) Math.ceil(Math.sqrt(count + 1.0D)));
    }

    private static int gridY(int count) {
        return (int) Math.ceil((count + 1.0D) / gridX(count));
    }

    private static int reservedLines(int count) {
        return (gridY(count) * SLOT_H + 4 + LINE_H - 1) / LINE_H;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BundleItem)) return;
        List<ItemStack> contents = BundleItem.getContents(stack);
        if (contents.isEmpty()) return;
        List<ITextComponent> lines = event.getToolTip();
        int insertAt = Math.min(1, lines.size());
        int widthPx = gridX(contents.size()) * SLOT_W + 2;
        StringBuilder pad = new StringBuilder();
        while (pad.length() * 4 < widthPx) pad.append(' ');
        for (int i = 0; i < reservedLines(contents.size()); i++) {
            lines.add(insertAt, new StringTextComponent(i == 0 ? pad.toString() : ""));
        }
    }

    @SubscribeEvent
    public static void onPostText(RenderTooltipEvent.PostText event) {
        ItemStack stack = event.getStack();
        if (!(stack.getItem() instanceof BundleItem)) return;
        List<ItemStack> contents = BundleItem.getContents(stack);
        if (contents.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MatrixStack ms = event.getMatrixStack();
        int columns = gridX(contents.size());
        int rows = gridY(contents.size());
        // The reserved lines start right after the title line (title + 2 px gap).
        int x = event.getX();
        int y = event.getY() + LINE_H + 2;
        boolean full = BundleItem.getContentWeight(stack) >= BundleItem.MAX_WEIGHT;

        ms.pushPose();
        ms.translate(0, 0, 400);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bind(TEXTURE);
        int index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                int sx = x + c * SLOT_W + 1;
                int sy = y + r * SLOT_H + 1;
                boolean blocked = index >= contents.size() && full;
                AbstractGui.blit(ms, sx, sy, 0, 0, blocked ? 40 : 0, SLOT_W, SLOT_H, 128, 128);
                index++;
            }
        }
        ms.popPose();

        ItemRenderer items = mc.getItemRenderer();
        float oldOffset = items.blitOffset;
        items.blitOffset = 400.0F;
        index = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (index < contents.size()) {
                    ItemStack item = contents.get(index);
                    int ix = x + c * SLOT_W + 2;
                    int iy = y + r * SLOT_H + 2;
                    items.renderAndDecorateItem(item, ix, iy);
                    items.renderGuiItemDecorations(event.getFontRenderer(), item, ix, iy);
                }
                index++;
            }
        }
        items.blitOffset = oldOffset;
    }
}
