package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.StageMachine;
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
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Supplies purpose-built service faces for the first twenty powered stage machines.
 * Front, top, and underside art remains authored per machine; these files replace the
 * former repeated generic side panel with left, right, and rear engineering surfaces.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ModStageMachineFaceTextureProvider implements DataProvider {
    private static final Set<String> TARGETS = Set.of(
            "low_pressure_boiler", "high_pressure_boiler", "steam_turbine", "stirling_engine",
            "piston_combustion_engine", "turbo_combustion_engine", "gas_turbine",
            "thermoelectric_generator", "dc_converter_station", "ac_substation_tower",
            "photovoltaic_matrix", "solar_thermal_collector", "fission_reactor",
            "breeder_reactor", "molten_salt_reactor", "deuterium_fusion_reactor",
            "helium_fusion_reactor", "proton_accelerator", "tokamak_ring", "laser_fusion_chamber"
    );

    private final PackOutput output;

    public ModStageMachineFaceTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (StageMachine machine : StageMachine.MACHINES) {
                    if (!TARGETS.contains(machine.id())) {
                        continue;
                    }
                    saveBlock64(cachedOutput, machine.id() + "_left",
                            image -> leftServiceFace(image, machine));
                    saveBlock64(cachedOutput, machine.id() + "_right",
                            image -> rightServiceFace(image, machine));
                    saveBlock64(cachedOutput, machine.id() + "_back",
                            image -> rearServiceFace(image, machine));
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage machine service faces", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage Machine Service Faces";
    }

    private void leftServiceFace(BufferedImage image, StageMachine machine) {
        int shell = opaque(machine.colorA());
        int accent = opaque(machine.colorB());
        machineShell(image, shell, accent);

        // Left side: recessed service hatch with a vertical coolant or hydraulic manifold.
        rect(image, 10, 10, 35, 54, darken(shell, 42));
        rect(image, 13, 13, 32, 51, darken(shell, 72));
        rect(image, 16, 17, 29, 47, darken(shell, 94));
        for (int y = 20; y <= 42; y += 7) {
            rect(image, 18, y, 27, y + 2, lighten(shell, 20));
            line(image, 18, y + 3, 27, y + 3, 0xFF0B0E12);
        }
        rect(image, 39, 11, 51, 53, darken(accent, 55));
        rect(image, 42, 14, 48, 50, accent);
        rect(image, 44, 16, 46, 48, lighten(accent, 54));
        for (int y = 18; y <= 45; y += 9) {
            oval(image, 40, y, 10, 10, 0xFF10151B);
            oval(image, 42, y + 2, 6, 6, accent);
        }
        labelBars(image, 15, 13, accent, machine.stage());
        bolts(image);
    }

    private void rightServiceFace(BufferedImage image, StageMachine machine) {
        int shell = opaque(machine.colorA());
        int accent = opaque(machine.colorB());
        machineShell(image, shell, accent);

        // Right side: removable power bus cover, terminal sockets, and a safety stripe.
        rect(image, 9, 11, 54, 24, darken(shell, 82));
        rect(image, 12, 14, 51, 21, 0xFF10151B);
        for (int x = 15; x <= 45; x += 10) {
            oval(image, x, 15, 6, 6, accent);
            point(image, x + 2, 16, 0xFFFFFFFF);
        }
        rect(image, 11, 30, 53, 53, darken(shell, 52));
        rect(image, 14, 33, 50, 50, darken(shell, 86));
        rect(image, 17, 36, 47, 47, 0xFF0D1117);
        for (int x = 18; x < 47; x += 7) {
            line(image, x, 46, x + 8, 37, accent);
            line(image, x, 47, x + 8, 38, darken(accent, 48));
        }
        rect(image, 6, 27, 11, 55, lighten(shell, 12));
        rect(image, 8, 29, 9, 53, accent);
        labelBars(image, 15, 33, accent, machine.stage() + 3);
        bolts(image);
    }

    private void rearServiceFace(BufferedImage image, StageMachine machine) {
        int shell = opaque(machine.colorA());
        int accent = opaque(machine.colorB());
        machineShell(image, shell, accent);

        // Rear: hot-air grille / field coil exchanger, plus two distinct I/O couplings.
        rect(image, 9, 10, 54, 39, darken(shell, 72));
        rect(image, 12, 13, 51, 36, 0xFF0A0E13);
        for (int y = 15; y <= 33; y += 4) {
            rect(image, 15, y, 48, y + 1, lighten(shell, 16));
            line(image, 15, y + 2, 48, y + 2, 0xFF030507);
        }
        for (int x = 16; x <= 46; x += 10) {
            line(image, x, 13, x, 36, darken(shell, 26));
        }
        coupling(image, 16, 44, shell, accent, true);
        coupling(image, 37, 44, shell, accent, false);
        rect(image, 9, 55, 54, 58, darken(shell, 100));
        rect(image, 12, 55, 33, 55, accent);
        bolts(image);
    }

    private void machineShell(BufferedImage image, int shell, int accent) {
        fill(image, 0xFF080B10);
        rect(image, 2, 2, 61, 61, darken(shell, 96));
        rect(image, 4, 4, 59, 59, darken(shell, 42));
        rect(image, 7, 7, 56, 56, shell);
        line(image, 7, 7, 56, 7, lighten(shell, 42));
        line(image, 7, 56, 56, 56, darken(shell, 72));
        rect(image, 6, 28, 8, 35, darken(accent, 22));
        rect(image, 55, 28, 57, 35, accent);
    }

    private void coupling(BufferedImage image, int x, int y, int shell, int accent, boolean input) {
        rect(image, x, y, x + 11, y + 11, darken(shell, 80));
        rect(image, x + 2, y + 2, x + 9, y + 9, lighten(shell, 18));
        oval(image, x + 3, y + 3, 6, 6, 0xFF090D12);
        oval(image, x + 5, y + 5, 2, 2, input ? accent : lighten(accent, 55));
        point(image, x + 3, y + 3, 0xFFFFFFFF);
    }

    private void labelBars(BufferedImage image, int x, int y, int accent, int seed) {
        int width = 5 + seed % 8;
        rect(image, x, y, x + width, y + 1, accent);
        rect(image, x, y + 4, x + width + 6, y + 5, darken(accent, 30));
        rect(image, x, y + 8, x + width - 2, y + 9, 0xFFB8C4D0);
    }

    private void bolts(BufferedImage image) {
        for (int x : new int[]{8, 55}) {
            for (int y : new int[]{8, 55}) {
                oval(image, x - 2, y - 2, 5, 5, 0xFF11161C);
                oval(image, x - 1, y - 1, 3, 3, 0xFFC8D0D8);
                point(image, x - 1, y - 1, 0xFFFFFFFF);
            }
        }
    }

    private void saveBlock64(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        painter.paint(image);

        Path path = output.getOutputFolder().resolve("assets/ultratech/textures/block/" + name + ".png");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static int opaque(int color) {
        return 0xFF000000 | (color & 0x00FFFFFF);
    }

    private static int lighten(int color, int amount) {
        return 0xFF000000
                | (Math.min(255, ((color >> 16) & 0xFF) + amount) << 16)
                | (Math.min(255, ((color >> 8) & 0xFF) + amount) << 8)
                | Math.min(255, (color & 0xFF) + amount);
    }

    private static int darken(int color, int amount) {
        return 0xFF000000
                | (Math.max(0, ((color >> 16) & 0xFF) - amount) << 16)
                | (Math.max(0, ((color >> 8) & 0xFF) - amount) << 8)
                | Math.max(0, (color & 0xFF) - amount);
    }

    private static void fill(BufferedImage image, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int width, int height, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int color) {
        image.setRGB(x, y, color);
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
