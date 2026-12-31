package com.moltenveins;

public enum MiningMode {
    VEIN("Vein"),
    EXCAVATE("Excavate"),
    TUNNEL("Tunnel"),
    HAMMER("3x3"),
    LAYER("Layer");

    public final String displayName;

    MiningMode(String displayName) {
        this.displayName = displayName;
    }

    private static final MiningMode[] VALUES = values();

    public MiningMode next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public MiningMode prev() {
        return VALUES[(ordinal() - 1 + VALUES.length) % VALUES.length];
    }

    public static MiningMode byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            return VEIN;
        }
        return VALUES[ordinal];
    }
}
