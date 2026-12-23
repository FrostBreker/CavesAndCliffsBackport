package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.world.feature.VegetationPatch;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.IGrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** Bone meal spreads moss and its plants over the stone and dirt around. */
public class MossBlock extends Block implements IGrowable {
    public MossBlock(Properties props) {
        super(props);
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader world, BlockPos pos, BlockState state, boolean isClient) {
        return world.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(World world, Random rand, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld world, Random rand, BlockPos pos, BlockState state) {
        VegetationPatch.MOSS_BONEMEAL.place(world, rand, pos.above());
    }
}
