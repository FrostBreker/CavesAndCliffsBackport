package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import fr.frostbreker.cavesandcliffs.init.ModSoundTypes;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Glow lichen on any of the six faces. There are 64 combinations and a 1.12 block only has 16 values:
 * the values hold the four sides, and four blocks hold the ceiling and the floor.
 */
public class GlowLichen extends ShapedBlock implements IGrowable, IShearable {
    public static final PropertyBool[] FACES = new PropertyBool[6];
    private static final AxisAlignedBB[] BOXES = {
            box(0, 0, 0, 16, 1, 16), box(0, 15, 0, 16, 16, 16), box(0, 0, 0, 16, 16, 1),
            box(0, 0, 15, 16, 16, 16), box(0, 0, 0, 1, 16, 16), box(15, 0, 0, 16, 16, 16)};

    static {
        for (EnumFacing face : EnumFacing.values()) {
            FACES[face.getIndex()] = PropertyBool.create(face.getName());
        }
    }

    private final boolean down;
    private final boolean up;

    public GlowLichen(boolean down, boolean up) {
        super(WATER_PLANT, 0.2F, ModSoundTypes.GLOW_LICHEN);
        this.down = down;
        this.up = up;
        this.setLightLevel(7.0F / 15.0F);
        this.setHarvestLevel("axe", 0);
        this.setDefaultState(this.getStateFromMeta(0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACES);
    }

    /** Lichen without any face comes from the first versions of the mod: it lies on the floor. */
    @Override
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = this.blockState.getBaseState().withProperty(FACES[0], this.down || !this.up && meta == 0).withProperty(FACES[1], this.up);
        for (int i = 0; i < 4; i++) {
            state = state.withProperty(FACES[i + 2], (meta & 1 << i) != 0);
        }
        return state;
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        int meta = 0;
        for (int i = 0; i < 4; i++) {
            meta |= state.getValue(FACES[i + 2]) ? 1 << i : 0;
        }
        return meta;
    }

    public static boolean hasFace(IBlockState state, EnumFacing face) {
        return state.getBlock() instanceof GlowLichen && state.getValue(FACES[face.getIndex()]);
    }

    /** The faces as bits, in the order of {@link EnumFacing}. */
    private static int faces(IBlockState state) {
        int faces = 0;
        for (EnumFacing face : EnumFacing.values()) {
            faces |= hasFace(state, face) ? 1 << face.getIndex() : 0;
        }
        return faces;
    }

    @Nullable
    @SuppressWarnings("deprecation")
    private static IBlockState of(int faces) {
        return faces == 0 ? null : ModBlocks.GLOW_LICHENS[faces & 3].getStateFromMeta(faces >> 2);
    }

    public static boolean canAttachTo(IBlockAccess world, BlockPos pos, EnumFacing face) {
        BlockPos support = pos.offset(face);
        IBlockState state = world.getBlockState(support);
        return state.getBlockFaceShape(world, support, face.getOpposite()) == BlockFaceShape.SOLID;
    }

