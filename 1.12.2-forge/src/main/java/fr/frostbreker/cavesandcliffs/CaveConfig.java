package fr.frostbreker.cavesandcliffs;

import net.minecraftforge.common.config.Config;

@Config(modid = CavesAndCliffsMod.MOD_ID)
public final class CaveConfig {
    @Config.Comment("Generate the large 1.18 caves (cheese, spaghetti and noodle caves, flooded caves) in new chunks.")
    public static boolean noiseCaves = true;
    @Config.Comment("Generate the lush caves and dripstone caves biomes under the ground in new chunks.")
    public static boolean caveBiomes = true;
    @Config.Comment("Generate the six mountain biomes of 1.18 in new chunks.")
    @Config.RequiresMcRestart
    public static boolean mountainBiomes = true;
    @Config.Comment("As in 1.18, monsters only spawn where the block light level is 0.")
    public static boolean monstersNeedDarkness = true;

    private CaveConfig() {
    }
}
