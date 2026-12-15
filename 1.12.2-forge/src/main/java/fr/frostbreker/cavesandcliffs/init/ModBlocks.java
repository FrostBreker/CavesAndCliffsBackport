package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.block.CaveBlocks;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.*;

public class ModBlocks {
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
    public static Block CHISELED_DEEPSLATE, TUFF;
    public static Block DEEPSLATE_COAL_ORE, DEEPSLATE_IRON_ORE, DEEPSLATE_GOLD_ORE, DEEPSLATE_LAPIS_ORE, DEEPSLATE_REDSTONE_ORE, DEEPSLATE_DIAMOND_ORE, DEEPSLATE_EMERALD_ORE;

    public static Block MOSS_BLOCK, MOSS_CARPET, AZALEA, FLOWERING_AZALEA, AZALEA_LEAVES, FLOWERING_AZALEA_LEAVES;
    public static Block ROOTED_DIRT, HANGING_ROOTS, SPORE_BLOSSOM, BIG_DRIPLEAF, SMALL_DRIPLEAF, GLOW_LICHEN, CAVE_VINES;
    public static Block DRIPSTONE_BLOCK, POINTED_DRIPSTONE, POWDER_SNOW;
    public static Block CANDLE;
    public static final Map<String, Block> DYED_CANDLES = new LinkedHashMap<>();