    /** The lichen with one more face, or null when that face cannot hold it. */
    @Nullable
    public static IBlockState withFace(IBlockAccess world, BlockPos pos, EnumFacing face) {
        IBlockState existing = world.getBlockState(pos);
        if (hasFace(existing, face) || !(existing.getBlock() instanceof GlowLichen) && !world.isAirBlock(pos) && !isWaterSource(existing) || !canAttachTo(world, pos, face)) {
            return null;
        }
        return of(faces(existing) | 1 << face.getIndex());
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        AxisAlignedBB result = null;
        for (EnumFacing face : EnumFacing.values()) {
            if (hasFace(state, face)) {
                result = result == null ? BOXES[face.getIndex()] : result.union(BOXES[face.getIndex()]);
            }
        }
        return result == null ? FULL_BLOCK_AABB : result;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isPassable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, BlockPos pos) {
        return true;
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
        if (world.isRemote) {
            return;
        }
        int faces = faces(state);
        int kept = faces;
        for (EnumFacing face : EnumFacing.values()) {
            if (hasFace(state, face) && !canAttachTo(world, pos, face)) {
                kept &= ~(1 << face.getIndex());
            }
        }
        if (kept == 0) {
            world.setBlockToAir(pos);
        } else if (kept != faces) {
            world.setBlockState(pos, of(kept));
        }
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean isShearable(ItemStack item, IBlockAccess world, BlockPos pos) {
        return true;
    }

    /** One lichen for each face. */
    @Override
    public List<ItemStack> onSheared(ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        return Collections.singletonList(new ItemStack(ModBlocks.GLOW_LICHEN, Math.max(1, Integer.bitCount(faces(world.getBlockState(pos))))));
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(ModBlocks.GLOW_LICHEN);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        IBlockState result = state;
        for (EnumFacing face : EnumFacing.HORIZONTALS) {
            result = result.withProperty(FACES[rotation.rotate(face).getIndex()], state.getValue(FACES[face.getIndex()]));
        }
        return result;
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        IBlockState result = state;
        for (EnumFacing face : EnumFacing.HORIZONTALS) {
            result = result.withProperty(FACES[mirror.mirror(face).getIndex()], state.getValue(FACES[face.getIndex()]));
        }
        return result;
    }

    // --- bone meal: one more face around an existing one -------------------------------------------

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        for (EnumFacing face : EnumFacing.values()) {
            if (hasFace(state, face) && !targets(world, pos, face).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canUseBonemeal(World world, Random rand, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random rand, BlockPos pos, IBlockState state) {
        List<EnumFacing> faces = new ArrayList<>();
        for (EnumFacing face : EnumFacing.values()) {
            if (hasFace(state, face)) {
                faces.add(face);
            }
        }
        Collections.shuffle(faces, rand);
        for (EnumFacing face : faces) {
            Target target = randomTarget(world, rand, pos, face);
            if (target != null) {
                world.setBlockState(target.pos, target.state, 2);
                return;
            }
        }
    }

    /** A free place next to one face of the lichen: another face here, the next block, or around the corner. */
    @Nullable
    public static Target randomTarget(IBlockAccess world, Random rand, BlockPos pos, EnumFacing face) {
        List<Target> targets = targets(world, pos, face);
        return targets.isEmpty() ? null : targets.get(rand.nextInt(targets.size()));
    }

    private static List<Target> targets(IBlockAccess world, BlockPos pos, EnumFacing face) {
        List<Target> targets = new ArrayList<>();
        for (EnumFacing spread : EnumFacing.values()) {
            if (spread.getAxis() != face.getAxis()) {
                add(world, pos, spread, targets);
                add(world, pos.offset(spread), face, targets);
                add(world, pos.offset(spread).offset(face), spread.getOpposite(), targets);
            }
        }
        return targets;
    }

    private static void add(IBlockAccess world, BlockPos pos, EnumFacing face, List<Target> targets) {
        IBlockState state = withFace(world, pos, face);
        if (state != null) {
            targets.add(new Target(pos, state));
        }
    }

    public static final class Target {
        public final BlockPos pos;
        public final IBlockState state;

        Target(BlockPos pos, IBlockState state) {
            this.pos = pos;
            this.state = state;
        }
    }

    /** Puts the lichen on the face that the player looks at, or adds a face to an existing lichen. */
    public static class LichenItem extends ItemBlock {
        public LichenItem(Block block) {
            super(block);
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos clicked, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
            IBlockState state = world.getBlockState(clicked);
            boolean here = state.getBlock().isReplaceable(world, clicked) && !(state.getBlock() instanceof GlowLichen && faces(state) == 63);
            BlockPos pos = here ? clicked : clicked.offset(facing);
            ItemStack stack = player.getHeldItem(hand);
            if (stack.isEmpty() || !player.canPlayerEdit(pos, facing, stack)) {
                return EnumActionResult.FAIL;
            }
            for (EnumFacing face : lookOrder(player, here ? null : facing.getOpposite())) {
                IBlockState placed = place(world, pos, face);
                if (placed != null) {
                    if (!world.setBlockState(pos, placed, 11)) {
                        return EnumActionResult.FAIL;
                    }
                    SoundType sound = placed.getBlock().getSoundType(placed, world, pos, player);
                    world.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
                    stack.shrink(1);
                    return EnumActionResult.SUCCESS;
                }
            }
            return EnumActionResult.FAIL;
        }

        /** Lichen also takes the place of grass and other plants that a block can replace. */
        @Nullable
        private static IBlockState place(World world, BlockPos pos, EnumFacing face) {
            IBlockState existing = world.getBlockState(pos);
            if (existing.getBlock() instanceof GlowLichen || world.isAirBlock(pos) || isWaterSource(existing)) {
                return withFace(world, pos, face);
            }
            return existing.getBlock().isReplaceable(world, pos) && !existing.getMaterial().isLiquid() && canAttachTo(world, pos, face) ? of(1 << face.getIndex()) : null;
        }

        /** The six directions, from the one the player looks at the most to its opposite. */
        private static List<EnumFacing> lookOrder(EntityPlayer player, @Nullable EnumFacing first) {
            float pitch = player.rotationPitch * 0.017453292F;
            float yaw = -player.rotationYaw * 0.017453292F;
            double y = -MathHelper.sin(pitch);
            double x = MathHelper.sin(yaw) * MathHelper.cos(pitch);
            double z = MathHelper.cos(yaw) * MathHelper.cos(pitch);
            List<EnumFacing> order = new ArrayList<>();
            Collections.addAll(order, EnumFacing.values());
            order.sort(java.util.Comparator.comparingDouble(f -> f == first ? -10.0D : -(f.getXOffset() * x + f.getYOffset() * y + f.getZOffset() * z)));
            return order;
        }

        @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
        @Override
        public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
            return true;
        }
    }
}
