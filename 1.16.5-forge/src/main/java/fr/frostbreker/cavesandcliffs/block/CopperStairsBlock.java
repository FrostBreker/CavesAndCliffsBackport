package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.block.StairsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;
import java.util.function.Supplier;

public class CopperStairsBlock extends StairsBlock implements WeatheringCopper {
    private final int stage;
    private final boolean waxed;

    public CopperStairsBlock(Supplier<BlockState> base, Properties props, int stage, boolean waxed) {
        super(base, props);
        this.stage = stage;
        this.waxed = waxed;
    }

    @Override
    public int getWeatherStage() {
        return this.stage;
    }

    @Override
    public boolean isWaxed() {
        return this.waxed;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return this.weathers();
    }

    @Override
    public void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random rand) {
        if (this.weathers()) {
            WeatheringCopper.randomTick(state, world, pos, rand);
        }
    }
}
