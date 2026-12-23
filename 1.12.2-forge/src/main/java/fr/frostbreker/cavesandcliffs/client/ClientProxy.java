package fr.frostbreker.cavesandcliffs.client;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.CommonProxy;
import fr.frostbreker.cavesandcliffs.block.CaveVines;
import fr.frostbreker.cavesandcliffs.block.Light;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityFallingStalactite;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowItemFrame;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.event.Freezing;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockWall;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.client.renderer.entity.RenderFallingBlock;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderSquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.function.Consumer;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = CavesAndCliffsMod.MOD_ID)
public class ClientProxy extends CommonProxy {
    private static final String[] AXOLOTL_VARIANTS = {"lucy", "wild", "gold", "cyan", "blue"};
    private static final ResourceLocation[] AXOLOTL_TEXTURES = new ResourceLocation[AXOLOTL_VARIANTS.length];
    private static final ResourceLocation GLOW_SQUID_TEXTURE = location("textures/entity/glow_squid.png");
    private static final ResourceLocation GOAT_TEXTURE = location("textures/entity/goat/goat.png");
    private static final ResourceLocation SPYGLASS_SCOPE = location("textures/misc/spyglass_scope.png");
    private static final ResourceLocation POWDER_SNOW_OUTLINE = location("textures/misc/powder_snow_outline.png");

    static {
        for (int i = 0; i < AXOLOTL_VARIANTS.length; i++) {
            AXOLOTL_TEXTURES[i] = location("textures/entity/axolotl/axolotl_" + AXOLOTL_VARIANTS[i] + ".png");
        }
    }

