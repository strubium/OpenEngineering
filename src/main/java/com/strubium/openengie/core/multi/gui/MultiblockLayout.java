package com.strubium.openengie.core.multi.gui;

/** Shared slot/widget coordinates (relative to the GUI's top-left) for container and screen. */
public final class MultiblockLayout {

    private MultiblockLayout() {}

    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;

    public static int inputX(int i) {
        return 26 + 18 * (i % 2);
    }

    public static int inputY(int i) {
        return 17 + 18 * (i / 2);
    }

    public static int outputX(int i) {
        return 116 + 18 * (i % 2);
    }

    public static int outputY(int i) {
        return 17 + 18 * (i / 2);
    }

    public static final int FUEL_X = 80;
    public static final int FUEL_Y = 56;

    public static final int FLUID_CONTAINER_X = 152;
    public static final int FLUID_CONTAINER_Y = 55;

    public static final int FLUID_GAUGE_X = 152;
    public static final int FLUID_GAUGE_Y = 17;
    public static final int FLUID_GAUGE_W = 16;
    public static final int FLUID_GAUGE_H = 32;

    public static final int ARROW_X = 68;
    public static final int ARROW_Y = 28;
    public static final int ARROW_W = 40;
    public static final int ARROW_H = 8;

    public static final int FLAME_X = 83;
    public static final int FLAME_Y = 40;
    public static final int FLAME_W = 10;
    public static final int FLAME_H = 12;
}
