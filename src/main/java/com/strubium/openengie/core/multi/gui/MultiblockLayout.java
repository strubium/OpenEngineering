package com.strubium.openengie.core.multi.gui;

/** Shared slot/widget coordinates (relative to the GUI's top-left) for container and screen. */
public final class MultiblockLayout {
    private MultiblockLayout() {}

    public static final int WIDTH = 176, HEIGHT = 166;

    public static int inputX(int i) { return 26 + 18 * (i % 2); }
    public static int inputY(int i) { return 17 + 18 * (i / 2); }
    public static int outputX(int i) { return 116 + 18 * (i % 2); }
    public static int outputY(int i) { return 17 + 18 * (i / 2); }

    public static final int FUEL_X = 80, FUEL_Y = 56;
    public static final int ARROW_X = 68, ARROW_Y = 28, ARROW_W = 40, ARROW_H = 8;
    public static final int FLAME_X = 83, FLAME_Y = 40, FLAME_W = 10, FLAME_H = 12;
}
