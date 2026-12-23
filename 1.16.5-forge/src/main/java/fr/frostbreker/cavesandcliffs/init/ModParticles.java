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
    public static final RegistryObject<BasicParticleType> SMALL_FLAME = register("small_flame", false);
    public static final RegistryObject<BasicParticleType> GLOW = register("glow", true);
    public static final RegistryObject<BasicParticleType> GLOW_SQUID_INK = register("glow_squid_ink", true);
    public static final RegistryObject<BasicParticleType> WAX_ON = register("wax_on", true);
    public static final RegistryObject<BasicParticleType> WAX_OFF = register("wax_off", true);
    public static final RegistryObject<BasicParticleType> SCRAPE = register("scrape", true);
    public static final RegistryObject<BasicParticleType> ELECTRIC_SPARK = register("electric_spark", true);
    public static final RegistryObject<BasicParticleType> SNOWFLAKE = register("snowflake", false);
    public static final RegistryObject<BasicParticleType> FALLING_SPORE_BLOSSOM = register("falling_spore_blossom", false);
    public static final RegistryObject<BasicParticleType> SPORE_BLOSSOM_AIR = register("spore_blossom_air", false);
    public static final RegistryObject<BasicParticleType> DRIPPING_DRIPSTONE_WATER = register("dripping_dripstone_water", false);
    public static final RegistryObject<BasicParticleType> FALLING_DRIPSTONE_WATER = register("falling_dripstone_water", false);
    public static final RegistryObject<BasicParticleType> DRIPPING_DRIPSTONE_LAVA = register("dripping_dripstone_lava", false);
    public static final RegistryObject<BasicParticleType> FALLING_DRIPSTONE_LAVA = register("falling_dripstone_lava", false);

    private static RegistryObject<BasicParticleType> register(String name, boolean alwaysShow) {
        return PARTICLES.register(name, () -> new BasicParticleType(alwaysShow));
    }
}
