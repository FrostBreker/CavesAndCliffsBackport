package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.entity.EntityFallingStalactite;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import fr.frostbreker.cavesandcliffs.util.CaveParticle;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** Stalactites and stalagmites: they grow, they drip, they fall and they hurt. */
public class PointedDripstone extends ShapedBlock {
    public enum Thickness implements IStringSerializable {
        TIP("tip"), TIP_MERGE("tip_merge"), FRUSTUM("frustum"), MIDDLE("middle"), BASE("base");

        private final String name;

        Thickness(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    public static final DamageSource STALAGMITE = new DamageSource("stalagmite").setDamageBypassesArmor();
    public static final PropertyDirection DIRECTION = PropertyDirection.create("vertical_direction", EnumFacing.Plane.VERTICAL);
    public static final PropertyEnum<Thickness> THICKNESS = PropertyEnum.create("thickness", Thickness.class);
    private static final float WATER_CAULDRON_CHANCE = 0.17578125F;
    private static final float LAVA_CAULDRON_CHANCE = 0.05859375F;
    private static final float GROWTH_CHANCE = 0.011F;
    private static final int MAX_SEARCH = 11;
    private static final int MAX_GROWTH_LENGTH = 7;
    private static final int MAX_STALAGMITE_SEARCH = 10;
    private static final AxisAlignedBB TIP_UP = box(5, 0, 5, 11, 11, 11);
    private static final AxisAlignedBB TIP_DOWN = box(5, 5, 5, 11, 16, 11);
    private static final AxisAlignedBB[] BOXES = {TIP_UP, box(5, 0, 5, 11, 16, 11), box(4, 0, 4, 12, 16, 12), box(3, 0, 3, 13, 16, 13), box(2, 0, 2, 14, 16, 14)};
    /** The entity that falls on a stalagmite at this moment. */
    @Nullable
    private static Entity impaled;

    public PointedDripstone() {
        super(Material.ROCK, 1.5F, ModSoundTypes.POINTED_DRIPSTONE);
        this.setResistance(5.0F);
        this.setHarvestLevel("pickaxe", 0);
        this.setTickRandomly(true);
        this.setDefaultState(state(EnumFacing.UP, Thickness.TIP));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, DIRECTION, THICKNESS);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return state((meta & 1) == 1 ? EnumFacing.DOWN : EnumFacing.UP, Thickness.values()[Math.min(meta >> 1, 4)]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(THICKNESS).ordinal() << 1 | (state.getValue(DIRECTION) == EnumFacing.DOWN ? 1 : 0);
    }

    private IBlockState state(EnumFacing direction, Thickness thickness) {
        return this.blockState.getBaseState().withProperty(DIRECTION, direction).withProperty(THICKNESS, thickness);
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess world, BlockPos pos) {
        return MapColor.BROWN_STAINED_HARDENED_CLAY;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        AxisAlignedBB box = state.getValue(THICKNESS) == Thickness.TIP && state.getValue(DIRECTION) == EnumFacing.DOWN ? TIP_DOWN : BOXES[state.getValue(THICKNESS).ordinal()];
        return box.offset(state.getOffset(world, pos));
    }

    /** Vanilla moves each column by up to an eighth of a block. */
    @Override
    public net.minecraft.util.math.Vec3d getOffset(IBlockState state, IBlockAccess world, BlockPos pos) {
        long seed = net.minecraft.util.math.MathHelper.getCoordinateRandom(pos.getX(), 0, pos.getZ());
        double x = net.minecraft.util.math.MathHelper.clamp(((double) ((float) (seed >> 16 & 15L) / 15.0F) - 0.5D) * 0.5D, -0.125D, 0.125D);
        double z = net.minecraft.util.math.MathHelper.clamp(((double) ((float) (seed >> 24 & 15L) / 15.0F) - 0.5D) * 0.5D, -0.125D, 0.125D);
        return new net.minecraft.util.math.Vec3d(x, 0.0D, z);
    }

    @Override
    public EnumOffsetType getOffsetType() {
        return EnumOffsetType.XZ;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return false;
    }

    // --- support --------------------------------------------------------------------------------

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && (canSupport(world, pos, EnumFacing.UP) || canSupport(world, pos, EnumFacing.DOWN));
    }

