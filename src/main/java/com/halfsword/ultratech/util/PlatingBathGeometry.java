package com.halfsword.ultratech.util;

/** Shared north-facing bounds for the static lining and the fluid faces. */
public final class PlatingBathGeometry {
    private PlatingBathGeometry() {}
    public static final float BED = 4.625F, RIM = 11.5F, FRONT = 2.5F, BACK = 13.5F;
    public static final float WIDTH = 3.25F;
    public static float left(int slot) { return 2.5F + slot * 3.875F; }
}
