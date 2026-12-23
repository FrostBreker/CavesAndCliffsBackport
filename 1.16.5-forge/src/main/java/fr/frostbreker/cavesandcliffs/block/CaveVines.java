package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModItems;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.World;

/** Shared parts of the 1.17 cave vines head and body (vanilla {@code CaveVines}). */
public final class CaveVines {
    public static final BooleanProperty BERRIES = BooleanProperty.create("berries");
    public static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    public static ActionResultType use(BlockState state, World world, BlockPos pos) {
        if (!state.getValue(BERRIES)) {
            return ActionResultType.PASS;
        }
        Block.popResource(world, pos, new ItemStack(ModItems.GLOW_BERRIES.get(), 1));
        float pitch = 0.8F + world.random.nextFloat() * 0.4F;
        world.playSound(null, pos, ModSounds.CAVE_VINES_PICK_BERRIES.get(), SoundCategory.BLOCKS, 1.0F, pitch);
        world.setBlock(pos, state.setValue(BERRIES, false), 2);
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    public static boolean hasBerries(BlockState state) {
        return state.hasProperty(BERRIES) && state.getValue(BERRIES);
    }

    public static int light(BlockState state) {
        return state.getValue(BERRIES) ? 14 : 0;
    }

    private CaveVines() {
    }
}
