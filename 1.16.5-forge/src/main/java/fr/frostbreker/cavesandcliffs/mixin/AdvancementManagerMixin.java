package fr.frostbreker.cavesandcliffs.mixin;

import com.google.gson.JsonElement;
import fr.frostbreker.cavesandcliffs.event.VanillaAdvancements;
import net.minecraft.advancements.AdvancementManager;
import net.minecraft.profiler.IProfiler;
import net.minecraft.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Adds the new mobs, foods and biomes to the vanilla advancements that list them all. */
@Mixin(AdvancementManager.class)
public abstract class AdvancementManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/resources/IResourceManager;Lnet/minecraft/profiler/IProfiler;)V", at = @At("HEAD"))
    private void cavesandcliffs$extendVanilla(Map<ResourceLocation, JsonElement> advancements, IResourceManager resources, IProfiler profiler, CallbackInfo ci) {
        VanillaAdvancements.extend(advancements);
    }
}
