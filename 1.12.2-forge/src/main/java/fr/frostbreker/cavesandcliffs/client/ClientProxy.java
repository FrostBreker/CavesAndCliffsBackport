package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.CommonProxy;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderSquid;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(Side.CLIENT)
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
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, mgr -> new RenderLiving<EntityAxolotl>(mgr, new ModelAxolotl(), 0.35F) {
            @Override protected ResourceLocation getEntityTexture(EntityAxolotl e) { return AXOLOTL_TEX[Math.max(0, Math.min(4, e.getVariant()))]; }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGlowSquid.class, mgr -> new RenderSquid(mgr) {
            @Override protected ResourceLocation getEntityTexture(EntitySquid e) { return GLOW_SQUID_TEX; }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGoat.class, mgr -> new RenderLiving<EntityGoat>(mgr, new ModelGoat(), 0.6F) {
            @Override protected ResourceLocation getEntityTexture(EntityGoat e) { return GOAT_TEX; }
        });
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : ModItems.ALL_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        EntityPlayer p = event.getEntity();
        if (p != null && p.isHandActive() && p.getActiveItemStack().getItem() == ModItems.SPYGLASS) {
            event.setNewfov(0.1F);
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.isHandActive() && mc.player.getActiveItemStack().getItem() == ModItems.SPYGLASS) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.isHandActive() && mc.player.getActiveItemStack().getItem() == ModItems.SPYGLASS && mc.gameSettings.thirdPersonView == 0) {
            int w = event.getResolution().getScaledWidth();
            int h = event.getResolution().getScaledHeight();
            int size = Math.min(w, h);
            int x0 = (w - size) / 2;
            int y0 = (h - size) / 2;
            Gui.drawRect(0, 0, x0, h, 0xFF000000);
            Gui.drawRect(x0 + size, 0, w, h, 0xFF000000);
            Gui.drawRect(x0, 0, x0 + size, y0, 0xFF000000);
            Gui.drawRect(x0, y0 + size, x0 + size, h, 0xFF000000);
            GlStateManager.enableBlend();
            mc.getTextureManager().bindTexture(SPYGLASS_SCOPE);
            Gui.drawModalRectWithCustomSizedTexture(x0, y0, 0, 0, size, size, size, size);
            GlStateManager.disableBlend();
        }
    }
}
