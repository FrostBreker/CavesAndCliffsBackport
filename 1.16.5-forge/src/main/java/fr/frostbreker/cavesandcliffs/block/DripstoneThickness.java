package fr.frostbreker.cavesandcliffs.block;

import net.minecraft.util.IStringSerializable;

/** Pointed dripstone thickness (vanilla 1.17 {@code DripstoneThickness}). */
public enum DripstoneThickness implements IStringSerializable {
    TIP_MERGE("tip_merge"),
    TIP("tip"),
    FRUSTUM("frustum"),
    MIDDLE("middle"),
    BASE("base");

    private final String name;

    DripstoneThickness(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
