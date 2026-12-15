package fr.frostbreker.cavesandcliffs.init;

import fr.frostbreker.cavesandcliffs.CavesAndCliffsMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

import java.util.ArrayList;
import java.util.List;

public class ModSounds {
    public static final List<SoundEvent> ALL_SOUNDS = new ArrayList<>();
    public static SoundEvent MUSIC_DISC_OTHERSIDE;
    public static SoundEvent SPYGLASS_USE;
    public static SoundEvent SPYGLASS_STOP;
    public static SoundEvent GOAT_HORN_CALL;

    public static void init() {
        MUSIC_DISC_OTHERSIDE = reg("music_disc.otherside");
        SPYGLASS_USE = reg("item.spyglass.use");
        SPYGLASS_STOP = reg("item.spyglass.stop_using");
        GOAT_HORN_CALL = reg("item.goat_horn.sound.0");
    }

    private static SoundEvent reg(String name) {
        ResourceLocation rl = new ResourceLocation(CavesAndCliffsMod.MOD_ID, name);
        SoundEvent se = new SoundEvent(rl).setRegistryName(rl);
        ALL_SOUNDS.add(se);
        return se;
    }
}
