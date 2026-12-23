package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.GlowLichen;
import fr.frostbreker.cavesandcliffs.block.Light;
import fr.frostbreker.cavesandcliffs.block.Slab;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import fr.frostbreker.cavesandcliffs.item.CaveItems;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static Item RAW_COPPER, RAW_IRON, RAW_GOLD, COPPER_INGOT, AMETHYST_SHARD, GLOW_INK_SAC;
    public static Item GLOW_BERRIES, SPYGLASS, GOAT_HORN, POWDER_SNOW_BUCKET, AXOLOTL_BUCKET, MUSIC_DISC_OTHERSIDE, BUNDLE, GLOW_ITEM_FRAME;

    private ModItems() {
    }

    public static void init() {
        for (Block block : ModBlocks.ITEM_BLOCKS) {
            ALL_ITEMS.add(blockItem(block).setRegistryName(block.getRegistryName()));
        }
        RAW_COPPER = reg("raw_copper", new Item());
        RAW_IRON = reg("raw_iron", new Item());
        RAW_GOLD = reg("raw_gold", new Item());
        COPPER_INGOT = reg("copper_ingot", new Item());
        AMETHYST_SHARD = reg("amethyst_shard", new Item());
        GLOW_INK_SAC = reg("glow_ink_sac", new Item());
        GLOW_BERRIES = reg("glow_berries", new CaveItems.GlowBerries());
        SPYGLASS = reg("spyglass", new CaveItems.Spyglass());
        GOAT_HORN = reg("goat_horn", new CaveItems.GoatHorn());
        POWDER_SNOW_BUCKET = reg("powder_snow_bucket", new CaveItems.PowderSnowBucket());
        AXOLOTL_BUCKET = reg("axolotl_bucket", new CaveItems.AxolotlBucket());
        MUSIC_DISC_OTHERSIDE = reg("music_disc_otherside", new CaveItems.Record("otherside", ModSounds.MUSIC_DISC_OTHERSIDE));
        BUNDLE = reg("bundle", new BundleItem());
        GLOW_ITEM_FRAME = reg("glow_item_frame", new CaveItems.GlowItemFrame());
    }

    private static Item blockItem(Block block) {
        if (block instanceof Slab) {
            return new Slab.SlabItem((Slab) block);
        }
        if (block instanceof GlowLichen) {
            return new GlowLichen.LichenItem(block);
        }
        return block instanceof Light ? new Light.LightItem((Light) block) : new ItemBlock(block);
    }

    public static void registerSmelting() {
        smelt(RAW_COPPER, COPPER_INGOT, 0.7F);
        smelt(ModBlocks.COPPER_ORE, COPPER_INGOT, 0.7F);
        smelt(ModBlocks.DEEPSLATE_COPPER_ORE, COPPER_INGOT, 0.7F);
        smelt(RAW_IRON, Items.IRON_INGOT, 0.7F);
        smelt(RAW_GOLD, Items.GOLD_INGOT, 1.0F);
        smelt(ModBlocks.DEEPSLATE_IRON_ORE, Items.IRON_INGOT, 0.7F);
        smelt(ModBlocks.DEEPSLATE_GOLD_ORE, Items.GOLD_INGOT, 1.0F);
        smelt(ModBlocks.DEEPSLATE_COAL_ORE, Items.COAL, 0.1F);
        smelt(ModBlocks.DEEPSLATE_REDSTONE_ORE, Items.REDSTONE, 0.7F);
        smelt(ModBlocks.DEEPSLATE_DIAMOND_ORE, Items.DIAMOND, 1.0F);
        smelt(ModBlocks.DEEPSLATE_EMERALD_ORE, Items.EMERALD, 1.0F);
        GameRegistry.addSmelting(ModBlocks.DEEPSLATE_LAPIS_ORE, new ItemStack(Items.DYE, 1, 4), 0.2F);
        smelt(ModBlocks.COBBLED_DEEPSLATE, Item.getItemFromBlock(ModBlocks.DEEPSLATE), 0.1F);
        smelt(ModBlocks.DEEPSLATE_BRICKS, Item.getItemFromBlock(ModBlocks.CRACKED_DEEPSLATE_BRICKS), 0.1F);
        smelt(ModBlocks.DEEPSLATE_TILES, Item.getItemFromBlock(ModBlocks.CRACKED_DEEPSLATE_TILES), 0.1F);
    }

    private static void smelt(Block input, Item output, float experience) {
        GameRegistry.addSmelting(input, new ItemStack(output), experience);
    }

    private static void smelt(Item input, Item output, float experience) {
        GameRegistry.addSmelting(input, new ItemStack(output), experience);
    }

    private static Item reg(String name, Item item) {
        item.setRegistryName(CavesAndCliffsMod.MOD_ID, name).setTranslationKey(CavesAndCliffsMod.MOD_ID + "." + name).setCreativeTab(CavesAndCliffsMod.TAB);
        ALL_ITEMS.add(item);
        return item;
    }
}