    public static final String[] COLORS = {"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};

    public static void init() {
        COPPER_ORE = reg("copper_ore", new CaveBlocks.Ore(3.0F, 1, () -> ModItems.RAW_COPPER, 0, 2, 5, false, 0, 0));
        DEEPSLATE_COPPER_ORE = reg("deepslate_copper_ore", new CaveBlocks.Ore(4.5F, 1, () -> ModItems.RAW_COPPER, 0, 2, 5, false, 0, 0));
        RAW_COPPER_BLOCK = reg("raw_copper_block", makeStone(5.0F, 6.0F, 1));
        RAW_IRON_BLOCK = reg("raw_iron_block", makeStone(5.0F, 6.0F, 1));
        RAW_GOLD_BLOCK = reg("raw_gold_block", makeStone(5.0F, 6.0F, 2));

        COPPER_BLOCK = reg("copper_block", makeCopper());
        EXPOSED_COPPER = reg("exposed_copper", makeCopper());
        WEATHERED_COPPER = reg("weathered_copper", makeCopper());
        OXIDIZED_COPPER = reg("oxidized_copper", makeCopper());
        WAXED_COPPER_BLOCK = reg("waxed_copper_block", makeCopper());
        WAXED_EXPOSED_COPPER = reg("waxed_exposed_copper", makeCopper());
        WAXED_WEATHERED_COPPER = reg("waxed_weathered_copper", makeCopper());
        WAXED_OXIDIZED_COPPER = reg("waxed_oxidized_copper", makeCopper());

        CUT_COPPER = reg("cut_copper", makeCopper());
        EXPOSED_CUT_COPPER = reg("exposed_cut_copper", makeCopper());
        WEATHERED_CUT_COPPER = reg("weathered_cut_copper", makeCopper());
        OXIDIZED_CUT_COPPER = reg("oxidized_cut_copper", makeCopper());
        WAXED_CUT_COPPER = reg("waxed_cut_copper", makeCopper());
        WAXED_EXPOSED_CUT_COPPER = reg("waxed_exposed_cut_copper", makeCopper());
        WAXED_WEATHERED_CUT_COPPER = reg("waxed_weathered_cut_copper", makeCopper());
        WAXED_OXIDIZED_CUT_COPPER = reg("waxed_oxidized_cut_copper", makeCopper());

        CUT_COPPER_STAIRS = reg("cut_copper_stairs", new CaveBlocks.CopperStairs(CUT_COPPER.getDefaultState()));
        EXPOSED_CUT_COPPER_STAIRS = reg("exposed_cut_copper_stairs", new CaveBlocks.CopperStairs(EXPOSED_CUT_COPPER.getDefaultState()));
        WEATHERED_CUT_COPPER_STAIRS = reg("weathered_cut_copper_stairs", new CaveBlocks.CopperStairs(WEATHERED_CUT_COPPER.getDefaultState()));
        OXIDIZED_CUT_COPPER_STAIRS = reg("oxidized_cut_copper_stairs", new CaveBlocks.CopperStairs(OXIDIZED_CUT_COPPER.getDefaultState()));
        WAXED_CUT_COPPER_STAIRS = reg("waxed_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_CUT_COPPER.getDefaultState()));
        WAXED_EXPOSED_CUT_COPPER_STAIRS = reg("waxed_exposed_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_EXPOSED_CUT_COPPER.getDefaultState()));
        WAXED_WEATHERED_CUT_COPPER_STAIRS = reg("waxed_weathered_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_WEATHERED_CUT_COPPER.getDefaultState()));
        WAXED_OXIDIZED_CUT_COPPER_STAIRS = reg("waxed_oxidized_cut_copper_stairs", new CaveBlocks.CopperStairs(WAXED_OXIDIZED_CUT_COPPER.getDefaultState()));
        CUT_COPPER_SLAB = reg("cut_copper_slab", new CaveBlocks.CopperSlab());
        EXPOSED_CUT_COPPER_SLAB = reg("exposed_cut_copper_slab", new CaveBlocks.CopperSlab());
        WEATHERED_CUT_COPPER_SLAB = reg("weathered_cut_copper_slab", new CaveBlocks.CopperSlab());
        OXIDIZED_CUT_COPPER_SLAB = reg("oxidized_cut_copper_slab", new CaveBlocks.CopperSlab());
        WAXED_CUT_COPPER_SLAB = reg("waxed_cut_copper_slab", new CaveBlocks.CopperSlab());
        WAXED_EXPOSED_CUT_COPPER_SLAB = reg("waxed_exposed_cut_copper_slab", new CaveBlocks.CopperSlab());
        WAXED_WEATHERED_CUT_COPPER_SLAB = reg("waxed_weathered_cut_copper_slab", new CaveBlocks.CopperSlab());
        WAXED_OXIDIZED_CUT_COPPER_SLAB = reg("waxed_oxidized_cut_copper_slab", new CaveBlocks.CopperSlab());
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

        LIGHTNING_ROD = reg("lightning_rod", new Block(Material.IRON) {
            @Override public boolean isOpaqueCube(IBlockState s) { return false; }
            @Override public boolean isFullCube(IBlockState s) { return false; }
            @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return new AxisAlignedBB(0.375, 0, 0.375, 0.625, 1, 0.625); }
        }.setHardness(3.0F).setResistance(6.0F));

        AMETHYST_BLOCK = reg("amethyst_block", makeGlassStone(1.5F));
        BUDDING_AMETHYST = reg("budding_amethyst", new CaveBlocks.BuddingAmethyst());
        SMALL_AMETHYST_BUD = reg("small_amethyst_bud", new CaveBlocks.AmethystCluster(3, 4, 1.0F / 15.0F, false));
        MEDIUM_AMETHYST_BUD = reg("medium_amethyst_bud", new CaveBlocks.AmethystCluster(4, 3, 2.0F / 15.0F, false));
        LARGE_AMETHYST_BUD = reg("large_amethyst_bud", new CaveBlocks.AmethystCluster(5, 3, 4.0F / 15.0F, false));
        AMETHYST_CLUSTER = reg("amethyst_cluster", new CaveBlocks.AmethystCluster(7, 3, 5.0F / 15.0F, true));

        TINTED_GLASS = reg("tinted_glass", new CaveBlocks.TintedGlass());
        CALCITE = reg("calcite", makeStone(0.75F, 0.75F, 0));
        SMOOTH_BASALT = reg("smooth_basalt", makeStone(1.25F, 4.2F, 0));

        DEEPSLATE = reg("deepslate", new BlockRotatedPillar(Material.ROCK) {
            { setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Y)); }
            @Override public Item getItemDropped(IBlockState s, Random r, int f) { return Item.getItemFromBlock(COBBLED_DEEPSLATE); }
        }.setHardness(3.0F).setResistance(6.0F));
        COBBLED_DEEPSLATE = reg("cobbled_deepslate", makeStone(3.5F, 6.0F, 0));
        COBBLED_DEEPSLATE_SLAB = reg("cobbled_deepslate_slab", new CaveBlocks.Slab(Material.ROCK, 3.5F, 6.0F, 0));
        POLISHED_DEEPSLATE_SLAB = reg("polished_deepslate_slab", new CaveBlocks.Slab(Material.ROCK, 3.5F, 6.0F, 0));
        DEEPSLATE_BRICK_SLAB = reg("deepslate_brick_slab", new CaveBlocks.Slab(Material.ROCK, 3.5F, 6.0F, 0));
        DEEPSLATE_TILE_SLAB = reg("deepslate_tile_slab", new CaveBlocks.Slab(Material.ROCK, 3.5F, 6.0F, 0));
        COBBLED_DEEPSLATE_STAIRS = reg("cobbled_deepslate_stairs", new ModStairs(COBBLED_DEEPSLATE.getDefaultState()));
        COBBLED_DEEPSLATE_WALL = reg("cobbled_deepslate_wall", new ModWall(COBBLED_DEEPSLATE));

        POLISHED_DEEPSLATE = reg("polished_deepslate", makeStone(3.5F, 6.0F, 0));
        POLISHED_DEEPSLATE_STAIRS = reg("polished_deepslate_stairs", new ModStairs(POLISHED_DEEPSLATE.getDefaultState()));
        POLISHED_DEEPSLATE_WALL = reg("polished_deepslate_wall", new ModWall(POLISHED_DEEPSLATE));

        DEEPSLATE_BRICKS = reg("deepslate_bricks", makeStone(3.5F, 6.0F, 0));
        CRACKED_DEEPSLATE_BRICKS = reg("cracked_deepslate_bricks", makeStone(3.5F, 6.0F, 0));
        DEEPSLATE_BRICK_STAIRS = reg("deepslate_brick_stairs", new ModStairs(DEEPSLATE_BRICKS.getDefaultState()));
        DEEPSLATE_BRICK_WALL = reg("deepslate_brick_wall", new ModWall(DEEPSLATE_BRICKS));

        DEEPSLATE_TILES = reg("deepslate_tiles", makeStone(3.5F, 6.0F, 0));
        CRACKED_DEEPSLATE_TILES = reg("cracked_deepslate_tiles", makeStone(3.5F, 6.0F, 0));
        DEEPSLATE_TILE_STAIRS = reg("deepslate_tile_stairs", new ModStairs(DEEPSLATE_TILES.getDefaultState()));
        DEEPSLATE_TILE_WALL = reg("deepslate_tile_wall", new ModWall(DEEPSLATE_TILES));

        CHISELED_DEEPSLATE = reg("chiseled_deepslate", makeStone(3.5F, 6.0F, 0));
        TUFF = reg("tuff", makeStone(1.5F, 6.0F, 0));

        // Vanilla ore drops: fortune multiplier (redstone: +n), and the vanilla XP ranges
        DEEPSLATE_COAL_ORE = reg("deepslate_coal_ore", new CaveBlocks.Ore(4.5F, 0, () -> Items.COAL, 0, 1, 1, false, 0, 2));
        DEEPSLATE_IRON_ORE = reg("deepslate_iron_ore", new CaveBlocks.Ore(4.5F, 1, () -> ModItems.RAW_IRON, 0, 1, 1, false, 0, 0));
        DEEPSLATE_GOLD_ORE = reg("deepslate_gold_ore", new CaveBlocks.Ore(4.5F, 2, () -> ModItems.RAW_GOLD, 0, 1, 1, false, 0, 0));
        DEEPSLATE_LAPIS_ORE = reg("deepslate_lapis_ore", new CaveBlocks.Ore(4.5F, 1, () -> Items.DYE, 4, 4, 9, false, 2, 5));
        DEEPSLATE_REDSTONE_ORE = reg("deepslate_redstone_ore", new CaveBlocks.Ore(4.5F, 2, () -> Items.REDSTONE, 0, 4, 5, true, 1, 5));
        DEEPSLATE_DIAMOND_ORE = reg("deepslate_diamond_ore", new CaveBlocks.Ore(4.5F, 2, () -> Items.DIAMOND, 0, 1, 1, false, 3, 7));
        DEEPSLATE_EMERALD_ORE = reg("deepslate_emerald_ore", new CaveBlocks.Ore(4.5F, 2, () -> Items.EMERALD, 0, 1, 1, false, 3, 7));

        MOSS_BLOCK = reg("moss_block", new Block(Material.GRASS).setHardness(0.1F));
        MOSS_CARPET = reg("moss_carpet", new Block(Material.GRASS) {
            @Override public boolean isOpaqueCube(IBlockState s) { return false; }
            @Override public boolean isFullCube(IBlockState s) { return false; }
            @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return new AxisAlignedBB(0, 0, 0, 1, 0.0625, 1); }
        }.setHardness(0.1F));
        AZALEA = reg("azalea", new CaveBlocks.Plant(0.0F, CaveBlocks.Support.FLOOR));
        FLOWERING_AZALEA = reg("flowering_azalea", new CaveBlocks.Plant(0.0F, CaveBlocks.Support.FLOOR));
        AZALEA_LEAVES = reg("azalea_leaves", new CaveBlocks.AzaleaLeaves(() -> AZALEA));
        FLOWERING_AZALEA_LEAVES = reg("flowering_azalea_leaves", new CaveBlocks.AzaleaLeaves(() -> FLOWERING_AZALEA));
        ROOTED_DIRT = reg("rooted_dirt", new Block(Material.GROUND).setHardness(0.5F));
        HANGING_ROOTS = reg("hanging_roots", new CaveBlocks.Plant(0.0F, CaveBlocks.Support.CEILING));
        SPORE_BLOSSOM = reg("spore_blossom", new CaveBlocks.Plant(0.0F, CaveBlocks.Support.CEILING));
        BIG_DRIPLEAF = reg("big_dripleaf", new CaveBlocks.Plant(0.1F, CaveBlocks.Support.FLOOR));
        SMALL_DRIPLEAF = reg("small_dripleaf", new CaveBlocks.Plant(0.0F, CaveBlocks.Support.FLOOR));
        GLOW_LICHEN = reg("glow_lichen", new CaveBlocks.GlowLichen());
        CAVE_VINES = regBlockOnly("cave_vines", new CaveBlocks.CaveVines());
        DRIPSTONE_BLOCK = reg("dripstone_block", makeStone(1.5F, 1.0F, 0));
        POINTED_DRIPSTONE = reg("pointed_dripstone", new Block(Material.ROCK) {
            @Override public boolean isOpaqueCube(IBlockState s) { return false; }
            @Override public boolean isFullCube(IBlockState s) { return false; }
            @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
            @Override public void neighborChanged(IBlockState s, World w, BlockPos p, Block b, BlockPos from) {
                if (!w.isRemote) {
                    boolean upSupport = !w.isAirBlock(p.up());
                    boolean downSupport = !w.isAirBlock(p.down());
                    if (!upSupport && !downSupport) {
                        net.minecraft.entity.item.EntityFallingBlock fall = new net.minecraft.entity.item.EntityFallingBlock(w, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, s);
                        fall.setHurtEntities(true);
                        w.setBlockToAir(p);
                        w.spawnEntity(fall);
                    }
                }
            }
            @Override public void updateTick(World w, BlockPos p, IBlockState s, Random r) {
                if (w.isRemote || r.nextInt(20) != 0) return;
                BlockPos top = p;
                int len = 1;
                while (len < 7 && w.getBlockState(top.up()).getBlock() == this) { top = top.up(); len++; }
                if (w.getBlockState(top.up()).getBlock() == DRIPSTONE_BLOCK && w.getBlockState(top.up(2)).getMaterial() == Material.WATER) {
                    if (w.isAirBlock(p.down()) && len < 7) {
                        w.setBlockState(p.down(), this.getDefaultState());
                    }
                }
            }
            @Override public void onFallenUpon(World w, BlockPos p, Entity e, float dist) {
                if (dist > 2.0F) e.fall(dist + 2.0F, 2.0F);
                else super.onFallenUpon(w, p, e, dist);
            }
        }.setTickRandomly(true).setHardness(1.5F));

        POWDER_SNOW = regBlockOnly("powder_snow", new CaveBlocks.PowderSnow());

        CANDLE = reg("candle", makeCandle());
        for (String c : COLORS) DYED_CANDLES.put(c, reg(c + "_candle", makeCandle()));
    }

