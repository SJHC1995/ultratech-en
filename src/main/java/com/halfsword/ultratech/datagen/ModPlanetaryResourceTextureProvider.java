package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.content.PlanetaryResource;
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

public class ModPlanetaryResourceTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModPlanetaryResourceTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
                    saveBlock32(cachedOutput, planet.surfaceBlockName(), image -> surfaceRock(image, planet.baseColor(), planet.oreColor()));
                    saveBlock32(cachedOutput, planet.oreBlockName(), image -> resourceOre(image, planet.baseColor(), planet.oreColor()));
                    saveItem32(cachedOutput, planet.sampleItemName(), image -> mineralSample(image, planet.baseColor(), planet.oreColor()));
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate planetary resource textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Planetary Resource Textures";
    }

    private void surfaceRock(BufferedImage image, int baseColor, int accentColor) {
        fill(image, darken(baseColor, 0.42F));
        rect(image, 1, 1, 30, 30, darken(baseColor, 0.72F));
        rect(image, 3, 3, 28, 28, baseColor);
        for (int i = 0; i < 46; i++) {
            int x = 2 + (i * 11) % 28;
            int y = 2 + (i * 17) % 28;
            int color = i % 5 == 0 ? accentColor : i % 2 == 0 ? lighten(baseColor, 1.18F) : darken(baseColor, 0.62F);
            rect(image, x, y, Math.min(30, x + 1 + i % 3), y, color);
        }
        line(image, 4, 23, 21, 6, darken(baseColor, 0.48F));
        line(image, 10, 29, 29, 13, darken(baseColor, 0.56F));
        line(image, 3, 5, 26, 2, lighten(baseColor, 1.24F));
    }

    private void resourceOre(BufferedImage image, int baseColor, int oreColor) {
        surfaceRock(image, baseColor, oreColor);
        int darkOre = darken(oreColor, 0.58F);
        int brightOre = lighten(oreColor, 1.26F);
        oreVein(image, 5, 7, 23, 11, darkOre, brightOre);
        oreVein(image, 8, 20, 27, 24, darkOre, brightOre);
        oreVein(image, 2, 16, 14, 27, darkOre, brightOre);
        for (int i = 0; i < 8; i++) {
            int x = 5 + (i * 7) % 22;
            int y = 5 + (i * 13) % 22;
            rect(image, x, y, x + 1, y + 1, brightOre);
        }
    }

    private void mineralSample(BufferedImage image, int baseColor, int oreColor) {
        fill(image, 0x00000000);
        rect(image, 8, 17, 23, 25, darken(baseColor, 0.48F));
        rect(image, 10, 13, 25, 21, baseColor);
        rect(image, 7, 20, 19, 28, darken(baseColor, 0.68F));
        rect(image, 12, 8, 20, 17, oreColor);
        rect(image, 15, 5, 23, 14, lighten(oreColor, 1.18F));
        rect(image, 18, 11, 27, 19, darken(oreColor, 0.68F));
        line(image, 14, 7, 22, 15, 0xAAFFFFFF);
        line(image, 8, 20, 22, 13, 0x66000000);
        point(image, 19, 7, 0xFFFFFFFF);
        point(image, 22, 12, 0xDDFFFFFF);
    }

    private void oreVein(BufferedImage image, int x1, int y1, int x2, int y2, int darkOre, int brightOre) {
        line(image, x1, y1, x2, y2, darkOre);
        line(image, x1, y1 + 1, x2, y2 + 1, brightOre);
        point(image, x1, y1, brightOre);
        point(image, x2, y2, brightOre);
    }

    private void saveBlock32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/block/" + name + ".png", painter);
    }

    private void saveItem32(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        save(cachedOutput, "textures/item/" + name + ".png", painter);
    }

    private void save(CachedOutput cachedOutput, String relativePath, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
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
        return new Color(
                Math.max(0, Math.min(255, (int) (color.getRed() * factor))),
                Math.max(0, Math.min(255, (int) (color.getGreen() * factor))),
                Math.max(0, Math.min(255, (int) (color.getBlue() * factor))),
                color.getAlpha()).getRGB();
    }

    private static int lighten(int argb, float factor) {
        Color color = new Color(argb, true);
        return new Color(
                Math.max(0, Math.min(255, (int) (color.getRed() * factor))),
                Math.max(0, Math.min(255, (int) (color.getGreen() * factor))),
                Math.max(0, Math.min(255, (int) (color.getBlue() * factor))),
                color.getAlpha()).getRGB();
    }

    private static void fill(BufferedImage image, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(0, 0, image.getWidth(), image.getHeight());
        graphics.dispose();
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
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
