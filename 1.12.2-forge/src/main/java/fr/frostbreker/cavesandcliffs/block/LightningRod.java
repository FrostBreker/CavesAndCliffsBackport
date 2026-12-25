package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** Lightning rod: attracts the lightning and gives a redstone signal for 8 ticks. */
public class LightningRod extends ShapedBlock {
    public static final PropertyDirection FACING = BlockDirectional.FACING;
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    private static final AxisAlignedBB[] BOXES = {box(0, 6, 6, 16, 10, 10), box(6, 0, 6, 10, 16, 10), box(6, 6, 0, 10, 10, 16)};
    private static final int ACTIVATION_TICKS = 8;
    private static final int ATTRACTION_RANGE = 128;

    public LightningRod() {
        super(Material.IRON, 3.0F, ModSoundTypes.COPPER);
        this.setResistance(10.0F);
        this.setHarvestLevel("pickaxe", 1);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP).withProperty(POWERED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, POWERED);
    }

    /** The value 0 is a rod that points up: the first versions of the mod only had this one. */
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byIndex(((meta & 7) + 1) % 6)).withProperty(POWERED, (meta & 8) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(FACING).getIndex() + 5) % 6 | (state.getValue(POWERED) ? 8 : 0);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, facing);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return BOXES[state.getValue(FACING).getAxis().ordinal()];
    }

    @Override
    public boolean canProvidePower(IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    /** The block that carries the rod gets a strong signal. */
    @Override
    public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return state.getValue(POWERED) && state.getValue(FACING) == side ? 15 : 0;
    }

    public void onLightningStrike(World world, BlockPos pos, IBlockState state) {
        world.setBlockState(pos, state.withProperty(POWERED, true), 3);
        this.updateNeighbours(state, world, pos);
        world.scheduleUpdate(pos, this, ACTIVATION_TICKS);
        CaveParticle.alongAxis(world, pos, state.getValue(FACING).getAxis(), 0.125D, CaveParticle.ELECTRIC_SPARK, 10, 19);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && state.getValue(POWERED)) {
            world.setBlockState(pos, state.withProperty(POWERED, false), 3);
            this.updateNeighbours(state, world, pos);
        }
    }

    /** Ages only with another backport that has the older rods. */
    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        Copper.randomTick(world, pos, state, random);
    }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote && state.getValue(POWERED) && !world.isUpdateScheduled(pos, this)) {
            world.scheduleUpdate(pos, this, ACTIVATION_TICKS);
        }
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (state.getValue(POWERED)) {
            this.updateNeighbours(state, world, pos);
        }
        super.breakBlock(world, pos, state);
    }

    private void updateNeighbours(IBlockState state, World world, BlockPos pos) {
        world.notifyNeighborsOfStateChange(pos.offset(state.getValue(FACING).getOpposite()), this, false);
    }

    /** Sparks on the highest rod during a thunderstorm. */
    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (world.isThundering() && world.rand.nextInt(200) <= world.getTotalWorldTime() % 200L && pos.getY() == world.getPrecipitationHeight(pos).getY() - 1) {
            CaveParticle.alongAxis(world, pos, state.getValue(FACING).getAxis(), 0.125D, CaveParticle.ELECTRIC_SPARK, 1, 2);
        }
    }

    /** The closest rod that is the highest block of its column, in the loaded chunks around a strike. */
    @Nullable
    public static BlockPos findRod(World world, BlockPos strike) {
        BlockPos best = null;
        double bestDistance = (double) ATTRACTION_RANGE * ATTRACTION_RANGE;
        for (int cx = (strike.getX() - ATTRACTION_RANGE) >> 4; cx <= (strike.getX() + ATTRACTION_RANGE) >> 4; cx++) {
            for (int cz = (strike.getZ() - ATTRACTION_RANGE) >> 4; cz <= (strike.getZ() + ATTRACTION_RANGE) >> 4; cz++) {
                Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int i = 0; i < 256; i++) {
                    BlockPos top = highest(chunk, (cx << 4) + (i & 15), (cz << 4) + (i >> 4));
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

    private static BlockPos highest(Chunk chunk, int x, int z) {
        return chunk.getPrecipitationHeight(new BlockPos(x, 0, z)).down();
    }
}
