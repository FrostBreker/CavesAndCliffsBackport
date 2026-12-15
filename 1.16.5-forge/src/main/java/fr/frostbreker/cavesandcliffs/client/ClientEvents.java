package fr.frostbreker.cavesandcliffs.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import fr.frostbreker.cavesandcliffs.event.FreezeEvents;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import net.minecraft.block.Block;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientEvents {
    private static final ResourceLocation SPYGLASS_SCOPE = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/misc/spyglass_scope.png");

    public static void clientSetup(FMLClientSetupEvent event) {
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.AXOLOTL.get(), AxolotlRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.GLOW_SQUID.get(), GlowSquidRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.GOAT.get(), GoatRenderer::new);

        RenderTypeLookup.setRenderLayer(ModBlocks.TINTED_GLASS.get(), RenderType.translucent());
        RenderTypeLookup.setRenderLayer(ModBlocks.SMALL_AMETHYST_BUD.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.MEDIUM_AMETHYST_BUD.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.LARGE_AMETHYST_BUD.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.AMETHYST_CLUSTER.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.AZALEA.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.FLOWERING_AZALEA.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.AZALEA_LEAVES.get(), RenderType.cutoutMipped());
        RenderTypeLookup.setRenderLayer(ModBlocks.FLOWERING_AZALEA_LEAVES.get(), RenderType.cutoutMipped());
        RenderTypeLookup.setRenderLayer(ModBlocks.HANGING_ROOTS.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.SPORE_BLOSSOM.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.BIG_DRIPLEAF.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.SMALL_DRIPLEAF.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.GLOW_LICHEN.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.CAVE_VINES.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.POINTED_DRIPSTONE.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.LIGHTNING_ROD.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.CAVE_VINES_PLANT.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.BIG_DRIPLEAF_STEM.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.POTTED_AZALEA.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.POTTED_FLOWERING_AZALEA.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.CANDLE.get(), RenderType.cutout());
        RenderTypeLookup.setRenderLayer(ModBlocks.CANDLE_CAKE.get(), RenderType.cutout());
        for (RegistryObject<Block> candle : ModBlocks.DYED_CANDLES.values()) {
            RenderTypeLookup.setRenderLayer(candle.get(), RenderType.cutout());
        }
        for (RegistryObject<Block> cake : ModBlocks.DYED_CANDLE_CAKES.values()) {
            RenderTypeLookup.setRenderLayer(cake.get(), RenderType.cutout());
        }

        RenderingRegistry.registerEntityRenderingHandler(ModEntities.GLOW_ITEM_FRAME.get(), GlowItemFrameRenderer::new);

        event.enqueueWork(() -> {
            ItemModelsProperties.register(ModItems.BUNDLE.get(), new ResourceLocation("filled"), (stack, world, entity) -> BundleItem.getFullnessDisplay(stack));
            ItemModelsProperties.register(ModItems.LIGHT.get(), new ResourceLocation("level"), (stack, world, entity) -> {
                CompoundNBT tag = stack.getTagElement("BlockStateTag");
                if (tag != null && tag.contains("level")) {
                    try {
                        return Integer.parseInt(tag.getString("level")) / 16.0F;
                    } catch (NumberFormatException ignored) {
                    }
                }
                return 1.0F;
            });
        });
    }

    /** Glow item frame block models, loaded like the vanilla item frame ones. */
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.addSpecialModel(GlowItemFrameRenderer.FRAME_MODEL);
        ModelLoader.addSpecialModel(GlowItemFrameRenderer.MAP_FRAME_MODEL);
    }

    /** 1.17 {@code small_flame}: the flame particle at half size. */
    public static void registerParticles(ParticleFactoryRegisterEvent event) {
        Minecraft.getInstance().particleEngine.register(ModParticles.SMALL_FLAME.get(), sprites -> {
            FlameParticle.Factory flame = new FlameParticle.Factory(sprites);
            return (type, world, x, y, z, dx, dy, dz) -> {
                Particle particle = flame.createParticle(type, world, x, y, z, dx, dy, dz);
                return particle == null ? null : particle.scale(0.5F);
            };
        });
    }

    private static final ResourceLocation POWDER_SNOW_OUTLINE = new ResourceLocation(CavesAndCliffsMod.MOD_ID, "textures/misc/powder_snow_outline.png");

    /** Vanilla 1.17 freezing overlay, drawn with the frozen fraction as opacity. */
    @SubscribeEvent
    public static void onRenderFreezeOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return;
        float frozen = FreezeEvents.getPercentFrozen(mc.player);
        if (frozen <= 0.0F) return;
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, frozen);
        mc.getTextureManager().bind(POWDER_SNOW_OUTLINE);
        AbstractGui.blit(event.getMatrixStack(), 0, 0, 0, 0, w, h, w, h);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    @SubscribeEvent
    public static void onFovUpdate(FOVUpdateEvent event) {
        PlayerEntity player = event.getEntity();
        if (player != null && player.isUsingItem() && player.getUseItem().getItem() == ModItems.SPYGLASS.get()) {
            event.setNewfov(0.1F);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.isUsingItem() && mc.player.getUseItem().getItem() == ModItems.SPYGLASS.get()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.isUsingItem() && mc.player.getUseItem().getItem() == ModItems.SPYGLASS.get() && mc.options.getCameraType().isFirstPerson()) {
            int w = event.getWindow().getGuiScaledWidth();
            int h = event.getWindow().getGuiScaledHeight();
            int size = Math.min(w, h);
            int x0 = (w - size) / 2;
            int y0 = (h - size) / 2;
            AbstractGui.fill(event.getMatrixStack(), 0, 0, x0, h, 0xFF000000);
            AbstractGui.fill(event.getMatrixStack(), x0 + size, 0, w, h, 0xFF000000);
            AbstractGui.fill(event.getMatrixStack(), x0, 0, x0 + size, y0, 0xFF000000);
            AbstractGui.fill(event.getMatrixStack(), x0, y0 + size, x0 + size, h, 0xFF000000);
            RenderSystem.enableBlend();
            mc.getTextureManager().bind(SPYGLASS_SCOPE);
            AbstractGui.blit(event.getMatrixStack(), x0, y0, 0, 0, size, size, size, size);
            RenderSystem.disableBlend();
        }
    }
}
