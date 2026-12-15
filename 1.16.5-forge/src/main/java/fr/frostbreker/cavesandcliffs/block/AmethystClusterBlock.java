package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DirectionalBlock;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;

public class AmethystClusterBlock extends DirectionalBlock {
    private final VoxelShape upShape, downShape, northShape, southShape, eastShape, westShape;

    public AmethystClusterBlock(int height, int offset, Properties props) {
        super(props);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
        this.upShape = Block.box(offset, 0, offset, 16 - offset, height, 16 - offset);
        this.downShape = Block.box(offset, 16 - height, offset, 16 - offset, 16, 16 - offset);
        this.northShape = Block.box(offset, offset, 16 - height, 16 - offset, 16 - offset, 16);
        this.southShape = Block.box(offset, offset, 0, 16 - offset, 16 - offset, height);
        this.eastShape = Block.box(0, offset, offset, height, 16 - offset, 16 - offset);
        this.westShape = Block.box(16 - height, offset, offset, 16, 16 - offset, 16 - offset);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getClickedFace());
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext ctx) {
        switch (state.getValue(FACING)) {
            case DOWN: return downShape;
            case NORTH: return northShape;
            case SOUTH: return southShape;
            case EAST: return eastShape;
            case WEST: return westShape;
            default: return upShape;
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
