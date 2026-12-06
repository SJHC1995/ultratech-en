package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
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

public class ModStageSixTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModStageSixTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Texture: steel pressure vessel, welded silver cylinder #C0C0C0 with dark reinforced seams.
                saveItem(cachedOutput, "steel_pressure_vessel", image -> {
                    fill(image, 0x00000000);
                    rect(image, 4, 2, 11, 13, 0xFF737B84);
                    rect(image, 5, 1, 10, 14, 0xFFC0C0C0);
                    rect(image, 6, 1, 8, 14, 0xFFE5E5E5);
                    line(image, 10, 2, 10, 13, 0xFF4B535A);
                    line(image, 5, 4, 10, 4, 0xFF4B535A);
                    line(image, 5, 11, 10, 11, 0xFF4B535A);
                    point(image, 10, 4, 0xFFFFFFFF);
                    point(image, 10, 8, 0xFFFFFFFF);
                    point(image, 10, 12, 0xFFFFFFFF);
                });
                // Texture: high pressure pipe, thick dark steel tube #808080 with bolted rings.
                saveItem(cachedOutput, "high_pressure_pipe", image -> {
                    fill(image, 0x00000000);
                    rect(image, 2, 5, 13, 10, 0xFF4B535A);
                    rect(image, 3, 6, 12, 8, 0xFF808080);
                    rect(image, 2, 4, 4, 11, 0xFFC0C0C0);
                    rect(image, 11, 4, 13, 11, 0xFFC0C0C0);
                    rect(image, 5, 7, 10, 8, 0xFF1A1D20);
                    point(image, 3, 5, 0xFFFFFFFF);
                    point(image, 12, 5, 0xFFFFFFFF);
                });
                // Texture: pressure gauge, white dial and red needle.
                saveItem(cachedOutput, "pressure_gauge", image -> {
                    fill(image, 0x00000000);
                    oval(image, 2, 2, 12, 12, 0xFF3B3F46);
                    oval(image, 3, 3, 10, 10, 0xFFFFFFFF);
                    line(image, 8, 8, 12, 5, 0xFFFF0000);
                    point(image, 8, 8, 0xFF1A1A1A);
                    line(image, 4, 8, 5, 8, 0xFF1A1A1A);
                    line(image, 11, 8, 12, 8, 0xFF1A1A1A);
                    line(image, 8, 4, 8, 5, 0xFF1A1A1A);
                });
                // Texture: reinforced piston, bulky metal piston #A9A9A9 with titanium-blue bands.
                saveItem(cachedOutput, "reinforced_piston", image -> {
                    fill(image, 0x00000000);
                    rect(image, 3, 4, 12, 11, 0xFF4B535A);
                    rect(image, 4, 3, 11, 10, 0xFFA9A9A9);
                    rect(image, 5, 4, 10, 9, 0xFFD3D3D3);
                    rect(image, 1, 7, 4, 8, 0xFF2B2B2B);
                    rect(image, 11, 7, 15, 8, 0xFF2B2B2B);
                    rect(image, 4, 3, 11, 4, 0xFF58A8D8);
                    rect(image, 4, 9, 11, 10, 0xFF58A8D8);
                    point(image, 5, 4, 0xFFFFFFFF);
                });
                // Texture: high pressure boiler idle is supplied by existing stage machine assets; generate only state variants.
                saveBlock(cachedOutput, "high_pressure_boiler_active", image -> boiler(image, 1));
                saveBlock(cachedOutput, "high_pressure_boiler_preheating", image -> boiler(image, 2));
                saveBlock(cachedOutput, "high_pressure_boiler_overpressure", image -> boiler(image, 3));
                steamTurbine(cachedOutput, "high_pressure_steam_turbine", 0xFF49515B, 0xFFFFB15C);
                saveBlock(cachedOutput, "advanced_kinetic_buffer", image -> buffer(image, false));
                saveBlock(cachedOutput, "advanced_kinetic_buffer_active", image -> buffer(image, true));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage six textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage Six Textures";
    }

    private void boiler(BufferedImage image, int state) {
        fill(image, 0xFF12161A);
        rect(image, 1, 2, 14, 14, 0xFF2A2F35);
        rect(image, 3, 2, 12, 12, 0xFF5A626B);
        rect(image, 4, 1, 11, 13, 0xFFA9B1BA);
        rect(image, 5, 2, 8, 12, 0xFFD8DDE2);
        rect(image, 2, 10, 13, 14, 0xFF3B3F46);
        rect(image, 5, 11, 10, 14, state == 1 ? 0xFFFF5A20 : state == 2 ? 0xFFFFB347 : 0xFF302621);
        rect(image, 12, 0, 14, 4, 0xFF4B535A);
        oval(image, 2, 3, 5, 5, 0xFF242A30);
        oval(image, 3, 4, 3, 3, state == 3 ? 0xFFFF3535 : state == 1 ? 0xFF42E878 : state == 2 ? 0xFFFFD34A : 0xFF6A7480);
        line(image, 9, 2, 9, 13, 0xFF4B535A);
        line(image, 4, 4, 11, 4, 0xFF4B535A);
        line(image, 4, 9, 11, 9, 0xFF4B535A);
        if (state == 3) {
            point(image, 13, 0, 0xFFFFFFFF);
            point(image, 12, 1, 0xFFFFFFFF);
            point(image, 14, 1, 0xFFFFFFFF);
        }
    }

    private void buffer(BufferedImage image, boolean active) {
        fill(image, 0xFF15191D);
        rect(image, 1, 1, 14, 14, 0xFF4C5661);
        rect(image, 3, 3, 12, 12, 0xFF20262C);
        oval(image, 3, 3, 10, 10, active ? 0xFFFFA500 : 0xFFD3D3D3);
        oval(image, 5, 5, 6, 6, 0xFF2B2B2B);
        rect(image, 7, 2, 8, 14, active ? 0xFFFFFFAA : 0xFFA9A9A9);
        rect(image, 2, 7, 14, 8, active ? 0xFFFFFFAA : 0xFFA9A9A9);
        point(image, 13, 3, active ? 0xFFFFF0A0 : 0xFF6A7480);
    }

    private void steamTurbine(CachedOutput cachedOutput, String id, int casing, int accent) throws IOException {
        saveBlock(cachedOutput, id, image -> turbineSide(image, casing, accent));
        saveBlock(cachedOutput, id + "_active", image -> turbineSide(image, casing, accent));
        saveBlock(cachedOutput, id + "_top", image -> {
            fill(image, darken(casing, 72));
            rect(image, 1, 1, 14, 14, darken(casing, 28));
            rect(image, 3, 3, 12, 12, casing);
            oval(image, 2, 2, 12, 12, 0xFF101418);
            oval(image, 5, 5, 6, 6, accent);
            rect(image, 7, 1, 8, 14, darken(accent, 42));
            rect(image, 1, 7, 14, 8, darken(accent, 42));
            line(image, 3, 4, 12, 11, 0xCCFFFFFF);
            line(image, 12, 4, 3, 11, 0xAA050607);
            point(image, 2, 2, 0xFFFFFFFF);
            point(image, 13, 13, 0xFF050607);
        });
        saveBlock(cachedOutput, id + "_bottom", image -> {
            fill(image, darken(casing, 96));
            rect(image, 0, 0, 15, 15, darken(casing, 64));
            rect(image, 2, 2, 13, 13, darken(casing, 28));
            rect(image, 4, 4, 11, 11, 0xFF0D1116);
            rect(image, 6, 6, 9, 9, darken(accent, 72));
            line(image, 2, 2, 13, 2, lighten(casing, 40));
            line(image, 2, 13, 13, 13, 0xFF050607);
        });
    }

    private void turbineSide(BufferedImage image, int casing, int accent) {
        fill(image, 0xFF0E1217);
        rect(image, 1, 1, 14, 14, darken(casing, 50));
        rect(image, 2, 2, 13, 13, casing);
        rect(image, 3, 3, 12, 12, darken(casing, 24));
        rect(image, 4, 4, 11, 11, 0xFF111820);
        oval(image, 3, 3, 10, 10, darken(accent, 80));
        oval(image, 5, 5, 6, 6, 0xFF0E1217);
        rect(image, 0, 4, 3, 11, 0xFFA9B1BA);
        rect(image, 12, 5, 15, 10, 0xFF303844);
        rect(image, 1, 12, 14, 14, 0xFF20252C);
        line(image, 2, 2, 13, 2, lighten(casing, 60));
        line(image, 2, 14, 13, 14, 0xFF050607);
        for (int y = 4; y <= 10; y += 3) {
            line(image, 4, y, 11, y, 0x665E6872);
        }
        point(image, 2, 2, 0xFFFFFFFF);
        point(image, 13, 13, 0xFF050607);
    }

    private static int lighten(int argb, int amount) {
        int a = argb & 0xFF000000;
        int r = Math.min(255, ((argb >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((argb >> 8) & 0xFF) + amount);
        int b = Math.min(255, (argb & 0xFF) + amount);
        return a | (r << 16) | (g << 8) | b;
    }

    private static int darken(int argb, int amount) {
        int a = argb & 0xFF000000;
        int r = Math.max(0, ((argb >> 16) & 0xFF) - amount);
        int g = Math.max(0, ((argb >> 8) & 0xFF) - amount);
        int b = Math.max(0, (argb & 0xFF) - amount);
        return a | (r << 16) | (g << 8) | b;
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        painter.paint(image);
        Path path = output.getOutputFolder().resolve("assets/ultratech/" + relativePath);
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static void fill(BufferedImage image, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(0, 0, 16, 16);
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int w, int h, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, w, h);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int argb) {
        image.setRGB(x, y, argb);
    }

    @FunctionalInterface
    private interface TexturePainter {
        void paint(BufferedImage image);
    }
}
