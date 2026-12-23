package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.world.CaveBiomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The locatebiome command also finds the cave biomes. */
@Mixin(ServerWorld.class)
public abstract class ServerWorldLocateMixin {
    @Inject(method = "findNearestBiome", at = @At("HEAD"), cancellable = true)
    private void cavesandcliffs$locateCaveBiome(Biome biome, BlockPos from, int radius, int step, CallbackInfoReturnable<BlockPos> cir) {
        ResourceLocation name = biome.getRegistryName();
        if (!CaveBiomes.LUSH_CAVES.equals(name) && !CaveBiomes.DRIPSTONE_CAVES.equals(name)) {
            return;
        }
        ServerWorld world = (ServerWorld) (Object) this;
        ChunkGenerator generator = world.getChunkSource().getGenerator();
        cir.setReturnValue(CaveBiomes.isOverworld(generator) ? CaveBiomes.locate(world.getSeed(), generator.getBiomeSource(), name, from, Math.min(radius, 6400)) : null);
    }
}
