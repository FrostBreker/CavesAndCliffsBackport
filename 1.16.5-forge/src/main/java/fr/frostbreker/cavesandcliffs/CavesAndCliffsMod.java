package fr.frostbreker.cavesandcliffs;

import fr.frostbreker.cavesandcliffs.client.ClientEvents;
import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import fr.frostbreker.cavesandcliffs.entity.GlowSquidEntity;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import fr.frostbreker.cavesandcliffs.event.AdvancementEvents;
import fr.frostbreker.cavesandcliffs.event.CommonEvents;
import fr.frostbreker.cavesandcliffs.event.FreezeEvents;
import fr.frostbreker.cavesandcliffs.event.LootEvents;
import fr.frostbreker.cavesandcliffs.event.MobEvents;
import fr.frostbreker.cavesandcliffs.event.WorldRules;
import fr.frostbreker.cavesandcliffs.init.ModBehaviors;
import fr.frostbreker.cavesandcliffs.init.ModBiomes;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.world.ModWorldGen;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CavesAndCliffsMod.MOD_ID)
public class CavesAndCliffsMod {
    public static final String MOD_ID = "cavesandcliffs";
    public static final Logger LOGGER = LogManager.getLogger();

    public static final ItemGroup TAB = new ItemGroup("cavesandcliffs") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ModItems.AMETHYST_SHARD.get());
        }
    };

    public CavesAndCliffsMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModBiomes.SURFACES.register(bus);
        ModBiomes.BIOMES.register(bus);
        ModWorldGen.FEATURES.register(bus);
        ModParticles.PARTICLES.register(bus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CaveConfig.SPEC);

        bus.addListener(this::commonSetup);
        bus.addListener(this::registerAttributes);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            bus.addListener(ClientEvents::clientSetup);
            bus.addListener(ClientEvents::registerModels);
            bus.addListener(ClientEvents::registerParticles);
            MinecraftForge.EVENT_BUS.register(ClientEvents.class);
            MinecraftForge.EVENT_BUS.register(fr.frostbreker.cavesandcliffs.client.BundleTooltipRenderer.class);
        });

        MinecraftForge.EVENT_BUS.register(ModWorldGen.class);
        MinecraftForge.EVENT_BUS.register(CommonEvents.class);
        MinecraftForge.EVENT_BUS.register(FreezeEvents.class);
        WorldRules.register();
        MinecraftForge.EVENT_BUS.register(MobEvents.class);
        MinecraftForge.EVENT_BUS.register(LootEvents.class);
        MinecraftForge.EVENT_BUS.register(AdvancementEvents.class);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModBiomes.registerBiomeManagers();
            ModBehaviors.register();
            FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
            pot.addPlant(ModBlocks.AZALEA.getId(), ModBlocks.POTTED_AZALEA);
            pot.addPlant(ModBlocks.FLOWERING_AZALEA.getId(), ModBlocks.POTTED_FLOWERING_AZALEA);
            EntitySpawnPlacementRegistry.register(ModEntities.GOAT.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, GoatEntity::checkGoatSpawnRules);
            EntitySpawnPlacementRegistry.register(ModEntities.AXOLOTL.get(), ModEntities.IN_SHALLOW_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, AxolotlEntity::checkAxolotlSpawnRules);
            EntitySpawnPlacementRegistry.register(ModEntities.GLOW_SQUID.get(), ModEntities.IN_SHALLOW_WATER, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, GlowSquidEntity::checkGlowSquidSpawnRules);
        });
        LOGGER.info("CavesAndCliffsBackport 1.16.5 initialized!");
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.AXOLOTL.get(), AxolotlEntity.createAttributes().build());
        event.put(ModEntities.GLOW_SQUID.get(), GlowSquidEntity.createAttributes().build());
        event.put(ModEntities.GOAT.get(), GoatEntity.createAttributes().build());
    }
}
