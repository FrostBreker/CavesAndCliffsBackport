package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CavesAndCliffsMod.MOD_ID);

    private static AbstractBlock.Properties stoneProps(float strength, float blast) {
        return AbstractBlock.Properties.of(Material.STONE).strength(strength, blast).requiresCorrectToolForDrops().harvestTool(ToolType.PICKAXE).sound(SoundType.STONE);
    }

    private static AbstractBlock.Properties copperProps() {
        return AbstractBlock.Properties.of(Material.METAL, MaterialColor.COLOR_ORANGE).strength(3.0F, 6.0F).requiresCorrectToolForDrops().harvestTool(ToolType.PICKAXE).harvestLevel(1).sound(ModSoundTypes.COPPER);
    }

    /** Vanilla map colours: orange, light grey terracotta, warped stem, warped nylium. */
    private static AbstractBlock.Properties copperProps(int stage) {
        MaterialColor color = stage == 0 ? MaterialColor.COLOR_ORANGE : stage == 1 ? MaterialColor.TERRACOTTA_LIGHT_GRAY : stage == 2 ? MaterialColor.WARPED_STEM : MaterialColor.WARPED_NYLIUM;
        return AbstractBlock.Properties.of(Material.METAL, color).strength(3.0F, 6.0F).requiresCorrectToolForDrops().harvestTool(ToolType.PICKAXE).harvestLevel(1).sound(ModSoundTypes.COPPER);
    }

    // === COPPER ORES & RAW BLOCKS ===
    public static final RegistryObject<Block> COPPER_ORE = register("copper_ore", () -> new OreBlock(stoneProps(3.0F, 3.0F).harvestLevel(1)));
    public static final RegistryObject<Block> DEEPSLATE_COPPER_ORE = register("deepslate_copper_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(1)));
    public static final RegistryObject<Block> RAW_COPPER_BLOCK = register("raw_copper_block", () -> new Block(stoneProps(5.0F, 6.0F).harvestLevel(1)));
    public static final RegistryObject<Block> RAW_IRON_BLOCK = register("raw_iron_block", () -> new Block(stoneProps(5.0F, 6.0F).harvestLevel(1)));
    public static final RegistryObject<Block> RAW_GOLD_BLOCK = register("raw_gold_block", () -> new Block(stoneProps(5.0F, 6.0F).harvestLevel(2)));

    // === COPPER: four stages, plain and waxed ===
    public static final RegistryObject<Block> COPPER_BLOCK = register("copper_block", () -> new OxidizableCopperBlock(copperProps(0).randomTicks(), 0, false));
    public static final RegistryObject<Block> EXPOSED_COPPER = register("exposed_copper", () -> new OxidizableCopperBlock(copperProps(1).randomTicks(), 1, false));
    public static final RegistryObject<Block> WEATHERED_COPPER = register("weathered_copper", () -> new OxidizableCopperBlock(copperProps(2).randomTicks(), 2, false));
    public static final RegistryObject<Block> OXIDIZED_COPPER = register("oxidized_copper", () -> new OxidizableCopperBlock(copperProps(3), 3, false));
    public static final RegistryObject<Block> WAXED_COPPER_BLOCK = register("waxed_copper_block", () -> new OxidizableCopperBlock(copperProps(0), 0, true));
    public static final RegistryObject<Block> WAXED_EXPOSED_COPPER = register("waxed_exposed_copper", () -> new OxidizableCopperBlock(copperProps(1), 1, true));
    public static final RegistryObject<Block> WAXED_WEATHERED_COPPER = register("waxed_weathered_copper", () -> new OxidizableCopperBlock(copperProps(2), 2, true));
    public static final RegistryObject<Block> WAXED_OXIDIZED_COPPER = register("waxed_oxidized_copper", () -> new OxidizableCopperBlock(copperProps(3), 3, true));

    public static final RegistryObject<Block> CUT_COPPER = register("cut_copper", () -> new OxidizableCopperBlock(copperProps(0).randomTicks(), 0, false));
    public static final RegistryObject<Block> EXPOSED_CUT_COPPER = register("exposed_cut_copper", () -> new OxidizableCopperBlock(copperProps(1).randomTicks(), 1, false));
    public static final RegistryObject<Block> WEATHERED_CUT_COPPER = register("weathered_cut_copper", () -> new OxidizableCopperBlock(copperProps(2).randomTicks(), 2, false));
    public static final RegistryObject<Block> OXIDIZED_CUT_COPPER = register("oxidized_cut_copper", () -> new OxidizableCopperBlock(copperProps(3), 3, false));
    public static final RegistryObject<Block> WAXED_CUT_COPPER = register("waxed_cut_copper", () -> new OxidizableCopperBlock(copperProps(0), 0, true));
    public static final RegistryObject<Block> WAXED_EXPOSED_CUT_COPPER = register("waxed_exposed_cut_copper", () -> new OxidizableCopperBlock(copperProps(1), 1, true));
    public static final RegistryObject<Block> WAXED_WEATHERED_CUT_COPPER = register("waxed_weathered_cut_copper", () -> new OxidizableCopperBlock(copperProps(2), 2, true));
    public static final RegistryObject<Block> WAXED_OXIDIZED_CUT_COPPER = register("waxed_oxidized_cut_copper", () -> new OxidizableCopperBlock(copperProps(3), 3, true));

    public static final RegistryObject<Block> CUT_COPPER_STAIRS = register("cut_copper_stairs", () -> new CopperStairsBlock(() -> CUT_COPPER.get().defaultBlockState(), copperProps(0).randomTicks(), 0, false));
    public static final RegistryObject<Block> EXPOSED_CUT_COPPER_STAIRS = register("exposed_cut_copper_stairs", () -> new CopperStairsBlock(() -> EXPOSED_CUT_COPPER.get().defaultBlockState(), copperProps(1).randomTicks(), 1, false));
    public static final RegistryObject<Block> WEATHERED_CUT_COPPER_STAIRS = register("weathered_cut_copper_stairs", () -> new CopperStairsBlock(() -> WEATHERED_CUT_COPPER.get().defaultBlockState(), copperProps(2).randomTicks(), 2, false));
    public static final RegistryObject<Block> OXIDIZED_CUT_COPPER_STAIRS = register("oxidized_cut_copper_stairs", () -> new CopperStairsBlock(() -> OXIDIZED_CUT_COPPER.get().defaultBlockState(), copperProps(3), 3, false));
    public static final RegistryObject<Block> WAXED_CUT_COPPER_STAIRS = register("waxed_cut_copper_stairs", () -> new CopperStairsBlock(() -> WAXED_CUT_COPPER.get().defaultBlockState(), copperProps(0), 0, true));
    public static final RegistryObject<Block> WAXED_EXPOSED_CUT_COPPER_STAIRS = register("waxed_exposed_cut_copper_stairs", () -> new CopperStairsBlock(() -> WAXED_EXPOSED_CUT_COPPER.get().defaultBlockState(), copperProps(1), 1, true));
    public static final RegistryObject<Block> WAXED_WEATHERED_CUT_COPPER_STAIRS = register("waxed_weathered_cut_copper_stairs", () -> new CopperStairsBlock(() -> WAXED_WEATHERED_CUT_COPPER.get().defaultBlockState(), copperProps(2), 2, true));
    public static final RegistryObject<Block> WAXED_OXIDIZED_CUT_COPPER_STAIRS = register("waxed_oxidized_cut_copper_stairs", () -> new CopperStairsBlock(() -> WAXED_OXIDIZED_CUT_COPPER.get().defaultBlockState(), copperProps(3), 3, true));

    public static final RegistryObject<Block> CUT_COPPER_SLAB = register("cut_copper_slab", () -> new CopperSlabBlock(copperProps(0).randomTicks(), 0, false));
    public static final RegistryObject<Block> EXPOSED_CUT_COPPER_SLAB = register("exposed_cut_copper_slab", () -> new CopperSlabBlock(copperProps(1).randomTicks(), 1, false));
    public static final RegistryObject<Block> WEATHERED_CUT_COPPER_SLAB = register("weathered_cut_copper_slab", () -> new CopperSlabBlock(copperProps(2).randomTicks(), 2, false));
    public static final RegistryObject<Block> OXIDIZED_CUT_COPPER_SLAB = register("oxidized_cut_copper_slab", () -> new CopperSlabBlock(copperProps(3), 3, false));
    public static final RegistryObject<Block> WAXED_CUT_COPPER_SLAB = register("waxed_cut_copper_slab", () -> new CopperSlabBlock(copperProps(0), 0, true));
    public static final RegistryObject<Block> WAXED_EXPOSED_CUT_COPPER_SLAB = register("waxed_exposed_cut_copper_slab", () -> new CopperSlabBlock(copperProps(1), 1, true));
    public static final RegistryObject<Block> WAXED_WEATHERED_CUT_COPPER_SLAB = register("waxed_weathered_cut_copper_slab", () -> new CopperSlabBlock(copperProps(2), 2, true));
    public static final RegistryObject<Block> WAXED_OXIDIZED_CUT_COPPER_SLAB = register("waxed_oxidized_cut_copper_slab", () -> new CopperSlabBlock(copperProps(3), 3, true));

    public static final RegistryObject<Block> LIGHTNING_ROD = register("lightning_rod", () -> new LightningRodBlock(copperProps().noOcclusion()));

    // === AMETHYST & GEODE ===
    public static final RegistryObject<Block> AMETHYST_BLOCK = register("amethyst_block", () -> new AmethystBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.COLOR_PURPLE).strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.AMETHYST).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> BUDDING_AMETHYST = register("budding_amethyst", () -> new BuddingAmethystBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.COLOR_PURPLE).randomTicks().strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.AMETHYST).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> SMALL_AMETHYST_BUD = register("small_amethyst_bud", () -> new AmethystClusterBlock(3, 4, AbstractBlock.Properties.of(Material.STONE).noOcclusion().lightLevel(s -> 1).strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.SMALL_AMETHYST_BUD)));
    public static final RegistryObject<Block> MEDIUM_AMETHYST_BUD = register("medium_amethyst_bud", () -> new AmethystClusterBlock(4, 3, AbstractBlock.Properties.of(Material.STONE).noOcclusion().lightLevel(s -> 2).strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.MEDIUM_AMETHYST_BUD)));
    public static final RegistryObject<Block> LARGE_AMETHYST_BUD = register("large_amethyst_bud", () -> new AmethystClusterBlock(5, 3, AbstractBlock.Properties.of(Material.STONE).noOcclusion().lightLevel(s -> 4).strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.LARGE_AMETHYST_BUD)));
    public static final RegistryObject<Block> AMETHYST_CLUSTER = register("amethyst_cluster", () -> new AmethystClusterBlock(7, 3, AbstractBlock.Properties.of(Material.STONE).noOcclusion().lightLevel(s -> 5).strength(1.5F).harvestTool(ToolType.PICKAXE).sound(ModSoundTypes.AMETHYST_CLUSTER)));
    public static final RegistryObject<Block> TINTED_GLASS = register("tinted_glass", () -> new TintedGlassBlock(AbstractBlock.Properties.of(Material.GLASS, MaterialColor.COLOR_GRAY).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
    public static final RegistryObject<Block> CALCITE = register("calcite", () -> new Block(stoneProps(0.75F, 0.75F).sound(ModSoundTypes.CALCITE)));
    public static final RegistryObject<Block> SMOOTH_BASALT = register("smooth_basalt", () -> new Block(stoneProps(1.25F, 4.2F).sound(SoundType.BASALT)));

    // === DEEPSLATE & TUFF ===
    public static final RegistryObject<Block> DEEPSLATE = register("deepslate", () -> new RotatedPillarBlock(stoneProps(3.0F, 6.0F).sound(ModSoundTypes.DEEPSLATE)));
    public static final RegistryObject<Block> COBBLED_DEEPSLATE = register("cobbled_deepslate", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE)));
    public static final RegistryObject<Block> COBBLED_DEEPSLATE_STAIRS = register("cobbled_deepslate_stairs", () -> new StairsBlock(() -> COBBLED_DEEPSLATE.get().defaultBlockState(), stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE)));
    public static final RegistryObject<Block> COBBLED_DEEPSLATE_SLAB = register("cobbled_deepslate_slab", () -> new SlabBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE)));
    public static final RegistryObject<Block> COBBLED_DEEPSLATE_WALL = register("cobbled_deepslate_wall", () -> new WallBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE)));

    public static final RegistryObject<Block> POLISHED_DEEPSLATE = register("polished_deepslate", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.POLISHED_DEEPSLATE)));
    public static final RegistryObject<Block> POLISHED_DEEPSLATE_STAIRS = register("polished_deepslate_stairs", () -> new StairsBlock(() -> POLISHED_DEEPSLATE.get().defaultBlockState(), stoneProps(3.5F, 6.0F).sound(ModSoundTypes.POLISHED_DEEPSLATE)));
    public static final RegistryObject<Block> POLISHED_DEEPSLATE_SLAB = register("polished_deepslate_slab", () -> new SlabBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.POLISHED_DEEPSLATE)));
    public static final RegistryObject<Block> POLISHED_DEEPSLATE_WALL = register("polished_deepslate_wall", () -> new WallBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.POLISHED_DEEPSLATE)));

    public static final RegistryObject<Block> DEEPSLATE_BRICKS = register("deepslate_bricks", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> CRACKED_DEEPSLATE_BRICKS = register("cracked_deepslate_bricks", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> DEEPSLATE_BRICK_STAIRS = register("deepslate_brick_stairs", () -> new StairsBlock(() -> DEEPSLATE_BRICKS.get().defaultBlockState(), stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> DEEPSLATE_BRICK_SLAB = register("deepslate_brick_slab", () -> new SlabBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> DEEPSLATE_BRICK_WALL = register("deepslate_brick_wall", () -> new WallBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));

    public static final RegistryObject<Block> DEEPSLATE_TILES = register("deepslate_tiles", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_TILES)));
    public static final RegistryObject<Block> CRACKED_DEEPSLATE_TILES = register("cracked_deepslate_tiles", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_TILES)));
    public static final RegistryObject<Block> DEEPSLATE_TILE_STAIRS = register("deepslate_tile_stairs", () -> new StairsBlock(() -> DEEPSLATE_TILES.get().defaultBlockState(), stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_TILES)));
    public static final RegistryObject<Block> DEEPSLATE_TILE_SLAB = register("deepslate_tile_slab", () -> new SlabBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_TILES)));
    public static final RegistryObject<Block> DEEPSLATE_TILE_WALL = register("deepslate_tile_wall", () -> new WallBlock(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_TILES)));

    public static final RegistryObject<Block> CHISELED_DEEPSLATE = register("chiseled_deepslate", () -> new Block(stoneProps(3.5F, 6.0F).sound(ModSoundTypes.DEEPSLATE_BRICKS)));
    public static final RegistryObject<Block> TUFF = register("tuff", () -> new Block(stoneProps(1.5F, 6.0F).sound(ModSoundTypes.TUFF)));

    public static final RegistryObject<Block> INFESTED_DEEPSLATE = register("infested_deepslate", () -> new InfestedDeepslateBlock(DEEPSLATE.get(), AbstractBlock.Properties.of(Material.CLAY, MaterialColor.COLOR_GRAY).strength(1.5F, 0.75F).sound(ModSoundTypes.DEEPSLATE)));

    // === DEEPSLATE ORES ===
    public static final RegistryObject<Block> DEEPSLATE_COAL_ORE = register("deepslate_coal_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE)));
    public static final RegistryObject<Block> DEEPSLATE_IRON_ORE = register("deepslate_iron_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(1)));
    public static final RegistryObject<Block> DEEPSLATE_GOLD_ORE = register("deepslate_gold_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(2)));
    public static final RegistryObject<Block> DEEPSLATE_LAPIS_ORE = register("deepslate_lapis_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(1)));
    public static final RegistryObject<Block> DEEPSLATE_REDSTONE_ORE = register("deepslate_redstone_ore", () -> new RedstoneOreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(2).lightLevel(s -> s.getValue(RedstoneOreBlock.LIT) ? 9 : 0)));
    public static final RegistryObject<Block> DEEPSLATE_DIAMOND_ORE = register("deepslate_diamond_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(2)));
    public static final RegistryObject<Block> DEEPSLATE_EMERALD_ORE = register("deepslate_emerald_ore", () -> new OreBlock(stoneProps(4.5F, 3.0F).sound(ModSoundTypes.DEEPSLATE).harvestLevel(2)));

    // === LUSH & DRIPSTONE CAVES ===
    public static final RegistryObject<Block> MOSS_BLOCK = register("moss_block", () -> new MossBlock(AbstractBlock.Properties.of(Material.GRASS, MaterialColor.COLOR_GREEN).strength(0.1F).harvestTool(ToolType.HOE).sound(ModSoundTypes.MOSS)));
    public static final RegistryObject<Block> MOSS_CARPET = register("moss_carpet", () -> new CarpetBlock(DyeColor.GREEN, AbstractBlock.Properties.of(Material.GRASS, MaterialColor.COLOR_GREEN).strength(0.1F).harvestTool(ToolType.HOE).sound(ModSoundTypes.MOSS_CARPET)));
    public static final RegistryObject<Block> AZALEA = register("azalea", () -> new AzaleaBlock(AbstractBlock.Properties.of(Material.PLANT).instabreak().noOcclusion().sound(ModSoundTypes.AZALEA)));
    public static final RegistryObject<Block> FLOWERING_AZALEA = register("flowering_azalea", () -> new AzaleaBlock(AbstractBlock.Properties.of(Material.PLANT).instabreak().noOcclusion().sound(ModSoundTypes.FLOWERING_AZALEA)));
    public static final RegistryObject<Block> AZALEA_LEAVES = register("azalea_leaves", () -> new LeavesBlock(AbstractBlock.Properties.of(Material.LEAVES).strength(0.2F).randomTicks().harvestTool(ToolType.HOE).sound(ModSoundTypes.AZALEA_LEAVES).noOcclusion()));
    public static final RegistryObject<Block> FLOWERING_AZALEA_LEAVES = register("flowering_azalea_leaves", () -> new LeavesBlock(AbstractBlock.Properties.of(Material.LEAVES).strength(0.2F).randomTicks().harvestTool(ToolType.HOE).sound(ModSoundTypes.AZALEA_LEAVES).noOcclusion()));
    public static final RegistryObject<Block> ROOTED_DIRT = register("rooted_dirt", () -> new RootedDirtBlock(AbstractBlock.Properties.of(Material.DIRT, MaterialColor.DIRT).strength(0.5F).harvestTool(ToolType.SHOVEL).sound(ModSoundTypes.ROOTED_DIRT)));
    public static final RegistryObject<Block> HANGING_ROOTS = register("hanging_roots", () -> new HangingRootsBlock(AbstractBlock.Properties.of(Material.REPLACEABLE_PLANT, MaterialColor.DIRT).noCollission().instabreak().sound(ModSoundTypes.HANGING_ROOTS)));
    public static final RegistryObject<Block> SPORE_BLOSSOM = register("spore_blossom", () -> new SporeBlossomBlock(AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(ModSoundTypes.SPORE_BLOSSOM)));
    public static final RegistryObject<Block> BIG_DRIPLEAF = register("big_dripleaf", () -> new BigDripleafBlock(AbstractBlock.Properties.of(Material.PLANT).strength(0.1F).harvestTool(ToolType.AXE).sound(ModSoundTypes.BIG_DRIPLEAF)));
    public static final RegistryObject<Block> BIG_DRIPLEAF_STEM = registerBlockOnly("big_dripleaf_stem", () -> new BigDripleafStemBlock(AbstractBlock.Properties.of(Material.PLANT).noCollission().strength(0.1F).harvestTool(ToolType.AXE).sound(ModSoundTypes.BIG_DRIPLEAF)));
    public static final RegistryObject<Block> SMALL_DRIPLEAF = registerWithItem("small_dripleaf", () -> new SmallDripleafBlock(AbstractBlock.Properties.of(Material.PLANT).noCollission().instabreak().sound(ModSoundTypes.SMALL_DRIPLEAF)), b -> new net.minecraft.item.TallBlockItem(b, new Item.Properties().tab(CavesAndCliffsMod.TAB)));
    public static final RegistryObject<Block> GLOW_LICHEN = register("glow_lichen", () -> new GlowLichenBlock(AbstractBlock.Properties.of(Material.REPLACEABLE_PLANT).noCollission().strength(0.2F).lightLevel(GlowLichenBlock::lightLevel).harvestTool(ToolType.AXE).sound(ModSoundTypes.GLOW_LICHEN)));
    public static final RegistryObject<Block> CAVE_VINES = registerBlockOnly("cave_vines", () -> new CaveVinesBlock(AbstractBlock.Properties.of(Material.PLANT).randomTicks().noCollission().lightLevel(CaveVines::light).instabreak().sound(ModSoundTypes.CAVE_VINES)));
    public static final RegistryObject<Block> CAVE_VINES_PLANT = registerBlockOnly("cave_vines_plant", () -> new CaveVinesPlantBlock(AbstractBlock.Properties.of(Material.PLANT).noCollission().lightLevel(CaveVines::light).instabreak().sound(ModSoundTypes.CAVE_VINES)));
    public static final RegistryObject<Block> POTTED_AZALEA = registerBlockOnly("potted_azalea_bush", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT.delegate.get(), AZALEA, AbstractBlock.Properties.of(Material.DECORATION).instabreak().noOcclusion()));
    public static final RegistryObject<Block> POTTED_FLOWERING_AZALEA = registerBlockOnly("potted_flowering_azalea_bush", () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT.delegate.get(), FLOWERING_AZALEA, AbstractBlock.Properties.of(Material.DECORATION).instabreak().noOcclusion()));
    public static final RegistryObject<Block> DRIPSTONE_BLOCK = register("dripstone_block", () -> new Block(stoneProps(1.5F, 1.0F).sound(ModSoundTypes.DRIPSTONE)));
    public static final RegistryObject<Block> POINTED_DRIPSTONE = register("pointed_dripstone", () -> new PointedDripstoneBlock(AbstractBlock.Properties.of(Material.STONE, MaterialColor.TERRACOTTA_BROWN).noOcclusion().sound(ModSoundTypes.POINTED_DRIPSTONE).randomTicks().strength(1.5F, 3.0F).dynamicShape()));

    // === POWDER SNOW ===
    public static final RegistryObject<Block> POWDER_SNOW = registerBlockOnly("powder_snow", () -> new PowderSnowBlock(AbstractBlock.Properties.of(Material.SNOW).strength(0.25F).sound(ModSoundTypes.POWDER_SNOW).dynamicShape().noOcclusion().isSuffocating((s, w, p) -> false)));

    // === CAULDRONS ===
    public static final RegistryObject<Block> LAVA_CAULDRON = registerBlockOnly("lava_cauldron", () -> new LavaCauldronBlock(AbstractBlock.Properties.copy(Blocks.CAULDRON).lightLevel(s -> 15)));
    public static final RegistryObject<Block> POWDER_SNOW_CAULDRON = registerBlockOnly("powder_snow_cauldron", () -> new PowderSnowCauldronBlock(AbstractBlock.Properties.copy(Blocks.CAULDRON)));

    // === LIGHT ===
    public static final RegistryObject<Block> LIGHT = registerBlockOnly("light", () -> new LightBlock(AbstractBlock.Properties.of(Material.AIR).strength(-1.0F, 3600000.8F).noDrops().noOcclusion().lightLevel(s -> s.getValue(LightBlock.LEVEL))));

    // === CANDLES (17 COLORS) ===
    public static final RegistryObject<Block> CANDLE = register("candle", () -> new CandleBlock(AbstractBlock.Properties.of(Material.DECORATION).noOcclusion().strength(0.1F).sound(ModSoundTypes.CANDLE).lightLevel(CandleBlock::lightLevel)));
    public static final Map<DyeColor, RegistryObject<Block>> DYED_CANDLES = new LinkedHashMap<>();

    static {
        for (DyeColor color : DyeColor.values()) {
            DYED_CANDLES.put(color, register(color.getName() + "_candle",
                    () -> new CandleBlock(AbstractBlock.Properties.of(Material.DECORATION, color.getMaterialColor()).noOcclusion().strength(0.1F).sound(ModSoundTypes.CANDLE).lightLevel(CandleBlock::lightLevel))));
        }
    }

    public static final RegistryObject<Block> CANDLE_CAKE = registerBlockOnly("candle_cake", () -> candleCake(CANDLE.get()));
    public static final Map<DyeColor, RegistryObject<Block>> DYED_CANDLE_CAKES = new LinkedHashMap<>();

    static {
        for (DyeColor color : DyeColor.values()) {
            DYED_CANDLE_CAKES.put(color, registerBlockOnly(color.getName() + "_candle_cake", () -> candleCake(DYED_CANDLES.get(color).get())));
        }
    }

    private static Block candleCake(Block candle) {
        return new CandleCakeBlock(candle, AbstractBlock.Properties.copy(Blocks.CAKE).lightLevel(s -> s.getValue(CandleCakeBlock.LIT) ? 3 : 0));
    }

    private static <T extends Block> RegistryObject<T> registerWithItem(String name, Supplier<T> sup, java.util.function.Function<T, Item> item) {
        RegistryObject<T> ret = BLOCKS.register(name, sup);
        ModItems.ITEMS.register(name, () -> item.apply(ret.get()));
        return ret;
    }

    private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> sup) {
        RegistryObject<T> ret = BLOCKS.register(name, sup);
        ModItems.ITEMS.register(name, () -> new BlockItem(ret.get(), new Item.Properties().tab(CavesAndCliffsMod.TAB)));
        return ret;
    }

    private static <T extends Block> RegistryObject<T> registerBlockOnly(String name, Supplier<T> sup) {
        return BLOCKS.register(name, sup);
    }
}
