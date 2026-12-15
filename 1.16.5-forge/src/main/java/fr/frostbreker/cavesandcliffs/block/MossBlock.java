package fr.frostbreker.cavesandcliffs.block;

import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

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
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) continue;
                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    BlockState s = world.getBlockState(p);
                    if (s.is(Blocks.STONE) || s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(ModBlocks.DEEPSLATE.get()) || s.is(ModBlocks.TUFF.get())) {
                        if (world.getBlockState(p.above()).isAir()) {
                            world.setBlockAndUpdate(p, ModBlocks.MOSS_BLOCK.get().defaultBlockState());
                            int r = rand.nextInt(10);
                            if (r < 3) world.setBlockAndUpdate(p.above(), ModBlocks.MOSS_CARPET.get().defaultBlockState());
                            else if (r == 3) world.setBlockAndUpdate(p.above(), ModBlocks.AZALEA.get().defaultBlockState());
                            else if (r == 4) world.setBlockAndUpdate(p.above(), ModBlocks.FLOWERING_AZALEA.get().defaultBlockState());
                            else if (r == 5) world.setBlockAndUpdate(p.above(), Blocks.GRASS.defaultBlockState());
                            break;
                        }
                    }
                }
            }
        }
    }
}
