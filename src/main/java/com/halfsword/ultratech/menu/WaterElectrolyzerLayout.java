package com.halfsword.ultratech.menu;

/** Coordinates shared by the one-machine menu and screen, not a global GUI migration. */
public final class WaterElectrolyzerLayout {
    public static final int WIDTH = 176;
    public static final int HEIGHT = 222;
    public static final int BUFFER_Y = 106;
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 140;
    public static final int HOTBAR_Y = 198;
    public static final int INVENTORY_LABEL_Y = 128;
    public static final int WATER_X = 32;
    public static final int HYDROGEN_X = 117;
    public static final int OXYGEN_X = 143;
    public static final int GAUGE_Y = 31;
    public static final int GAUGE_WIDTH = 20;
    public static final int GAUGE_HEIGHT = 44;
    public static final int GAUGE_INNER_HEIGHT = 40;
    public static final int ATLAS_SIZE = 256;
    public static final int GAUGE_U = 176;
    public static final int GAUGE_V = 0;
    public static final int CELL_U = 196;
    public static final int CELL_V = 0;
    public static final int SLOT_U = 176;
    public static final int SLOT_V = 88;
    public static final int GLYPH_U = 176;
    public static final int GLYPH_V = 48;
    private WaterElectrolyzerLayout() {}
    public static int inputX(int index) { return 8 + index * 18; }
    public static int outputX(int index) { return 116 + index * 18; }

    /** A visibility floor, never a different stored amount or capacity. */
    public static int gaugePixels(int amount, int capacity) {
        if (amount <= 0 || capacity <= 0) return 0;
        return Math.max(2, (int) Math.min(GAUGE_INNER_HEIGHT,
                Math.round((double) amount * GAUGE_INNER_HEIGHT / capacity)));
    }
}
