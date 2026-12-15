package fr.frostbreker.cavesandcliffs.client;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.CommonProxy;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public class ClientProxy extends CommonProxy {
    private static final ResourceLocation[] AXOLOTL_TEX = new ResourceLocation[]{
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_lucy.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_wild.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_gold.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_cyan.png"),
            new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/axolotl/axolotl_blue.png")
    };
    private static final ResourceLocation GLOW_SQUID_TEX = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/glow_squid.png");
    private static final ResourceLocation GOAT_TEX = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/entity/goat/goat.png");
    private static final ResourceLocation SPYGLASS_SCOPE = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/misc/spyglass_scope.png");

    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, new RenderLiving(new ModelAxolotl(), 0.35F) {
            @Override protected ResourceLocation getEntityTexture(Entity e) {
                return AXOLOTL_TEX[Math.max(0, Math.min(4, ((EntityAxolotl) e).getVariant()))];
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGlowSquid.class, new RenderLiving(new ModelSquid(), 0.7F) {
            @Override protected ResourceLocation getEntityTexture(Entity e) { return GLOW_SQUID_TEX; }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGoat.class, new RenderLiving(new ModelGoat(), 0.6F) {
            @Override protected ResourceLocation getEntityTexture(Entity e) { return GOAT_TEX; }
        });
        int budRenderId = RenderingRegistry.getNextAvailableRenderId();
        fr.frostbreker.cavesandcliffs.block.CaveBlocks.AmethystCluster.renderId = budRenderId;
        RenderingRegistry.registerBlockHandler(new OrientedCrossRenderer(budRenderId));
        int candleRenderId = RenderingRegistry.getNextAvailableRenderId();
        fr.frostbreker.cavesandcliffs.block.CaveBlocks.Candle.renderId = candleRenderId;
        RenderingRegistry.registerBlockHandler(new CandleRenderer(candleRenderId));
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        EntityPlayer p = event.entity;
        if (p != null && p.isUsingItem() && p.getItemInUse() != null && p.getItemInUse().getItem() == ModItems.SPYGLASS) {
            event.newfov = 0.1F;
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.isUsingItem() && mc.thePlayer.getItemInUse() != null && mc.thePlayer.getItemInUse().getItem() == ModItems.SPYGLASS) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HELMET) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.isUsingItem() && mc.thePlayer.getItemInUse() != null && mc.thePlayer.getItemInUse().getItem() == ModItems.SPYGLASS && mc.gameSettings.thirdPersonView == 0) {
            int w = event.resolution.getScaledWidth();
            int h = event.resolution.getScaledHeight();
            int size = Math.min(w, h);
            int x0 = (w - size) / 2;
            int y0 = (h - size) / 2;
            Gui.drawRect(0, 0, x0, h, 0xFF000000);
            Gui.drawRect(x0 + size, 0, w, h, 0xFF000000);
            Gui.drawRect(x0, 0, x0 + size, y0, 0xFF000000);
            Gui.drawRect(x0, y0 + size, x0 + size, h, 0xFF000000);
            GL11.glEnable(GL11.GL_BLEND);
            mc.getTextureManager().bindTexture(SPYGLASS_SCOPE);
            Gui.func_146110_a(x0, y0, 0, 0, size, size, size, size);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }
}
