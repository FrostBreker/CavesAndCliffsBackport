package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, CavesAndCliffsMod.MOD_ID);

    /** 1.17 {@code small_flame}: the flame particle at half size, used by candles. */
    public static final RegistryObject<BasicParticleType> SMALL_FLAME = PARTICLES.register("small_flame", () -> new BasicParticleType(false));
}
