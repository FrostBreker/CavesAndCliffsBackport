package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.world.CaveBiomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeManager;
import net.minecraft.world.biome.FuzzedBiomeMagnifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The overworld only reads the biomes at y 0. This returns the cave biome for the positions that are in one. */
@Mixin(BiomeManager.class)
public abstract class BiomeManagerMixin {
    @Shadow @Final private BiomeManager.IBiomeReader noiseBiomeSource;
    @Shadow @Final private long biomeZoomSeed;

    @Inject(method = "getBiome", at = @At("HEAD"), cancellable = true)
    private void cavesandcliffs$caveBiome(BlockPos pos, CallbackInfoReturnable<Biome> cir) {
        int y = pos.getY();
        if (y < CaveBiomes.MIN_QUART_Y * 4 || y >= CaveBiomes.MAX_QUART_Y * 4) {
            return;
        }
        Biome biome = FuzzedBiomeMagnifier.INSTANCE.getBiome(this.biomeZoomSeed, pos.getX(), y, pos.getZ(), this.noiseBiomeSource);
        if (CaveBiomes.isCaveBiome(biome)) {
            cir.setReturnValue(biome);
        }
    }
}
