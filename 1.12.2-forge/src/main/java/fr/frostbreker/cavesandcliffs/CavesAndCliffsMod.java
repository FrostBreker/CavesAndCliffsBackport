package fr.frostbreker.cavesandcliffs;

import fr.frostbreker.cavesandcliffs.client.ClientProxy;
import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.world.ModWorldGen;
import net.minecraft.block.Block;
import fr.frostbreker.cavesandcliffs.block.CaveBlocks;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = CavesAndCliffsMod.MOD_ID, name = "CavesAndCliffsBackport", version = "1.0.1-1.12.2", dependencies = "required-after:frostbackport@[1.0.1,)")
@Mod.EventBusSubscriber
public class CavesAndCliffsMod {
    public static final String MOD_ID = "cavesandcliffs";
    public static final Logger LOGGER = LogManager.getLogger();

    @Mod.Instance
    public static CavesAndCliffsMod instance;

    @SidedProxy(clientSide = "fr.frostbreker.cavesandcliffs.client.ClientProxy", serverSide = "fr.frostbreker.cavesandcliffs.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs("cavesandcliffs") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.AMETHYST_SHARD);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModBlocks.init();
        ModItems.init();
        ModSounds.init();
        EntityRegistry.registerModEntity(new ResourceLocation(MOD_ID, "axolotl"), EntityAxolotl.class, "axolotl", 1, instance, 64, 3, true, 0xFBC1E3, 0xA62D74);
        EntityRegistry.registerModEntity(new ResourceLocation(MOD_ID, "glow_squid"), EntityGlowSquid.class, "glow_squid", 2, instance, 64, 3, true, 0x095656, 0x85F1BC);
        EntityRegistry.registerModEntity(new ResourceLocation(MOD_ID, "goat"), EntityGoat.class, "goat", 3, instance, 64, 3, true, 0xA5947C, 0x55493E);
        // Vanilla spawn rules: glow squid and axolotl in dark underground water, goats in mountains (weight 5, 1-3)
        EntitySpawnPlacementRegistry.setPlacementType(EntityGlowSquid.class, EntityLiving.SpawnPlacementType.IN_WATER);
        EntitySpawnPlacementRegistry.setPlacementType(EntityAxolotl.class, EntityLiving.SpawnPlacementType.IN_WATER);
        proxy.preInit();
    }

    private static void registerSpawns() {
        List<Biome> overworld = new ArrayList<>();
        for (Biome b : ForgeRegistries.BIOMES) {
            if (!BiomeDictionary.hasType(b, BiomeDictionary.Type.NETHER) && !BiomeDictionary.hasType(b, BiomeDictionary.Type.END)) overworld.add(b);
        }
        Biome[] all = overworld.toArray(new Biome[0]);
        EntityRegistry.addSpawn(EntityGlowSquid.class, 10, 4, 6, EnumCreatureType.WATER_CREATURE, all);
        EntityRegistry.addSpawn(EntityAxolotl.class, 10, 4, 6, EnumCreatureType.WATER_CREATURE, all);
        EntityRegistry.addSpawn(EntityGoat.class, 5, 1, 3, EnumCreatureType.CREATURE,
                Biomes.EXTREME_HILLS, Biomes.EXTREME_HILLS_WITH_TREES, Biomes.MUTATED_EXTREME_HILLS,
                Biomes.MUTATED_EXTREME_HILLS_WITH_TREES, Biomes.ICE_MOUNTAINS);
    }

    /** Powder snow freeze meter, and fire thaws it (vanilla). */
    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase living = event.getEntityLiving();
        if (living.isBurning()) CaveBlocks.PowderSnowFreezing.thaw(living);
        else CaveBlocks.PowderSnowFreezing.tick(living);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 5);
        ModItems.registerSmelting();
        registerSpawns();
        LOGGER.info("CavesAndCliffsBackport 1.12.2 initialized!");
    }

    /**
     * OreDictionary entries must exist before Forge loads JSON recipes (start of init),
     * so FrostBackportLib's oredict_present conditions in companion mods can see them.
     * LOWEST priority: runs after every item (including ItemBlocks) is registered.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerOreDict(RegistryEvent.Register<Item> event) {
        OreDictionary.registerOre("ingotCopper", ModItems.COPPER_INGOT);
        OreDictionary.registerOre("blockCopper", ModBlocks.COPPER_BLOCK);
        OreDictionary.registerOre("oreCopper", ModBlocks.COPPER_ORE);
        OreDictionary.registerOre("oreCopper", ModBlocks.DEEPSLATE_COPPER_ORE);
        OreDictionary.registerOre("gemAmethyst", ModItems.AMETHYST_SHARD);
        // Canonical names shared with FrostBackportLib (BackportTags)
        OreDictionary.registerOre(BackportTags.TUFF, ModBlocks.TUFF);
        OreDictionary.registerOre(BackportTags.DEEPSLATE, ModBlocks.DEEPSLATE);
        OreDictionary.registerOre(BackportTags.DEEPSLATE, ModBlocks.COBBLED_DEEPSLATE);
        OreDictionary.registerOre(BackportTags.MOSS_BLOCK, ModBlocks.MOSS_BLOCK);
        // Legacy names kept for packs and scripts that already use them
        OreDictionary.registerOre("tuff", ModBlocks.TUFF);
        OreDictionary.registerOre("deepslate", ModBlocks.DEEPSLATE);
        OreDictionary.registerOre("deepslate", ModBlocks.COBBLED_DEEPSLATE);
        OreDictionary.registerOre("mossBlock", ModBlocks.MOSS_BLOCK);
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        for (Block b : ModBlocks.ALL_BLOCKS) event.getRegistry().register(b);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (Item i : ModItems.ALL_ITEMS) event.getRegistry().register(i);
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        for (SoundEvent s : ModSounds.ALL_SOUNDS) event.getRegistry().register(s);
    }
}
