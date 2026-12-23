package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;
import java.util.function.Supplier;

/** The ores of the copper and of the deepslate, and the deepslate with a silverfish in it. */
public final class Ores {
    private Ores() {
    }

    /** Vanilla ore: the fortune multiplies the drop (or adds to it for redstone), and the vanilla range of experience. */
    public static class Ore extends Block {
        private final Supplier<Item> drop;
        private final int meta;
        private final int min;
        private final int max;
        private final boolean additiveFortune;
        private final int xpMin;
        private final int xpMax;

        public Ore(float hardness, int level, Supplier<Item> drop, int meta, int min, int max, boolean additiveFortune, int xpMin, int xpMax, SoundType sound) {
            super(Material.ROCK);
            this.drop = drop;
            this.meta = meta;
            this.min = min;
            this.max = max;
            this.additiveFortune = additiveFortune;
            this.xpMin = xpMin;
            this.xpMax = xpMax;
            this.setHardness(hardness).setResistance(5.0F);
            this.setSoundType(sound);
            this.setHarvestLevel("pickaxe", level);
        }

        @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return this.drop.get(); }
        @Override public int damageDropped(IBlockState state) { return this.meta; }
        @Override public int quantityDropped(Random random) { return this.min + (this.max > this.min ? random.nextInt(this.max - this.min + 1) : 0); }

        /** The silk touch drop is the ore itself, not the damage value of its drop. */
        @Override protected ItemStack getSilkTouchDrop(IBlockState state) { return new ItemStack(this); }
        @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(this); }

        @Override
        public int quantityDroppedWithBonus(int fortune, Random random) {
            int base = this.quantityDropped(random);
            if (fortune <= 0) {
                return base;
            }
            if (this.additiveFortune) {
                return base + random.nextInt(fortune + 1);
            }
            return base * (Math.max(random.nextInt(fortune + 2) - 1, 0) + 1);
        }

        @Override
        public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
            return this.xpMax <= 0 ? 0 : MathHelper.getInt(world instanceof World ? ((World) world).rand : RANDOM, this.xpMin, this.xpMax);
        }
    }

    /** Deepslate redstone ore: it shines when something touches it, until a random tick. */
    public static class RedstoneOre extends Ore {
        private final boolean lit;

        public RedstoneOre(boolean lit, Supplier<Item> drop) {
            super(4.5F, 2, drop, 0, 4, 5, true, 1, 5, ModSoundTypes.DEEPSLATE);
            this.lit = lit;
            if (lit) {
                this.setTickRandomly(true);
                this.setLightLevel(0.625F);
            }
        }

        @Override protected ItemStack getSilkTouchDrop(IBlockState state) { return new ItemStack(ModBlocks.DEEPSLATE_REDSTONE_ORE); }
        @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(ModBlocks.DEEPSLATE_REDSTONE_ORE); }

        @Override
        public void onBlockClicked(World world, BlockPos pos, EntityPlayer player) {
            this.touch(world, pos);
        }

        @Override
        public void onEntityWalk(World world, BlockPos pos, Entity entity) {
            this.touch(world, pos);
        }

        @Override
        public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            this.touch(world, pos);
            return false;
        }

        private void touch(World world, BlockPos pos) {
            particles(world, pos);
            if (!this.lit) {
                world.setBlockState(pos, ModBlocks.LIT_DEEPSLATE_REDSTONE_ORE.getDefaultState());
            }
        }

        @Override
        public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
            if (this.lit) {
                world.setBlockState(pos, ModBlocks.DEEPSLATE_REDSTONE_ORE.getDefaultState());
            }
        }

        @SideOnly(Side.CLIENT)
        @Override
        public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
            if (this.lit) {
                particles(world, pos);
            }
        }

        private static void particles(World world, BlockPos pos) {
            Random rand = world.rand;
            for (EnumFacing face : EnumFacing.values()) {
                if (!world.getBlockState(pos.offset(face)).isOpaqueCube()) {
                    double x = face.getXOffset() == 0 ? rand.nextFloat() : 0.5D + 0.5625D * face.getXOffset();
                    double y = face.getYOffset() == 0 ? rand.nextFloat() : 0.5D + 0.5625D * face.getYOffset();
                    double z = face.getZOffset() == 0 ? rand.nextFloat() : 0.5D + 0.5625D * face.getZOffset();
                    world.spawnParticle(EnumParticleTypes.REDSTONE, pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0.0D, 0.0D, 0.0D);
                }
            }
        }
    }

    public static class Deepslate extends BlockRotatedPillar {
        public Deepslate() {
            super(Material.ROCK);
            this.setHardness(3.0F).setResistance(10.0F);
            this.setSoundType(ModSoundTypes.DEEPSLATE);
            this.setHarvestLevel("pickaxe", 0);
            this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Y));
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return Item.getItemFromBlock(ModBlocks.COBBLED_DEEPSLATE);
        }

        @Override
        public boolean isReplaceableOreGen(IBlockState state, IBlockAccess world, BlockPos pos, Predicate<IBlockState> target) {
            return isStoneFor(target);
        }
    }

    /** An ore that replaces stone also replaces deepslate and tuff. */
    static boolean isStoneFor(Predicate<IBlockState> target) {
        return target.apply(Blocks.STONE.getDefaultState());
    }

    public static class Tuff extends Block {
        public Tuff() {
            super(Material.ROCK, MapColor.GRAY_STAINED_HARDENED_CLAY);
            this.setHardness(1.5F).setResistance(10.0F);
            this.setSoundType(ModSoundTypes.TUFF);
            this.setHarvestLevel("pickaxe", 0);
        }

        @Override
        public boolean isReplaceableOreGen(IBlockState state, IBlockAccess world, BlockPos pos, Predicate<IBlockState> target) {
            return isStoneFor(target);
        }
    }

    /** Looks like deepslate. A silverfish comes out when it breaks, except with silk touch. */
    public static class InfestedDeepslate extends BlockRotatedPillar {
        public InfestedDeepslate() {
            super(Material.CLAY, MapColor.GRAY);
            this.setHardness(1.5F).setResistance(1.25F);
            this.setSoundType(ModSoundTypes.DEEPSLATE);
            this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Y));
        }

        @Override
        public int quantityDropped(Random random) {
            return 0;
        }

        @Override
        protected ItemStack getSilkTouchDrop(IBlockState state) {
            return new ItemStack(ModBlocks.DEEPSLATE);
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(this);
        }

        @Override
        public void dropBlockAsItemWithChance(World world, BlockPos pos, IBlockState state, float chance, int fortune) {
            if (!world.isRemote && world.getGameRules().getBoolean("doTileDrops")) {
                EntitySilverfish silverfish = new EntitySilverfish(world);
                silverfish.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
                world.spawnEntity(silverfish);
                silverfish.spawnExplosionParticle();
            }
        }
    }
}
