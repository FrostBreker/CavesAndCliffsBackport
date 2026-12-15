package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SilverfishBlock;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Rotation;

/** Vanilla 1.17 {@code InfestedRotatedPillarBlock}: infested deepslate keeps the deepslate axis. */
public class InfestedDeepslateBlock extends SilverfishBlock {
    public static final EnumProperty<Direction.Axis> AXIS = RotatedPillarBlock.AXIS;

    public InfestedDeepslateBlock(Block host, Properties props) {
        super(host, props);
        this.registerDefaultState(this.defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        if (rot == Rotation.COUNTERCLOCKWISE_90 || rot == Rotation.CLOCKWISE_90) {
            Direction.Axis axis = state.getValue(AXIS);
            if (axis == Direction.Axis.X) return state.setValue(AXIS, Direction.Axis.Z);
            if (axis == Direction.Axis.Z) return state.setValue(AXIS, Direction.Axis.X);
        }
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext ctx) {
        return this.defaultBlockState().setValue(AXIS, ctx.getClickedFace().getAxis());
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }
}