    private static ResourceLocation location(String path) {
        return new ResourceLocation(CavesAndCliffsMod.MOD_ID, path);
    }

    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, manager -> new RenderLiving<EntityAxolotl>(manager, new ModelAxolotl(), 0.35F) {
            @Override
            protected ResourceLocation getEntityTexture(EntityAxolotl axolotl) {
                return AXOLOTL_TEXTURES[MathHelper.clamp(axolotl.getVariant(), 0, AXOLOTL_TEXTURES.length - 1)];
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGlowSquid.class, manager -> new RenderSquid(manager) {
            @Override
            protected ResourceLocation getEntityTexture(EntitySquid squid) {
                return GLOW_SQUID_TEXTURE;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGoat.class, manager -> new RenderLiving<EntityGoat>(manager, new ModelGoat(), 0.7F) {
            @Override
            protected ResourceLocation getEntityTexture(EntityGoat goat) {
                return GOAT_TEXTURE;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityGlowItemFrame.class, RenderGlowItemFrame::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFallingStalactite.class, RenderFallingBlock::new);
    }

    @Override
    public void init() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySign.class, new GlowingSignRenderer());
    }

    /** As in the vanilla game: nothing beyond 32 blocks, and the option for particles counts. */
    @Override
    public void spawnParticle(CaveParticle type, World world, double x, double y, double z, double dx, double dy, double dz) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity viewer = mc.getRenderViewEntity();
        int setting = mc.gameSettings.particleSetting;
        if (viewer == null || setting > 1 || setting == 1 && world.rand.nextInt(3) == 0 || viewer.getDistanceSq(x, y, z) > 1024.0D) {
            return;
        }
        Particle particle = CaveParticles.create(type, world, x, y, z, dx, dy, dz);
        if (particle != null) {
            mc.effectRenderer.addEffect(particle);
        }
    }

    @Override
    public void showLightMarker(World world, BlockPos pos, int level) {
        Minecraft.getMinecraft().effectRenderer.addEffect(CaveParticles.lightMarker(world, pos, level));
    }

    @Override
    public void runOnClient(Consumer<World> action) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world != null) {
                action.accept(mc.world);
            }
        });
    }

    @SubscribeEvent
    public static void onStitch(TextureStitchEvent.Pre event) {
        CaveParticles.registerSprites(event.getMap());
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.getWorld().isRemote) {
            CaveParticles.resetCounters();
        }
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Block block : ModBlocks.ALL_BLOCKS) {
            if (block instanceof BlockWall) {
                ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(BlockWall.VARIANT).build());
            } else if (block instanceof BlockLeaves) {
                ModelLoader.setCustomStateMapper(block, new StateMap.Builder().ignore(BlockLeaves.CHECK_DECAY, BlockLeaves.DECAYABLE).build());
            }
        }
        ModelLoader.setCustomStateMapper(ModBlocks.CAVE_VINES, new StateMap.Builder().ignore(CaveVines.Head.AGE).build());
        ModelLoader.setCustomStateMapper(ModBlocks.LIGHT, new StateMap.Builder().ignore(Light.LEVEL).build());
        for (Item item : ModItems.ALL_ITEMS) {
            if (item instanceof Light.LightItem) {
                for (int damage = 0; damage < 16; damage++) {
                    ModelLoader.setCustomModelResourceLocation(item, damage, inventory(String.format("light_%02d", 15 - damage)));
                }
            } else if (item instanceof BundleItem) {
                ModelResourceLocation empty = inventory("bundle");
                ModelResourceLocation filled = inventory("bundle_filled");
                ModelLoader.registerItemVariants(item, empty, filled);
                ModelLoader.setCustomMeshDefinition(item, stack -> BundleItem.getContentWeight(stack) > 0 ? filled : empty);
            } else {
                ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
            }
        }
        ModelLoader.registerItemVariants(ModItems.GLOW_ITEM_FRAME, new ModelResourceLocation(ModItems.GLOW_ITEM_FRAME.getRegistryName(), "inventory"),
                RenderGlowItemFrame.FRAME, RenderGlowItemFrame.MAP_FRAME);
    }

    private static ModelResourceLocation inventory(String name) {
        return new ModelResourceLocation(location(name), "inventory");
    }

    private static boolean usesSpyglass(EntityPlayer player) {
        return player != null && player.isHandActive() && player.getActiveItemStack().getItem() == ModItems.SPYGLASS;
    }

    @SubscribeEvent
    public static void onFovUpdate(FOVUpdateEvent event) {
        if (usesSpyglass(event.getEntity())) {
            event.setNewfov(0.1F);
        }
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (usesSpyglass(Minecraft.getMinecraft().player)) {
            event.setCanceled(true);
        }
    }

    /** Inside powder snow everything is white. */
    @SubscribeEvent
    public static void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (event.getState().getBlock() == ModBlocks.POWDER_SNOW) {
            event.setRed(0.623F);
            event.setGreen(0.734F);
            event.setBlue(0.785F);
        }
    }

    /** Vanilla: a player sees 2 blocks far in powder snow, a spectator half of the render distance. */
    @SubscribeEvent
    public static void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (event.getState().getBlock() == ModBlocks.POWDER_SNOW) {
            boolean spectator = event.getEntity() instanceof EntityPlayer && ((EntityPlayer) event.getEntity()).isSpectator();
            GlStateManager.setFog(GlStateManager.FogMode.LINEAR);
            GlStateManager.setFogStart(spectator ? -8.0F : 0.0F);
            GlStateManager.setFogEnd(spectator ? Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 8.0F : 2.0F);
            event.setDensity(1.0F);
            event.setCanceled(true);
        }
    }

    /** The frost of the powder snow is as opaque as the player is frozen. */
    @SubscribeEvent
    public static void onFrost(RenderGameOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET || mc.player == null || mc.gameSettings.thirdPersonView != 0) {
            return;
        }
        float frozen = Freezing.getPercentFrozen(mc.player);
        if (frozen <= 0.0F) {
            return;
        }
        int width = event.getResolution().getScaledWidth();
        int height = event.getResolution().getScaledHeight();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.disableAlpha();
        GlStateManager.color(1.0F, 1.0F, 1.0F, frozen);
        mc.getTextureManager().bindTexture(POWDER_SNOW_OUTLINE);
        Gui.drawModalRectWithCustomSizedTexture(0, 0, 0.0F, 0.0F, width, height, width, height);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
    }

    @SubscribeEvent
    public static void onScope(RenderGameOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.getType() != RenderGameOverlayEvent.ElementType.HELMET || !usesSpyglass(mc.player) || mc.gameSettings.thirdPersonView != 0) {
            return;
        }
        ScaledResolution resolution = event.getResolution();
        int width = resolution.getScaledWidth();
        int height = resolution.getScaledHeight();
        int size = Math.min(width, height);
        int left = (width - size) / 2;
        int top = (height - size) / 2;
        Gui.drawRect(0, 0, left, height, 0xFF000000);
        Gui.drawRect(left + size, 0, width, height, 0xFF000000);
        Gui.drawRect(left, 0, left + size, top, 0xFF000000);
        Gui.drawRect(left, top + size, left + size, height, 0xFF000000);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableBlend();
        mc.getTextureManager().bindTexture(SPYGLASS_SCOPE);
        Gui.drawModalRectWithCustomSizedTexture(left, top, 0, 0, size, size, size, size);
        GlStateManager.disableBlend();
    }
}
