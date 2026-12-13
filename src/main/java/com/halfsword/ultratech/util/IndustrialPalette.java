package com.halfsword.ultratech.util;

/** Opaque sRGB values without alpha, shared by baked tints and generated surface tiles. */
public final class IndustrialPalette {
    private IndustrialPalette() {}

    public static final int RECESS = 0x12181D;
    public static final int DARK = 0x1C252C;
    public static final int CASING = 0x2B373F;
    public static final int PANEL = 0x3D4D58;
    public static final int CAST = 0x506470;
    public static final int STEEL = 0x5B6E7A;
    public static final int BRUSHED = 0x697F8B;
    public static final int HIGHLIGHT = 0x8396A2;
    public static final int LIP = 0x9AAEB8;
    public static final int GLINT = 0xB7C3CB;
    public static final int INSULATION = 0x101418;
    public static final int BRONZE = 0xAB8050;
    public static final int BRASS_EDGE = 0xF0BF71;
    public static final int BRASS_SHADE = 0x795137;
    public static final int PORCELAIN = 0xDFE3DC;
    public static final int SATIN = 0xC2CFCD;
    public static final int PETROL_EDGE = 0x78A5AC;
    public static final int PETROL = 0x407884;
    public static final int PETROL_SHADE = 0x29515E;
    public static final int RUNNING = 0x4CE0B0;
    public static final int STANDBY = 0x1E5A46;
    public static final int BLOCKED = 0xE8A33A;

    /** Precision finish ramp. Never recolor the other process machines through their shared tiles. */
    public static final class Precision {
        private Precision() {}

        public static final int G0 = 0x0E1317;
        public static final int G1 = 0x151C21;
        public static final int G2 = 0x1D262C;
        public static final int G3 = 0x28343C;
        public static final int G4 = 0x364650;
        public static final int G5 = 0x4B5D69;
        public static final int T1 = 0x4F4D4A;
        public static final int T2 = 0x726F6A;
        public static final int T3 = 0x98948E;
        public static final int T4 = 0xBDB9B2;
        public static final int S1 = 0x424C53;
        public static final int S2 = 0x7C8A92;
        public static final int S3 = 0xA9B7BE;
        public static final int S4 = 0xD2DCE1;
        public static final int O1 = 0x14191D;
        public static final int O2 = 0x20272D;
        public static final int O3 = 0x333D45;
        public static final int B1 = 0x4A3318;
        public static final int B2 = 0x8F6A33;
        public static final int B3 = 0xBE9150;
        public static final int B4 = 0xDDB879;
    }
}
