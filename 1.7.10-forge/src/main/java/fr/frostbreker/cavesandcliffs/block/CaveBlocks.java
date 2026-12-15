package fr.frostbreker.cavesandcliffs.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Caves &amp; Cliffs (1.17/1.18) blocks with their vanilla behaviour, for 1.7.10.
 * Honeycomb does not exist in 1.7.10, so a slime ball is the waxing item (same substitute as the candle recipe).
 */
public final class CaveBlocks {
    private CaveBlocks() {}

    // ------------------------------------------------------------------ copper

    /** Oxidation chain, scraping (axe) and waxing. Metadata (stairs facing) is kept on every swap. */
    public static final class Copper {
        static final Map<Block, Block> NEXT = new HashMap<Block, Block>();
        static final Map<Block, Block> PREVIOUS = new HashMap<Block, Block>();
        static final Map<Block, Block> WAX = new HashMap<Block, Block>();
        static final Map<Block, Block> UNWAX = new HashMap<Block, Block>();
        static final Map<Block, Integer> AGE = new HashMap<Block, Integer>();

        private Copper() {}

        public static void chain(Block... stages) {
            for (int i = 0; i < stages.length; i++) {
                AGE.put(stages[i], i);
                if (i + 1 < stages.length) {
                    NEXT.put(stages[i], stages[i + 1]);
                    PREVIOUS.put(stages[i + 1], stages[i]);
                }
            }
        }

        public static void wax(Block plain, Block waxed) {
            WAX.put(plain, waxed);
            UNWAX.put(waxed, plain);
        }

        /** Vanilla ChangeOverTimeBlock: 0.05688889 chance per random tick, slowed by younger copper nearby. */
        static void randomTick(Block self, World world, int x, int y, int z, Random random) {
            Block next = NEXT.get(self);
            if (next == null || random.nextFloat() >= 0.05688889F) return;
            int age = AGE.get(self);
            int older = 0;
            int same = 0;
            for (int dx = -4; dx <= 4; dx++) {
                for (int dy = -4; dy <= 4; dy++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        int dist = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                        if (dist > 4 || dist == 0) continue;
                        Integer other = AGE.get(world.getBlock(x + dx, y + dy, z + dz));
                        if (other == null) continue;
                        if (other < age) return;
                        if (other > age) older++;
                        else same++;
                    }
                }
            }
            float f = (float) (older + 1) / (float) (older + same + 1);
            float chance = f * f * (age == 0 ? 0.75F : 1.0F);
            if (random.nextFloat() < chance) {
                world.setBlock(x, y, z, next, world.getBlockMetadata(x, y, z), 3);
            }
        }

