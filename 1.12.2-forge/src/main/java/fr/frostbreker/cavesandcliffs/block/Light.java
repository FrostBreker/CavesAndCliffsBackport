package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** An invisible block that gives light. Only a player who holds a light can see and touch it. */
public class Light extends ShapedBlock {
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 15);

    private static final Material LIGHT = new Material(MapColor.AIR) {
        @Override public boolean isSolid() { return false; }
        @Override public boolean blocksLight() { return false; }
        @Override public boolean blocksMovement() { return false; }
    };

    public Light() {
        super(LIGHT, -1.0F, SoundType.STONE);
        this.setResistance(6000001.0F);
        this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 15));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LEVEL); }
    @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(LEVEL, meta); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(LEVEL); }
    @Override public int getLightValue(IBlockState state) { return state.getValue(LEVEL); }
    @Override public int quantityDropped(Random random) { return 0; }
    @Override protected boolean canSilkHarvest() { return false; }
    @Override public EnumBlockRenderType getRenderType(IBlockState state) { return EnumBlockRenderType.INVISIBLE; }
    @Nullable @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) { return NULL_AABB; }
    @Override public boolean isPassable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public boolean isReplaceable(IBlockAccess world, BlockPos pos) { return true; }
    @Override public EnumPushReaction getPushReaction(IBlockState state) { return EnumPushReaction.DESTROY; }
    @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(this, 1, 15 - state.getValue(LEVEL)); }

    public static boolean holdsLight(@Nullable EntityPlayer player) {
        Item light = Item.getItemFromBlock(ModBlocks.LIGHT);
        return player != null && (player.getHeldItemMainhand().getItem() == light || player.getHeldItemOffhand().getItem() == light);
    }

    /** The ray does not know its player: the closest player to its start is the one who looks. */
    @Nullable
    @Override
    public RayTraceResult collisionRayTrace(IBlockState state, World world, BlockPos pos, Vec3d start, Vec3d end) {
        EntityPlayer player = world.getClosestPlayer(start.x, start.y, start.z, 3.0D, false);
        return holdsLight(player) ? super.collisionRayTrace(state, world, pos, start, end) : null;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!player.canUseCommandBlock()) {
            return false;
        }
        if (!world.isRemote) {
            world.setBlockState(pos, state.cycleProperty(LEVEL), 3);
        }
        return true;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(LEVEL, 15 - (meta & 15));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        CavesAndCliffsMod.proxy.showLightMarker(world, pos, state.getValue(LEVEL));
    }

    /** The damage of the item is the light that is missing, so that the item without data gives the full light. */
    public static class LightItem extends ItemBlock {
        public LightItem(Light block) {
            super(block);
            this.setHasSubtypes(true);
            this.setMaxDamage(0);
        }

        @Override
        public int getMetadata(int damage) {
            return damage;
        }

        @Override
        public net.minecraft.item.EnumRarity getRarity(ItemStack stack) {
            return net.minecraft.item.EnumRarity.EPIC;
        }
    }
}
