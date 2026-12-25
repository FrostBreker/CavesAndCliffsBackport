package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * The oxidation, the wax and the scraping of the copper blocks.
 * Honeycomb does not exist in 1.12: a slime ball is the wax, and so is any item with the ore name "honeycomb".
 */
public final class Copper {
    private static final Map<Block, Block> NEXT = new HashMap<>();
    private static final Map<Block, Block> PREVIOUS = new HashMap<>();
    private static final Map<Block, Block> WAX = new HashMap<>();
    private static final Map<Block, Block> UNWAX = new HashMap<>();
    /** The stage of the copper without wax: 0 is new and 3 is oxidized. */
    private static final Map<Block, Integer> AGE = new HashMap<>();

    private Copper() {
    }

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

    public static boolean isWax(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() == Items.SLIME_BALL) {
            return true;
        }
        for (int id : OreDictionary.getOreIDs(stack)) {
            if ("honeycomb".equals(OreDictionary.getOreName(id))) {
                return true;
            }
        }
        return false;
    }

    /** Vanilla {@code ChangeOverTimeBlock}: a 5.7 % chance for each random tick, and younger copper nearby stops it. */
    static void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        Block next = NEXT.get(state.getBlock());
        if (world.isRemote || next == null || random.nextFloat() >= 0.05688889F) {
            return;
        }
        int age = AGE.get(state.getBlock());
        int older = 0;
        int same = 0;
        for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-4, -4, -4), pos.add(4, 4, 4))) {
            int distance = Math.abs(p.getX() - pos.getX()) + Math.abs(p.getY() - pos.getY()) + Math.abs(p.getZ() - pos.getZ());
            if (distance > 4 || distance == 0 || !world.isBlockLoaded(p)) {
                continue;
            }
            Integer other = AGE.get(world.getBlockState(p).getBlock());
            if (other == null) {
                continue;
            }
            if (other < age) {
                return;
            }
            if (other > age) {
                older++;
            } else {
                same++;
            }
        }
        float share = (float) (older + 1) / (float) (older + same + 1);
        if (random.nextFloat() < share * share * (age == 0 ? 0.75F : 1.0F)) {
            world.setBlockState(pos, copy(state, next));
        }
    }

    /** Wax or an axe on copper. True when the copper changes. */
    public static boolean activate(World world, BlockPos pos, IBlockState state, EntityPlayer player, ItemStack stack) {
        Block block = state.getBlock();
        boolean waxing = isWax(stack);
        boolean waxed = UNWAX.containsKey(block);
        Block target = waxing ? WAX.get(block) : stack.getItem() instanceof ItemAxe || stack.getItem().getToolClasses(stack).contains("axe") ? waxed ? UNWAX.get(block) : PREVIOUS.get(block) : null;
        if (target == null || !player.isAllowEdit()) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (waxing) {
            applyWax(world, pos, copy(state, target));
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        } else {
            world.setBlockState(pos, copy(state, target), 11);
            world.playSound(null, pos, waxed ? ModSounds.ITEM_AXE_WAX_OFF : ModSounds.ITEM_AXE_SCRAPE, SoundCategory.BLOCKS, 1.0F, 1.0F);
            CaveParticle.onFaces(world, pos, waxed ? CaveParticle.WAX_OFF : CaveParticle.SCRAPE, 3, 5);
            stack.damageItem(1, player);
        }
        return true;
    }

    /** The waxed state, or null when the block takes no wax. */
    @Nullable
    public static IBlockState waxed(IBlockState state) {
        Block target = WAX.get(state.getBlock());
        return target == null ? null : copy(state, target);
    }

    public static void applyWax(World world, BlockPos pos, IBlockState waxed) {
        world.setBlockState(pos, waxed, 11);
        world.playSound(null, pos, ModSounds.ITEM_HONEYCOMB_WAX_ON, SoundCategory.BLOCKS, 1.0F, 1.0F);
        CaveParticle.onFaces(world, pos, CaveParticle.WAX_ON, 3, 5);
    }

    /** Cleans the copper that a lightning bolt hits, then random copper around it (vanilla 1.17). */
    public static void cleanByLightning(World world, BlockPos hit) {
        IBlockState state = world.getBlockState(hit);
        BlockPos copper = hit;
        // Other backports have rods of other ages.
        if (state.getBlock().getRegistryName().getPath().endsWith("lightning_rod") && state.getPropertyKeys().contains(LightningRod.FACING)) {
            copper = hit.offset(state.getValue(LightningRod.FACING).getOpposite());
            state = world.getBlockState(copper);
        }
        if (!AGE.containsKey(state.getBlock())) {
            return;
        }
        while (PREVIOUS.containsKey(state.getBlock())) {
            state = copy(state, PREVIOUS.get(state.getBlock()));
        }
        world.setBlockState(copper, state);
        int walks = (world.rand.nextInt(3) + 3) * 2;
        int length = 0;
        for (int i = 0; i < walks; i++) {
            if (i % 2 == 0) {
                length = world.rand.nextInt(8) + 1;
            }
            BlockPos cursor = copper;
            for (int step = 0; step < length && cursor != null; step++) {
                cursor = cleanNear(world, cursor);
            }
        }
    }

    @Nullable
    private static BlockPos cleanNear(World world, BlockPos center) {
        for (int i = 0; i < 10; i++) {
            BlockPos pos = center.add(world.rand.nextInt(3) - 1, world.rand.nextInt(3) - 1, world.rand.nextInt(3) - 1);
            IBlockState state = world.getBlockState(pos);
            if (AGE.containsKey(state.getBlock())) {
                Block previous = PREVIOUS.get(state.getBlock());
                if (previous != null) {
                    world.setBlockState(pos, copy(state, previous));
                }
                CaveParticle.onFaces(world, pos, CaveParticle.ELECTRIC_SPARK, 3, 5);
                return pos;
            }
        }
        return null;
    }

    /** Keeps the facing, the half and the type of the old state. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static IBlockState copy(IBlockState from, Block to) {
        IBlockState result = to.getDefaultState();
        for (IProperty property : from.getPropertyKeys()) {
            if (result.getPropertyKeys().contains(property)) {
                result = result.withProperty(property, (Comparable) from.getValue(property));
            }
        }
        return result;
    }

    public static class Full extends Block {
        public Full(net.minecraft.block.material.MapColor color) {
            super(Material.IRON, color);
            this.setHardness(3.0F).setResistance(10.0F);
            this.setSoundType(ModSoundTypes.COPPER);
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Copper.randomTick(world, pos, state, random);
        }
    }

    public static class Stairs extends BlockStairs {
        public Stairs(IBlockState model) {
            super(model);
            this.useNeighborBrightness = true;
            this.setSoundType(ModSoundTypes.COPPER);
            this.setHarvestLevel("pickaxe", 1);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Copper.randomTick(world, pos, state, random);
        }
    }

    public static class HalfBlock extends Slab {
        public HalfBlock() {
            super(Material.IRON, 3.0F, 6.0F, 1, ModSoundTypes.COPPER);
            this.setTickRandomly(true);
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            Copper.randomTick(world, pos, state, random);
        }
    }
}
