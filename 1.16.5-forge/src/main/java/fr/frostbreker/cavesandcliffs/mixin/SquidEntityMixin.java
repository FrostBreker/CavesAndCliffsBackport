package fr.frostbreker.cavesandcliffs.mixin;

import fr.frostbreker.cavesandcliffs.entity.GlowSquidEntity;
import fr.frostbreker.cavesandcliffs.init.ModParticles;
import fr.frostbreker.cavesandcliffs.init.ModSounds;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.util.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The glow squid squirts glowing ink with its own sound. */
@Mixin(SquidEntity.class)
public abstract class SquidEntityMixin {
    @ModifyArg(method = "spawnInk", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/SquidEntity;playSound(Lnet/minecraft/util/SoundEvent;FF)V"), index = 0)
    private SoundEvent cavesandcliffs$squirtSound(SoundEvent sound) {
        return (Object) this instanceof GlowSquidEntity ? ModSounds.GLOW_SQUID_SQUIRT.get() : sound;
    }

    @ModifyArg(method = "spawnInk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/server/ServerWorld;sendParticles(Lnet/minecraft/particles/IParticleData;DDDIDDDD)I"), index = 0)
    private IParticleData cavesandcliffs$inkParticle(IParticleData particle) {
        return (Object) this instanceof GlowSquidEntity ? ModParticles.GLOW_SQUID_INK.get() : particle;
    }
}
