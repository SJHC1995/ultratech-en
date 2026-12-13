package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.util.PlatingBathGeometry;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraftforge.client.model.generators.BlockModelBuilder;

/** North-facing process machine parts. Coordinates are in sixteenths of a block. */
final class MachineKitModels {
    private final BlockModelBuilder body;
    private float offsetY;

    private MachineKitModels(BlockModelBuilder body, Consumer<String> generated) {
        this.body = body;
        for (String tile : new String[]{"deck", "collar", "stay", "titanium", "socket"}) {
            surface(tile, "block/tank_r1/" + tile, generated);
        }
        for (String tile : new String[]{"gasket", "plinth", "bore", "pressure_plate", "tie_rod"}) {
            surface(tile, "block/machines/water_electrolyzer/" + tile, generated);
        }
        body.texture("particle", "#titanium")
                .texture("indicator", UltraTech.id(ModProcessIndicatorProvider.IDLE))
                .texture("feed", UltraTech.id("block/machines/water_electrolyzer/water_loop"));
    }

    private void surface(String tile, String path, Consumer<String> generated) {
        generated.accept(path);
        body.texture(tile, UltraTech.id(path));
    }

    static BlockModelBuilder membranePress(BlockModelBuilder model, Consumer<String> generated) {
        var kit = new MachineKitModels(model, generated);
        kit.skid();
        kit.press();
        kit.sockets();
        kit.panel();
        return model;
    }

    static BlockModelBuilder platingTank(BlockModelBuilder model, Consumer<String> generated) {
        var kit = new MachineKitModels(model, generated);
        model.texture("copper", UltraTech.id("block/machines/water_electrolyzer/copper"));
        kit.skid();
        kit.trough();
        kit.sockets();
        kit.panel();
        return model;
    }

    static BlockModelBuilder centrifuge(BlockModelBuilder model, Consumer<String> generated, String part) {
        var kit = new MachineKitModels(model, generated);
        for (String tile : CentrifugeFinish.TILES) {
            kit.surface(tile, "block/" + CentrifugeFinish.FOLDER + tile, generated);
        }
        switch (part) {
            case "base" -> kit.drive();
            case "head" -> kit.crown();
            case "rotor" -> kit.drum();
            case "inventory" -> {
                // Center the two-block silhouette on the vanilla item pivot.
                kit.offsetY = -8;
                kit.drive();
                kit.drum();
                kit.offsetY = 4;
                kit.drum();
                kit.offsetY = 8;
                kit.crown();
            }
            default -> throw new IllegalArgumentException(part);
        }
        return model;
    }

    private void drive() {
        skid("enamel");
        sockets();
        spindle(4.625F, 15.5F);
        // Wrap the port faces around the drive. Leave a narrow moving reveal above the console.
        for (float x : new float[]{1, 13.625F}) {
            box("hatch", x, 4.625F, 3.5F, x + 1.375F, 14.75F, 15);
        }
        box("hatch", 2.375F, 4.625F, 13.625F, 13.625F, 14.75F, 15);
        for (float x : new float[]{.75F, 12.75F}) {
            box("cheek", x, 4.625F, .75F, x + 2.5F, 14.75F, 3.5F);
        }
        // Hollow rim: the lower rotor still turns inside the upper edge of the base.
        for (float p : new float[]{1, 13.625F}) {
            box("collar", 1, 14.75F, p, 15, 15.5F, p + 1.375F);
            box("collar", p, 14.75F, 2.375F, p + 1.375F, 15.5F, 13.625F);
        }
        driveConsole();
        box("gasket", 1, 15.5F, 1, 15, 16, 15);
    }

    private void driveConsole() {
        // Set the pilot behind the raised surround without changing its shared overlay plane.
        box("plinth", 3.25F, 4.625F, 1.25F, 12.75F, 12.875F, 2.25F);
        box("gasket", 3.25F, 5, .875F, 12.75F, 9.5F, 1.25F);
        for (float y : new float[]{5.625F, 6.875F, 8.125F}) {
            box("louver", 3.5F, y, .375F, 12.5F, y + .75F, .875F);
        }
        box("deck", 3.25F, 9.5F, .375F, 12.75F, 10.25F, 1.25F);
        box("titanium", 3.25F, 12.25F, .25F, 12.75F, 12.875F, 1.25F);
        for (float x : new float[]{3.25F, 11.5F}) {
            box("guide", x, 10.25F, .375F, x + 1.25F, 12.25F, 1.25F);
        }
        panel();
    }

