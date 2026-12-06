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

public class ModCeresTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModCeresTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveBlock(cachedOutput, "ceres_surface_ice", image -> ice(image, 0xFFE8F7FF, 0xFF9EC8E5, 0xFFFFFFFF));
                saveBlock(cachedOutput, "ceres_ice_rock_mix", image -> mixedIceRock(image));
                saveBlock(cachedOutput, "ceres_hydrated_silicate", image -> rock(image, 0xFF6F8F91, 0xFF314F52, 0xFFB7E1DF));
                saveBlock(cachedOutput, "ceres_carbonate_rock", image -> layered(image, 0xFFC8C9B8, 0xFF7A7D72, 0xFFFFFFFF));
                saveBlock(cachedOutput, "ceres_silicate_rock", image -> rock(image, 0xFF777B80, 0xFF34383C, 0xFFC7CDD2));
                saveBlock(cachedOutput, "ceres_dense_silicate", image -> rock(image, 0xFF4D535C, 0xFF1F242A, 0xFF8D98A4));
                saveBlock(cachedOutput, "ceres_iron_nickel_sulfide_ore", image -> ore(image, 0xFF3A3935, 0xFFC7B56A, 0xFFFFD36A));
                saveBlock(cachedOutput, "ceres_carbonaceous_chondrite_ore", image -> ore(image, 0xFF242424, 0xFFBFA074, 0xFFE8D2A8));
                saveBlock(cachedOutput, "ceres_ammonia_ice", image -> ice(image, 0xFFDFFBFF, 0xFF7FB6D0, 0xFFB8FFF2));
                saveBlock(cachedOutput, "ceres_carbonate_mineral", image -> ore(image, 0xFFDBDCCB, 0xFFFFFFFF, 0xFFA9D8FF));
                saveBlock(cachedOutput, "ceres_organic_deposit", image -> ore(image, 0xFF6C4B3A, 0xFF2E2018, 0xFFC48B5F));
                saveBlock(cachedOutput, "ceres_bright_salt_deposit", image -> brightSalt(image));
                saveBlock(cachedOutput, "ceres_mining_outpost", image -> machine(image, 0xFFFFD36A));
                saveBlock(cachedOutput, "ceres_ice_drill", image -> machine(image, 0xFF68D8FF));
                saveItem(cachedOutput, "ceres_ice_drill_bit", image -> drillBit(image));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate Ceres textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Ceres Textures";
    }

    private void rock(BufferedImage image, int base, int dark, int highlight) {
        fill(image, darken(base, 0.72F));
        rect(image, 1, 1, 14, 14, base);
        for (int i = 0; i < 34; i++) {
            int x = (i * 7 + 2) & 15;
            int y = (i * 11 + 5) & 15;
            int c = i % 5 == 0 ? highlight : i % 2 == 0 ? dark : darken(base, 0.82F);
            point(image, x, y, c);
            if ((i & 3) == 0 && x < 15) {
                point(image, x + 1, y, c);
            }
        }
        line(image, 1, 12, 12, 3, dark);
        line(image, 4, 15, 15, 8, darken(base, 0.58F));
        line(image, 1, 2, 12, 0, highlight);
    }

    private void layered(BufferedImage image, int base, int dark, int highlight) {
        fill(image, base);
        for (int y = 2; y < 16; y += 4) {
            line(image, 0, y, 15, y + (y % 2), dark);
            line(image, 0, y + 1, 15, y + 1, highlight);
        }
        rect(image, 3, 5, 6, 6, darken(base, 0.7F));
        rect(image, 10, 11, 13, 12, darken(base, 0.72F));
    }

    private void ice(BufferedImage image, int base, int shadow, int highlight) {
        fill(image, shadow);
        rect(image, 1, 1, 14, 14, base);
        line(image, 1, 5, 14, 2, highlight);
        line(image, 0, 12, 11, 4, shadow);
        line(image, 6, 15, 15, 8, shadow);
        for (int i = 0; i < 18; i++) {
            point(image, (i * 5 + 3) & 15, (i * 9 + 1) & 15, i % 3 == 0 ? highlight : 0x88FFFFFF);
        }
    }

    private void mixedIceRock(BufferedImage image) {
        rock(image, 0xFFA9B6C0, 0xFF4F5862, 0xFFEAF8FF);
        rect(image, 2, 2, 5, 4, 0xFFE8F7FF);
        rect(image, 9, 8, 13, 10, 0xFFD4EEF8);
        line(image, 3, 13, 12, 5, 0xFF7DAED0);
    }

    private void ore(BufferedImage image, int base, int ore, int bright) {
        rock(image, base, darken(base, 0.55F), lighten(base, 1.18F));
        line(image, 3, 4, 13, 7, darken(ore, 0.62F));
        line(image, 3, 5, 13, 8, bright);
        line(image, 2, 12, 9, 6, darken(ore, 0.62F));
        line(image, 3, 13, 10, 7, ore);
        point(image, 5, 4, bright);
        point(image, 12, 8, bright);
    }

    private void brightSalt(BufferedImage image) {
        ice(image, 0xFFF7F7EA, 0xFFB7C2C6, 0xFFFFFFFF);
        oval(image, 4, 4, 8, 7, 0xDDFFFFFF);
        line(image, 2, 11, 13, 6, 0xFFCFEFFF);
    }

    private void machine(BufferedImage image, int accent) {
        fill(image, 0xFF121820);
        rect(image, 1, 1, 14, 14, 0xFF4E5964);
        rect(image, 3, 3, 12, 12, 0xFF202A34);
        rect(image, 4, 4, 11, 7, 0xFF07111B);
        line(image, 5, 6, 10, 6, accent);
        rect(image, 4, 10, 11, 12, 0xFF8FA0AE);
        rect(image, 5, 11, 6, 12, accent);
        rect(image, 9, 11, 10, 12, accent);
        point(image, 12, 3, 0xFFFFFFFF);
        point(image, 3, 13, 0xFF0A0D10);
    }

    private void drillBit(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 6, 1, 9, 2, 0xFFBFD7E8);
        rect(image, 5, 3, 10, 4, 0xFF7C8792);
        rect(image, 6, 5, 9, 11, 0xFF343C44);
        line(image, 5, 5, 5, 10, 0xFF8EA2B2);
        line(image, 10, 5, 10, 10, 0xFF1A2028);
        rect(image, 4, 11, 11, 12, 0xFF68D8FF);
        point(image, 6, 6, 0xFFEAF8FF);
        point(image, 8, 8, 0xFF9CEBFF);
        line(image, 7, 12, 7, 15, 0xFFE6F8FF);
        line(image, 8, 12, 8, 15, 0xFF7DAED0);
        point(image, 6, 14, 0xFF4E5964);
        point(image, 9, 14, 0xFF4E5964);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void saveItem(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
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

    private static int darken(int argb, float factor) {
        Color color = new Color(argb, true);
        return new Color(Math.max(0, Math.min(255, (int) (color.getRed() * factor))),
                Math.max(0, Math.min(255, (int) (color.getGreen() * factor))),
                Math.max(0, Math.min(255, (int) (color.getBlue() * factor))),
                color.getAlpha()).getRGB();
    }

    private static int lighten(int argb, float factor) {
        Color color = new Color(argb, true);
        return new Color(Math.max(0, Math.min(255, (int) (color.getRed() * factor))),
                Math.max(0, Math.min(255, (int) (color.getGreen() * factor))),
                Math.max(0, Math.min(255, (int) (color.getBlue() * factor))),
                color.getAlpha()).getRGB();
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
