package fr.frostbreker.cavesandcliffs;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import fr.frostbreker.cavesandcliffs.block.CaveBlocks;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import java.util.ArrayList;
import java.util.List;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.world.ModWorldGen;
import fr.frostbreker.frostbackport.api.BackportTags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.oredict.OreDictionary;

@Mod(modid = CavesAndCliffsMod.MOD_ID, name = "CavesAndCliffsBackport", version = "1.0.1-1.7.10", dependencies = "required-after:frostbackport@[1.0.1,)")
public class CavesAndCliffsMod {
    public static final String MOD_ID = "cavesandcliffs";

    @Mod.Instance
    public static CavesAndCliffsMod instance;

    @SidedProxy(clientSide = "fr.frostbreker.cavesandcliffs.client.ClientProxy", serverSide = "fr.frostbreker.cavesandcliffs.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs("cavesandcliffs") {
        @Override
        public Item getTabIconItem() {
            return ModItems.AMETHYST_SHARD;
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModBlocks.init();
        ModItems.init();
        int id = EntityRegistry.findGlobalUniqueEntityId();
        EntityRegistry.registerGlobalEntityID(EntityAxolotl.class, "axolotl", id, 0xFBC1E3, 0xA62D74);
        EntityRegistry.registerModEntity(EntityAxolotl.class, "axolotl", 1, instance, 64, 3, true);

        id = EntityRegistry.findGlobalUniqueEntityId();
        EntityRegistry.registerGlobalEntityID(EntityGlowSquid.class, "glow_squid", id, 0x095656, 0x85F1BC);
        EntityRegistry.registerModEntity(EntityGlowSquid.class, "glow_squid", 2, instance, 64, 3, true);

        id = EntityRegistry.findGlobalUniqueEntityId();
        EntityRegistry.registerGlobalEntityID(EntityGoat.class, "goat", id, 0xA5947C, 0x55493E);
        EntityRegistry.registerModEntity(EntityGoat.class, "goat", 3, instance, 64, 3, true);

        proxy.registerRenderers();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModItems.registerRecipes();
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 5);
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

        // Vanilla spawn rules: glow squid and axolotl in dark underground water, goats in mountains (weight 5, 1-3)
        List<BiomeGenBase> overworld = new ArrayList<BiomeGenBase>();
        for (BiomeGenBase b : BiomeGenBase.getBiomeGenArray()) {
            if (b != null && !BiomeDictionary.isBiomeOfType(b, BiomeDictionary.Type.NETHER) && !BiomeDictionary.isBiomeOfType(b, BiomeDictionary.Type.END)) overworld.add(b);
        }
        BiomeGenBase[] all = overworld.toArray(new BiomeGenBase[0]);
        EntityRegistry.addSpawn(EntityGlowSquid.class, 10, 4, 6, EnumCreatureType.waterCreature, all);
        EntityRegistry.addSpawn(EntityAxolotl.class, 10, 4, 6, EnumCreatureType.waterCreature, all);
        EntityRegistry.addSpawn(EntityGoat.class, 5, 1, 3, EnumCreatureType.creature,
                BiomeGenBase.extremeHills, BiomeGenBase.extremeHillsEdge, BiomeGenBase.extremeHillsPlus, BiomeGenBase.iceMountains);

        MinecraftForge.EVENT_BUS.register(this);
    }

    /** Powder snow freeze meter; fire thaws it (vanilla). */
    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        CaveBlocks.PowderSnowFreezing.tick(event.entityLiving);
    }
}