    private static Block makeStone(float hard, float res, int level) {
        Block b = new Block(Material.ROCK).setHardness(hard).setResistance(res);
        b.setHarvestLevel("pickaxe", level);
        return b;
    }

    private static Block makeCopper() {
        return new CaveBlocks.CopperBlock();
    }

    private static Block makeGlassStone(float hard) {
        Block b = new Block(Material.ROCK).setHardness(hard);
        b.setHarvestLevel("pickaxe", 0);
        return b;
    }

    private static Block makeOre(float hard, int level, java.util.function.Supplier<Item> drop, int min, int max) {
        Block b = new Block(Material.ROCK) {
            @Override public Item getItemDropped(IBlockState s, Random r, int f) { return drop.get(); }
            @Override public int quantityDropped(Random r) { return min + (max > min ? r.nextInt(max - min + 1) : 0); }
        }.setHardness(hard).setResistance(3.0F);
        b.setHarvestLevel("pickaxe", level);
        return b;
    }

    private static Block makeCluster(float light, boolean dropsShard) {
        return new Block(Material.ROCK) {
            @Override public boolean isOpaqueCube(IBlockState s) { return false; }
            @Override public boolean isFullCube(IBlockState s) { return false; }
            @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
            @Override public Item getItemDropped(IBlockState s, Random r, int f) { return dropsShard ? ModItems.AMETHYST_SHARD : Items.AIR; }
            @Override public int quantityDropped(Random r) { return dropsShard ? 4 : 0; }
        }.setHardness(1.5F).setLightLevel(light);
    }

