package fr.frostbreker.cavesandcliffs.block;

/** A sign whose text can glow (vanilla 1.17). Every sign tile entity implements it through a mixin. */
public interface GlowingSign {
    boolean cavesandcliffs$isGlowing();

    /** @return true when the state changed */
    boolean cavesandcliffs$setGlowing(boolean glowing);
}
