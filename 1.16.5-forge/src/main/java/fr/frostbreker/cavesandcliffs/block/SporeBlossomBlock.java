package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;

import java.util.Random;

/** Hangs from a ceiling and fills the air around it with green spores. */
public class SporeBlossomBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(2.0D, 13.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    public SporeBlossomBlock(Properties props) {
        super(props);
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader world, BlockPos pos) {
        return Block.canSupportCenter(world, pos.above(), Direction.DOWN) && !world.isWaterAt(pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbour, IWorld world, BlockPos pos, BlockPos neighbourPos) {
        return side == Direction.UP && !state.canSurvive(world, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, side, neighbour, world, pos, neighbourPos);
    }

    @Override
    public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
        world.addParticle(ModParticles.FALLING_SPORE_BLOSSOM.get(), pos.getX() + rand.nextDouble(), pos.getY() + 0.7D, pos.getZ() + rand.nextDouble(), 0.0D, 0.0D, 0.0D);
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        for (int i = 0; i < 14; i++) {
            cursor.set(pos.getX() + MathHelper.nextInt(rand, -10, 10), pos.getY() - rand.nextInt(10), pos.getZ() + MathHelper.nextInt(rand, -10, 10));
            if (!world.getBlockState(cursor).isCollisionShapeFullBlock(world, cursor)) {
                world.addParticle(ModParticles.SPORE_BLOSSOM_AIR.get(), cursor.getX() + rand.nextDouble(), cursor.getY() + rand.nextDouble(), cursor.getZ() + rand.nextDouble(), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        return SHAPE;
    }
}