    /** Looking up puts a stalactite, and looking down a stalagmite, when the place allows it. */
    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        EnumFacing tip = placer == null || placer.rotationPitch >= 0.0F ? EnumFacing.UP : EnumFacing.DOWN;
        if (!canSupport(world, pos, tip)) {
            tip = tip.getOpposite();
        }
        return state(tip, thickness(world, pos, tip, placer == null || !placer.isSneaking()));
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (world.isRemote || from.getX() != pos.getX() || from.getZ() != pos.getZ() || from.getY() == pos.getY()) {
            return;
        }
        EnumFacing tip = state.getValue(DIRECTION);
        if (tip == EnumFacing.DOWN && world.isUpdateScheduled(pos, this)) {
            return;
        }
        boolean fromBehind = from.equals(pos.offset(tip.getOpposite()));
        if (fromBehind && !canSupport(world, pos, tip)) {
            world.scheduleUpdate(pos, this, tip == EnumFacing.DOWN ? 2 : 1);
            return;
        }
        Thickness thickness = thickness(world, pos, tip, state.getValue(THICKNESS) == Thickness.TIP_MERGE);
        if (thickness != state.getValue(THICKNESS)) {
            world.setBlockState(pos, state.withProperty(THICKNESS, thickness));
        }
    }

    public static boolean canSupport(IBlockAccess world, BlockPos pos, EnumFacing direction) {
        BlockPos behind = pos.offset(direction.getOpposite());
        IBlockState state = world.getBlockState(behind);
        return state.isSideSolid(world, behind, direction) || points(state, direction);
    }

    private static Thickness thickness(IBlockAccess world, BlockPos pos, EnumFacing direction, boolean merge) {
        IBlockState front = world.getBlockState(pos.offset(direction));
        if (points(front, direction.getOpposite())) {
            return merge || front.getValue(THICKNESS) == Thickness.TIP_MERGE ? Thickness.TIP_MERGE : Thickness.TIP;
        }
        if (!points(front, direction)) {
            return Thickness.TIP;
        }
        Thickness next = front.getValue(THICKNESS);
        if (next == Thickness.TIP || next == Thickness.TIP_MERGE) {
            return Thickness.FRUSTUM;
        }
        return points(world.getBlockState(pos.offset(direction.getOpposite())), direction) ? Thickness.MIDDLE : Thickness.BASE;
    }

