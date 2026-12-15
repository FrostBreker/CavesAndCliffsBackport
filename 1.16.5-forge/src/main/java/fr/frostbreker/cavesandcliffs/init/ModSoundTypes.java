package fr.frostbreker.cavesandcliffs.init;

import net.minecraft.block.SoundType;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.fml.RegistryObject;

/** The 1.17 block sound sets (volume 1, pitch 1), built on the mod's own sound events. */
public final class ModSoundTypes {
    public static final SoundType AMETHYST = make(ModSounds.AMETHYST_BREAK, ModSounds.AMETHYST_STEP, ModSounds.AMETHYST_PLACE, ModSounds.AMETHYST_HIT, ModSounds.AMETHYST_FALL);
    public static final SoundType AMETHYST_CLUSTER = make(ModSounds.AMETHYST_CLUSTER_BREAK, ModSounds.AMETHYST_CLUSTER_STEP, ModSounds.AMETHYST_CLUSTER_PLACE, ModSounds.AMETHYST_CLUSTER_HIT, ModSounds.AMETHYST_CLUSTER_FALL);
    public static final SoundType SMALL_AMETHYST_BUD = make(ModSounds.SMALL_AMETHYST_BUD_BREAK, ModSounds.AMETHYST_CLUSTER_STEP, ModSounds.SMALL_AMETHYST_BUD_PLACE, ModSounds.AMETHYST_CLUSTER_HIT, ModSounds.AMETHYST_CLUSTER_FALL);
    public static final SoundType MEDIUM_AMETHYST_BUD = make(ModSounds.MEDIUM_AMETHYST_BUD_BREAK, ModSounds.AMETHYST_CLUSTER_STEP, ModSounds.MEDIUM_AMETHYST_BUD_PLACE, ModSounds.AMETHYST_CLUSTER_HIT, ModSounds.AMETHYST_CLUSTER_FALL);
    public static final SoundType LARGE_AMETHYST_BUD = make(ModSounds.LARGE_AMETHYST_BUD_BREAK, ModSounds.AMETHYST_CLUSTER_STEP, ModSounds.LARGE_AMETHYST_BUD_PLACE, ModSounds.AMETHYST_CLUSTER_HIT, ModSounds.AMETHYST_CLUSTER_FALL);
    public static final SoundType TUFF = make(ModSounds.TUFF_BREAK, ModSounds.TUFF_STEP, ModSounds.TUFF_PLACE, ModSounds.TUFF_HIT, ModSounds.TUFF_FALL);
    public static final SoundType CALCITE = make(ModSounds.CALCITE_BREAK, ModSounds.CALCITE_STEP, ModSounds.CALCITE_PLACE, ModSounds.CALCITE_HIT, ModSounds.CALCITE_FALL);
    public static final SoundType DRIPSTONE = make(ModSounds.DRIPSTONE_BREAK, ModSounds.DRIPSTONE_STEP, ModSounds.DRIPSTONE_PLACE, ModSounds.DRIPSTONE_HIT, ModSounds.DRIPSTONE_FALL);
    public static final SoundType POINTED_DRIPSTONE = make(ModSounds.POINTED_DRIPSTONE_BREAK, ModSounds.POINTED_DRIPSTONE_STEP, ModSounds.POINTED_DRIPSTONE_PLACE, ModSounds.POINTED_DRIPSTONE_HIT, ModSounds.POINTED_DRIPSTONE_FALL);
    public static final SoundType COPPER = make(ModSounds.COPPER_BREAK, ModSounds.COPPER_STEP, ModSounds.COPPER_PLACE, ModSounds.COPPER_HIT, ModSounds.COPPER_FALL);
    public static final SoundType CAVE_VINES = make(ModSounds.CAVE_VINES_BREAK, ModSounds.CAVE_VINES_STEP, ModSounds.CAVE_VINES_PLACE, ModSounds.CAVE_VINES_HIT, ModSounds.CAVE_VINES_FALL);
    public static final SoundType SPORE_BLOSSOM = make(ModSounds.SPORE_BLOSSOM_BREAK, ModSounds.SPORE_BLOSSOM_STEP, ModSounds.SPORE_BLOSSOM_PLACE, ModSounds.SPORE_BLOSSOM_HIT, ModSounds.SPORE_BLOSSOM_FALL);
    public static final SoundType AZALEA = make(ModSounds.AZALEA_BREAK, ModSounds.AZALEA_STEP, ModSounds.AZALEA_PLACE, ModSounds.AZALEA_HIT, ModSounds.AZALEA_FALL);
    public static final SoundType FLOWERING_AZALEA = make(ModSounds.FLOWERING_AZALEA_BREAK, ModSounds.FLOWERING_AZALEA_STEP, ModSounds.FLOWERING_AZALEA_PLACE, ModSounds.FLOWERING_AZALEA_HIT, ModSounds.FLOWERING_AZALEA_FALL);
    public static final SoundType MOSS_CARPET = make(ModSounds.MOSS_CARPET_BREAK, ModSounds.MOSS_CARPET_STEP, ModSounds.MOSS_CARPET_PLACE, ModSounds.MOSS_CARPET_HIT, ModSounds.MOSS_CARPET_FALL);
    public static final SoundType MOSS = make(ModSounds.MOSS_BREAK, ModSounds.MOSS_STEP, ModSounds.MOSS_PLACE, ModSounds.MOSS_HIT, ModSounds.MOSS_FALL);
    public static final SoundType BIG_DRIPLEAF = make(ModSounds.BIG_DRIPLEAF_BREAK, ModSounds.BIG_DRIPLEAF_STEP, ModSounds.BIG_DRIPLEAF_PLACE, ModSounds.BIG_DRIPLEAF_HIT, ModSounds.BIG_DRIPLEAF_FALL);
    public static final SoundType SMALL_DRIPLEAF = make(ModSounds.SMALL_DRIPLEAF_BREAK, ModSounds.SMALL_DRIPLEAF_STEP, ModSounds.SMALL_DRIPLEAF_PLACE, ModSounds.SMALL_DRIPLEAF_HIT, ModSounds.SMALL_DRIPLEAF_FALL);
    public static final SoundType ROOTED_DIRT = make(ModSounds.ROOTED_DIRT_BREAK, ModSounds.ROOTED_DIRT_STEP, ModSounds.ROOTED_DIRT_PLACE, ModSounds.ROOTED_DIRT_HIT, ModSounds.ROOTED_DIRT_FALL);
    public static final SoundType HANGING_ROOTS = make(ModSounds.HANGING_ROOTS_BREAK, ModSounds.HANGING_ROOTS_STEP, ModSounds.HANGING_ROOTS_PLACE, ModSounds.HANGING_ROOTS_HIT, ModSounds.HANGING_ROOTS_FALL);
    public static final SoundType AZALEA_LEAVES = make(ModSounds.AZALEA_LEAVES_BREAK, ModSounds.AZALEA_LEAVES_STEP, ModSounds.AZALEA_LEAVES_PLACE, ModSounds.AZALEA_LEAVES_HIT, ModSounds.AZALEA_LEAVES_FALL);
    public static final SoundType DEEPSLATE = make(ModSounds.DEEPSLATE_BREAK, ModSounds.DEEPSLATE_STEP, ModSounds.DEEPSLATE_PLACE, ModSounds.DEEPSLATE_HIT, ModSounds.DEEPSLATE_FALL);
    public static final SoundType DEEPSLATE_BRICKS = make(ModSounds.DEEPSLATE_BRICKS_BREAK, ModSounds.DEEPSLATE_BRICKS_STEP, ModSounds.DEEPSLATE_BRICKS_PLACE, ModSounds.DEEPSLATE_BRICKS_HIT, ModSounds.DEEPSLATE_BRICKS_FALL);
    public static final SoundType DEEPSLATE_TILES = make(ModSounds.DEEPSLATE_TILES_BREAK, ModSounds.DEEPSLATE_TILES_STEP, ModSounds.DEEPSLATE_TILES_PLACE, ModSounds.DEEPSLATE_TILES_HIT, ModSounds.DEEPSLATE_TILES_FALL);
    public static final SoundType POLISHED_DEEPSLATE = make(ModSounds.POLISHED_DEEPSLATE_BREAK, ModSounds.POLISHED_DEEPSLATE_STEP, ModSounds.POLISHED_DEEPSLATE_PLACE, ModSounds.POLISHED_DEEPSLATE_HIT, ModSounds.POLISHED_DEEPSLATE_FALL);
    public static final SoundType CANDLE = make(ModSounds.CANDLE_BREAK, ModSounds.CANDLE_STEP, ModSounds.CANDLE_PLACE, ModSounds.CANDLE_HIT, ModSounds.CANDLE_FALL);
    public static final SoundType POWDER_SNOW = make(ModSounds.POWDER_SNOW_BREAK, ModSounds.POWDER_SNOW_STEP, ModSounds.POWDER_SNOW_PLACE, ModSounds.POWDER_SNOW_HIT, ModSounds.POWDER_SNOW_FALL);
    public static final SoundType GLOW_LICHEN = make(ModSounds.VINE_BREAK, ModSounds.VINE_STEP, ModSounds.VINE_PLACE, ModSounds.VINE_HIT, ModSounds.VINE_FALL);

    private static SoundType make(RegistryObject<SoundEvent> brk, RegistryObject<SoundEvent> step, RegistryObject<SoundEvent> place,
                                  RegistryObject<SoundEvent> hit, RegistryObject<SoundEvent> fall) {
        return new ForgeSoundType(1.0F, 1.0F, brk, step, place, hit, fall);
    }

    private ModSoundTypes() {
    }
}