    private static Block makePlant(float hard) {
        return new Block(Material.PLANTS) {
            @Override public boolean isOpaqueCube(IBlockState s) { return false; }
            @Override public boolean isFullCube(IBlockState s) { return false; }
            @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return NULL_AABB; }
            @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
        }.setHardness(hard);
    }

    private static Block makeCandle() {
        return new CaveBlocks.Candle();
    }

    private static Block reg(String name, Block b) {
        b.setRegistryName(CavesAndCliffsMod.MOD_ID, name).setTranslationKey(CavesAndCliffsMod.MOD_ID + "." + name).setCreativeTab(CavesAndCliffsMod.TAB);
        ALL_BLOCKS.add(b);
        ITEM_BLOCKS.add(b);
        return b;
    }

    private static Block regBlockOnly(String name, Block b) {
        b.setRegistryName(CavesAndCliffsMod.MOD_ID, name).setTranslationKey(CavesAndCliffsMod.MOD_ID + "." + name);
        ALL_BLOCKS.add(b);
        return b;
    }

    private static class ModStairs extends BlockStairs {
        ModStairs(IBlockState modelState) { super(modelState); this.useNeighborBrightness = true; }
    }

    private static class ModWall extends BlockWall {
        ModWall(Block modelBlock) { super(modelBlock); }
        @Override public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) { items.add(new ItemStack(this, 1, 0)); }
    }
}
