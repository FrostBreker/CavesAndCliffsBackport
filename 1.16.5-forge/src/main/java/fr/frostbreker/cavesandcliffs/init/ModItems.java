package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.item.AxolotlBucketItem;
import fr.frostbreker.cavesandcliffs.item.BundleItem;
import fr.frostbreker.cavesandcliffs.item.GlowItemFrameItem;
import fr.frostbreker.cavesandcliffs.item.GoatHornItem;
import fr.frostbreker.cavesandcliffs.item.PowderSnowBucketItem;
import fr.frostbreker.cavesandcliffs.item.SpyglassItem;
import net.minecraft.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CavesAndCliffsMod.MOD_ID);

    public static final RegistryObject<Item> RAW_COPPER = ITEMS.register("raw_copper", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Item> RAW_IRON = ITEMS.register("raw_iron", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Item> RAW_GOLD = ITEMS.register("raw_gold", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Item> COPPER_INGOT = ITEMS.register("copper_ingot", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Item> AMETHYST_SHARD = ITEMS.register("amethyst_shard", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Item> GLOW_INK_SAC = ITEMS.register("glow_ink_sac", () -> new Item(new Item.Properties().tab(CavesAndCliffsMod.TAB)));

    public static final RegistryObject<Item> GLOW_BERRIES = ITEMS.register("glow_berries",
            () -> new BlockNamedItem(ModBlocks.CAVE_VINES.get(), new Item.Properties().tab(CavesAndCliffsMod.TAB)
                    .food(new Food.Builder().nutrition(2).saturationMod(0.1F).build())));

    public static final RegistryObject<Item> SPYGLASS = ITEMS.register("spyglass",
            () -> new SpyglassItem(new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1)));

    public static final RegistryObject<Item> GOAT_HORN = ITEMS.register("goat_horn",
            () -> new GoatHornItem(new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1)));

    public static final RegistryObject<Item> POWDER_SNOW_BUCKET = ITEMS.register("powder_snow_bucket",
            () -> new PowderSnowBucketItem(ModBlocks.POWDER_SNOW.get(), new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1)));

    public static final RegistryObject<Item> AXOLOTL_BUCKET = ITEMS.register("axolotl_bucket",
            () -> new AxolotlBucketItem(() -> net.minecraft.fluid.Fluids.WATER, new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1)));

    public static final RegistryObject<Item> MUSIC_DISC_OTHERSIDE = ITEMS.register("music_disc_otherside",
            () -> new MusicDiscItem(14, ModSounds.MUSIC_DISC_OTHERSIDE, new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1).rarity(Rarity.RARE)));

    // === SPAWN EGGS ===
    public static final RegistryObject<Item> AXOLOTL_SPAWN_EGG = ITEMS.register("axolotl_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.AXOLOTL, 0xFBC1E3, 0xA62D74, new Item.Properties().tab(CavesAndCliffsMod.TAB)));

    public static final RegistryObject<Item> GLOW_SQUID_SPAWN_EGG = ITEMS.register("glow_squid_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLOW_SQUID, 0x095656, 0x85F1BC, new Item.Properties().tab(CavesAndCliffsMod.TAB)));

    public static final RegistryObject<Item> GOAT_SPAWN_EGG = ITEMS.register("goat_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOAT, 0xA5947C, 0x55493E, new Item.Properties().tab(CavesAndCliffsMod.TAB)));

    public static final RegistryObject<Item> GLOW_ITEM_FRAME = ITEMS.register("glow_item_frame",
            () -> new GlowItemFrameItem(new Item.Properties().tab(CavesAndCliffsMod.TAB)));

    public static final RegistryObject<Item> BUNDLE = ITEMS.register("bundle",
            () -> new BundleItem(new Item.Properties().tab(CavesAndCliffsMod.TAB).stacksTo(1)));

    /** Vanilla 1.17 light: in no creative tab, given by commands or pick block. */
    public static final RegistryObject<Item> LIGHT = ITEMS.register("light",
            () -> new BlockItem(ModBlocks.LIGHT.get(), new Item.Properties()));
}
