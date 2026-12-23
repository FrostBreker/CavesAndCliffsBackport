package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.entity.EntityAxolotl;
import fr.frostbreker.cavesandcliffs.entity.EntityFallingStalactite;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowItemFrame;
import fr.frostbreker.cavesandcliffs.entity.EntityGlowSquid;
import fr.frostbreker.cavesandcliffs.entity.EntityGoat;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class ModEntities {
    /** Vanilla 1.17 mob categories: at most 5 of each around a player. */
    public static final EnumCreatureType AXOLOTLS = EnumHelper.addCreatureType("CAVESANDCLIFFS_AXOLOTLS", EntityAxolotl.class, 5, Material.WATER, true, false);
    public static final EnumCreatureType UNDERGROUND_WATER_CREATURE = EnumHelper.addCreatureType("CAVESANDCLIFFS_UNDERGROUND_WATER_CREATURE", EntityGlowSquid.class, 5, Material.WATER, true, false);
    /** The rule of 1.12 also wants water under the mob, and the pools of the lush caves are one block deep. */
    private static final EntityLiving.SpawnPlacementType IN_SHALLOW_WATER = EnumHelper.addSpawnPlacementType("CAVESANDCLIFFS_IN_SHALLOW_WATER",
            (world, pos) -> world.getBlockState(pos).getMaterial() == Material.WATER && !world.getBlockState(pos.up()).isNormalCube());

    private ModEntities() {
    }

    public static void register() {
        mob("axolotl", EntityAxolotl.class, 1, 0xFBC1E3, 0xA62D74);
        mob("glow_squid", EntityGlowSquid.class, 2, 0x095656, 0x85F1BC);
        mob("goat", EntityGoat.class, 3, 0xA5947C, 0x55493E);
        EntityRegistry.registerModEntity(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "falling_stalactite"), EntityFallingStalactite.class, "falling_stalactite", 4, CavesAndCliffsMod.instance, 160, 20, true);
        EntityRegistry.registerModEntity(new ResourceLocation(CavesAndCliffsMod.MOD_ID, "glow_item_frame"), EntityGlowItemFrame.class, "glow_item_frame", 5, CavesAndCliffsMod.instance, 160, Integer.MAX_VALUE, false);
        EntitySpawnPlacementRegistry.setPlacementType(EntityGlowSquid.class, IN_SHALLOW_WATER);
        EntitySpawnPlacementRegistry.setPlacementType(EntityAxolotl.class, IN_SHALLOW_WATER);
        LootTableList.register(EntityGlowSquid.LOOT);
    }

    private static void mob(String name, Class<? extends Entity> type, int id, int shell, int spots) {
        EntityRegistry.registerModEntity(new ResourceLocation(CavesAndCliffsMod.MOD_ID, name), type, name, id, CavesAndCliffsMod.instance, 80, 3, true, shell, spots);
    }

    /** The biomes of 1.12 cover the whole height: the mobs themselves check that they are in the right cave. */
    public static void addSpawns() {
        List<Biome> overworld = new ArrayList<>();
        for (Biome biome : ForgeRegistries.BIOMES) {
            if (!BiomeDictionary.hasType(biome, BiomeDictionary.Type.NETHER) && !BiomeDictionary.hasType(biome, BiomeDictionary.Type.END) && !BiomeDictionary.hasType(biome, BiomeDictionary.Type.VOID)) {
                overworld.add(biome);
            }
        }
        Biome[] biomes = overworld.toArray(new Biome[0]);
        EntityRegistry.addSpawn(EntityGlowSquid.class, 10, 4, 6, UNDERGROUND_WATER_CREATURE, biomes);
        EntityRegistry.addSpawn(EntityAxolotl.class, 10, 4, 6, AXOLOTLS, biomes);
    }

    /** The field is private in 1.12. */
    public static void setLookHelper(EntityLiving mob, EntityLookHelper helper) {
        ObfuscationReflectionHelper.setPrivateValue(EntityLiving.class, mob, helper, "field_70749_g");
    }
}
