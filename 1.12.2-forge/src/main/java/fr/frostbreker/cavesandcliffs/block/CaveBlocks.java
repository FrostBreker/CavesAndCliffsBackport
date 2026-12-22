package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * Caves &amp; Cliffs (1.17/1.18) blocks with their vanilla behaviour, for 1.12.2.
 * Honeycomb does not exist in 1.12, so a slime ball is the waxing item (same substitute as the candle recipe).
 */
public final class CaveBlocks {
    private CaveBlocks() {}

    // ------------------------------------------------------------------ copper

    /** Oxidation chain, scraping (axe) and waxing for copper blocks and cut copper stairs. */
    public static final class Copper {
        static final Map<Block, Block> NEXT = new HashMap<>();
        static final Map<Block, Block> PREVIOUS = new HashMap<>();
        static final Map<Block, Block> WAX = new HashMap<>();
        static final Map<Block, Block> UNWAX = new HashMap<>();
        static final Map<Block, Integer> AGE = new HashMap<>();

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
        static void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Block next = NEXT.get(state.getBlock());
            if (next == null || random.nextFloat() >= 0.05688889F) return;
            int age = AGE.get(state.getBlock());
            int older = 0;
            int same = 0;
            for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-4, -4, -4), pos.add(4, 4, 4))) {
                int dist = Math.abs(p.getX() - pos.getX()) + Math.abs(p.getY() - pos.getY()) + Math.abs(p.getZ() - pos.getZ());
                if (dist > 4 || p.equals(pos)) continue;
                Integer other = AGE.get(world.getBlockState(p).getBlock());
                if (other == null) continue;
                if (other < age) return;
                if (other > age) older++;
                else same++;
            }
            float f = (float) (older + 1) / (float) (older + same + 1);
            float chance = f * f * (age == 0 ? 0.75F : 1.0F);
            if (random.nextFloat() < chance) {
                world.setBlockState(pos, copyProperties(state, next));
            }
        }

        static boolean activate(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            Block block = state.getBlock();
            Block target = null;
            int event = 0;
            if (stack.getItem() == Items.SLIME_BALL && WAX.containsKey(block)) {
                target = WAX.get(block);
                event = 3003; // wax on particles
                if (!player.capabilities.isCreativeMode) stack.shrink(1);
            } else if (stack.getItem() instanceof ItemAxe) {
                if (UNWAX.containsKey(block)) {
                    target = UNWAX.get(block);
                    event = 3004; // wax off
                } else if (PREVIOUS.containsKey(block)) {
                    target = PREVIOUS.get(block);
                    event = 3005; // scrape
                }
                if (target != null) stack.damageItem(1, player);
            }
            if (target == null) return false;
            if (!world.isRemote) {
                world.setBlockState(pos, copyProperties(state, target), 11);
                world.playSound(null, pos, event == 3003 ? SoundEvents.ENTITY_SLIME_SQUISH : SoundEvents.ITEM_ARMOR_EQUIP_IRON,
                        SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            return true;
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        static IBlockState copyProperties(IBlockState from, Block to) {
            IBlockState result = to.getDefaultState();
            for (IProperty prop : from.getPropertyKeys()) {
                if (result.getPropertyKeys().contains(prop)) {
                    result = result.withProperty(prop, (Comparable) from.getValue(prop));
                }
            }
            return result;
        }
    }

    public static class CopperBlock extends Block {
        public CopperBlock() {
            super(Material.IRON);
            this.setHardness(3.0F).setResistance(6.0F);
            this.setSoundType(SoundType.METAL);
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Copper.randomTick(world, pos, state, random);
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                        EnumFacing facing, float hitX, float hitY, float hitZ) {
            return Copper.activate(world, pos, state, player, hand);
        }
    }

    public static class CopperStairs extends BlockStairs {
        public CopperStairs(IBlockState modelState) {
            super(modelState);
            this.useNeighborBrightness = true;
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Copper.randomTick(world, pos, state, random);
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                        EnumFacing facing, float hitX, float hitY, float hitZ) {
            return Copper.activate(world, pos, state, player, hand);
        }
    }

    // ------------------------------------------------------------------ ores

    /** Vanilla ore: fortune multiplier (or +n for redstone) and the vanilla XP range. */
    public static class Ore extends Block {
        private final Supplier<Item> drop;
        private final int meta;
        private final int min;
        private final int max;
        private final boolean additiveFortune;
        private final int xpMin;
        private final int xpMax;

        public Ore(float hardness, int level, Supplier<Item> drop, int meta, int min, int max, boolean additiveFortune, int xpMin, int xpMax) {
            super(Material.ROCK);
            this.drop = drop;
            this.meta = meta;
            this.min = min;
            this.max = max;
            this.additiveFortune = additiveFortune;
            this.xpMin = xpMin;
            this.xpMax = xpMax;
            this.setHardness(hardness).setResistance(3.0F);
            this.setSoundType(SoundType.STONE);
            this.setHarvestLevel("pickaxe", level);
        }

        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return drop.get(); }
        @Override public int damageDropped(IBlockState state) { return meta; }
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
        public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
            if (xpMax <= 0) return 0;
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            return MathHelper.getInt(rand, xpMin, xpMax);
        }
    }

    // ------------------------------------------------------------------ amethyst

    public static class AmethystCluster extends Block {
        public static final PropertyDirection FACING = PropertyDirection.create("facing");
        private final AxisAlignedBB[] boxes = new AxisAlignedBB[6];
        private final boolean cluster;

        public AmethystCluster(int height, int xz, float light, boolean cluster) {
            super(Material.GLASS);
            this.cluster = cluster;
            double h = height / 16.0;
            double o = xz / 16.0;
            boxes[EnumFacing.UP.getIndex()] = new AxisAlignedBB(o, 0, o, 1 - o, h, 1 - o);
            boxes[EnumFacing.DOWN.getIndex()] = new AxisAlignedBB(o, 1 - h, o, 1 - o, 1, 1 - o);
            boxes[EnumFacing.NORTH.getIndex()] = new AxisAlignedBB(o, o, 1 - h, 1 - o, 1 - o, 1);
            boxes[EnumFacing.SOUTH.getIndex()] = new AxisAlignedBB(o, o, 0, 1 - o, 1 - o, h);
            boxes[EnumFacing.EAST.getIndex()] = new AxisAlignedBB(0, o, o, h, 1 - o, 1 - o);
            boxes[EnumFacing.WEST.getIndex()] = new AxisAlignedBB(1 - h, o, o, 1, 1 - o, 1 - o);
            this.setHardness(1.5F);
            this.setSoundType(SoundType.GLASS);
            this.setLightLevel(light);
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING); }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(FACING, EnumFacing.byIndex(meta)); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getIndex(); }
        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @Override public boolean isFullCube(IBlockState s) { return false; }
        @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
        @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return boxes[s.getValue(FACING).getIndex()]; }

        @Override
        public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side) {
            BlockPos support = pos.offset(side.getOpposite());
            return world.getBlockState(support).isSideSolid(world, support, side);
        }

        @Override
        public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ,
                                                int meta, EntityLivingBase placer) {
            return getDefaultState().withProperty(FACING, facing);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            EnumFacing facing = state.getValue(FACING);
            BlockPos support = pos.offset(facing.getOpposite());
            if (!world.getBlockState(support).isSideSolid(world, support, facing)) {
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockToAir(pos);
            }
        }

        @Override public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) { return true; }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            if (!cluster) return; // buds only drop with silk touch
            EntityPlayer player = harvesters.get();
            boolean pickaxe = player != null && player.getHeldItemMainhand().getItem() instanceof ItemPickaxe;
            int count;
            if (pickaxe) {
                Random rand = world instanceof World ? ((World) world).rand : RANDOM;
                int bonus = fortune > 0 ? Math.max(rand.nextInt(fortune + 2) - 1, 0) : 0;
                count = 4 * (bonus + 1);
            } else {
                count = 2;
            }
            drops.add(new ItemStack(ModItems.AMETHYST_SHARD, count));
        }
    }

    public static class BuddingAmethyst extends Block {
        public BuddingAmethyst() {
            super(Material.GLASS);
            this.setHardness(1.5F);
            this.setSoundType(SoundType.GLASS);
            this.setTickRandomly(true);
            this.setHarvestLevel("pickaxe", 0);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (random.nextInt(5) != 0) return;
            EnumFacing dir = EnumFacing.values()[random.nextInt(6)];
            BlockPos target = pos.offset(dir);
            IBlockState there = world.getBlockState(target);
            Block next = null;
            if (there.getBlock().isAir(there, world, target)
                    || (there.getBlock() == Blocks.WATER && there.getValue(net.minecraft.block.BlockLiquid.LEVEL) == 0)) {
                next = ModBlocks.SMALL_AMETHYST_BUD;
            } else if (there.getBlock() instanceof AmethystCluster && there.getValue(AmethystCluster.FACING) == dir) {
                if (there.getBlock() == ModBlocks.SMALL_AMETHYST_BUD) next = ModBlocks.MEDIUM_AMETHYST_BUD;
                else if (there.getBlock() == ModBlocks.MEDIUM_AMETHYST_BUD) next = ModBlocks.LARGE_AMETHYST_BUD;
                else if (there.getBlock() == ModBlocks.LARGE_AMETHYST_BUD) next = ModBlocks.AMETHYST_CLUSTER;
            }
            if (next != null) {
                world.setBlockState(target, next.getDefaultState().withProperty(AmethystCluster.FACING, dir));
            }
        }

        /** Vanilla: budding amethyst drops nothing, even with silk touch. */
        @Override public int quantityDropped(Random random) { return 0; }
        @Override public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) { return false; }
    }

    /** Vanilla tinted glass always drops itself. */
    public static class TintedGlass extends BlockGlass {
        public TintedGlass() {
            super(Material.GLASS, false);
            this.setHardness(0.3F);
            this.setSoundType(SoundType.GLASS);
        }

        @Override public int getLightOpacity(IBlockState s, IBlockAccess w, BlockPos p) { return 255; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.TRANSLUCENT; }
        @Override public int quantityDropped(Random random) { return 1; }
        @Override protected boolean canSilkHarvest() { return true; }
    }

    // ------------------------------------------------------------------ azalea leaves

    /** Leaves that decay away from logs and drop azalea (5 %, fortune) and sticks (2 %); itself only with shears or silk touch. */
    public static class AzaleaLeaves extends BlockLeaves {
        private static final float[] SAPLING_CHANCE = {0.05F, 0.0625F, 0.083333336F, 0.1F};
        private static final float[] STICK_CHANCE = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};
        private final Supplier<Block> sapling;

        public AzaleaLeaves(Supplier<Block> sapling) {
            this.sapling = sapling;
            this.setHardness(0.2F);
            this.setLightOpacity(1);
            this.setSoundType(SoundType.PLANT);
            this.setDefaultState(this.blockState.getBaseState().withProperty(CHECK_DECAY, true).withProperty(DECAYABLE, true));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, CHECK_DECAY, DECAYABLE); }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return getDefaultState().withProperty(DECAYABLE, (meta & 4) == 0).withProperty(CHECK_DECAY, (meta & 8) > 0);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            int meta = 0;
            if (!state.getValue(DECAYABLE)) meta |= 4;
            if (state.getValue(CHECK_DECAY)) meta |= 8;
            return meta;
        }

        @Override public BlockPlanks.EnumType getWoodType(int meta) { return BlockPlanks.EnumType.OAK; }
        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT_MIPPED; }

        @SideOnly(Side.CLIENT)
        @Override
        public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
            return true;
        }

        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Item.getItemFromBlock(sapling.get()); }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            Random rand = world instanceof World ? ((World) world).rand : RANDOM;
            int f = Math.min(fortune, 3);
            if (rand.nextFloat() < SAPLING_CHANCE[f]) drops.add(new ItemStack(sapling.get()));
            if (rand.nextFloat() < STICK_CHANCE[Math.min(fortune, 4)]) drops.add(new ItemStack(Items.STICK, 1 + rand.nextInt(2)));
        }

        @Override protected boolean canSilkHarvest() { return true; }

        @Override
        public NonNullList<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
            return NonNullList.withSize(1, new ItemStack(this));
        }
    }

    // ------------------------------------------------------------------ plants

    public enum Support { FLOOR, CEILING, ANY }

    /** Plants that pop off when their support is removed (vanilla canSurvive rules). */
    public static class Plant extends Block {
        private final Support support;

        public Plant(float hardness, Support support) {
            super(Material.PLANTS);
            this.support = support;
            this.setHardness(hardness);
            this.setSoundType(SoundType.PLANT);
        }

        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @Override public boolean isFullCube(IBlockState s) { return false; }
        @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return NULL_AABB; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }

        protected boolean canStay(World world, BlockPos pos) {
            switch (support) {
                case FLOOR: return world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP);
                case CEILING: {
                    IBlockState up = world.getBlockState(pos.up());
                    return up.getBlock() == this || up.isSideSolid(world, pos.up(), EnumFacing.DOWN);
                }
                default:
                    for (EnumFacing f : EnumFacing.values()) {
                        BlockPos p = pos.offset(f);
                        if (world.getBlockState(p).isSideSolid(world, p, f.getOpposite())) return true;
                    }
                    return false;
            }
        }

        @Override public boolean canPlaceBlockAt(World world, BlockPos pos) { return super.canPlaceBlockAt(world, pos) && canStay(world, pos); }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!canStay(world, pos)) {
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockToAir(pos);
            }
        }
    }

    /** Glow lichen: light 7, only drops with shears. */
    public static class GlowLichen extends Plant implements IShearable {
        public GlowLichen() {
            super(0.2F, Support.ANY);
            this.setLightLevel(7.0F / 15.0F);
            this.setSoundType(SoundType.PLANT);
        }

        @Override public int quantityDropped(Random random) { return 0; }
        @Override public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) { return true; }
        @Override public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
            return Collections.singletonList(new ItemStack(this));
        }
        @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return true; }
    }

    /** Cave vines: light 14 only with glow berries; berries grow (11 % per random tick) and are picked by hand. */
    /** Azalea: bone meal grows an azalea tree (vanilla: 45 % chance, with room for a sapling to grow). */
    public static class Azalea extends Plant implements IGrowable {
        public Azalea() { super(0.0F, Support.FLOOR); }

        @Override public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) { return world.isAirBlock(pos.up()); }
        @Override public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) { return rand.nextFloat() < 0.45F; }

        @Override
        public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
            int height = 4 + rand.nextInt(2);
            for (int y = 1; y <= height + 1; y++) {
                if (!isReplaceable(world, pos.up(y))) return;
            }
            Material ground = world.getBlockState(pos.down()).getMaterial();
            if (ground == Material.GROUND || ground == Material.GRASS) {
                world.setBlockState(pos.down(), ModBlocks.ROOTED_DIRT.getDefaultState());
            }
            for (int y = 0; y < height; y++) {
                world.setBlockState(pos.up(y), Blocks.LOG.getDefaultState());
            }
            for (int dy = height - 1; dy <= height + 1; dy++) {
                int radius = dy == height + 1 ? 1 : 2;
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (radius == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2 && rand.nextBoolean()) continue;
                        BlockPos p = pos.add(dx, dy, dz);
                        if (!world.isAirBlock(p)) continue;
                        Block leaves = rand.nextInt(4) == 0 ? ModBlocks.FLOWERING_AZALEA_LEAVES : ModBlocks.AZALEA_LEAVES;
                        world.setBlockState(p, leaves.getDefaultState().withProperty(BlockLeaves.CHECK_DECAY, false));
                    }
                }
            }
        }

        private static boolean isReplaceable(World world, BlockPos pos) {
            return world.isAirBlock(pos) || world.getBlockState(pos).getMaterial() == Material.LEAVES;
        }
    }

    /** Lightning rod: gives a redstone signal for 8 ticks when lightning strikes it. */
    public static class LightningRod extends Block {
        public static final PropertyBool POWERED = PropertyBool.create("powered");
        private static final AxisAlignedBB AABB = new AxisAlignedBB(0.375, 0, 0.375, 0.625, 1, 0.625);
        private static final int ACTIVATION_TICKS = 8;
        private static final int ATTRACTION_RANGE = 128;

        public LightningRod() {
            super(Material.IRON);
            this.setHardness(3.0F);
            this.setResistance(6.0F);
            this.setDefaultState(this.blockState.getBaseState().withProperty(POWERED, false));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, POWERED); }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(POWERED, (meta & 1) == 1); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(POWERED) ? 1 : 0; }
        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @Override public boolean isFullCube(IBlockState s) { return false; }
        @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return AABB; }

        @Override public boolean canProvidePower(IBlockState state) { return true; }
        @Override public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return state.getValue(POWERED) ? 15 : 0; }
        /** The block below the rod gets a strong signal. */
        @Override public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) { return side == EnumFacing.UP ? getWeakPower(state, world, pos, side) : 0; }

        public void onLightningStrike(World world, BlockPos pos, IBlockState state) {
            world.setBlockState(pos, state.withProperty(POWERED, true), 3);
            world.notifyNeighborsOfStateChange(pos.down(), this, false);
            world.scheduleUpdate(pos, this, ACTIVATION_TICKS);
        }

        @Override
        public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
            if (!world.isRemote && state.getValue(POWERED)) {
                world.setBlockState(pos, state.withProperty(POWERED, false), 3);
                world.notifyNeighborsOfStateChange(pos.down(), this, false);
            }
        }

        @Override
        public void breakBlock(World world, BlockPos pos, IBlockState state) {
            if (state.getValue(POWERED)) world.notifyNeighborsOfStateChange(pos.down(), this, false);
            super.breakBlock(world, pos, state);
        }

        /** Closest rod that is the highest block of its column, in the loaded chunks around a strike. */
        @Nullable
        public static BlockPos findRod(World world, BlockPos strike) {
            BlockPos best = null;
            double bestDistance = (double) ATTRACTION_RANGE * ATTRACTION_RANGE;
            for (int cx = (strike.getX() - ATTRACTION_RANGE) >> 4; cx <= (strike.getX() + ATTRACTION_RANGE) >> 4; cx++) {
                for (int cz = (strike.getZ() - ATTRACTION_RANGE) >> 4; cz <= (strike.getZ() + ATTRACTION_RANGE) >> 4; cz++) {
                    net.minecraft.world.chunk.Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
                    if (chunk == null) continue;
                    for (int i = 0; i < 256; i++) {
                        BlockPos top = chunk.getPrecipitationHeight(new BlockPos((cx << 4) + (i & 15), 0, (cz << 4) + (i >> 4))).down();
                        double distance = top.distanceSq(strike);
                        if (distance <= bestDistance && chunk.getBlockState(top).getBlock() instanceof LightningRod) {
                            best = top;
                            bestDistance = distance;
                        }
                    }
                }
            }
            return best;
        }
    }

    public static class CaveVines extends Plant {
        public static final PropertyBool BERRIES = PropertyBool.create("berries");

        public CaveVines() {
            super(0.0F, Support.CEILING);
            this.setSoundType(SoundType.PLANT);
            this.setTickRandomly(true);
            this.setDefaultState(this.blockState.getBaseState().withProperty(BERRIES, false));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, BERRIES); }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(BERRIES, (meta & 1) == 1); }
        @Override public int getMetaFromState(IBlockState state) { return state.getValue(BERRIES) ? 1 : 0; }
        @Override public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) { return state.getValue(BERRIES) ? 14 : 0; }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (!state.getValue(BERRIES) && random.nextFloat() < 0.11F) {
                world.setBlockState(pos, state.withProperty(BERRIES, true), 2);
            }
            // Vanilla head growth: 10 % chance to grow one block down
            if (random.nextFloat() < 0.1F && world.isAirBlock(pos.down()) && vineLength(world, pos) < 26) {
                world.setBlockState(pos.down(), getDefaultState().withProperty(BERRIES, random.nextFloat() < 0.11F), 2);
            }
        }

        private int vineLength(World world, BlockPos pos) {
            int n = 1;
            BlockPos p = pos.up();
            while (n < 26 && world.getBlockState(p).getBlock() == this) { n++; p = p.up(); }
            return n;
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                        EnumFacing facing, float hitX, float hitY, float hitZ) {
            if (!state.getValue(BERRIES)) return false;
            if (!world.isRemote) {
                spawnAsEntity(world, pos, new ItemStack(ModItems.GLOW_BERRIES));
                world.playSound(null, pos, SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.BLOCKS, 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
                world.setBlockState(pos, state.withProperty(BERRIES, false), 2);
            }
            return true;
        }

        @Override
        public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
            if (state.getValue(BERRIES)) drops.add(new ItemStack(ModItems.GLOW_BERRIES));
        }

        @Override
        public ItemStack getPickBlock(IBlockState state, net.minecraft.util.math.RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
            return new ItemStack(ModItems.GLOW_BERRIES);
        }
    }

    // ------------------------------------------------------------------ candles

    /** Candles: 1 to 4 per block, light 3 per lit candle, lit with flint and steel, put out by hand. */
    public static class Candle extends Block {
        public static final PropertyInteger CANDLES = PropertyInteger.create("candles", 1, 4);
        public static final PropertyBool LIT = PropertyBool.create("lit");
        private static final AxisAlignedBB[] BOXES = {
                new AxisAlignedBB(7 / 16.0, 0, 7 / 16.0, 9 / 16.0, 6 / 16.0, 9 / 16.0),
                new AxisAlignedBB(5 / 16.0, 0, 6 / 16.0, 11 / 16.0, 6 / 16.0, 9 / 16.0),
                new AxisAlignedBB(5 / 16.0, 0, 6 / 16.0, 10 / 16.0, 6 / 16.0, 11 / 16.0),
                new AxisAlignedBB(5 / 16.0, 0, 5 / 16.0, 11 / 16.0, 6 / 16.0, 10 / 16.0)};

        public Candle() {
            super(Material.CIRCUITS);
            this.setHardness(0.1F);
            this.setSoundType(SoundType.CLOTH);
            this.setDefaultState(this.blockState.getBaseState().withProperty(CANDLES, 1).withProperty(LIT, false));
        }

        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, CANDLES, LIT); }
        @Override public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(CANDLES, (meta & 3) + 1).withProperty(LIT, (meta & 4) != 0); }
        @Override public int getMetaFromState(IBlockState s) { return (s.getValue(CANDLES) - 1) | (s.getValue(LIT) ? 4 : 0); }
        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @Override public boolean isFullCube(IBlockState s) { return false; }
        @Override public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return BlockFaceShape.UNDEFINED; }
        @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT; }
        @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return BOXES[s.getValue(CANDLES) - 1]; }
        @Override public int getLightValue(IBlockState s, IBlockAccess w, BlockPos p) { return s.getValue(LIT) ? 3 * s.getValue(CANDLES) : 0; }
        @Override public int quantityDropped(IBlockState state, int fortune, Random random) { return state.getValue(CANDLES); }

        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP);
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) {
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockToAir(pos);
            }
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand,
                                        EnumFacing facing, float hitX, float hitY, float hitZ) {
            ItemStack stack = player.getHeldItem(hand);
            if (stack.getItem() == Item.getItemFromBlock(this) && state.getValue(CANDLES) < 4) {
                if (!world.isRemote) {
                    world.setBlockState(pos, state.withProperty(CANDLES, state.getValue(CANDLES) + 1), 3);
                    world.playSound(null, pos, SoundEvents.BLOCK_CLOTH_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if (!player.capabilities.isCreativeMode) stack.shrink(1);
                }
                return true;
            }
            if (!state.getValue(LIT) && (stack.getItem() == Items.FLINT_AND_STEEL || stack.getItem() == Items.FIRE_CHARGE)) {
                if (!world.isRemote) {
                    world.setBlockState(pos, state.withProperty(LIT, true), 11);
                    world.playSound(null, pos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if (stack.getItem() == Items.FLINT_AND_STEEL) stack.damageItem(1, player);
                    else if (!player.capabilities.isCreativeMode) stack.shrink(1);
                }
                return true;
            }
            if (state.getValue(LIT) && stack.isEmpty()) {
                if (!world.isRemote) {
                    world.setBlockState(pos, state.withProperty(LIT, false), 11);
                    world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }
                return true;
            }
            return false;
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
            if (!state.getValue(LIT)) return;
            world.spawnParticle(net.minecraft.util.EnumParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ powder snow

    /** Powder snow: sink and freeze; leather boots let you walk on top; any leather armour piece prevents freezing. */
    public static class PowderSnow extends Block {
        public PowderSnow() {
            super(Material.SNOW);
            this.setHardness(0.25F);
            this.setSoundType(SoundType.SNOW);
        }

        public static boolean wearsLeatherBoots(Entity entity) {
            if (!(entity instanceof EntityLivingBase)) return false;
            ItemStack boots = ((EntityLivingBase) entity).getItemStackFromSlot(EntityEquipmentSlot.FEET);
            return boots.getItem() == Items.LEATHER_BOOTS;
        }

        public static boolean wearsLeather(EntityLivingBase living) {
            for (ItemStack s : living.getArmorInventoryList()) {
                if (s.getItem() instanceof ItemArmor && ((ItemArmor) s.getItem()).getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) return true;
            }
            return false;
        }

        @Override
        public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                          List<AxisAlignedBB> list, @Nullable Entity entity, boolean actual) {
            if (entity != null && entity.fallDistance <= 2.5F && wearsLeatherBoots(entity) && !entity.isSneaking()
                    && entity.posY > pos.getY() + 1.0 - 1.0E-5) {
                addCollisionBoxToList(pos, entityBox, list, FULL_BLOCK_AABB);
            }
        }

        @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return NULL_AABB; }
        @Override public boolean isOpaqueCube(IBlockState s) { return false; }
        @Override public boolean isFullCube(IBlockState s) { return false; }

        @Override
        public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
            if (!(entity instanceof EntityLivingBase)) return;
            if (!wearsLeatherBoots(entity) || entity.posY < pos.getY() + 1.0 - 1.0E-5) {
                entity.setInWeb();
            }
            entity.getEntityData().setLong(PowderSnowFreezing.IN_SNOW_TAG, world.getTotalWorldTime());
        }

        @Override public int quantityDropped(Random random) { return 0; }
    }

    /** Tick helper for the vanilla freeze meter (140 ticks to freeze, 1 damage every 40 ticks once frozen). */
    public static final class PowderSnowFreezing {
        public static final String IN_SNOW_TAG = "cavesandcliffs:in_powder_snow";
        public static final String FROZEN_TAG = "cavesandcliffs:ticks_frozen";
        public static final int FREEZE_TICKS = 140;
        public static final net.minecraft.util.DamageSource FREEZE = new net.minecraft.util.DamageSource("freeze").setDamageBypassesArmor();

        private PowderSnowFreezing() {}

        public static void tick(EntityLivingBase living) {
            if (living.world.isRemote) return;
            net.minecraft.nbt.NBTTagCompound data = living.getEntityData();
            int frozen = data.getInteger(FROZEN_TAG);
            boolean inSnow = data.getLong(IN_SNOW_TAG) >= living.world.getTotalWorldTime() - 1;
            boolean canFreeze = !PowderSnow.wearsLeather(living)
                    && !(living instanceof EntityPlayer && ((EntityPlayer) living).isSpectator());
            if (inSnow && canFreeze) frozen = Math.min(FREEZE_TICKS, frozen + 1);
            else frozen = Math.max(0, frozen - 2);
            if (frozen == 0) data.removeTag(FROZEN_TAG);
            else data.setInteger(FROZEN_TAG, frozen);
            if (frozen >= FREEZE_TICKS && living.ticksExisted % 40 == 0) {
                living.attackEntityFrom(FREEZE, 1.0F);
            }
        }

        /** Fire melts the freeze meter. */
        public static void thaw(EntityLivingBase living) {
            living.getEntityData().removeTag(FROZEN_TAG);
        }
    }

    /** Full top/bottom/double slab for Deepslate & Cut Copper in 1.12.2 (drops 2 when double). */
    public static class Slab extends Block {
        public enum Type implements net.minecraft.util.IStringSerializable {
            BOTTOM("bottom"), TOP("top"), DOUBLE("double");
            private final String name;
            Type(String name) { this.name = name; }
            @Override public String getName() { return name; }
        }
        public static final net.minecraft.block.properties.PropertyEnum<Type> TYPE = net.minecraft.block.properties.PropertyEnum.create("type", Type.class);
        private static final AxisAlignedBB BOTTOM_AABB = new AxisAlignedBB(0, 0, 0, 1, 0.5, 1);
        private static final AxisAlignedBB TOP_AABB = new AxisAlignedBB(0, 0.5, 0, 1, 1, 1);

        public Slab(Material mat, float hardness, float resistance, int harvestLevel) {
            super(mat);
            this.setHardness(hardness);
            this.setResistance(resistance);
            this.setHarvestLevel("pickaxe", harvestLevel);
            this.setDefaultState(this.blockState.getBaseState().withProperty(TYPE, Type.BOTTOM));
            this.useNeighborBrightness = true;
        }

        @Override public boolean isOpaqueCube(IBlockState s) { return s.getValue(TYPE) == Type.DOUBLE; }
        @Override public boolean isFullCube(IBlockState s) { return s.getValue(TYPE) == Type.DOUBLE; }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
            Type t = s.getValue(TYPE);
            return t == Type.DOUBLE ? FULL_BLOCK_AABB : (t == Type.TOP ? TOP_AABB : BOTTOM_AABB);
        }

        @Override
        public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
            if (facing == EnumFacing.DOWN || (facing != EnumFacing.UP && hitY > 0.5F)) {
                return this.getDefaultState().withProperty(TYPE, Type.TOP);
            }
            return this.getDefaultState().withProperty(TYPE, Type.BOTTOM);
        }

        @Override
        public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
            ItemStack held = player.getHeldItem(hand);
            Type t = state.getValue(TYPE);
            if (t != Type.DOUBLE && held.getItem() == Item.getItemFromBlock(this)) {
                boolean merge = (t == Type.BOTTOM && facing == EnumFacing.UP) || (t == Type.TOP && facing == EnumFacing.DOWN);
                if (merge) {
                    if (!w.isRemote) {
                        w.setBlockState(pos, state.withProperty(TYPE, Type.DOUBLE), 3);
                        if (!player.capabilities.isCreativeMode) held.shrink(1);
                    }
                    return true;
                }
            }
            return super.onBlockActivated(w, pos, state, player, hand, facing, hx, hy, hz);
        }

        @Override public int quantityDropped(IBlockState s, int fortune, Random r) { return s.getValue(TYPE) == Type.DOUBLE ? 2 : 1; }
        @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, TYPE); }
        @Override public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(TYPE, Type.values()[m % 3]); }
        @Override public int getMetaFromState(IBlockState s) { return s.getValue(TYPE).ordinal(); }
    }

    /** Oxidizing / waxable / scrapable Cut Copper Slab. */
    public static class CopperSlab extends Slab {
        public CopperSlab() {
            super(Material.IRON, 3.0F, 6.0F, 1);
            this.setSoundType(SoundType.METAL);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World w, BlockPos pos, IBlockState state, Random r) {
            if (w.isRemote) return;
            Block next = Copper.NEXT.get(this);
            if (next != null && r.nextFloat() < 0.05688889F) {
                w.setBlockState(pos, next.getDefaultState().withProperty(TYPE, state.getValue(TYPE)), 3);
            }
        }

        @Override
        public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
            ItemStack held = player.getHeldItem(hand);
            if (held.getItem() instanceof ItemAxe) {
                Block out = Copper.UNWAX.get(this);
                if (out == null) out = Copper.PREVIOUS.get(this);
                if (out != null) {
                    if (!w.isRemote) {
                        w.setBlockState(pos, out.getDefaultState().withProperty(TYPE, state.getValue(TYPE)), 3);
                        held.damageItem(1, player);
                    }
                    return true;
                }
            } else if (held.getItem() == Items.SLIME_BALL) {
                Block waxed = Copper.WAX.get(this);
                if (waxed != null) {
                    if (!w.isRemote) {
                        w.setBlockState(pos, waxed.getDefaultState().withProperty(TYPE, state.getValue(TYPE)), 3);
                        if (!player.capabilities.isCreativeMode) held.shrink(1);
                    }
                    return true;
                }
            }
            return super.onBlockActivated(w, pos, state, player, hand, facing, hx, hy, hz);
        }
    }

}
