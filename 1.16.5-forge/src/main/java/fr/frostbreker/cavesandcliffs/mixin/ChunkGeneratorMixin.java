package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.CaveConfig;
import fr.frostbreker.cavesandcliffs.world.CaveBiomes;
import fr.frostbreker.cavesandcliffs.world.NoiseCaves;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeManager;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the cave biomes and the 1.18 caves to the overworld chunks. */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    /** The noise generator gives the world seed here. */
    @Shadow @Final private long strongholdSeed;

    @Inject(method = "createBiomes", at = @At("TAIL"))
    private void cavesandcliffs$caveBiomes(Registry<Biome> registry, IChunk chunk, CallbackInfo ci) {
        if (CaveConfig.CAVE_BIOMES.get() && CaveBiomes.isOverworld((ChunkGenerator) (Object) this)) {
            CaveBiomes.fill(this.strongholdSeed, registry, chunk);
        }
    }

    @Inject(method = "applyCarvers", at = @At("TAIL"))
    private void cavesandcliffs$noiseCaves(long seed, BiomeManager biomes, IChunk chunk, GenerationStage.Carving carving, CallbackInfo ci) {
        if (carving == GenerationStage.Carving.AIR && chunk instanceof ChunkPrimer && CaveConfig.NOISE_CAVES.get() && CaveBiomes.isOverworld((ChunkGenerator) (Object) this)) {
            NoiseCaves.carve(seed, (ChunkPrimer) chunk);
        }
    }
}
