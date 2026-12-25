package fr.frostbreker.cavesandcliffs;

import fr.frostbreker.cavesandcliffs.event.LootEvents;
import fr.frostbreker.cavesandcliffs.init.ModBehaviors;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModEntities;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.item.BundleClick;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import fr.frostbreker.cavesandcliffs.world.ModBiomes;
import fr.frostbreker.cavesandcliffs.world.ModWorldGen;
import fr.frostbreker.frostbackport.api.BackportTags;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = CavesAndCliffsMod.MOD_ID, name = "CavesAndCliffsBackport", version = "1.1.0-1.12.2", dependencies = "required-after:frostbackport@[1.0.2,)")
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
        ModEntities.register();
        CaveParticle.registerMessages();
        BundleClick.registerMessages();
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModWorldGen worldGen = new ModWorldGen();
        GameRegistry.registerWorldGenerator(worldGen, 5);
        MinecraftForge.TERRAIN_GEN_BUS.register(worldGen);
        ModItems.registerSmelting();
        ModBehaviors.register();
        ModEntities.addSpawns();
        LootEvents.registerTrades();
        proxy.init();
        LOGGER.info("CavesAndCliffsBackport 1.12.2 initialized!");
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ModBehaviors.registerHoneycombs();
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
        OreDictionary.registerOre("oreCoal", ModBlocks.DEEPSLATE_COAL_ORE);
        OreDictionary.registerOre("oreIron", ModBlocks.DEEPSLATE_IRON_ORE);
        OreDictionary.registerOre("oreGold", ModBlocks.DEEPSLATE_GOLD_ORE);
        OreDictionary.registerOre("oreLapis", ModBlocks.DEEPSLATE_LAPIS_ORE);
        OreDictionary.registerOre("oreRedstone", ModBlocks.DEEPSLATE_REDSTONE_ORE);
        OreDictionary.registerOre("oreDiamond", ModBlocks.DEEPSLATE_DIAMOND_ORE);
        OreDictionary.registerOre("oreEmerald", ModBlocks.DEEPSLATE_EMERALD_ORE);
        OreDictionary.registerOre("gemAmethyst", ModItems.AMETHYST_SHARD);
        OreDictionary.registerOre("treeLeaves", ModBlocks.AZALEA_LEAVES);
        OreDictionary.registerOre("treeLeaves", ModBlocks.FLOWERING_AZALEA_LEAVES);
        OreDictionary.registerOre("record", ModItems.MUSIC_DISC_OTHERSIDE);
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
        for (Block block : ModBlocks.ALL_BLOCKS) {
            event.getRegistry().register(block);
        }
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        for (Item item : ModItems.ALL_ITEMS) {
            event.getRegistry().register(item);
        }
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        for (SoundEvent sound : ModSounds.ALL_SOUNDS) {
            event.getRegistry().register(sound);
        }
    }

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        ModBiomes.register(event.getRegistry());
        if (CaveConfig.mountainBiomes) {
            ModBiomes.addToWorld();
        }
    }
}
