package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.item.BundleClick;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Mouse;

import java.util.List;

/** Right clicks with bundles in the screens, and the grid of items in the text of a bundle. */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = CavesAndCliffsMod.MOD_ID)
public final class BundleScreen {
    private static final ResourceLocation TEXTURE = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/gui/container/bundle.png");
    private static final int SLOT_W = 18;
    private static final int SLOT_H = 20;
    private static final int LINE_H = 10;
    private static final int RIGHT_BUTTON = 1;
    private static boolean pressed;

    private BundleScreen() {
    }

    @SubscribeEvent
    public static void onMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (Mouse.getEventButton() != RIGHT_BUTTON || !(event.getGui() instanceof GuiContainer)) {
            return;
        }
        if (!Mouse.getEventButtonState()) {
            // The game would take the release of the button for a second click.
            if (pressed) {
                pressed = false;
                event.setCanceled(true);
            }
            return;
        }
        pressed = false;
        GuiContainer gui = (GuiContainer) event.getGui();
        Slot slot = gui.getSlotUnderMouse();
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (slot == null || !BundleClick.applies(slot, player.inventory.getItemStack())) {
            return;
        }
        if (gui instanceof GuiContainerCreative) {
            // This screen has its own container: the client changes the inventory and sends the result.
            if (((GuiContainerCreative) gui).getSelectedTabIndex() != CreativeTabs.INVENTORY.getIndex() && slot.inventory != player.inventory) {
                return;
            }
            BundleClick.click(slot, player);
            player.inventoryContainer.detectAndSendChanges();
        } else {
            BundleClick.click(slot, player);
            new BundleClick(gui.inventorySlots.windowId, slot.slotNumber).sendToServer();
        }
        pressed = true;
        event.setCanceled(true);
    }

    private static int columns(int count) {
        return Math.max(2, (int) Math.ceil(Math.sqrt(count + 1.0D)));
    }

    private static int rows(int count) {
        return (int) Math.ceil((count + 1.0D) / columns(count));
    }

    /** Empty lines after the name keep the place of the grid. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTooltip(ItemTooltipEvent event) {
        List<ItemStack> contents = BundleItem.getContents(event.getItemStack());
        if (!(event.getItemStack().getItem() instanceof BundleItem) || contents.isEmpty()) {
            return;
        }
        List<String> lines = event.getToolTip();
        StringBuilder pad = new StringBuilder();
        while (pad.length() * 4 < columns(contents.size()) * SLOT_W + 2) {
            pad.append(' ');
        }
        int reserved = (rows(contents.size()) * SLOT_H + 4 + LINE_H - 1) / LINE_H;
        for (int i = 0; i < reserved; i++) {
            lines.add(Math.min(1, lines.size()), i == 0 ? pad.toString() : "");
        }
    }

    @SubscribeEvent
    public static void onTooltipText(RenderTooltipEvent.PostText event) {
        ItemStack stack = event.getStack();
        List<ItemStack> contents = BundleItem.getContents(stack);
        if (!(stack.getItem() instanceof BundleItem) || contents.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        int columns = columns(contents.size());
        int cells = columns * rows(contents.size());
        int x = event.getX();
        int y = event.getY() + LINE_H + 2;
        boolean full = BundleItem.getContentWeight(stack) >= BundleItem.MAX_WEIGHT;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.0F, 300.0F);
        GlStateManager.disableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        for (int i = 0; i < cells; i++) {
            Gui.drawModalRectWithCustomSizedTexture(x + i % columns * SLOT_W + 1, y + i / columns * SLOT_H + 1, 0.0F, i >= contents.size() && full ? 40.0F : 0.0F, SLOT_W, SLOT_H, 128.0F, 128.0F);
        }
        GlStateManager.popMatrix();

        RenderItem items = mc.getRenderItem();
        float oldLevel = items.zLevel;
        items.zLevel = 300.0F;
        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < contents.size(); i++) {
            int left = x + i % columns * SLOT_W + 2;
            int top = y + i / columns * SLOT_H + 2;
            items.renderItemAndEffectIntoGUI(contents.get(i), left, top);
            items.renderItemOverlayIntoGUI(event.getFontRenderer(), contents.get(i), left, top, null);
        }
        items.zLevel = oldLevel;
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
    }
}
