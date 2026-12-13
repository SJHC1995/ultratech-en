package com.halfsword.ultratech.datagen;

import java.util.List;
import java.util.stream.Stream;

import static com.halfsword.ultratech.util.IndustrialPalette.Precision.*;
import com.halfsword.ultratech.util.IndustrialPalette;

/** Precision industrial finishes. Preserve V6 resource IDs and UV conventions. */
final class CentrifugeFinish {
    static final String FOLDER = "machines/uranium_gas_centrifuge/";
    static final List<String> FULL_FACE = List.of("enamel", "guide", "ceramic", "satin", "clamp", "index_key",
            "guard", "cheek", "louver", "hatch", "waist", "cap", "hub");
    // Local overrides must not change the shared kit's materials or turn implicit UVs into full tiles.
    static final List<String> TILES = Stream.concat(FULL_FACE.stream(), Stream.of(
            "deck", "collar", "socket", "gasket", "plinth", "bore", "titanium", "indicator", "table", "bearing",
            "waiting", "blocked")).toList();

    private CentrifugeFinish() {}

    static int pixel(String tile, int x, int y) {
        int edge = Math.min(x, 31 - x);
        int end = Math.min(y, 31 - y);
        int rim = Math.min(edge, end);
        return switch (tile) {
            case "gasket" -> G1;
            case "bore" -> G2;
            case "plinth" -> G3;
            case "deck" -> y == 29 || y == 7 ? G4 : G2;
            case "collar" -> end == 3 ? T2 : end < 2 ? G1 : G3;
            case "titanium" -> T2;
            case "socket" -> {
                if (edge >= 4 && edge <= 6 && end >= 4 && end <= 6) yield end == 4 ? T3 : O2;
                yield rim >= 8 ? G0 : rim == 0 ? G1 : rim == 1 ? T2 : rim == 7 ? T1 : G3;
            }
            case "indicator", "waiting", "blocked" -> {
                if (x >= 14 || y >= 4) yield G1;
                if (x == 0 || y == 0) yield G4;
                if (x == 13 || y == 3 || x == 3 || x == 4 || x > 4 && x % 2 == 0) yield G1;
                if (x <= 2 && tile.equals("waiting")) yield IndustrialPalette.STANDBY;
                if (x <= 2 && tile.equals("blocked")) yield IndustrialPalette.RUNNING;
                if (x == 11 && tile.equals("blocked")) yield IndustrialPalette.BLOCKED;
                yield G2;
            }
            case "guard" -> {
                if (rim < 3) yield G2;
                if (y < 7 || x < 6) yield G5;
                if (y > 24 || x > 25) yield G3;
                if (edge >= 11 && end >= 10) yield y < 15 ? T3 : O2;
                yield G4;
            }
            case "cheek" -> {
                if (edge < 3 || end < 2) yield G1;
                if (x < 8 || y == 2) yield T2;
                if (x >= 25 || y == 29) yield G2;
                if (edge >= 10 && y >= 6 && y <= 10) yield y == 6 ? T3 : T1;
                if (edge >= 11 && y > 15 && y < 26) yield G1;
                yield G4;
            }
            case "louver" -> edge < 2 || y > 25 ? G2 : y < 7 ? T2 : y < 18 ? G5 : G3;
            case "hatch" -> {
                if (rim < 2) yield G1;
                if (x == 2 || y == 2) yield G5;
                if (edge >= 4 && edge <= 6 && end >= 4 && end <= 6) yield end == 4 ? T2 : O1;
                if (edge > 8 && y >= 4 && y < 9) yield y % 2 == 0 ? G1 : G5;
                yield x > 28 || y > 28 ? G2 : G3;
            }
            case "waist" -> end < 3 ? G1 : y < 8 ? G4 : G2;
            case "table" -> rim == 0 ? T1 : rim == 1 ? T3 : T2;
            case "cap" -> {
                if (edge >= 3 && edge < 7 && end >= 3 && end < 7) yield end == 3 ? T2 : O2;
                int inset = Math.min(rim, (edge + end - 8) * 3 / 4);
                yield inset < 1 ? G2 : inset < 3 ? T1 : inset < 6 ? G4 : G1;
            }
            case "hub" -> rim < 4 ? G2 : rim < 7 ? T1 : end >= 13 && edge >= 10 ? G1 : G4;
            case "enamel" -> {
                if (edge == 3 && end >= 10) yield y < 15 ? T2 : O2;
                if (edge < 2 || end < 3) yield G1;
                yield y < 7 ? G5 : y > 24 ? G2 : G3;
            }
            case "guide" -> {
                if (end < 2) yield O2;
                if (end < 4) yield x < 10 ? T4 : T1;
                yield x < 3 ? T1 : x < 7 ? T4 : x < 23 ? T3 : x < 29 ? T2 : T1;
            }
            // Legacy tile names: ceramic is now stainless, satin is blackened steel.
            case "ceramic" -> {
                if (end < 2) yield T1;
                if (y == 2) yield T3;
                if (x == 3) yield S4;
                yield edge < 3 ? S1 : x < 8 ? S3 : S2;
            }
            case "satin" -> end < 2 ? T1 : x < 3 ? S2 : edge < 5 ? S1 : G5;
            case "clamp" -> end < 3 ? O1 : end < 5 ? T4 : x < 7 ? T3 : x < 23 ? T1 : O3;
            case "index_key" -> {
                if (x >= 13 && x < 19 && y >= 8 && y < 10) yield y == 8 ? B4 : B3;
                yield end < 3 || edge < 4 ? O1 : x < 9 ? G5 : x < 23 ? O2 : S1;
            }
            case "bearing" -> {
                // Small bronze inserts separated by titanium lands, never a continuous orange stripe.
                if (end < 3) yield O1;
                if (y < 6) yield T4;
                if (y >= 8 && y < 25 && x % 8 < 6 && y % 3 != 0) {
                    yield y == 8 ? B4 : y < 14 ? B3 : y < 23 ? B2 : B1;
                }
                yield y < 9 ? T3 : y > 25 ? T1 : T2;
            }
            default -> throw new IllegalArgumentException(tile);
        };
    }
}
