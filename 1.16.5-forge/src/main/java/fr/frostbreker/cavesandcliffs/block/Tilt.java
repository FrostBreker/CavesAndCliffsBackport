package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.util.IStringSerializable;

/** Big dripleaf tilt (vanilla 1.17 {@code Tilt}). */
public enum Tilt implements IStringSerializable {
    NONE("none", true),
    UNSTABLE("unstable", false),
    PARTIAL("partial", true),
    FULL("full", true);

    private final String name;
    private final boolean causesVibration;

    Tilt(String name, boolean causesVibration) {
        this.name = name;
        this.causesVibration = causesVibration;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public boolean causesVibration() {
        return this.causesVibration;
    }
}
