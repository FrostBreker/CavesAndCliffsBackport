package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;
import java.util.Random;

/** Cave vines hang from the ceiling, give glow berries and light, and can be climbed. */
public abstract class CaveVines extends ShapedBlock implements IGrowable {
    public static final PropertyBool BERRIES = PropertyBool.create("berries");
    private static final AxisAlignedBB AABB = box(1, 0, 1, 15, 16, 15);

    protected CaveVines() {
        super(Material.PLANTS, 0.0F, ModSoundTypes.CAVE_VINES);
    }

    @Override
    public int getLightValue(IBlockState state) {
        return state.getValue(BERRIES) ? 14 : 0;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return AABB;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isLadder(IBlockState state, IBlockAccess world, BlockPos pos, EntityLivingBase entity) {
        return true;
    }

    public static boolean canHang(IBlockAccess world, BlockPos pos) {
        IBlockState above = world.getBlockState(pos.up());
        return above.getBlock() instanceof CaveVines || above.isSideSolid(world, pos.up(), EnumFacing.DOWN);
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && canHang(world, pos);
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (world.isRemote) {
            return;
        }
        if (!canHang(world, pos)) {
            world.scheduleUpdate(pos, this, 1);
            return;
        }
        boolean longer = world.getBlockState(pos.down()).getBlock() instanceof CaveVines;
        if (longer != this instanceof Plant) {
            IBlockState other = longer ? ModBlocks.CAVE_VINES_PLANT.getDefaultState() : ModBlocks.CAVE_VINES.getDefaultState().withProperty(Head.AGE, world.rand.nextInt(8));
            world.setBlockState(pos, other.withProperty(BERRIES, state.getValue(BERRIES)));
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && !canHang(world, pos)) {
            popOff(world, pos);
        }
    }

    /** Gives the glow berries. False when there are none. */
    public static boolean pick(World world, BlockPos pos, IBlockState state) {
        if (!state.getValue(BERRIES)) {
            return false;
        }
        if (!world.isRemote) {
            spawnAsEntity(world, pos, new ItemStack(ModItems.GLOW_BERRIES));
            world.playSound(null, pos, ModSounds.CAVE_VINES_PICK_BERRIES, SoundCategory.BLOCKS, 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
            world.setBlockState(pos, state.withProperty(BERRIES, false), 2);
        }
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        return pick(world, pos, state);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        if (state.getValue(BERRIES)) {
            drops.add(new ItemStack(ModItems.GLOW_BERRIES));
        }
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(ModItems.GLOW_BERRIES);
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return !state.getValue(BERRIES);
    }

    @Override
    public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
        world.setBlockState(pos, state.withProperty(BERRIES, true), 2);
    }

    /** The end of the vine, the only part that grows. */
    public static class Head extends CaveVines {
        /** The 26 ages of vanilla in 8 steps. The vine stops at the last one. */
        public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 7);
        private static final float NEXT_AGE_CHANCE = 7.0F / 25.0F;

        public Head() {
            this.setTickRandomly(true);
            this.setDefaultState(this.blockState.getBaseState().withProperty(BERRIES, false).withProperty(AGE, 0));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, BERRIES, AGE);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(BERRIES, (meta & 1) == 1).withProperty(AGE, meta >> 1);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return (state.getValue(BERRIES) ? 1 : 0) | state.getValue(AGE) << 1;
        }

        @Override
        public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
            int age = state.getValue(AGE);
            BlockPos next = pos.down();
            if (world.isRemote || age >= 7 || !ForgeHooks.onCropsGrowPre(world, next, world.getBlockState(next), random.nextDouble() < 0.1D)) {
                return;
            }
            if (world.isAirBlock(next) && next.getY() > 0) {
                int nextAge = age + (random.nextFloat() < NEXT_AGE_CHANCE ? 1 : 0);
                world.setBlockState(next, this.getDefaultState().withProperty(AGE, nextAge).withProperty(BERRIES, random.nextFloat() < 0.11F));
                ForgeHooks.onCropsGrowPost(world, next, state, world.getBlockState(next));
            }
        }
    }

    /** The rest of the vine. */
    public static class Plant extends CaveVines {
        public Plant() {
            this.setDefaultState(this.blockState.getBaseState().withProperty(BERRIES, false));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, BERRIES);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(BERRIES, (meta & 1) == 1);
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            return state.getValue(BERRIES) ? 1 : 0;
        }
    }
}
