package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.AxolotlEntity;
import fr.frostbreker.cavesandcliffs.entity.GlowItemFrameEntity;
import fr.frostbreker.cavesandcliffs.entity.GlowSquidEntity;
import fr.frostbreker.cavesandcliffs.entity.GoatEntity;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITIES, CavesAndCliffsMod.MOD_ID);

    /** The two spawn categories that 1.17 added. */
    public static final EntityClassification AXOLOTLS = EntityClassification.create("CAVESANDCLIFFS_AXOLOTLS", "axolotls", 5, true, false, 128);
    public static final EntityClassification UNDERGROUND_WATER_CREATURE = EntityClassification.create("CAVESANDCLIFFS_UNDERGROUND_WATER_CREATURE", "underground_water_creature", 5, true, false, 128);
    /** The water rule of 1.17. The one of 1.16 also needs water under the mob, and an axolotl needs clay there. */
    public static final EntitySpawnPlacementRegistry.PlacementType IN_SHALLOW_WATER = EntitySpawnPlacementRegistry.PlacementType.create("CAVESANDCLIFFS_IN_SHALLOW_WATER",
            (world, pos, type) -> world.getFluidState(pos).is(FluidTags.WATER) && !world.getBlockState(pos.above()).isRedstoneConductor(world, pos.above()));

    public static final RegistryObject<EntityType<AxolotlEntity>> AXOLOTL = ENTITIES.register("axolotl",
            () -> EntityType.Builder.of(AxolotlEntity::new, AXOLOTLS)
                    .sized(0.75F, 0.42F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "axolotl").toString()));

    public static final RegistryObject<EntityType<GlowSquidEntity>> GLOW_SQUID = ENTITIES.register("glow_squid",
            () -> EntityType.Builder.of(GlowSquidEntity::new, UNDERGROUND_WATER_CREATURE)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "glow_squid").toString()));

    public static final RegistryObject<EntityType<GoatEntity>> GOAT = ENTITIES.register("goat",
            () -> EntityType.Builder.of(GoatEntity::new, EntityClassification.CREATURE)
                    .sized(0.9F, 1.3F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "goat").toString()));

    public static final RegistryObject<EntityType<GlowItemFrameEntity>> GLOW_ITEM_FRAME = ENTITIES.register("glow_item_frame",
            () -> EntityType.Builder.<GlowItemFrameEntity>of(GlowItemFrameEntity::new, EntityClassification.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "glow_item_frame").toString()));
}
