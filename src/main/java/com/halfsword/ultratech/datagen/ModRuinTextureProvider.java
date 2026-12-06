package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import com.halfsword.ultratech.superconducting.SuperconductingLinkKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"deprecation", "removal"})

public final class ModRuinTextureProvider implements DataProvider {
    private static final String[] ARTIFACT_ITEMS = {
            "ruins_key", "lunar_tech_fragment", "titanium_alloy_scrap", "research_data_fragment",
            "martian_tech_core", "rare_alloy_scrap", "geology_sample_container",
            "heat_resistant_alloy_component", "solar_array_fragment", "radiation_shielding_plate",
            "ice_drilling_core", "water_ice_sample_canister", "carbonaceous_chondrite_fragment",
            "corrosion_resistant_alloy", "sulfur_crystal_sample", "volcanic_activity_recorder",
            "deep_space_array_part", "cryogenic_sample_canister", "plutonian_crystal",
            "unanalysed_artifact", "refined_artifact_material", "ruins_excavator"
    };
    private final PackOutput output;

    public ModRuinTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveBlock(cachedOutput, "weathered_metal_block", this::weatheredMetal);
                saveBlock(cachedOutput, "weathered_glass", this::weatheredGlass);
                saveBlock(cachedOutput, "ancient_steel", this::ancientSteel);
                saveBlock(cachedOutput, "ancient_circuitry", this::ancientCircuitry);
                saveBlock(cachedOutput, "ancient_core", this::ancientCore);
                saveBlock(cachedOutput, "ancient_locked_door", this::lockedDoor);
                machineFaces(cachedOutput, "artifact_analysis_terminal", 0xFF43D6E6);
                machineFaces(cachedOutput, "ruins_detector", 0xFFFFC24C);
                for (SuperconductingFactoryKind kind : SuperconductingFactoryKind.values()) {
                    machineFaces(cachedOutput, kind.id(), factoryAccent(kind));
                }
                for (SuperconductingLinkKind kind : SuperconductingLinkKind.values()) {
                    saveBlock(cachedOutput, kind.id(), image -> factoryLink(image, kind));
                }
                for (int index = 0; index < ARTIFACT_ITEMS.length; index++) {
                    final int itemIndex = index;
                    saveItem(cachedOutput, ARTIFACT_ITEMS[index], image -> artifactItem(image, itemIndex));
                }
                for (int tier = 1; tier <= 5; tier++) {
                    final int scannerTier = tier;
                    saveItem(cachedOutput, "archaeological_scanner_tier_" + tier,
                            image -> scannerItem(image, scannerTier));
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate ruins textures", exception);
            }
        });
    }

    private void machineFaces(CachedOutput output, String id, int accent) throws IOException {
        saveBlock(output, id, image -> terminalFront(image, accent));
        saveBlock(output, id + "_left", image -> terminalSide(image, accent, 0));
        saveBlock(output, id + "_right", image -> terminalSide(image, accent, 1));
        saveBlock(output, id + "_back", image -> terminalSide(image, accent, 2));
        saveBlock(output, id + "_top", image -> terminalTop(image, accent));
        saveBlock(output, id + "_bottom", this::terminalBottom);
    }

    private void weatheredMetal(BufferedImage image) {
        fill(image, 0xFF283139);
        for (int x = 0; x < 64; x += 16) {
            line(image, x, 0, x, 63, 0xFF151B20);
            line(image, x + 2, 0, x + 2, 63, 0xFF3E4B55);
        }
        for (int y = 0; y < 64; y += 16) {
            line(image, 0, y, 63, y, 0xFF151B20);
            line(image, 0, y + 2, 63, y + 2, 0xFF42515A);
        }
        for (int rust = 0; rust < 14; rust++) {
            int x = Math.floorMod(rust * 19 + 7, 58);
            int y = Math.floorMod(rust * 31 + 11, 58);
            rect(image, x, y, x + 5, y + 3, rust % 2 == 0 ? 0xFF9B5631 : 0xFF6E3927);
            point(image, x + 1, y, 0xFFD98645);
        }
    }

    private void weatheredGlass(BufferedImage image) {
        fill(image, 0x553D8B99);
        rect(image, 0, 0, 63, 63, 0x88558193);
        for (int crack = 0; crack < 7; crack++) {
            int x = 4 + crack * 9;
            line(image, x, 0, x - 4, 19, 0xD6C7EAF2);
            line(image, x - 4, 19, x + 2, 34, 0xD6C7EAF2);
            line(image, x + 2, 34, x - 5, 51, 0xD6C7EAF2);
        }
        rect(image, 0, 0, 63, 2, 0xFF2E535E);
        rect(image, 0, 61, 63, 63, 0xFF2E535E);
    }

    private void ancientSteel(BufferedImage image) {
        fill(image, 0xFF121820);
        rect(image, 3, 3, 60, 60, 0xFF26323D);
        rect(image, 6, 6, 57, 57, 0xFF1B2630);
        for (int y = 10; y < 58; y += 12) {
            line(image, 8, y, 55, y, 0xFF334550);
            point(image, 11, y, 0xFF7DA3A9);
            point(image, 53, y, 0xFF7DA3A9);
        }
        polygon(image, new int[]{31, 39, 46, 39, 31, 23, 16, 23}, new int[]{13, 20, 32, 44, 51, 44, 32, 20}, 0xFF49616C);
        polygon(image, new int[]{31, 36, 41, 36, 31, 26, 21, 26}, new int[]{18, 23, 32, 41, 46, 41, 32, 23}, 0xFF10262E);
        line(image, 31, 21, 31, 43, 0xFF91D8DF);
    }

    private void ancientCircuitry(BufferedImage image) {
        fill(image, 0xFF0E1718);
        rect(image, 3, 3, 60, 60, 0xFF173128);
        for (int lineIndex = 0; lineIndex < 8; lineIndex++) {
            int y = 8 + lineIndex * 7;
            int targetX = lineIndex % 2 == 0 ? 51 : 12;
            line(image, 7, y, targetX, y, 0xFF5B9C6C);
            line(image, targetX, y, targetX, y + 4, 0xFF5B9C6C);
            oval(image, targetX - 2, y + 2, 5, 5, lineIndex % 3 == 0 ? 0xFFFFC953 : 0xFF4DE6A2);
        }
        rect(image, 24, 22, 40, 42, 0xFF1B282C);
        rect(image, 27, 25, 37, 39, 0xFF27464B);
        for (int pin = 0; pin < 5; pin++) {
            rect(image, 21, 26 + pin * 3, 24, 27 + pin * 3, 0xFFD8B44E);
            rect(image, 40, 26 + pin * 3, 43, 27 + pin * 3, 0xFFD8B44E);
        }
    }

    private void ancientCore(BufferedImage image) {
        fill(image, 0xFF0C101A);
        for (int ring = 0; ring < 4; ring++) {
            oval(image, 8 + ring * 6, 8 + ring * 6, 48 - ring * 12, 48 - ring * 12,
                    ring % 2 == 0 ? 0xFF4A2C75 : 0xFF271643);
        }
        oval(image, 25, 25, 15, 15, 0xFFB66DFF);
        oval(image, 28, 28, 9, 9, 0xFFEEC9FF);
        point(image, 31, 29, 0xFFFFFFFF);
        for (int ray = 0; ray < 8; ray++) {
            int x = 8 + Math.floorMod(ray * 13, 47);
            int y = 8 + Math.floorMod(ray * 17, 47);
            line(image, 32, 32, x, y, 0xFF7547AF);
        }
    }

    private void lockedDoor(BufferedImage image) {
        fill(image, 0xFF1A222B);
        rect(image, 6, 3, 57, 60, 0xFF2B3A44);
        rect(image, 9, 6, 54, 57, 0xFF172029);
        for (int y = 8; y < 56; y += 10) {
            line(image, 10, y, 53, y, 0xFF3C515D);
        }
        rect(image, 25, 22, 39, 40, 0xFF927543);
        oval(image, 27, 18, 10, 13, 0xFFD8B55E);
        rect(image, 29, 28, 35, 36, 0xFF19191A);
        point(image, 32, 31, 0xFFFFE7A1);
    }

    private void terminalFront(BufferedImage image, int accent) {
        fill(image, 0xFF131A20);
        rect(image, 3, 3, 60, 60, 0xFF27323A);
        rect(image, 8, 8, 55, 43, 0xFF071014);
        rect(image, 11, 11, 52, 40, 0xFF10242A);
        rect(image, 14, 14, 49, 28, accent);
        rect(image, 16, 16, 47, 26, 0xFF071419);
        for (int scan = 0; scan < 4; scan++) {
            line(image, 18, 18 + scan * 2, 45, 18 + scan * 2, scan % 2 == 0 ? 0xFFEAFBFF : 0xFF5EA5B0);
        }
        rect(image, 10, 47, 53, 55, 0xFF1B232A);
        for (int light = 0; light < 4; light++) {
            oval(image, 15 + light * 10, 49, 5, 5, light == 1 ? accent : 0xFF55717A);
        }
    }

    private void terminalSide(BufferedImage image, int accent, int variant) {
        fill(image, 0xFF182128);
        rect(image, 3, 3, 60, 60, 0xFF26363E);
        for (int y = 8; y < 58; y += 9) {
            line(image, 7, y, 56, y, 0xFF10161B);
            line(image, 9, y + 1, 54, y + 1, 0xFF3D5059);
        }
        for (int vent = 0; vent < 5; vent++) {
            rect(image, 10 + variant * 8, 14 + vent * 7, 34 + variant * 8, 16 + vent * 7, 0xFF090D10);
            line(image, 11 + variant * 8, 14 + vent * 7, 33 + variant * 8, 14 + vent * 7, accent);
        }
    }

    private void terminalTop(BufferedImage image, int accent) {
        fill(image, 0xFF1A252D);
        rect(image, 4, 4, 59, 59, 0xFF263B45);
        for (int ring = 0; ring < 4; ring++) {
            rect(image, 9 + ring * 6, 9 + ring * 6, 54 - ring * 6, 54 - ring * 6,
                    ring % 2 == 0 ? accent : 0xFF1A2930);
        }
        oval(image, 25, 25, 15, 15, 0xFF0A1015);
        oval(image, 29, 29, 7, 7, accent);
    }

    private void terminalBottom(BufferedImage image) {
        fill(image, 0xFF11171C);
        for (int x = 4; x < 64; x += 12) {
            for (int y = 4; y < 64; y += 12) {
                rect(image, x, y, x + 7, y + 7, 0xFF2A353C);
                point(image, x + 1, y + 1, 0xFF46555D);
            }
        }
    }

    private static int factoryAccent(SuperconductingFactoryKind kind) {
        return switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> 0xFF48CBE5;
            case PRECISION_SOLAR_ARRAY -> 0xFFFFD56B;
            case SOLAR_THERMAL_POWER_FIELD -> 0xFFFF8B4A;
            case NUCLEAR_SALT_POWER_COMPLEX -> 0xFF92E45A;
            case CRYOGENIC_CORE -> 0xFF76E7FF;
            case SUPERCONDUCTOR_FABRICATION -> 0xFF6DA7FF;
            case MAGNETIC_FIELD_RING -> 0xFFB27BFF;
            case MAGNETIC_CONFINEMENT -> 0xFFFF6DE0;
            case MHD_GENERATOR -> 0xFFFFC45B;
        };
    }

    private void factoryLink(BufferedImage image, SuperconductingLinkKind kind) {
        int accent = switch (kind) {
            case CRYOGENIC_PIPE -> 0xFF7AE8FF;
            case MAGNETIC_FIELD_CONDUCTOR -> 0xFFB573FF;
            case SUPERCONDUCTING_BUSBAR -> 0xFFFFCE63;
        };
        fill(image, 0xFF121A23);
        rect(image, 2, 2, 61, 61, 0xFF263949);
        rect(image, 7, 7, 56, 56, 0xFF0B131B);
        for (int stripe = 0; stripe < 5; stripe++) {
            rect(image, 10, 11 + stripe * 10, 53, 14 + stripe * 10, 0xFF1A2A35);
            line(image, 12, 12 + stripe * 10, 51, 12 + stripe * 10, accent);
        }
        if (kind == SuperconductingLinkKind.MAGNETIC_FIELD_CONDUCTOR) {
            oval(image, 20, 20, 24, 24, 0xFF301A55);
            oval(image, 25, 25, 14, 14, accent);
            oval(image, 29, 29, 6, 6, 0xFFFFFFFF);
        } else if (kind == SuperconductingLinkKind.CRYOGENIC_PIPE) {
            rect(image, 25, 4, 38, 59, 0xFF1C425B);
            rect(image, 28, 6, 35, 57, accent);
        } else {
            rect(image, 8, 25, 55, 39, 0xFF493617);
            rect(image, 10, 29, 53, 35, accent);
        }
    }

    private void artifactItem(BufferedImage image, int index) {
        fill(image, 0x00000000);
        int[] palette = {0xFF90B3C7, 0xFFB86F4A, 0xFFE5BE56, 0xFFBA4B45, 0xFF6DA4B3, 0xFFDF764A, 0xFF7EA2B5,
                0xFFE07B34, 0xFFF1CB4F, 0xFF89A6B6, 0xFF80BED4, 0xFFE2F3FF, 0xFF6A5843, 0xFF689A78,
                0xFFE6D34D, 0xFFBD6F5C, 0xFF73B8D9, 0xFFA9E6EF, 0xFF8B64DF, 0xFFB49564, 0xFFB2D2D6, 0xFF8FA9BD};
        int base = palette[index % palette.length];
        int dark = shade(base, 0.42F);
        int light = shade(base, 1.48F);
        if (index == 0) {
            oval(image, 16, 19, 32, 28, dark);
            oval(image, 20, 22, 24, 21, base);
            rect(image, 28, 13, 36, 33, dark);
            rect(image, 30, 15, 34, 32, light);
        } else if (index == ARTIFACT_ITEMS.length - 1) {
            rect(image, 29, 7, 36, 47, dark);
            rect(image, 31, 8, 35, 46, 0xFF7B4D2A);
            polygon(image, new int[]{29, 19, 24, 33}, new int[]{11, 5, 23, 21}, dark);
            polygon(image, new int[]{36, 48, 42, 33}, new int[]{11, 5, 23, 21}, light);
            rect(image, 25, 44, 40, 55, 0xFF4A2E1C);
        } else {
            polygon(image, new int[]{14, 27, 46, 53, 39, 18}, new int[]{39, 17, 22, 39, 51, 48}, dark);
            polygon(image, new int[]{18, 28, 43, 49, 37, 21}, new int[]{37, 21, 25, 38, 47, 44}, base);
            polygon(image, new int[]{28, 42, 48, 37, 24}, new int[]{21, 25, 38, 44, 37}, light);
            line(image, 22, 42, 45, 32, dark);
            point(image, 34, 27, 0xFFFFFFFF);
        }
    }

    private void scannerItem(BufferedImage image, int tier) {
        fill(image, 0x00000000);
        int accent = switch (tier) {
            case 1 -> 0xFF52C6DE;
            case 2 -> 0xFF73D57B;
            case 3 -> 0xFFE7C552;
            case 4 -> 0xFFC47BF2;
            default -> 0xFFFF795E;
        };
        rect(image, 15, 16, 48, 49, 0xFF1A252B);
        rect(image, 18, 19, 45, 46, 0xFF31454E);
        rect(image, 21, 22, 42, 37, 0xFF071116);
        oval(image, 25, 24, 13, 10, accent);
        point(image, 30, 26, 0xFFFFFFFF);
        rect(image, 20, 41, 43, 44, 0xFF11181D);
        for (int bar = 0; bar < tier; bar++) {
            rect(image, 22 + bar * 4, 42, 24 + bar * 4, 43, accent);
        }
        line(image, 31, 16, 31, 7, accent);
        line(image, 31, 7, 43, 3, accent);
    }

    private void saveItem(CachedOutput cachedOutput, String id, Painter painter) throws IOException {
        save(cachedOutput, "textures/item/" + id + ".png", painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String id, Painter painter) throws IOException {
        save(cachedOutput, "textures/block/" + id + ".png", painter);
    }

    private void save(CachedOutput cachedOutput, String path, Painter painter) throws IOException {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        painter.paint(image);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        Path target = output.getOutputFolder().resolve("assets/" + UltraTech.MODID + "/" + path);
        cachedOutput.writeIfNeeded(target, bytes.toByteArray(), Hashing.sha1().hashBytes(bytes.toByteArray()));
    }

    private static void fill(BufferedImage image, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.setColor(new Color(color, true));
        graphics.fillRect(0, 0, 64, 64);
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int w, int h, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillOval(x, y, w, h);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void polygon(BufferedImage image, int[] xs, int[] ys, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillPolygon(xs, ys, Math.min(xs.length, ys.length));
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < 64 && y < 64) {
            image.setRGB(x, y, color);
        }
    }

    private static int shade(int color, float factor) {
        int alpha = color & 0xFF000000;
        int red = Math.min(255, Math.round(((color >> 16) & 0xFF) * factor));
        int green = Math.min(255, Math.round(((color >> 8) & 0xFF) * factor));
        int blue = Math.min(255, Math.round((color & 0xFF) * factor));
        return alpha | red << 16 | green << 8 | blue;
    }

    @Override
    public String getName() {
        return "UltraTech Planetary Ruin Textures";
    }

    @FunctionalInterface
    private interface Painter {
        void paint(BufferedImage image);
    }
}