    private void spindle(float y, float top) {
        // The core stays visible at distances beyond the moving trim's render range.
        box("plinth", 4.5F, y, 5.5F, 11.5F, top, 10.5F);
        box("bore", 5.5F, y, 4.5F, 10.5F, top, 5.5F);
        box("bore", 5.5F, y, 10.5F, 10.5F, top, 11.5F);
    }

    private void crown() {
        box("waist", 1, 0, 1, 15, .875F, 15, Direction.UP, "table");
        spindle(.875F, 11.5F);
        // The head has no facing property. Match the silhouette from all four directions.
        for (boolean east : new boolean[]{false, true}) {
            for (boolean south : new boolean[]{false, true}) {
                shoulder("guard", east, south, 1, .875F, 4, 3.125F);
                shoulder("guide", east, south, 1.625F, 3.125F, 3.5F, 10);
                shoulder("guard", east, south, 1, 10, 4, 11.5F);
            }
        }
        box("deck", 1, 11.5F, 1, 15, 12.5F, 15);
        box("enamel", 1.5F, 12.5F, 1.5F, 14.5F, 13.75F, 14.5F);
        box("gasket", 2.75F, 13.75F, 2.75F, 13.25F, 14, 13.25F);
        box("collar", 3, 14, 3, 13, 14.75F, 13);
        box("plinth", 3.625F, 14.75F, 3.625F, 12.375F, 15.5F, 12.375F, Direction.UP, "cap");
        box("titanium", 5.75F, 15.5F, 5.75F, 10.25F, 16, 10.25F, Direction.UP, "hub");
    }

    private void shoulder(String tile, boolean east, boolean south, float outer, float y, float inner, float top) {
        box(tile, east ? 16 - inner : outer, y, south ? 16 - inner : outer,
                east ? 16 - outer : inner, top, south ? 16 - outer : inner);
    }

    private void drum() {
        // Only one rib carries an index mark. The clamps stay neutral.
        for (int i = 0; i < 8; i++) {
            sector(i, i % 2 == 0 ? "ceramic" : "satin", 1.6875F, 4.125F, 5, 5.375F, 14.625F);
            sector(i, "bearing", 1.75F, 4.25F, 5.125F, 5, 5.375F);
            sector(i, "bearing", 1.75F, 4.25F, 5.125F, 14.625F, 15.25F);
            if (i == 0 || i == 3 || i == 6) {
                sector(i, i == 0 ? "index_key" : "clamp", i == 0 ? .625F : .375F, 5, 5.1875F, 6, 14);
            }
        }
    }

    private void sector(int index, String tile, float half, float inner, float outer, float y, float top) {
        float left = 8 - half, right = 8 + half;
        var part = body.element();
        y += offsetY;
        top += offsetY;
        switch (index / 2) {
            case 0 -> part.from(left, y, 8 - outer).to(right, top, 8 - inner);
            case 1 -> part.from(8 - outer, y, left).to(8 - inner, top, right);
            case 2 -> part.from(left, y, 8 + inner).to(right, top, 8 + outer);
            default -> part.from(8 + inner, y, left).to(8 + outer, top, right);
        }
        if ((index & 1) != 0) part.rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(45);
        for (Direction face : Direction.values()) part.face(face).texture("#" + tile).uvs(0, 0, 16, 16);
    }

    private void trough() {
        float bed = PlatingBathGeometry.BED, front = PlatingBathGeometry.FRONT;
        float back = PlatingBathGeometry.BACK;
        box("titanium", 1, bed, 1.25F, 2.5F, 12.25F, 15);
        box("titanium", 13.5F, bed, 1.25F, 15, 12.25F, 15);
        box("plinth", 2.5F, bed, back, 13.5F, 12.25F, 15);
        box("deck", 2.5F, 10.25F, 1.25F, 13.5F, 12.25F, front);
        box("collar", 2.5F, bed, 1.25F, 13.5F, 5, front);
        for (int slot = 0; slot < 3; slot++) {
            float left = PlatingBathGeometry.left(slot);
            float right = left + PlatingBathGeometry.WIDTH;
            if (slot < 2) box("stay", right, bed, 1.25F, PlatingBathGeometry.left(slot + 1), 12, back);
            // Narrow, recessed liquid sight windows below the shared controls.
            box("plinth", left, 5, 1.25F, left + .875F, 10.25F, front);
            box("plinth", right - .875F, 5, 1.25F, right, 10.25F, front);
            // A pair of suspended plates per independent bath.
            for (float z : new float[]{5, 10}) {
                box("pressure_plate", left + .5F, 5.375F, z + .25F, right - .5F, 13.25F, z + .75F);
                box("tie_rod", left + 1, 13.25F, z + .125F, right - 1, 14.5F, z + .875F);
            }
        }
        for (float x : new float[]{.75F, 13.25F}) {
            box("collar", x, 12.25F, .875F, x + 2, 13, 15.125F);
            box("stay", x + .25F, bed, .5F, x + 1.5F, 12.25F, 1.25F);
            for (float z : new float[]{5, 10}) {
                box("gasket", x, 13, z - .5F, x + 2, 14.5F, z + 1.5F);
            }
        }
        box("copper", .875F, 14.5F, 5, 15.125F, 15.5F, 6);
        box("tie_rod", .875F, 14.5F, 10, 15.125F, 15.5F, 11);
    }

