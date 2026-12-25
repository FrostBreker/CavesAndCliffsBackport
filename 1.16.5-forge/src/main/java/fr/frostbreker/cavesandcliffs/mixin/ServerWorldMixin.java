package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.block.LightningRodBlock;
import fr.frostbreker.cavesandcliffs.block.PowderSnowCauldronBlock;
import fr.frostbreker.cavesandcliffs.event.WorldRules;
import fr.frostbreker.cavesandcliffs.init.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CauldronBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla 1.17 snowfall fills cauldrons with powder snow. 1.16.5 only calls
 * {@code handleRain} in rain biomes, so snowy chunks get the same 1/16 roll here
 * and a 10 % chance per hit (vanilla {@code shouldHandlePrecipitation} for snow).
 * Natural lightning also goes to the closest lightning rod, as in vanilla 1.17.
 */
@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin {
    @Shadow
    private boolean allPlayersSleeping;

    @Inject(method = "updateSleepingPlayerList", at = @At("TAIL"))
    private void cavesandcliffs$sleepingPercentage(CallbackInfo ci) {
        if (WorldRules.decidesSleep((ServerWorld) (Object) this)) {
            this.allPlayersSleeping = false;
        }
    }

    @Inject(method = "findLightingTargetAround", at = @At("HEAD"), cancellable = true)
    private void cavesandcliffs$lightningRod(BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        BlockPos rod = LightningRodBlock.findRod((ServerWorld) (Object) this, pos);
        if (rod != null) {
            cir.setReturnValue(rod.above());
        }
    }

    @Inject(method = "tickChunk", at = @At("TAIL"))
    private void cavesandcliffs$snowIntoCauldrons(Chunk chunk, int randomTickSpeed, CallbackInfo ci) {
        ServerWorld world = (ServerWorld) (Object) this;
        if (!world.isRaining() || world.random.nextInt(16) != 0) {
            return;
        }
        ChunkPos chunkPos = chunk.getPos();
        BlockPos top = world.getHeightmapPos(Heightmap.Type.MOTION_BLOCKING, world.getBlockRandomPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ(), 15));
        BlockPos below = top.below();
        if (!world.isLoaded(below)) {
            return;
        }
        Biome biome = world.getBiome(below);
        if (biome.getPrecipitation() == Biome.RainType.NONE || biome.getTemperature(below) >= 0.15F || world.random.nextFloat() >= 0.1F) {
            return;
        }
        BlockState state = world.getBlockState(below);
        if (state.is(Blocks.CAULDRON) && state.getValue(CauldronBlock.LEVEL) == 0) {
            world.setBlockAndUpdate(below, ModBlocks.POWDER_SNOW_CAULDRON.get().defaultBlockState());
        } else if (state.is(ModBlocks.POWDER_SNOW_CAULDRON.get())) {
            PowderSnowCauldronBlock.receiveSnow(state, world, below);
        }
    }
}
