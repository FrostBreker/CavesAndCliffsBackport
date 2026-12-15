package fr.frostbreker.cavesandcliffs.init;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.CaveBlocks;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class ModBlocks {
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

    public static Block DEEPSLATE, COBBLED_DEEPSLATE, COBBLED_DEEPSLATE_STAIRS, COBBLED_DEEPSLATE_SLAB, POLISHED_DEEPSLATE, POLISHED_DEEPSLATE_STAIRS, POLISHED_DEEPSLATE_SLAB;
    public static Block DEEPSLATE_BRICKS, CRACKED_DEEPSLATE_BRICKS, DEEPSLATE_BRICK_STAIRS, DEEPSLATE_BRICK_SLAB;
    public static Block DEEPSLATE_TILES, CRACKED_DEEPSLATE_TILES, DEEPSLATE_TILE_STAIRS, DEEPSLATE_TILE_SLAB;
    public static Block CHISELED_DEEPSLATE, TUFF;
    public static Block DEEPSLATE_COAL_ORE, DEEPSLATE_IRON_ORE, DEEPSLATE_GOLD_ORE, DEEPSLATE_LAPIS_ORE, DEEPSLATE_REDSTONE_ORE, DEEPSLATE_DIAMOND_ORE, DEEPSLATE_EMERALD_ORE;

    public static Block MOSS_BLOCK, MOSS_CARPET, AZALEA, FLOWERING_AZALEA, AZALEA_LEAVES, FLOWERING_AZALEA_LEAVES;
    public static Block ROOTED_DIRT, HANGING_ROOTS, SPORE_BLOSSOM, BIG_DRIPLEAF, SMALL_DRIPLEAF, GLOW_LICHEN, CAVE_VINES;
    public static Block DRIPSTONE_BLOCK, POINTED_DRIPSTONE, POWDER_SNOW, CANDLE;
    public static final Map<String, Block> DYED_CANDLES = new LinkedHashMap<>();
    public static final String[] COLORS = {"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};

    public static void init() {
        COPPER_ORE = reg("copper_ore", makeOre(3.0F, 1, 0, 2, 5, false, 0, 0));
        DEEPSLATE_COPPER_ORE = reg("deepslate_copper_ore", makeOre(4.5F, 1, 0, 2, 5, false, 0, 0));
        RAW_COPPER_BLOCK = reg("raw_copper_block", makeStone(5.0F, 6.0F, 1));
        RAW_IRON_BLOCK = reg("raw_iron_block", makeStone(5.0F, 6.0F, 1));
        RAW_GOLD_BLOCK = reg("raw_gold_block", makeStone(5.0F, 6.0F, 2));

        COPPER_BLOCK = reg("copper_block", makeCopper("copper_block"));
        EXPOSED_COPPER = reg("exposed_copper", makeCopper("exposed_copper"));
        WEATHERED_COPPER = reg("weathered_copper", makeCopper("weathered_copper"));
        OXIDIZED_COPPER = reg("oxidized_copper", makeCopper("oxidized_copper"));
        WAXED_COPPER_BLOCK = reg("waxed_copper_block", makeCopper("copper_block"));
        WAXED_EXPOSED_COPPER = reg("waxed_exposed_copper", makeCopper("exposed_copper"));
        WAXED_WEATHERED_COPPER = reg("waxed_weathered_copper", makeCopper("weathered_copper"));
        WAXED_OXIDIZED_COPPER = reg("waxed_oxidized_copper", makeCopper("oxidized_copper"));

        CUT_COPPER = reg("cut_copper", makeCopper("cut_copper"));
        EXPOSED_CUT_COPPER = reg("exposed_cut_copper", makeCopper("exposed_cut_copper"));
        WEATHERED_CUT_COPPER = reg("weathered_cut_copper", makeCopper("weathered_cut_copper"));
        OXIDIZED_CUT_COPPER = reg("oxidized_cut_copper", makeCopper("oxidized_cut_copper"));
        WAXED_CUT_COPPER = reg("waxed_cut_copper", makeCopper("cut_copper"));
        WAXED_EXPOSED_CUT_COPPER = reg("waxed_exposed_cut_copper", makeCopper("exposed_cut_copper"));
        WAXED_WEATHERED_CUT_COPPER = reg("waxed_weathered_cut_copper", makeCopper("weathered_cut_copper"));
        WAXED_OXIDIZED_CUT_COPPER = reg("waxed_oxidized_cut_copper", makeCopper("oxidized_cut_copper"));

        CUT_COPPER_STAIRS = reg("cut_copper_stairs", new CaveBlocks.CopperStairs(CUT_COPPER));
        EXPOSED_CUT_COPPER_STAIRS = reg("exposed_cut_copper_stairs", new CaveBlocks.CopperStairs(EXPOSED_CUT_COPPER));
        WEATHERED_CUT_COPPER_STAIRS = reg("weathered_cut_copper_stairs", new CaveBlocks.CopperStairs(WEATHERED_CUT_COPPER));
        OXIDIZED_CUT_COPPER_STAIRS = reg("oxidized_cut_copper_stairs", new CaveBlocks.CopperStairs(OXIDIZED_CUT_COPPER));
        WAXED_CUT_COPPER_STAIRS = reg("waxed_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_CUT_COPPER));
        WAXED_EXPOSED_CUT_COPPER_STAIRS = reg("waxed_exposed_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_EXPOSED_CUT_COPPER));
        WAXED_WEATHERED_CUT_COPPER_STAIRS = reg("waxed_weathered_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_WEATHERED_CUT_COPPER));
        WAXED_OXIDIZED_CUT_COPPER_STAIRS = reg("waxed_oxidized_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_OXIDIZED_CUT_COPPER));

        CUT_COPPER_SLAB = regTex("cut_copper_slab", new CaveBlocks.CopperSlab(), "cut_copper");
        EXPOSED_CUT_COPPER_SLAB = regTex("exposed_cut_copper_slab", new CaveBlocks.CopperSlab(), "exposed_cut_copper");
        WEATHERED_CUT_COPPER_SLAB = regTex("weathered_cut_copper_slab", new CaveBlocks.CopperSlab(), "weathered_cut_copper");
        OXIDIZED_CUT_COPPER_SLAB = regTex("oxidized_cut_copper_slab", new CaveBlocks.CopperSlab(), "oxidized_cut_copper");
        WAXED_CUT_COPPER_SLAB = regTex("waxed_cut_copper_slab", new CaveBlocks.CopperSlab(), "cut_copper");
        WAXED_EXPOSED_CUT_COPPER_SLAB = regTex("waxed_exposed_cut_copper_slab", new CaveBlocks.CopperSlab(), "exposed_cut_copper");
        WAXED_WEATHERED_CUT_COPPER_SLAB = regTex("waxed_weathered_cut_copper_slab", new CaveBlocks.CopperSlab(), "weathered_cut_copper");
        WAXED_OXIDIZED_CUT_COPPER_SLAB = regTex("waxed_oxidized_cut_copper_slab", new CaveBlocks.CopperSlab(), "oxidized_cut_copper");

        CaveBlocks.Copper.chain(COPPER_BLOCK, EXPOSED_COPPER, WEATHERED_COPPER, OXIDIZED_COPPER);
        CaveBlocks.Copper.chain(CUT_COPPER, EXPOSED_CUT_COPPER, WEATHERED_CUT_COPPER, OXIDIZED_CUT_COPPER);
        CaveBlocks.Copper.chain(CUT_COPPER_STAIRS, EXPOSED_CUT_COPPER_STAIRS, WEATHERED_CUT_COPPER_STAIRS, OXIDIZED_CUT_COPPER_STAIRS);
        CaveBlocks.Copper.chain(CUT_COPPER_SLAB, EXPOSED_CUT_COPPER_SLAB, WEATHERED_CUT_COPPER_SLAB, OXIDIZED_CUT_COPPER_SLAB);
        CaveBlocks.Copper.wax(COPPER_BLOCK, WAXED_COPPER_BLOCK);
        CaveBlocks.Copper.wax(EXPOSED_COPPER, WAXED_EXPOSED_COPPER);
        CaveBlocks.Copper.wax(WEATHERED_COPPER, WAXED_WEATHERED_COPPER);
        CaveBlocks.Copper.wax(OXIDIZED_COPPER, WAXED_OXIDIZED_COPPER);
        CaveBlocks.Copper.wax(CUT_COPPER, WAXED_CUT_COPPER);
        CaveBlocks.Copper.wax(EXPOSED_CUT_COPPER, WAXED_EXPOSED_CUT_COPPER);
        CaveBlocks.Copper.wax(WEATHERED_CUT_COPPER, WAXED_WEATHERED_CUT_COPPER);
        CaveBlocks.Copper.wax(OXIDIZED_CUT_COPPER, WAXED_OXIDIZED_CUT_COPPER);
        CaveBlocks.Copper.wax(CUT_COPPER_STAIRS, WAXED_CUT_COPPER_STAIRS);
        CaveBlocks.Copper.wax(EXPOSED_CUT_COPPER_STAIRS, WAXED_EXPOSED_CUT_COPPER_STAIRS);
        CaveBlocks.Copper.wax(WEATHERED_CUT_COPPER_STAIRS, WAXED_WEATHERED_CUT_COPPER_STAIRS);
        CaveBlocks.Copper.wax(OXIDIZED_CUT_COPPER_STAIRS, WAXED_OXIDIZED_CUT_COPPER_STAIRS);
        CaveBlocks.Copper.wax(CUT_COPPER_SLAB, WAXED_CUT_COPPER_SLAB);
        CaveBlocks.Copper.wax(EXPOSED_CUT_COPPER_SLAB, WAXED_EXPOSED_CUT_COPPER_SLAB);
        CaveBlocks.Copper.wax(WEATHERED_CUT_COPPER_SLAB, WAXED_WEATHERED_CUT_COPPER_SLAB);
        CaveBlocks.Copper.wax(OXIDIZED_CUT_COPPER_SLAB, WAXED_OXIDIZED_CUT_COPPER_SLAB);

        LIGHTNING_ROD = reg("lightning_rod", new Block(Material.iron) {
            { setBlockBounds(0.375F, 0F, 0.375F, 0.625F, 1F, 0.625F); }
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
        }.setHardness(3.0F).setResistance(6.0F));

        AMETHYST_BLOCK = reg("amethyst_block", makeStone(1.5F, 1.5F, 0));
        BUDDING_AMETHYST = reg("budding_amethyst", new CaveBlocks.BuddingAmethyst());
        SMALL_AMETHYST_BUD = reg("small_amethyst_bud", new CaveBlocks.AmethystCluster(3, 4, 1.0F / 15.0F, false));
        MEDIUM_AMETHYST_BUD = reg("medium_amethyst_bud", new CaveBlocks.AmethystCluster(4, 3, 2.0F / 15.0F, false));
        LARGE_AMETHYST_BUD = reg("large_amethyst_bud", new CaveBlocks.AmethystCluster(5, 3, 4.0F / 15.0F, false));
        AMETHYST_CLUSTER = reg("amethyst_cluster", new CaveBlocks.AmethystCluster(7, 3, 5.0F / 15.0F, true));

        TINTED_GLASS = reg("tinted_glass", new CaveBlocks.TintedGlass());
        CALCITE = reg("calcite", makeStone(0.75F, 0.75F, 0));
        SMOOTH_BASALT = reg("smooth_basalt", makeStone(1.25F, 4.2F, 0));

        DEEPSLATE = reg("deepslate", new Block(Material.rock) {
            @SideOnly(Side.CLIENT) private IIcon topIcon;
            @SideOnly(Side.CLIENT) @Override public void registerBlockIcons(IIconRegister reg) {
                this.blockIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":deepslate");
                this.topIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":deepslate_top");
            }
            @SideOnly(Side.CLIENT) @Override public IIcon getIcon(int side, int meta) {
                return (side == 0 || side == 1) ? topIcon : blockIcon;
            }
            @Override public Item getItemDropped(int meta, Random r, int f) { return Item.getItemFromBlock(COBBLED_DEEPSLATE); }
        }.setHardness(3.0F).setResistance(6.0F));
        COBBLED_DEEPSLATE = reg("cobbled_deepslate", makeStone(3.5F, 6.0F, 0));
        COBBLED_DEEPSLATE_SLAB = regTex("cobbled_deepslate_slab", new CaveBlocks.Slab(Material.rock, 3.5F, 6.0F, 0), "cobbled_deepslate");
        POLISHED_DEEPSLATE_SLAB = regTex("polished_deepslate_slab", new CaveBlocks.Slab(Material.rock, 3.5F, 6.0F, 0), "polished_deepslate");
        DEEPSLATE_BRICK_SLAB = regTex("deepslate_brick_slab", new CaveBlocks.Slab(Material.rock, 3.5F, 6.0F, 0), "deepslate_bricks");
        DEEPSLATE_TILE_SLAB = regTex("deepslate_tile_slab", new CaveBlocks.Slab(Material.rock, 3.5F, 6.0F, 0), "deepslate_tiles");
        COBBLED_DEEPSLATE_STAIRS = reg("cobbled_deepslate_stairs", new ModStairs(COBBLED_DEEPSLATE, 0));
        POLISHED_DEEPSLATE = reg("polished_deepslate", makeStone(3.5F, 6.0F, 0));
        POLISHED_DEEPSLATE_STAIRS = reg("polished_deepslate_stairs", new ModStairs(POLISHED_DEEPSLATE, 0));
        DEEPSLATE_BRICKS = reg("deepslate_bricks", makeStone(3.5F, 6.0F, 0));
        CRACKED_DEEPSLATE_BRICKS = reg("cracked_deepslate_bricks", makeStone(3.5F, 6.0F, 0));
        DEEPSLATE_BRICK_STAIRS = reg("deepslate_brick_stairs", new ModStairs(DEEPSLATE_BRICKS, 0));
        DEEPSLATE_TILES = reg("deepslate_tiles", makeStone(3.5F, 6.0F, 0));
        CRACKED_DEEPSLATE_TILES = reg("cracked_deepslate_tiles", makeStone(3.5F, 6.0F, 0));
        DEEPSLATE_TILE_STAIRS = reg("deepslate_tile_stairs", new ModStairs(DEEPSLATE_TILES, 0));
        CHISELED_DEEPSLATE = reg("chiseled_deepslate", makeStone(3.5F, 6.0F, 0));
        TUFF = reg("tuff", makeStone(1.5F, 6.0F, 0));

        // Vanilla ore drops: fortune multiplier (redstone: +n), and the vanilla XP ranges
        DEEPSLATE_COAL_ORE = reg("deepslate_coal_ore", makeOre(4.5F, 0, 1, 1, 1, false, 0, 2));
        DEEPSLATE_IRON_ORE = reg("deepslate_iron_ore", makeOre(4.5F, 1, 2, 1, 1, false, 0, 0));
        DEEPSLATE_GOLD_ORE = reg("deepslate_gold_ore", makeOre(4.5F, 2, 3, 1, 1, false, 0, 0));
        DEEPSLATE_LAPIS_ORE = reg("deepslate_lapis_ore", makeOre(4.5F, 1, 4, 4, 9, false, 2, 5));
        DEEPSLATE_REDSTONE_ORE = reg("deepslate_redstone_ore", makeOre(4.5F, 2, 5, 4, 5, true, 1, 5));
        DEEPSLATE_DIAMOND_ORE = reg("deepslate_diamond_ore", makeOre(4.5F, 2, 6, 1, 1, false, 3, 7));
        DEEPSLATE_EMERALD_ORE = reg("deepslate_emerald_ore", makeOre(4.5F, 2, 7, 1, 1, false, 3, 7));

        MOSS_BLOCK = reg("moss_block", new Block(Material.grass) {}.setHardness(0.1F));
        MOSS_CARPET = reg("moss_carpet", new Block(Material.grass) {
            { setBlockBounds(0F, 0F, 0F, 1F, 0.0625F, 1F); }
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
        }.setHardness(0.1F).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":moss_block"));
        AZALEA = reg("azalea", new CaveBlocks.Plant(0F, CaveBlocks.FLOOR).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":azalea_side"));
        FLOWERING_AZALEA = reg("flowering_azalea", new CaveBlocks.Plant(0F, CaveBlocks.FLOOR).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":flowering_azalea_side"));
        CaveBlocks.AzaleaLeaves azaleaLeaves = new CaveBlocks.AzaleaLeaves("azalea_leaves");
        azaleaLeaves.setSapling(AZALEA);
        AZALEA_LEAVES = reg("azalea_leaves", azaleaLeaves);
        CaveBlocks.AzaleaLeaves floweringLeaves = new CaveBlocks.AzaleaLeaves("flowering_azalea_leaves");
        floweringLeaves.setSapling(FLOWERING_AZALEA);
        FLOWERING_AZALEA_LEAVES = reg("flowering_azalea_leaves", floweringLeaves);
        ROOTED_DIRT = reg("rooted_dirt", new Block(Material.ground) {}.setHardness(0.5F));
        HANGING_ROOTS = reg("hanging_roots", new CaveBlocks.Plant(0F, CaveBlocks.CEILING));
        SPORE_BLOSSOM = reg("spore_blossom", new CaveBlocks.Plant(0F, CaveBlocks.CEILING));
        BIG_DRIPLEAF = reg("big_dripleaf", new CaveBlocks.Plant(0.1F, CaveBlocks.FLOOR).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":big_dripleaf_top"));
        SMALL_DRIPLEAF = reg("small_dripleaf", new CaveBlocks.Plant(0F, CaveBlocks.FLOOR).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":small_dripleaf_top"));
        GLOW_LICHEN = reg("glow_lichen", new CaveBlocks.GlowLichen());
        CAVE_VINES = reg("cave_vines", new CaveBlocks.CaveVines());
        DRIPSTONE_BLOCK = reg("dripstone_block", makeStone(1.5F, 1.0F, 0));
        POINTED_DRIPSTONE = reg("pointed_dripstone", new Block(Material.rock) {
            { setTickRandomly(true); }
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
            @Override public int getRenderType() { return 1; }
            @Override public void onNeighborBlockChange(World w, int x, int y, int z, Block b) {
                if (!w.isRemote && w.isAirBlock(x, y + 1, z) && w.isAirBlock(x, y - 1, z)) {
                    net.minecraft.entity.item.EntityFallingBlock fall = new net.minecraft.entity.item.EntityFallingBlock(w, x + 0.5, y + 0.5, z + 0.5, this, 0);
                    fall.func_145806_a(true);
                    w.setBlockToAir(x, y, z);
                    w.spawnEntityInWorld(fall);
                }
            }
            @Override public void updateTick(World w, int x, int y, int z, Random r) {
                if (w.isRemote || r.nextInt(20) != 0) return;
                int ty = y, len = 1;
                while (len < 7 && w.getBlock(x, ty + 1, z) == this) { ty++; len++; }
                if (w.getBlock(x, ty + 1, z) == DRIPSTONE_BLOCK && w.getBlock(x, ty + 2, z).getMaterial() == Material.water) {
                    if (w.isAirBlock(x, y - 1, z) && len < 7) {
                        w.setBlock(x, y - 1, z, this);
                    }
                }
            }
            @Override public void onFallenUpon(World w, int x, int y, int z, Entity e, float dist) {
                if (dist > 2.0F) e.attackEntityFrom(DamageSource.fall, (dist - 1.0F) * 2.0F);
            }
        }.setHardness(1.5F).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":pointed_dripstone_up_tip"));

        POWDER_SNOW = reg("powder_snow", new CaveBlocks.PowderSnow());

        CANDLE = reg("candle", new CaveBlocks.Candle("candle"));
        for (String c : COLORS) DYED_CANDLES.put(c, reg(c + "_candle", new CaveBlocks.Candle(c + "_candle")));
    }

    private static Block makeStone(float h, float r, int lvl) {
        Block b = new Block(Material.rock) {}.setHardness(h).setResistance(r);
        b.setHarvestLevel("pickaxe", lvl);
        return b;
    }

    private static Block makeCopper(String tex) {
        return new CaveBlocks.CopperBlock(tex);
    }

    private static Block makeOre(float h, int lvl, final int dropType, int min, int max, boolean additive, int xpMin, int xpMax) {
        return new CaveBlocks.Ore(h, lvl, dropType == 4 ? 4 : 0, min, max, additive, xpMin, xpMax) {
            @Override protected Item drop() {
                switch (dropType) {
                    case 0: return ModItems.RAW_COPPER;
                    case 1: return Items.coal;
                    case 2: return ModItems.RAW_IRON;
                    case 3: return ModItems.RAW_GOLD;
                    case 4: return Items.dye;
                    case 5: return Items.redstone;
                    case 6: return Items.diamond;
                    default: return Items.emerald;
                }
            }
        };
    }

    private static Block makeCross(String tex, float light, final boolean dropsShard) {
        return new Block(Material.plants) {
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
            @Override public int getRenderType() { return 1; }
            @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World w, int x, int y, int z) { return null; }
            @Override public Item getItemDropped(int m, Random r, int f) { return dropsShard ? ModItems.AMETHYST_SHARD : super.getItemDropped(m, r, f); }
            @Override public int quantityDropped(Random r) { return dropsShard ? 4 : 1; }
        }.setHardness(0.5F).setLightLevel(light).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":" + tex);
    }

    private static Block makeCandle(String tex) {
        return new Block(Material.circuits) {
            { setBlockBounds(0.4F, 0F, 0.4F, 0.6F, 0.4F, 0.6F); }
            @Override public boolean isOpaqueCube() { return false; }
            @Override public boolean renderAsNormalBlock() { return false; }
        }.setHardness(0.1F).setLightLevel(0.6F).setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":" + tex);
    }

    private static Block regTex(String name, Block b, String tex) {
        b.setBlockName(CavesAndCliffsMod.MOD_ID + "." + name).setCreativeTab(CavesAndCliffsMod.TAB)
                .setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":" + tex);
        GameRegistry.registerBlock(b, name);
        return b;
    }

    private static Block reg(String name, Block b) {
        b.setBlockName(CavesAndCliffsMod.MOD_ID + "." + name).setCreativeTab(CavesAndCliffsMod.TAB);
        if (!name.startsWith("waxed_") && !name.endsWith("_candle") && !name.equals("candle") && !name.equals("moss_carpet")
                && !name.equals("azalea") && !name.equals("flowering_azalea") && !name.equals("big_dripleaf") && !name.equals("small_dripleaf")
                && !name.equals("cave_vines") && !name.equals("pointed_dripstone") && !name.equals("deepslate")
                && !(b instanceof CaveBlocks.CopperBlock)) {
            b.setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":" + name);
        }
        GameRegistry.registerBlock(b, name);
        return b;
    }

    private static class ModStairs extends BlockStairs {
        ModStairs(Block base, int meta) { super(base, meta); this.useNeighborBrightness = true; }
    }
}