    private void skid() {
        skid("titanium");
    }

    private void skid(String cover) {
        box("deck", 0, 0, 0, 16, 1.25F, 16);
        box("collar", 0, 1.25F, 0, 16, 2, 16);
        box(cover, .75F, 2, .75F, 15.25F, 4.25F, 15.25F);
        box("gasket", 1, 4.25F, 1, 15, 4.625F, 15);
    }

    private void press() {
        // Expose the horizontal plate edges between two continuous clamp rails.
        box("titanium", 1, 4.625F, 3, 15, 12.25F, 15);
        box("bore", 3.5F, 4.625F, 2, 12.5F, 12.25F, 3);
        for (int i = 0; i < 5; i++) {
            float y = 4.875F + i;
            box("pressure_plate", 3.5F, y, 1, 12.5F, y + .625F, 2);
        }
        box("plinth", 3.5F, 9.875F, 1.25F, 12.5F, 12.25F, 2);
        for (float x : new float[]{1, 12.5F}) {
            box("stay", x, 4.625F, .75F, x + 2.5F, 12.25F, 3);
            box("feed", x + .75F, 3, .25F, x + 1.75F, 13.5F, .75F);
            for (float y : new float[]{4.625F, 11.5F}) {
                box("collar", x + .375F, y, 0, x + 2.125F, y + .75F, .75F);
            }
        }
        box("deck", .625F, 12.25F, .75F, 15.375F, 13.5F, 15.25F);
        box("gasket", 1.5F, 13.5F, 2, 14.5F, 14, 14);
        box("titanium", 1, 14, 1.25F, 15, 15, 14.75F);
        for (float x : new float[]{1.5F, 12.5F}) {
            box("stay", x, 15, 2, x + 2, 16, 14);
        }
        box("plinth", 5, 15, 5, 11, 15.75F, 11);
        box("collar", 5.25F, 15.75F, 5.25F, 10.75F, 16, 10.75F);
    }

    private void sockets() {
        // Seat the coupling on the block boundary. These are not flow-direction markers.
        box("plinth", 15, 4.5F, 4.5F, 15.875F, 11.5F, 11.5F, Direction.EAST, "socket");
        box("bore", 15.875F, 6, 6, 16, 10, 10);
        box("plinth", .125F, 4.5F, 4.5F, 1, 11.5F, 11.5F, Direction.WEST, "socket");
        box("bore", 0, 6, 6, .125F, 10, 10);
        box("plinth", 4.5F, 4.5F, 15, 11.5F, 11.5F, 15.875F, Direction.SOUTH, "socket");
        box("bore", 6, 6, 15.875F, 10, 10, 16);
    }

    private void panel() {
        var bezel = body.element().from(4.5F, offsetY + 10.25F, .625F).to(11.5F, offsetY + 12.25F, 1.25F);
        bezel.face(Direction.NORTH).texture("#indicator").uvs(0, 0, 7, 2);
        for (Direction side : Direction.values()) {
            if (side != Direction.NORTH && side != Direction.SOUTH) bezel.face(side).texture("#plinth");
        }
    }

    private void box(String tile, float x, float y, float z, float xx, float yy, float zz) {
        box(tile, x, y, z, xx, yy, zz, null, tile);
    }

    private void box(String tile, float x, float y, float z, float xx, float yy, float zz,
                     Direction front, String faceTile) {
        var element = body.element().from(x, y + offsetY, z).to(xx, yy + offsetY, zz);
        for (Direction side : Direction.values()) {
            var face = element.face(side).texture("#" + (side == front ? faceTile : tile));
            if (side == front || offsetY != 0 || CentrifugeFinish.FULL_FACE.contains(tile)) {
                face.uvs(0, 0, 16, 16);
            }
        }
    }
}