    // --- fall -----------------------------------------------------------------------------------

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || canSupport(world, pos, state.getValue(DIRECTION))) {
            return;
        }
        if (state.getValue(DIRECTION) == EnumFacing.UP) {
            popOff(world, pos);
            return;
        }
        BlockPos piece = pos;
        IBlockState current = state;
        while (points(current, EnumFacing.DOWN)) {
            boolean tip = isTip(current, true);
            // A longer stalactite hurts more: at least 6 for each block of the fall.
            float damage = tip ? Math.max(1 + pos.getY() - piece.getY(), 6) : 0.0F;
            world.setBlockToAir(piece);
            world.spawnEntity(new EntityFallingStalactite(world, piece, current, damage));
            if (tip) {
                break;
            }
            piece = piece.down();
            current = world.getBlockState(piece);
        }
    }

    /** Vanilla hurts twice as much, as if the fall had two more blocks. */
    @Override
    public void onFallenUpon(World world, BlockPos pos, Entity entity, float distance) {
        IBlockState state = world.getBlockState(pos);
        if (points(state, EnumFacing.UP) && state.getValue(THICKNESS) == Thickness.TIP) {
            impaled = world.isRemote ? null : entity;
            try {
                entity.fall(distance + 2.0F, 2.0F);
            } finally {
                impaled = null;
            }
        } else {
            super.onFallenUpon(world, pos, entity, distance);
        }
    }

    public static boolean isImpaled(Entity entity) {
        return impaled == entity;
    }

    // --- growth and drops -----------------------------------------------------------------------

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || !points(state, EnumFacing.DOWN) || world.getBlockState(pos.up()).getBlock() == this) {
            return;
        }
        fillCauldron(world, pos, random.nextFloat());
        if (random.nextFloat() < GROWTH_CHANCE) {
            this.growColumn(world, pos, random);
        }
    }

    /** Wet dripstone blocks make the stalactite or the stalagmite under it longer. */
    public void growColumn(World world, BlockPos pos, Random random) {
        if (world.getBlockState(pos.up()).getBlock() != ModBlocks.DRIPSTONE_BLOCK || !isWaterSource(world.getBlockState(pos.up(2)))) {
            return;
        }
        BlockPos tip = findTip(world, pos, MAX_GROWTH_LENGTH);
        if (tip == null || !this.canTipGrow(world, tip, EnumFacing.DOWN)) {
            return;
        }
        if (random.nextBoolean()) {
            this.grow(world, tip, EnumFacing.DOWN);
            return;
        }
        BlockPos below = tip;
        for (int i = 0; i < MAX_STALAGMITE_SEARCH; i++) {
            below = below.down();
            IBlockState state = world.getBlockState(below);
            if (state.getMaterial().isLiquid()) {
                return;
            }
            if (isTip(state, false) && points(state, EnumFacing.UP) && this.canTipGrow(world, below, EnumFacing.UP)) {
                this.grow(world, below, EnumFacing.UP);
                return;
            }
            if (canSupport(world, below, EnumFacing.UP) && !world.getBlockState(below.down()).getMaterial().isLiquid()) {
                this.grow(world, below.down(), EnumFacing.UP);
                return;
            }
        }
    }

    private boolean canTipGrow(World world, BlockPos pos, EnumFacing direction) {
        BlockPos next = pos.offset(direction);
        IBlockState state = world.getBlockState(next);
        return world.isAirBlock(next) || isTip(state, false) && points(state, direction.getOpposite());
    }

    private void grow(World world, BlockPos pos, EnumFacing direction) {
        BlockPos next = pos.offset(direction);
        IBlockState state = world.getBlockState(next);
        if (isTip(state, false) && points(state, direction.getOpposite())) {
            world.setBlockState(next, state.withProperty(THICKNESS, Thickness.TIP_MERGE));
            world.setBlockState(pos, world.getBlockState(pos).withProperty(THICKNESS, Thickness.TIP_MERGE));
        } else if (world.isAirBlock(next) || isWaterSource(state)) {
            world.setBlockState(next, state(direction, Thickness.TIP));
        }
    }

    @Nullable
    private static BlockPos findTip(World world, BlockPos pos, int max) {
        for (int i = 0; i <= max; i++) {
            BlockPos p = pos.down(i);
            IBlockState state = world.getBlockState(p);
            if (!points(state, EnumFacing.DOWN)) {
                return null;
            }
            if (isTip(state, false)) {
                return p;
            }
        }
        return null;
    }

    /** Vanilla: 17.6 % for water and 5.9 % for lava, at each random tick of the start of the column. */
    private static void fillCauldron(World world, BlockPos pos, float roll) {
        if (roll > WATER_CAULDRON_CHANCE) {
            return;
        }
        Material liquid = world.getBlockState(pos.up(2)).getMaterial();
        boolean lava = liquid == Material.LAVA;
        if (!lava && liquid != Material.WATER || lava && roll >= LAVA_CAULDRON_CHANCE) {
            return;
        }
        BlockPos tip = findTip(world, pos, MAX_SEARCH);
        if (tip == null) {
            return;
        }
        for (int i = 1; i <= MAX_SEARCH; i++) {
            BlockPos p = tip.down(i);
            IBlockState state = world.getBlockState(p);
            if (state.getBlock() == Blocks.CAULDRON) {
                int level = state.getValue(BlockCauldron.LEVEL);
                float pitch = 0.9F + world.rand.nextFloat() * 0.2F;
                if (lava && level == 0) {
                    world.setBlockState(p, ModBlocks.LAVA_CAULDRON.getDefaultState());
                    world.playSound(null, p, ModSounds.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON, SoundCategory.BLOCKS, 2.0F, pitch);
                } else if (!lava && level < 3) {
                    Blocks.CAULDRON.setWaterLevel(world, p, state, level + 1);
                    world.playSound(null, p, ModSounds.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundCategory.BLOCKS, 2.0F, pitch);
                }
                return;
            }
            if (state.getMaterial().isLiquid() || state.getCollisionBoundingBox(world, p) != null) {
                return;
            }
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random rand) {
        if (!points(state, EnumFacing.DOWN) || state.getValue(THICKNESS) != Thickness.TIP || rand.nextFloat() > 0.12F) {
            return;
        }
        BlockPos root = pos;
        for (int i = 0; i < MAX_SEARCH && points(world.getBlockState(root), EnumFacing.DOWN); i++) {
            root = root.up();
        }
        Material liquid = world.getBlockState(root.up()).getMaterial();
        boolean lava = liquid == Material.LAVA || liquid != Material.WATER && world.provider.doesWaterVaporize();
        net.minecraft.util.math.Vec3d offset = this.getOffset(state, world, pos);
        (lava ? CaveParticle.DRIPPING_DRIPSTONE_LAVA : CaveParticle.DRIPPING_DRIPSTONE_WATER)
                .spawn(world, pos.getX() + 0.5D + offset.x, pos.getY() + 0.25D, pos.getZ() + 0.5D + offset.z, 0.0D, 0.0D, 0.0D);
    }

    // --- tests of a state -------------------------------------------------------------------------

    private static boolean points(IBlockState state, EnumFacing direction) {
        return state.getBlock() instanceof PointedDripstone && state.getValue(DIRECTION) == direction;
    }

    private static boolean isTip(IBlockState state, boolean merged) {
        return state.getBlock() instanceof PointedDripstone && (state.getValue(THICKNESS) == Thickness.TIP || merged && state.getValue(THICKNESS) == Thickness.TIP_MERGE);
    }
}
