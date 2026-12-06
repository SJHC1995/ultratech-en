package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockPartType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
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

/**
 * Original UltraTech panel artwork for the shared, tiered multiblock hardware.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ModMultiblockTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModMultiblockTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (MultiblockTier tier : MultiblockTier.values()) {
                    for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                        saveBlock(cachedOutput, tier.componentBlockName(componentType),
                                image -> component(image, tier, componentType));
                    }
                    for (MultiblockPortType portType : MultiblockPortType.values()) {
                        saveBlock(cachedOutput, tier.hatchBlockName(portType), image -> hatch(image, tier, portType));
                    }
                    for (MultiblockPartType partType : MultiblockPartType.values()) {
                        saveItem(cachedOutput, tier.partItemName(partType), image -> part(image, tier, partType));
                    }
                }
                saveBlock(cachedOutput, "multiblock_item_input_port", image -> hatch(image, MultiblockTier.REINFORCED, MultiblockPortType.ITEM_INPUT));
                saveBlock(cachedOutput, "multiblock_item_output_port", image -> hatch(image, MultiblockTier.REINFORCED, MultiblockPortType.ITEM_OUTPUT));
                saveBlock(cachedOutput, "multiblock_energy_port", image -> hatch(image, MultiblockTier.REINFORCED, MultiblockPortType.ENERGY_INPUT));
                saveBlock(cachedOutput, "multiblock_fluid_port", image -> hatch(image, MultiblockTier.REINFORCED, MultiblockPortType.FLUID_INPUT));
                saveBlock(cachedOutput, "multiblock_fluid_output_port", image -> hatch(image, MultiblockTier.REINFORCED, MultiblockPortType.FLUID_OUTPUT));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate multiblock textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Tiered Multiblock Textures";
    }

    private void casing(BufferedImage image, MultiblockTier tier) {
        int shell = 0xFF000000 | tier.colorA();
        int accent = 0xFF000000 | tier.colorB();
        int dark = shade(shell, 0.30F);
        int mid = shade(shell, 0.68F);
        int light = shade(shell, 1.34F);
        fill(image, dark);
        rect(image, 3, 3, 60, 60, mid);
        rect(image, 6, 6, 57, 57, shell);
        rect(image, 10, 10, 53, 53, shade(shell, 0.48F));
        line(image, 7, 7, 56, 7, light);
        line(image, 7, 56, 56, 56, shade(shell, 0.22F));
        for (int offset = 0; offset < 5; offset++) {
            line(image, 12 + offset * 9, 12, 12 + offset * 9, 52, shade(shell, 0.54F));
        }
        rect(image, 12, 15, 51, 19, shade(accent, 0.42F));
        line(image, 13, 15, 50, 15, shade(accent, 1.45F));
        rect(image, 15, 42, 48, 48, shade(shell, 0.28F));
        for (int bolt = 0; bolt < 4; bolt++) {
            int x = 17 + bolt * 9;
            oval(image, x, 44, 4, 4, accent);
            point(image, x + 1, 44, 0xFFEAF7FF);
        }
        tierMark(image, tier, accent);
    }

    private void component(BufferedImage image, MultiblockTier tier, MultiblockComponentType componentType) {
        casing(image, tier);
        int accent = 0xFF000000 | tier.colorB();
        int panel = shade(0xFF000000 | tier.colorA(), 0.24F);
        switch (componentType) {
            case MACHINE_CASING -> {
            }
            case REINFORCED_MACHINE_CASING -> {
                rect(image, 8, 22, 55, 27, panel);
                rect(image, 8, 37, 55, 42, panel);
                for (int x = 12; x < 54; x += 10) {
                    line(image, x, 18, x, 47, accent);
                    oval(image, x - 1, 20, 4, 4, 0xFFEAF7FF);
                    oval(image, x - 1, 40, 4, 4, 0xFFEAF7FF);
                }
            }
            case MACHINE_VENT -> {
                rect(image, 13, 20, 50, 44, 0xFF10171C);
                for (int y = 23; y <= 41; y += 4) {
                    rect(image, 16, y, 47, y + 1, shade(accent, 0.82F));
                    line(image, 17, y, 46, y, 0xFFEAF7FF);
                }
            }
            case GEARBOX_CASING -> {
                oval(image, 18, 20, 28, 28, 0xFF0A0F14);
                for (int tooth = 0; tooth < 8; tooth++) {
                    int x = switch (tooth) { case 0, 4 -> 30; case 1, 7 -> 39; case 2, 6 -> 43; default -> 21; };
                    int y = switch (tooth) { case 0 -> 17; case 1, 7 -> 22; case 2, 6 -> 32; case 3 -> 42; case 4 -> 46; default -> 32; };
                    rect(image, x - 2, y - 2, x + 2, y + 2, accent);
                }
                oval(image, 22, 24, 20, 20, accent);
                oval(image, 27, 29, 10, 10, 0xFF151A20);
            }
            case MACHINE_CIRCUITRY -> {
                rect(image, 14, 20, 49, 45, 0xFF0A1116);
                for (int y = 24; y <= 40; y += 5) {
                    line(image, 17, y, 45, y, shade(accent, 0.86F));
                    oval(image, 20, y - 1, 3, 3, 0xFFEAF7FF);
                    oval(image, 38, y - 1, 3, 3, accent);
                }
                rect(image, 29, 25, 35, 39, shade(accent, 0.55F));
            }
            case FIREBOX_CASING -> {
                rect(image, 14, 21, 49, 45, 0xFF17110D);
                rect(image, 18, 25, 45, 42, 0xFF2C1A10);
                for (int x = 21; x <= 42; x += 7) {
                    line(image, x, 27, x, 40, 0xFFD95826);
                }
                polygon(image, new int[]{30, 35, 40, 37, 38, 32, 26, 28}, new int[]{40, 30, 39, 39, 43, 46, 42, 39}, 0xFFFFB23E);
            }
        }
    }

    private void hatch(BufferedImage image, MultiblockTier tier, MultiblockPortType portType) {
        casing(image, tier);
        int shell = 0xFF000000 | tier.colorA();
        int accent = 0xFF000000 | tier.colorB();
        int panel = shade(shell, 0.20F);
        int signal = switch (portType) {
            case ITEM_INPUT -> 0xFF55C978;
            case ITEM_OUTPUT -> 0xFFF0A23A;
            case ENERGY_INPUT, ENERGY_OUTPUT -> 0xFF53B9FF;
            case FLUID_INPUT -> 0xFF4DE0D4;
            case FLUID_OUTPUT -> 0xFFC56CFF;
        };

        rect(image, 14, 22, 50, 42, 0xFF0A0E12);
        rect(image, 16, 24, 48, 40, panel);
        line(image, 16, 24, 48, 24, shade(signal, 1.35F));
        switch (portType) {
            case ITEM_INPUT -> itemArrow(image, 19, 29, true, signal);
            case ITEM_OUTPUT -> itemArrow(image, 45, 29, false, signal);
            case ENERGY_INPUT -> energySymbol(image, true, signal);
            case ENERGY_OUTPUT -> energySymbol(image, false, signal);
            case FLUID_INPUT -> fluidSymbol(image, true, signal);
            case FLUID_OUTPUT -> fluidSymbol(image, false, signal);
        }
        rect(image, 18, 37, 46, 39, shade(signal, 0.44F));
        for (int led = 0; led < 3; led++) {
            oval(image, 37 + led * 3, 27, 2, 2, led == 0 ? signal : accent);
        }
    }

    private void tierMark(BufferedImage image, MultiblockTier tier, int accent) {
        int bars = MultiblockTier.valuesList().indexOf(tier) + 1;
        rect(image, 15, 51, 49, 54, 0xFF11171C);
        for (int bar = 0; bar < bars; bar++) {
            rect(image, 17 + bar * 4, 52, 19 + bar * 4, 53, accent);
        }
    }

    private void itemArrow(BufferedImage image, int x, int y, boolean input, int color) {
        int direction = input ? 1 : -1;
        rect(image, x + (input ? 9 : -13), y, x + (input ? 21 : -1), y + 10, shade(color, 0.36F));
        polygon(image,
                new int[]{x + (input ? 0 : 22), x + (input ? 12 : 10), x + (input ? 12 : 10)},
                new int[]{y + 5, y - 4, y + 14},
                color);
        line(image, x + (input ? 2 : 20), y + 5, x + (input ? 17 : 5), y + 5, shade(color, 1.55F));
        point(image, x + 17 * direction + (input ? 0 : 2), y + 2, 0xFFFFFFFF);
    }

    private void energySymbol(BufferedImage image, boolean input, int color) {
        polygon(image, new int[]{31, 39, 35, 44, 28, 32},
                new int[]{25, 25, 31, 31, 39, 33}, color);
        polygon(image, new int[]{33, 38, 35, 40, 31, 33},
                new int[]{27, 27, 32, 32, 37, 32}, 0xFFFFFFFF);
        int source = input ? 21 : 47;
        int target = input ? 27 : 42;
        line(image, source, 33, target, 33, shade(color, 1.45F));
        polygon(image, input ? new int[]{27, 23, 23} : new int[]{42, 46, 46},
                new int[]{33, 30, 36}, color);
    }

    private void fluidSymbol(BufferedImage image, boolean input, int color) {
        oval(image, 27, 26, 11, 14, shade(color, 0.42F));
        oval(image, 29, 26, 7, 10, color);
        line(image, 32, 28, 32, 35, 0xCCFFFFFF);
        int y = input ? 28 : 36;
        int target = input ? 22 : 42;
        line(image, 32, y, target, y, shade(color, 1.5F));
        polygon(image, input ? new int[]{20, 25, 25} : new int[]{44, 39, 39},
                input ? new int[]{y, y - 4, y + 4} : new int[]{y, y - 4, y + 4}, color);
    }

    private void part(BufferedImage image, MultiblockTier tier, MultiblockPartType partType) {
        int accent = 0xFF000000 | tier.colorB();
        int shell = 0xFF000000 | tier.colorA();
        fill(image, 0x00000000);
        switch (partType) {
            case MECHANICAL_FRAME -> {
                rect(image, 12, 12, 51, 51, shade(shell, 0.64F));
                rect(image, 18, 18, 45, 45, 0x00000000);
                rect(image, 23, 23, 40, 40, 0x00000000);
                rect(image, 15, 15, 48, 18, accent);
                rect(image, 15, 45, 48, 48, accent);
            }
            case MACHINE_CIRCUIT_BOARD -> {
                rect(image, 12, 14, 51, 49, shade(shell, 0.72F));
                for (int y = 20; y <= 43; y += 7) {
                    line(image, 17, y, 46, y, accent);
                    oval(image, 20, y - 1, 3, 3, 0xFFFFFFFF);
                }
                rect(image, 30, 21, 38, 41, shade(accent, 0.65F));
            }
            case MECHANICAL_GEAR -> {
                for (int tooth = 0; tooth < 8; tooth++) {
                    int x = switch (tooth) { case 0, 4 -> 31; case 1, 7 -> 43; case 2, 6 -> 48; default -> 14; };
                    int y = switch (tooth) { case 0 -> 10; case 1, 7 -> 16; case 2, 6 -> 31; case 3 -> 46; case 4 -> 51; default -> 31; };
                    rect(image, x - 4, y - 4, x + 4, y + 4, accent);
                }
                oval(image, 16, 16, 31, 31, shell);
                oval(image, 23, 23, 17, 17, accent);
                oval(image, 28, 28, 7, 7, 0xFF151A20);
            }
            case THERMAL_DISSIPATION_COMPONENT -> {
                for (int x = 13; x <= 49; x += 6) {
                    rect(image, x, 14, x + 3, 50, shell);
                    line(image, x, 15, x, 49, accent);
                }
                rect(image, 10, 47, 53, 52, accent);
            }
            case FIREBOX_COMPONENT -> {
                rect(image, 14, 17, 49, 49, shade(shell, 0.62F));
                rect(image, 18, 22, 45, 46, 0xFF21120E);
                polygon(image, new int[]{31, 37, 42, 39, 40, 33, 26, 24}, new int[]{44, 31, 40, 40, 46, 50, 45, 38}, 0xFFFFA53B);
            }
        }
        tierMark(image, tier, accent);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "assets/ultratech/textures/block/" + name + ".png", painter);
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "assets/ultratech/textures/item/" + name + ".png", painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        painter.paint(image);
        Path path = output.getOutputFolder().resolve(relativePath);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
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

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int width, int height, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }

    private static void polygon(BufferedImage image, int[] xs, int[] ys, int color) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(color, true));
        graphics.fillPolygon(xs, ys, xs.length);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int color) {
        image.setRGB(x, y, color);
    }

    private static int shade(int color, float factor) {
        int alpha = color >>> 24 & 255;
        int red = Math.min(255, Math.max(0, Math.round((color >>> 16 & 255) * factor)));
        int green = Math.min(255, Math.max(0, Math.round((color >>> 8 & 255) * factor)));
        int blue = Math.min(255, Math.max(0, Math.round((color & 255) * factor)));
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
