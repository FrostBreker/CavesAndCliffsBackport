package fr.frostbreker.cavesandcliffs;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/cavesandcliffs-common.toml */
public final class CaveConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue NOISE_CAVES;
    public static final ForgeConfigSpec.BooleanValue CAVE_BIOMES;
    public static final ForgeConfigSpec.BooleanValue MONSTERS_NEED_DARKNESS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("world");
        NOISE_CAVES = builder.comment("Generate the large 1.18 caves (cheese, spaghetti and noodle caves, flooded caves) in new chunks.").define("noiseCaves", true);
        CAVE_BIOMES = builder.comment("Generate the lush caves and dripstone caves biomes under the ground in new chunks.").define("caveBiomes", true);
        builder.pop();
        builder.push("mobs");
        MONSTERS_NEED_DARKNESS = builder.comment("As in 1.18, monsters only spawn where the block light level is 0.").define("monstersNeedDarkness", true);
        builder.pop();
        SPEC = builder.build();
    }

    private CaveConfig() {
    }
}
