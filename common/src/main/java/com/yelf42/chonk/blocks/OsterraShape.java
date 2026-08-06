package com.yelf42.chonk.blocks;

import net.minecraft.util.StringRepresentable;

public enum OsterraShape implements StringRepresentable {

    FULL("full"),
    CENTER("center");

    private final String name;

    OsterraShape(final String string2) {
        this.name = string2;
    }

    @Override
    public String toString() {
        return this.name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
