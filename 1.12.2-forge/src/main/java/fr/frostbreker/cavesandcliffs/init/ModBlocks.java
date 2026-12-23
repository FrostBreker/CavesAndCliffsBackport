package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.Amethyst;
import fr.frostbreker.cavesandcliffs.block.Candle;
import fr.frostbreker.cavesandcliffs.block.CaveVines;
import fr.frostbreker.cavesandcliffs.block.Copper;
import fr.frostbreker.cavesandcliffs.block.Dripleaf;
import fr.frostbreker.cavesandcliffs.block.FilledCauldron;
import fr.frostbreker.cavesandcliffs.block.GlowLichen;
import fr.frostbreker.cavesandcliffs.block.Light;
import fr.frostbreker.cavesandcliffs.block.LightningRod;
import fr.frostbreker.cavesandcliffs.block.LushPlants;
import fr.frostbreker.cavesandcliffs.block.Ores;
import fr.frostbreker.cavesandcliffs.block.PointedDripstone;
import fr.frostbreker.cavesandcliffs.block.PowderSnow;
import fr.frostbreker.cavesandcliffs.block.Slab;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ModBlocks {
    public static final List<Block> ALL_BLOCKS = new ArrayList<>();
    public static final List<Block> ITEM_BLOCKS = new ArrayList<>();

    public static Block COPPER_ORE, DEEPSLATE_COPPER_ORE, RAW_COPPER_BLOCK, RAW_IRON_BLOCK, RAW_GOLD_BLOCK;
    public static Block COPPER_BLOCK, EXPOSED_COPPER, WEATHERED_COPPER, OXIDIZED_COPPER;
    public static Block WAXED_COPPER_BLOCK, WAXED_EXPOSED_COPPER, WAXED_WEATHERED_COPPER, WAXED_OXIDIZED_COPPER;
    public static Block CUT_COPPER, EXPOSED_CUT_COPPER, WEATHERED_CUT_COPPER, OXIDIZED_CUT_COPPER;
    public static Block WAXED_CUT_COPPER, WAXED_EXPOSED_CUT_COPPER, WAXED_WEATHERED_CUT_COPPER, WAXED_OXIDIZED_CUT_COPPER;
    public static Block CUT_COPPER_STAIRS, EXPOSED_CUT_COPPER_STAIRS, WEATHERED_CUT_COPPER_STAIRS, OXIDIZED_CUT_COPPER_STAIRS;
    public static Block WAXED_CUT_COPPER_STAIRS, WAXED_EXPOSED_CUT_COPPER_STAIRS, WAXED_WEATHERED_CUT_COPPER_STAIRS, WAXED_OXIDIZED_CUT_COPPER_STAIRS;
    public static Block CUT_COPPER_SLAB, EXPOSED_CUT_COPPER_SLAB, WEATHERED_CUT_COPPER_SLAB, OXIDIZED_CUT_COPPER_SLAB;
    public static Block WAXED_CUT_COPPER_SLAB, WAXED_EXPOSED_CUT_COPPER_SLAB, WAXED_WEATHERED_CUT_COPPER_SLAB, WAXED_OXIDIZED_CUT_COPPER_SLAB;
    public static Block LIGHTNING_ROD;

    public static Block AMETHYST_BLOCK, BUDDING_AMETHYST, SMALL_AMETHYST_BUD, MEDIUM_AMETHYST_BUD, LARGE_AMETHYST_BUD, AMETHYST_CLUSTER;
    public static Block TINTED_GLASS, CALCITE, SMOOTH_BASALT;

    public static Block DEEPSLATE, COBBLED_DEEPSLATE, COBBLED_DEEPSLATE_STAIRS, COBBLED_DEEPSLATE_SLAB, COBBLED_DEEPSLATE_WALL;
    public static Block POLISHED_DEEPSLATE, POLISHED_DEEPSLATE_STAIRS, POLISHED_DEEPSLATE_SLAB, POLISHED_DEEPSLATE_WALL;
    public static Block DEEPSLATE_BRICKS, CRACKED_DEEPSLATE_BRICKS, DEEPSLATE_BRICK_STAIRS, DEEPSLATE_BRICK_SLAB, DEEPSLATE_BRICK_WALL;
    public static Block DEEPSLATE_TILES, CRACKED_DEEPSLATE_TILES, DEEPSLATE_TILE_STAIRS, DEEPSLATE_TILE_SLAB, DEEPSLATE_TILE_WALL;
    public static Block CHISELED_DEEPSLATE, TUFF, INFESTED_DEEPSLATE;
    public static Block DEEPSLATE_COAL_ORE, DEEPSLATE_IRON_ORE, DEEPSLATE_GOLD_ORE, DEEPSLATE_LAPIS_ORE, DEEPSLATE_DIAMOND_ORE, DEEPSLATE_EMERALD_ORE;
    public static Block DEEPSLATE_REDSTONE_ORE, LIT_DEEPSLATE_REDSTONE_ORE;

    public static Block MOSS_BLOCK, MOSS_CARPET, AZALEA, FLOWERING_AZALEA, AZALEA_LEAVES, FLOWERING_AZALEA_LEAVES, POTTED_AZALEA, POTTED_FLOWERING_AZALEA;
    public static Block ROOTED_DIRT, HANGING_ROOTS, SPORE_BLOSSOM, BIG_DRIPLEAF, BIG_DRIPLEAF_STEM, SMALL_DRIPLEAF, CAVE_VINES, CAVE_VINES_PLANT;
    /** A block has 16 states in 1.12: four blocks hold the 64 shapes. The index has the bit 1 for the floor and the bit 2 for the ceiling. */
    public static final Block[] GLOW_LICHENS = new Block[4];
    /** The first of {@link #GLOW_LICHENS}, the one with an item. */
    public static Block GLOW_LICHEN;
    public static Block DRIPSTONE_BLOCK, POINTED_DRIPSTONE, POWDER_SNOW, LAVA_CAULDRON, POWDER_SNOW_CAULDRON, LIGHT;
    public static Block CANDLE;
    public static final Map<String, Block> DYED_CANDLES = new LinkedHashMap<>();

    public static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    /** Orange, light gray terracotta, then the closest colours to warped stem and warped nylium. */
    private static final MapColor[] COPPER_COLORS = {MapColor.ADOBE, MapColor.SILVER_STAINED_HARDENED_CLAY, MapColor.CYAN, MapColor.GREEN_STAINED_HARDENED_CLAY};

    private ModBlocks() {
    }

    public static void init() {
        COPPER_ORE = reg("copper_ore", new Ores.Ore(3.0F, 1, () -> ModItems.RAW_COPPER, 0, 2, 5, false, 0, 0, SoundType.STONE));
        DEEPSLATE_COPPER_ORE = reg("deepslate_copper_ore", new Ores.Ore(4.5F, 1, () -> ModItems.RAW_COPPER, 0, 2, 5, false, 0, 0, ModSoundTypes.DEEPSLATE));
        RAW_COPPER_BLOCK = reg("raw_copper_block", new Stone(5.0F, 6.0F, 1, SoundType.STONE, MapColor.ADOBE));
        RAW_IRON_BLOCK = reg("raw_iron_block", new Stone(5.0F, 6.0F, 1, SoundType.STONE, MapColor.IRON));
        RAW_GOLD_BLOCK = reg("raw_gold_block", new Stone(5.0F, 6.0F, 2, SoundType.STONE, MapColor.GOLD));
        initCopper();

        AMETHYST_BLOCK = reg("amethyst_block", new Amethyst.Full());
        BUDDING_AMETHYST = reg("budding_amethyst", new Amethyst.Budding());
        SMALL_AMETHYST_BUD = reg("small_amethyst_bud", new Amethyst.Cluster(3, 4, 1, false, ModSoundTypes.SMALL_AMETHYST_BUD));
        MEDIUM_AMETHYST_BUD = reg("medium_amethyst_bud", new Amethyst.Cluster(4, 3, 2, false, ModSoundTypes.MEDIUM_AMETHYST_BUD));
        LARGE_AMETHYST_BUD = reg("large_amethyst_bud", new Amethyst.Cluster(5, 3, 4, false, ModSoundTypes.LARGE_AMETHYST_BUD));
        AMETHYST_CLUSTER = reg("amethyst_cluster", new Amethyst.Cluster(7, 3, 5, true, ModSoundTypes.AMETHYST_CLUSTER));
        TINTED_GLASS = reg("tinted_glass", new Amethyst.TintedGlass());
        CALCITE = reg("calcite", new Stone(0.75F, 0.75F, 0, ModSoundTypes.CALCITE, MapColor.WHITE_STAINED_HARDENED_CLAY));
        SMOOTH_BASALT = reg("smooth_basalt", new Stone(1.25F, 4.2F, 0, SoundType.STONE, MapColor.BLACK));
        initDeepslate();
        initCavePlants();

        DRIPSTONE_BLOCK = reg("dripstone_block", new Stone(1.5F, 1.0F, 0, ModSoundTypes.DRIPSTONE, MapColor.BROWN_STAINED_HARDENED_CLAY));
        POINTED_DRIPSTONE = reg("pointed_dripstone", new PointedDripstone());
        POWDER_SNOW = regBlockOnly("powder_snow", new PowderSnow());
        LAVA_CAULDRON = regBlockOnly("lava_cauldron", new FilledCauldron.Lava());
        POWDER_SNOW_CAULDRON = regBlockOnly("powder_snow_cauldron", new FilledCauldron.Snow());
        LIGHT = regBlockOnly("light", new Light());
        ITEM_BLOCKS.add(LIGHT);

        CANDLE = reg("candle", new Candle(MapColor.SAND));
        regBlockOnly("candle_cake", new Candle.Cake(CANDLE));
        for (int i = 0; i < COLORS.length; i++) {
            Block candle = reg(COLORS[i] + "_candle", new Candle(MapColor.getBlockColor(EnumDyeColor.byMetadata(i))));
            DYED_CANDLES.put(COLORS[i], candle);
            regBlockOnly(COLORS[i] + "_candle_cake", new Candle.Cake(candle));
        }
    }

    private static Block[] copper(String suffix, boolean waxed) {
        String[] stages = {"", "exposed_", "weathered_", "oxidized_"};
        Block[] blocks = new Block[4];
        for (int i = 0; i < 4; i++) {
            String name = (waxed ? "waxed_" : "") + stages[i] + (suffix.isEmpty() ? i == 0 ? "copper_block" : "copper" : suffix);
            blocks[i] = reg(name, new Copper.Full(COPPER_COLORS[i]));
        }
        return blocks;
    }

    private static Block[] copperStairs(Block[] full) {
        Block[] blocks = new Block[4];
        for (int i = 0; i < 4; i++) {
            blocks[i] = reg(full[i].getRegistryName().getPath() + "_stairs", new Copper.Stairs(full[i].getDefaultState()));
        }
        return blocks;
    }

    private static Block[] copperSlabs(Block[] full) {
        Block[] blocks = new Block[4];
        for (int i = 0; i < 4; i++) {
            blocks[i] = reg(full[i].getRegistryName().getPath() + "_slab", new Copper.HalfBlock());
        }
        return blocks;
    }

    private static void link(Block[] plain, Block[] waxed) {
        Copper.chain(plain);
        for (int i = 0; i < 4; i++) {
            Copper.wax(plain[i], waxed[i]);
        }
    }

    private static void initCopper() {
        Block[] full = copper("", false);
        COPPER_BLOCK = full[0];
        EXPOSED_COPPER = full[1];
        WEATHERED_COPPER = full[2];
        OXIDIZED_COPPER = full[3];
        Block[] waxedFull = copper("", true);
        WAXED_COPPER_BLOCK = waxedFull[0];
        WAXED_EXPOSED_COPPER = waxedFull[1];
        WAXED_WEATHERED_COPPER = waxedFull[2];
        WAXED_OXIDIZED_COPPER = waxedFull[3];
        Block[] cut = copper("cut_copper", false);
        CUT_COPPER = cut[0];
        EXPOSED_CUT_COPPER = cut[1];
        WEATHERED_CUT_COPPER = cut[2];
        OXIDIZED_CUT_COPPER = cut[3];
        Block[] waxedCut = copper("cut_copper", true);
        WAXED_CUT_COPPER = waxedCut[0];
        WAXED_EXPOSED_CUT_COPPER = waxedCut[1];
        WAXED_WEATHERED_CUT_COPPER = waxedCut[2];
        WAXED_OXIDIZED_CUT_COPPER = waxedCut[3];
        Block[] stairs = copperStairs(cut);
        CUT_COPPER_STAIRS = stairs[0];
        EXPOSED_CUT_COPPER_STAIRS = stairs[1];
        WEATHERED_CUT_COPPER_STAIRS = stairs[2];
        OXIDIZED_CUT_COPPER_STAIRS = stairs[3];
        Block[] waxedStairs = copperStairs(waxedCut);
        WAXED_CUT_COPPER_STAIRS = waxedStairs[0];
        WAXED_EXPOSED_CUT_COPPER_STAIRS = waxedStairs[1];
        WAXED_WEATHERED_CUT_COPPER_STAIRS = waxedStairs[2];
        WAXED_OXIDIZED_CUT_COPPER_STAIRS = waxedStairs[3];
        Block[] slabs = copperSlabs(cut);
        CUT_COPPER_SLAB = slabs[0];
        EXPOSED_CUT_COPPER_SLAB = slabs[1];
        WEATHERED_CUT_COPPER_SLAB = slabs[2];
        OXIDIZED_CUT_COPPER_SLAB = slabs[3];
        Block[] waxedSlabs = copperSlabs(waxedCut);
        WAXED_CUT_COPPER_SLAB = waxedSlabs[0];
        WAXED_EXPOSED_CUT_COPPER_SLAB = waxedSlabs[1];
        WAXED_WEATHERED_CUT_COPPER_SLAB = waxedSlabs[2];
        WAXED_OXIDIZED_CUT_COPPER_SLAB = waxedSlabs[3];
        link(full, waxedFull);
        link(cut, waxedCut);
        link(stairs, waxedStairs);
        link(slabs, waxedSlabs);
        LIGHTNING_ROD = reg("lightning_rod", new LightningRod());
    }

    private static void initDeepslate() {
        DEEPSLATE = reg("deepslate", new Ores.Deepslate());
        COBBLED_DEEPSLATE = reg("cobbled_deepslate", deepslate(ModSoundTypes.DEEPSLATE));
        COBBLED_DEEPSLATE_STAIRS = reg("cobbled_deepslate_stairs", new Stairs(COBBLED_DEEPSLATE, ModSoundTypes.DEEPSLATE));
        COBBLED_DEEPSLATE_SLAB = reg("cobbled_deepslate_slab", new Slab(Material.ROCK, 3.5F, 6.0F, 0, ModSoundTypes.DEEPSLATE));
        COBBLED_DEEPSLATE_WALL = reg("cobbled_deepslate_wall", new Wall(COBBLED_DEEPSLATE, ModSoundTypes.DEEPSLATE));
        POLISHED_DEEPSLATE = reg("polished_deepslate", deepslate(ModSoundTypes.POLISHED_DEEPSLATE));
        POLISHED_DEEPSLATE_STAIRS = reg("polished_deepslate_stairs", new Stairs(POLISHED_DEEPSLATE, ModSoundTypes.POLISHED_DEEPSLATE));
        POLISHED_DEEPSLATE_SLAB = reg("polished_deepslate_slab", new Slab(Material.ROCK, 3.5F, 6.0F, 0, ModSoundTypes.POLISHED_DEEPSLATE));
        POLISHED_DEEPSLATE_WALL = reg("polished_deepslate_wall", new Wall(POLISHED_DEEPSLATE, ModSoundTypes.POLISHED_DEEPSLATE));
        DEEPSLATE_BRICKS = reg("deepslate_bricks", deepslate(ModSoundTypes.DEEPSLATE_BRICKS));
        CRACKED_DEEPSLATE_BRICKS = reg("cracked_deepslate_bricks", deepslate(ModSoundTypes.DEEPSLATE_BRICKS));
        DEEPSLATE_BRICK_STAIRS = reg("deepslate_brick_stairs", new Stairs(DEEPSLATE_BRICKS, ModSoundTypes.DEEPSLATE_BRICKS));
        DEEPSLATE_BRICK_SLAB = reg("deepslate_brick_slab", new Slab(Material.ROCK, 3.5F, 6.0F, 0, ModSoundTypes.DEEPSLATE_BRICKS));
        DEEPSLATE_BRICK_WALL = reg("deepslate_brick_wall", new Wall(DEEPSLATE_BRICKS, ModSoundTypes.DEEPSLATE_BRICKS));
        DEEPSLATE_TILES = reg("deepslate_tiles", deepslate(ModSoundTypes.DEEPSLATE_TILES));
        CRACKED_DEEPSLATE_TILES = reg("cracked_deepslate_tiles", deepslate(ModSoundTypes.DEEPSLATE_TILES));
        DEEPSLATE_TILE_STAIRS = reg("deepslate_tile_stairs", new Stairs(DEEPSLATE_TILES, ModSoundTypes.DEEPSLATE_TILES));
        DEEPSLATE_TILE_SLAB = reg("deepslate_tile_slab", new Slab(Material.ROCK, 3.5F, 6.0F, 0, ModSoundTypes.DEEPSLATE_TILES));
        DEEPSLATE_TILE_WALL = reg("deepslate_tile_wall", new Wall(DEEPSLATE_TILES, ModSoundTypes.DEEPSLATE_TILES));
        CHISELED_DEEPSLATE = reg("chiseled_deepslate", deepslate(ModSoundTypes.DEEPSLATE_BRICKS));
        TUFF = reg("tuff", new Ores.Tuff());
        INFESTED_DEEPSLATE = reg("infested_deepslate", new Ores.InfestedDeepslate());

        // Vanilla ore drops: fortune multiplier (redstone: +n), and the vanilla ranges of experience.
        DEEPSLATE_COAL_ORE = reg("deepslate_coal_ore", ore(0, () -> Items.COAL, 0, 1, 1, 0, 2));
        DEEPSLATE_IRON_ORE = reg("deepslate_iron_ore", ore(1, () -> ModItems.RAW_IRON, 0, 1, 1, 0, 0));
        DEEPSLATE_GOLD_ORE = reg("deepslate_gold_ore", ore(2, () -> ModItems.RAW_GOLD, 0, 1, 1, 0, 0));
        DEEPSLATE_LAPIS_ORE = reg("deepslate_lapis_ore", ore(1, () -> Items.DYE, 4, 4, 9, 2, 5));
        DEEPSLATE_REDSTONE_ORE = reg("deepslate_redstone_ore", new Ores.RedstoneOre(false, () -> Items.REDSTONE));
        LIT_DEEPSLATE_REDSTONE_ORE = regBlockOnly("lit_deepslate_redstone_ore", new Ores.RedstoneOre(true, () -> Items.REDSTONE));
        LIT_DEEPSLATE_REDSTONE_ORE.setTranslationKey(CavesAndCliffsMod.MOD_ID + ".deepslate_redstone_ore");
        DEEPSLATE_DIAMOND_ORE = reg("deepslate_diamond_ore", ore(2, () -> Items.DIAMOND, 0, 1, 1, 3, 7));
        DEEPSLATE_EMERALD_ORE = reg("deepslate_emerald_ore", ore(2, () -> Items.EMERALD, 0, 1, 1, 3, 7));
    }

    private static Block deepslate(SoundType sound) {
        return new Stone(3.5F, 6.0F, 0, sound, MapColor.STONE);
    }

    private static Block ore(int level, java.util.function.Supplier<net.minecraft.item.Item> drop, int meta, int min, int max, int xpMin, int xpMax) {
        return new Ores.Ore(4.5F, level, drop, meta, min, max, false, xpMin, xpMax, ModSoundTypes.DEEPSLATE);
    }

    private static void initCavePlants() {
        MOSS_BLOCK = reg("moss_block", new LushPlants.Moss());
        MOSS_CARPET = reg("moss_carpet", new LushPlants.MossCarpet());
        AZALEA = reg("azalea", new LushPlants.Azalea(ModSoundTypes.AZALEA));
        FLOWERING_AZALEA = reg("flowering_azalea", new LushPlants.Azalea(ModSoundTypes.FLOWERING_AZALEA));
        AZALEA_LEAVES = reg("azalea_leaves", new LushPlants.Leaves(() -> AZALEA));
        FLOWERING_AZALEA_LEAVES = reg("flowering_azalea_leaves", new LushPlants.Leaves(() -> FLOWERING_AZALEA));
        POTTED_AZALEA = regBlockOnly("potted_azalea_bush", new LushPlants.Potted(() -> AZALEA));
        POTTED_FLOWERING_AZALEA = regBlockOnly("potted_flowering_azalea_bush", new LushPlants.Potted(() -> FLOWERING_AZALEA));
        ROOTED_DIRT = reg("rooted_dirt", new LushPlants.RootedDirt());
        HANGING_ROOTS = reg("hanging_roots", new LushPlants.HangingRoots());
        SPORE_BLOSSOM = reg("spore_blossom", new LushPlants.SporeBlossom());
        BIG_DRIPLEAF = reg("big_dripleaf", new Dripleaf.Big());
        BIG_DRIPLEAF_STEM = regBlockOnly("big_dripleaf_stem", new Dripleaf.Stem());
        SMALL_DRIPLEAF = reg("small_dripleaf", new Dripleaf.Small());
        CAVE_VINES = regBlockOnly("cave_vines", new CaveVines.Head());
        CAVE_VINES_PLANT = regBlockOnly("cave_vines_plant", new CaveVines.Plant());
        GLOW_LICHEN = reg("glow_lichen", new GlowLichen(false, false));
        GLOW_LICHENS[0] = GLOW_LICHEN;
        GLOW_LICHENS[1] = regBlockOnly("glow_lichen_down", new GlowLichen(true, false));
        GLOW_LICHENS[2] = regBlockOnly("glow_lichen_up", new GlowLichen(false, true));
        GLOW_LICHENS[3] = regBlockOnly("glow_lichen_down_up", new GlowLichen(true, true));
        for (Block lichen : GLOW_LICHENS) {
            lichen.setTranslationKey(CavesAndCliffsMod.MOD_ID + ".glow_lichen");
        }
    }

    private static Block reg(String name, Block block) {
        regBlockOnly(name, block).setCreativeTab(CavesAndCliffsMod.TAB);
        ITEM_BLOCKS.add(block);
        return block;
    }

    private static Block regBlockOnly(String name, Block block) {
        block.setRegistryName(CavesAndCliffsMod.MOD_ID, name).setTranslationKey(CavesAndCliffsMod.MOD_ID + "." + name);
        ALL_BLOCKS.add(block);
        return block;
    }

    /** A plain block of rock. The resistance is the number of the modern game: 1.12 counts 5/3 of it. */
    private static class Stone extends Block {
        Stone(float hardness, float resistance, int harvestLevel, SoundType sound, MapColor color) {
            super(Material.ROCK, color);
            this.setHardness(hardness).setResistance(resistance * 5.0F / 3.0F);
            this.setSoundType(sound);
            this.setHarvestLevel("pickaxe", harvestLevel);
        }
    }

    private static class Stairs extends BlockStairs {
        Stairs(Block model, SoundType sound) {
            super(model.getDefaultState());
            this.useNeighborBrightness = true;
            this.setSoundType(sound);
            this.setHarvestLevel("pickaxe", 0);
        }
    }

    private static class Wall extends BlockWall {
        Wall(Block model, SoundType sound) {
            super(model);
            this.setSoundType(sound);
            this.setHarvestLevel("pickaxe", 0);
        }

        @Override
        public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
            items.add(new ItemStack(this));
        }
    }
}