        static boolean activate(Block self, World world, int x, int y, int z, EntityPlayer player) {
            ItemStack stack = player.getCurrentEquippedItem();
            if (stack == null) return false;
            Block target = null;
            boolean wax = false;
            if (stack.getItem() == Items.slime_ball && WAX.containsKey(self)) {
                target = WAX.get(self);
                wax = true;
                if (!player.capabilities.isCreativeMode) stack.stackSize--;
            } else if (stack.getItem().getToolClasses(stack).contains("axe")) {
                if (UNWAX.containsKey(self)) target = UNWAX.get(self);
                else if (PREVIOUS.containsKey(self)) target = PREVIOUS.get(self);
                if (target != null) stack.damageItem(1, player);
            }
            if (target == null) return false;
            if (!world.isRemote) {
                world.setBlock(x, y, z, target, world.getBlockMetadata(x, y, z), 3);
                world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, wax ? "mob.slime.small" : "random.anvil_land", 0.5F, 1.5F);
            }
            return true;
        }
    }

    public static class CopperBlock extends Block {
        public CopperBlock(String texture) {
            super(Material.iron);
            this.setHardness(3.0F).setResistance(6.0F);
            this.setStepSound(soundTypeMetal);
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
            this.setBlockTextureName(CavesAndCliffsMod.MOD_ID + ":" + texture);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (!world.isRemote) Copper.randomTick(this, world, x, y, z, random);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
            return Copper.activate(this, world, x, y, z, player);
        }
    }

    public static class CopperStairs extends BlockStairs {
        public CopperStairs(Block base) {
            super(base, 0);
            this.useNeighborBrightness = true;
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (!world.isRemote) Copper.randomTick(this, world, x, y, z, random);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
            return Copper.activate(this, world, x, y, z, player);
        }
    }

    // ------------------------------------------------------------------ ores

    /** Vanilla ore: fortune multiplier (or +n for redstone) and the vanilla XP range. */
    public abstract static class Ore extends Block {
        private final int meta;
        private final int min;
        private final int max;
        private final boolean additiveFortune;
        private final int xpMin;
        private final int xpMax;

        public Ore(float hardness, int level, int meta, int min, int max, boolean additiveFortune, int xpMin, int xpMax) {
            super(Material.rock);
            this.meta = meta;
            this.min = min;
            this.max = max;
            this.additiveFortune = additiveFortune;
            this.xpMin = xpMin;
            this.xpMax = xpMax;
            this.setHardness(hardness).setResistance(3.0F);
            this.setStepSound(soundTypePiston);
            this.setHarvestLevel("pickaxe", level);
        }

        /** Resolved lazily: blocks are registered before the items they drop. */
        protected abstract Item drop();

        @Override public Item getItemDropped(int m, Random rand, int fortune) { return drop(); }
        @Override public int damageDropped(int m) { return meta; }
        @Override public int quantityDropped(Random random) { return min + (max > min ? random.nextInt(max - min + 1) : 0); }

        @Override
        public int quantityDroppedWithBonus(int fortune, Random random) {
            int base = quantityDropped(random);
            if (fortune <= 0) return base;
            if (additiveFortune) return base + random.nextInt(fortune + 1);
            int bonus = random.nextInt(fortune + 2) - 1;
            return base * (Math.max(bonus, 0) + 1);
        }

        @Override
        public int getExpDrop(IBlockAccess world, int m, int fortune) {
            if (xpMax <= 0) return 0;
            return MathHelper.getRandomIntegerInRange(new Random(), xpMin, xpMax);
        }
    }

    // ------------------------------------------------------------------ amethyst

    /**
     * Buds and clusters. Metadata is the facing (ForgeDirection ordinal). 1.7.10 cross rendering cannot rotate,
     * so the facing drives the hit box, the support rule and growth, not the model.
     */
    public static class AmethystCluster extends Block {
        public static int renderId = 1;
        private final float height;
        private final float inset;
        private final boolean cluster;

        public AmethystCluster(int height, int xz, float light, boolean cluster) {
            super(Material.glass);
            this.height = height / 16.0F;
            this.inset = xz / 16.0F;
            this.cluster = cluster;
            this.setHardness(1.5F);
            this.setStepSound(soundTypeGlass);
            this.setLightLevel(light);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderType() { return renderId; }
        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World w, int x, int y, int z) { return null; }

        @Override
        public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
            float h = height;
            float o = inset;
            switch (ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z))) {
                case DOWN: setBlockBounds(o, 1 - h, o, 1 - o, 1, 1 - o); break;
                case NORTH: setBlockBounds(o, o, 1 - h, 1 - o, 1 - o, 1); break;
                case SOUTH: setBlockBounds(o, o, 0, 1 - o, 1 - o, h); break;
                case WEST: setBlockBounds(1 - h, o, o, 1, 1 - o, 1 - o); break;
                case EAST: setBlockBounds(0, o, o, h, 1 - o, 1 - o); break;
                default: setBlockBounds(o, 0, o, 1 - o, h, 1 - o);
            }
        }

        private static boolean supported(World world, int x, int y, int z, ForgeDirection facing) {
            ForgeDirection back = facing.getOpposite();
            return world.isSideSolid(x + back.offsetX, y + back.offsetY, z + back.offsetZ, facing);
        }

        @Override
        public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
            return supported(world, x, y, z, ForgeDirection.getOrientation(side));
        }

        @Override
        public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
            return side;
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!supported(world, x, y, z, ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z)))) {
                this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                world.setBlockToAir(x, y, z);
            }
        }

        @Override public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int metadata) { return true; }
        @Override protected ItemStack createStackedBlock(int meta) { return new ItemStack(this, 1, 0); }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
            ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
            if (!cluster) return drops; // buds only drop with silk touch
            EntityPlayer player = harvesters.get();
            ItemStack held = player != null ? player.getCurrentEquippedItem() : null;
            boolean pickaxe = held != null && held.getItem().getToolClasses(held).contains("pickaxe");
            int count;
            if (pickaxe) {
                int bonus = fortune > 0 ? Math.max(world.rand.nextInt(fortune + 2) - 1, 0) : 0;
                count = 4 * (bonus + 1);
            } else {
                count = 2;
            }
            drops.add(new ItemStack(ModItems.AMETHYST_SHARD, count));
            return drops;
        }
    }

    public static class BuddingAmethyst extends Block {
        public BuddingAmethyst() {
            super(Material.glass);
            this.setHardness(1.5F);
            this.setStepSound(soundTypeGlass);
            this.setTickRandomly(true);
            this.setHarvestLevel("pickaxe", 0);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote || random.nextInt(5) != 0) return;
            ForgeDirection dir = ForgeDirection.VALID_DIRECTIONS[random.nextInt(6)];
            int tx = x + dir.offsetX, ty = y + dir.offsetY, tz = z + dir.offsetZ;
            Block there = world.getBlock(tx, ty, tz);
            Block next = null;
            if (there.isAir(world, tx, ty, tz) || (there == Blocks.water && world.getBlockMetadata(tx, ty, tz) == 0)) {
                next = ModBlocks.SMALL_AMETHYST_BUD;
            } else if (world.getBlockMetadata(tx, ty, tz) == dir.ordinal()) {
                if (there == ModBlocks.SMALL_AMETHYST_BUD) next = ModBlocks.MEDIUM_AMETHYST_BUD;
                else if (there == ModBlocks.MEDIUM_AMETHYST_BUD) next = ModBlocks.LARGE_AMETHYST_BUD;
                else if (there == ModBlocks.LARGE_AMETHYST_BUD) next = ModBlocks.AMETHYST_CLUSTER;
            }
            if (next != null) world.setBlock(tx, ty, tz, next, dir.ordinal(), 3);
        }

        /** Vanilla: budding amethyst drops nothing, even with silk touch. */
        @Override public int quantityDropped(Random random) { return 0; }
        @Override public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int metadata) { return false; }
    }

    /** Vanilla tinted glass always drops itself. */
    public static class TintedGlass extends BlockGlass {
        public TintedGlass() {
            super(Material.glass, false);
            this.setLightOpacity(255);
            this.setHardness(0.3F);
            this.setStepSound(soundTypeGlass);
        }

        @Override public int getRenderBlockPass() { return 1; }
        @Override public int quantityDropped(Random random) { return 1; }
    }

    // ------------------------------------------------------------------ azalea leaves

    /** Leaves that decay away from logs and drop azalea (5 %, fortune) and sticks (2 %); itself with shears or silk touch. */
    public static class AzaleaLeaves extends BlockLeaves {
        private static final float[] SAPLING_CHANCE = {0.05F, 0.0625F, 0.083333336F, 0.1F};
        private static final float[] STICK_CHANCE = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};
        private final String texture;
        private Block sapling;

        public AzaleaLeaves(String texture) {
            this.texture = texture;
            this.setHardness(0.2F);
            this.setLightOpacity(1);
            this.setStepSound(soundTypeGrass);
        }

        public void setSapling(Block sapling) { this.sapling = sapling; }

        @Override public String[] func_150125_e() { return new String[]{texture}; }
        @Override public IIcon getIcon(int side, int meta) { return blockIcon; }
        @SideOnly(Side.CLIENT) @Override public void registerBlockIcons(IIconRegister reg) { blockIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":" + texture); }
        @Override public boolean isOpaqueCube() { return false; }
        @SideOnly(Side.CLIENT) @Override public boolean shouldSideBeRendered(IBlockAccess w, int x, int y, int z, int side) { return true; }
        // Azalea leaves are not biome-tinted
        @SideOnly(Side.CLIENT) @Override public int getBlockColor() { return 0xFFFFFF; }
        @SideOnly(Side.CLIENT) @Override public int getRenderColor(int meta) { return 0xFFFFFF; }
        @SideOnly(Side.CLIENT) @Override public int colorMultiplier(IBlockAccess w, int x, int y, int z) { return 0xFFFFFF; }

        /** Player-placed leaves never decay (vanilla "persistent"). */
        @Override
        public int onBlockPlaced(World world, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
            return 4;
        }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
            ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
            if (sapling != null && world.rand.nextFloat() < SAPLING_CHANCE[Math.min(fortune, 3)]) drops.add(new ItemStack(sapling));
            if (world.rand.nextFloat() < STICK_CHANCE[Math.min(fortune, 4)]) drops.add(new ItemStack(Items.stick, 1 + world.rand.nextInt(2)));
            return drops;
        }

        @Override public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int metadata) { return true; }
        @Override protected ItemStack createStackedBlock(int meta) { return new ItemStack(this, 1, 0); }

        @Override
        public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
            ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
            ret.add(new ItemStack(this, 1, 0));
            return ret;
        }
    }

    // ------------------------------------------------------------------ plants

    public static final int FLOOR = 0, CEILING = 1, ANY = 2;

    /** Cross-rendered plants that pop off when their support is removed (vanilla canSurvive rules). */
    public static class Plant extends Block {
        private final int support;

        public Plant(float hardness, int support) {
            super(Material.plants);
            this.support = support;
            this.setHardness(hardness);
            this.setStepSound(soundTypeGrass);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderType() { return 1; }
        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World w, int x, int y, int z) { return null; }

        @Override
        public boolean canBlockStay(World world, int x, int y, int z) {
            switch (support) {
                case FLOOR: return world.isSideSolid(x, y - 1, z, ForgeDirection.UP);
                case CEILING: return world.getBlock(x, y + 1, z) == this || world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN);
                default:
                    for (ForgeDirection d : ForgeDirection.VALID_DIRECTIONS) {
                        if (world.isSideSolid(x + d.offsetX, y + d.offsetY, z + d.offsetZ, d.getOpposite())) return true;
                    }
                    return false;
            }
        }

        @Override public boolean canPlaceBlockAt(World world, int x, int y, int z) { return super.canPlaceBlockAt(world, x, y, z) && canBlockStay(world, x, y, z); }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!canBlockStay(world, x, y, z)) {
                this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                world.setBlockToAir(x, y, z);
            }
        }
    }

    /** Glow lichen: light 7, only drops with shears. */
    public static class GlowLichen extends Plant implements IShearable {
        public GlowLichen() {
            super(0.2F, ANY);
            this.setLightLevel(7.0F / 15.0F);
        }

        @Override public int quantityDropped(Random random) { return 0; }
        @Override public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) { return true; }
        @Override public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
            ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
            ret.add(new ItemStack(this));
            return ret;
        }
        @Override public boolean isReplaceable(IBlockAccess world, int x, int y, int z) { return true; }
    }

    /** Cave vines: metadata 1 = glow berries; light 14 only with berries; berries grow and are picked by hand. */
    public static class CaveVines extends Plant {
        @SideOnly(Side.CLIENT) private IIcon litIcon;

        public CaveVines() {
            super(0.0F, CEILING);
            this.setTickRandomly(true);
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void registerBlockIcons(IIconRegister reg) {
            blockIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":cave_vines");
            litIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":cave_vines_lit");
        }

        @SideOnly(Side.CLIENT) @Override public IIcon getIcon(int side, int meta) { return (meta & 1) == 1 ? litIcon : blockIcon; }
        @Override public int getLightValue(IBlockAccess world, int x, int y, int z) { return (world.getBlockMetadata(x, y, z) & 1) == 1 ? 14 : 0; }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (world.isRemote) return;
            if (world.getBlockMetadata(x, y, z) == 0 && random.nextFloat() < 0.11F) world.setBlockMetadataWithNotify(x, y, z, 1, 2);
            if (random.nextFloat() < 0.1F && world.isAirBlock(x, y - 1, z) && vineLength(world, x, y, z) < 26) {
                world.setBlock(x, y - 1, z, this, random.nextFloat() < 0.11F ? 1 : 0, 2);
            }
        }

        private int vineLength(World world, int x, int y, int z) {
            int n = 1;
            while (n < 26 && world.getBlock(x, y + n, z) == this) n++;
            return n;
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
            if (world.getBlockMetadata(x, y, z) != 1) return false;
            if (!world.isRemote) {
                dropBlockAsItem(world, x, y, z, new ItemStack(ModItems.GLOW_BERRIES));
                world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.pop", 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
                world.setBlockMetadataWithNotify(x, y, z, 0, 2);
            }
            return true;
        }

        @Override
        public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
            ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
            if (metadata == 1) drops.add(new ItemStack(ModItems.GLOW_BERRIES));
            return drops;
        }
    }

    // ------------------------------------------------------------------ candles

    /** Candles: metadata bits 0-1 = count - 1, bit 2 = lit. Light 3 per lit candle. */
    public static class Candle extends Block {
        public static int renderId = 0;
        private final String texture;
        @SideOnly(Side.CLIENT) private IIcon litIcon;

        public Candle(String texture) {
            super(Material.circuits);
            this.texture = texture;
            this.setHardness(0.1F);
            this.setStepSound(soundTypeCloth);
            this.setBlockBounds(7 / 16F, 0F, 7 / 16F, 9 / 16F, 6 / 16F, 9 / 16F);
        }

        @Override public int getRenderType() { return renderId; }

        @SideOnly(Side.CLIENT)
        @Override
        public void registerBlockIcons(IIconRegister reg) {
            blockIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":" + texture);
            litIcon = reg.registerIcon(CavesAndCliffsMod.MOD_ID + ":" + texture + "_lit");
        }

        @SideOnly(Side.CLIENT) @Override public IIcon getIcon(int side, int meta) { return (meta & 4) != 0 ? litIcon : blockIcon; }
        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getLightValue(IBlockAccess w, int x, int y, int z) { int m = w.getBlockMetadata(x, y, z); return (m & 4) != 0 ? 3 * ((m & 3) + 1) : 0; }
        @Override public int quantityDropped(int meta, int fortune, Random random) { return (meta & 3) + 1; }
        @Override public int damageDropped(int meta) { return 0; }

        @Override
        public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
            switch (world.getBlockMetadata(x, y, z) & 3) {
                case 0: setBlockBounds(7 / 16F, 0F, 7 / 16F, 9 / 16F, 6 / 16F, 9 / 16F); break;
                case 1: setBlockBounds(5 / 16F, 0F, 6 / 16F, 11 / 16F, 6 / 16F, 9 / 16F); break;
                case 2: setBlockBounds(5 / 16F, 0F, 6 / 16F, 10 / 16F, 6 / 16F, 11 / 16F); break;
                default: setBlockBounds(5 / 16F, 0F, 5 / 16F, 11 / 16F, 6 / 16F, 10 / 16F);
            }
        }

        @Override public boolean canPlaceBlockAt(World world, int x, int y, int z) { return super.canPlaceBlockAt(world, x, y, z) && world.isSideSolid(x, y - 1, z, ForgeDirection.UP); }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
            if (!world.isSideSolid(x, y - 1, z, ForgeDirection.UP)) {
                this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
                world.setBlockToAir(x, y, z);
            }
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy, float hz) {
            ItemStack stack = player.getCurrentEquippedItem();
            int meta = world.getBlockMetadata(x, y, z);
            boolean lit = (meta & 4) != 0;
            if (stack != null && stack.getItem() == Item.getItemFromBlock(this) && (meta & 3) < 3) {
                if (!world.isRemote) {
                    world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "step.cloth", 1.0F, 1.0F);
                    if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return true;
            }
            if (!lit && stack != null && (stack.getItem() == Items.flint_and_steel || stack.getItem() == Items.fire_charge)) {
                if (!world.isRemote) {
                    world.setBlockMetadataWithNotify(x, y, z, meta | 4, 3);
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "fire.ignite", 1.0F, 1.0F);
                    if (stack.getItem() == Items.flint_and_steel) stack.damageItem(1, player);
                    else if (!player.capabilities.isCreativeMode) stack.stackSize--;
                }
                return true;
            }
            if (lit && stack == null) {
                if (!world.isRemote) {
                    world.setBlockMetadataWithNotify(x, y, z, meta & 3, 3);
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "random.fizz", 1.0F, 1.0F);
                }
                return true;
            }
            return false;
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
            if ((world.getBlockMetadata(x, y, z) & 4) != 0) world.spawnParticle("flame", x + 0.5, y + 0.5, z + 0.5, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ powder snow

    /** Powder snow: sink and freeze; leather boots let you walk on top; any leather armour piece prevents freezing. */
    public static class PowderSnow extends Block {
        public PowderSnow() {
            super(Material.snow);
            this.setHardness(0.25F);
            this.setStepSound(soundTypeSnow);
        }

        public static boolean wearsLeatherBoots(Entity entity) {
            if (!(entity instanceof EntityLivingBase)) return false;
            ItemStack boots = ((EntityLivingBase) entity).getEquipmentInSlot(1);
            return boots != null && boots.getItem() == Items.leather_boots;
        }

        public static boolean wearsLeather(EntityLivingBase living) {
            for (int slot = 1; slot <= 4; slot++) {
                ItemStack s = living.getEquipmentInSlot(slot);
                if (s != null && s.getItem() instanceof ItemArmor && ((ItemArmor) s.getItem()).getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH) return true;
            }
            return false;
        }

        @Override
        @SuppressWarnings({"rawtypes", "unchecked"})
        public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity) {
            if (entity != null && entity.fallDistance <= 2.5F && wearsLeatherBoots(entity) && !entity.isSneaking()
                    && entity.boundingBox.minY > y + 1.0 - 1.0E-5) {
                AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
                if (mask.intersectsWith(box)) list.add(box);
            }
        }

        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World w, int x, int y, int z) { return null; }
        @Override public boolean isOpaqueCube() { return false; }

        @Override
        public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
            if (!(entity instanceof EntityLivingBase)) return;
            if (!wearsLeatherBoots(entity) || entity.boundingBox.minY < y + 1.0 - 1.0E-5) entity.setInWeb();
            entity.getEntityData().setLong(PowderSnowFreezing.IN_SNOW_TAG, world.getTotalWorldTime());
        }

        @Override public int quantityDropped(Random random) { return 0; }
    }

    /** Tick helper for the vanilla freeze meter (140 ticks to freeze, 1 damage every 40 ticks once frozen). */
    public static final class PowderSnowFreezing {
        public static final String IN_SNOW_TAG = "cavesandcliffs:in_powder_snow";
        public static final String FROZEN_TAG = "cavesandcliffs:ticks_frozen";
        public static final int FREEZE_TICKS = 140;
        public static final DamageSource FREEZE = new DamageSource("freeze") {{ setDamageBypassesArmor(); }};

        private PowderSnowFreezing() {}

        public static void tick(EntityLivingBase living) {
            if (living.worldObj.isRemote) return;
            NBTTagCompound data = living.getEntityData();
            if (living.isBurning()) {
                data.removeTag(FROZEN_TAG);
                return;
            }
            int frozen = data.getInteger(FROZEN_TAG);
            boolean inSnow = data.getLong(IN_SNOW_TAG) >= living.worldObj.getTotalWorldTime() - 1;
            if (inSnow && !PowderSnow.wearsLeather(living)) frozen = Math.min(FREEZE_TICKS, frozen + 1);
            else frozen = Math.max(0, frozen - 2);
            if (frozen == 0) data.removeTag(FROZEN_TAG);
            else data.setInteger(FROZEN_TAG, frozen);
            if (frozen >= FREEZE_TICKS && living.ticksExisted % 40 == 0) living.attackEntityFrom(FREEZE, 1.0F);
        }
    }

    /** Full top/bottom/double slab for Deepslate & Cut Copper in 1.7.10 (meta 0=bottom, 1=top, 2=double; drops 2 when double). */
    public static class Slab extends Block {
        public Slab(Material mat, float hardness, float resistance, int harvestLevel) {
            super(mat);
            this.setHardness(hardness);
            this.setResistance(resistance);
            this.setHarvestLevel("pickaxe", harvestLevel);
            this.useNeighborBrightness = true;
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }

        @Override
        public void setBlockBoundsBasedOnState(IBlockAccess w, int x, int y, int z) {
            int m = w.getBlockMetadata(x, y, z);
            if (m == 2) this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            else if (m == 1) this.setBlockBounds(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
            else this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        @Override
        public void setBlockBoundsForItemRender() {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }

        @Override
        public int onBlockPlaced(World w, int x, int y, int z, int side, float hx, float hy, float hz, int meta) {
            return (side == 0 || (side != 1 && hy > 0.5F)) ? 1 : 0;
        }

        @Override
        public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float hx, float hy, float hz) {
            ItemStack held = p.getCurrentEquippedItem();
            int m = w.getBlockMetadata(x, y, z);
            if (m != 2 && held != null && held.getItem() == Item.getItemFromBlock(this)) {
                boolean merge = (m == 0 && side == 1) || (m == 1 && side == 0);
                if (merge) {
                    if (!w.isRemote) {
                        w.setBlockMetadataWithNotify(x, y, z, 2, 3);
                        if (!p.capabilities.isCreativeMode) held.stackSize--;
                    }
                    return true;
                }
            }
            return super.onBlockActivated(w, x, y, z, p, side, hx, hy, hz);
        }

        @Override public int quantityDropped(int meta, int fortune, Random r) { return meta == 2 ? 2 : 1; }
    }

    /** Oxidizing / waxable / scrapable Cut Copper Slab in 1.7.10. */
    public static class CopperSlab extends Slab {
        public CopperSlab() {
            super(Material.iron, 3.0F, 6.0F, 1);
            this.setStepSound(soundTypeMetal);
            this.setTickRandomly(true);
        }

        @Override
        public void updateTick(World w, int x, int y, int z, Random r) {
            if (w.isRemote) return;
            Block next = Copper.NEXT.get(this);
            if (next != null && r.nextFloat() < 0.05688889F) {
                w.setBlock(x, y, z, next, w.getBlockMetadata(x, y, z), 3);
            }
        }

        @Override
        public boolean onBlockActivated(World w, int x, int y, int z, EntityPlayer p, int side, float hx, float hy, float hz) {
            ItemStack held = p.getCurrentEquippedItem();
            int m = w.getBlockMetadata(x, y, z);
            if (held != null && held.getItem() instanceof net.minecraft.item.ItemAxe) {
                Block out = Copper.UNWAX.get(this);
                if (out == null) out = Copper.PREVIOUS.get(this);
                if (out != null) {
                    if (!w.isRemote) {
                        w.setBlock(x, y, z, out, m, 3);
                        held.damageItem(1, p);
                    }
                    return true;
                }
            } else if (held != null && held.getItem() == Items.slime_ball) {
                Block waxed = Copper.WAX.get(this);
                if (waxed != null) {
                    if (!w.isRemote) {
                        w.setBlock(x, y, z, waxed, m, 3);
                        if (!p.capabilities.isCreativeMode) held.stackSize--;
                    }
                    return true;
                }
            }
            return super.onBlockActivated(w, x, y, z, p, side, hx, hy, hz);
        }
    }
}
