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

public class ModStageOneTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModStageOneTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Texture: wooden frame, main #8B6914, border #5C4033, crossed wood grain.
                saveItem(cachedOutput, "wooden_frame", image -> {
                    fill(image, 0x00000000);
                    rect(image, 2, 2, 13, 13, 0xFF5C4033);
                    rect(image, 4, 4, 11, 11, 0x00000000);
                    line(image, 2, 2, 13, 13, 0xFF8B6914);
                    line(image, 13, 2, 2, 13, 0xFF8B6914);
                });
                // Texture: stone millstone, main #808080, center #404040, highlight #C0C0C0.
                saveItem(cachedOutput, "stone_millstone", image -> {
                    fill(image, 0x00000000);
                    oval(image, 2, 2, 12, 12, 0xFF808080);
                    oval(image, 6, 6, 4, 4, 0xFF404040);
                    line(image, 4, 4, 11, 4, 0xFFC0C0C0);
                });
                // Texture: belt drive wheel, main #D2B48C, belt #8B4513, center #000000.
                saveItem(cachedOutput, "belt_drive_wheel", image -> {
                    fill(image, 0x00000000);
                    oval(image, 2, 2, 12, 12, 0xFF8B4513);
                    oval(image, 5, 5, 6, 6, 0xFFD2B48C);
                    oval(image, 7, 7, 2, 2, 0xFF000000);
                });
                // Texture: wooden gear, main #DAA520, teeth #8B6914, center #000000.
                saveItem(cachedOutput, "wooden_gear", image -> {
                    fill(image, 0x00000000);
                    rect(image, 7, 1, 2, 14, 0xFF8B6914);
                    rect(image, 1, 7, 14, 2, 0xFF8B6914);
                    oval(image, 3, 3, 10, 10, 0xFFDAA520);
                    oval(image, 7, 7, 2, 2, 0xFF000000);
                });
                // Texture: iron_bolt is supplied by the shared fastener system; do not generate a duplicate resource.
                // Texture: hay feed, main #FFD700, grain #DAA520, highlight #FFF8DC.
                saveItem(cachedOutput, "hay_feed", image -> {
                    fill(image, 0x00000000);
                    rect(image, 3, 4, 10, 8, 0xFFFFD700);
                    for (int i = 3; i < 13; i += 3) line(image, i, 4, i + 2, 12, 0xFFDAA520);
                    line(image, 4, 5, 12, 5, 0xFFFFF8DC);
                });
                // Texture: wrench, iron head #C0C0C0, wooden grip #8B6914, dark outline #404040.
                saveItem(cachedOutput, "wrench", image -> {
                    fill(image, 0x00000000);
                    line(image, 3, 13, 12, 4, 0xFF404040);
                    line(image, 4, 13, 13, 4, 0xFF8B6914);
                    rect(image, 10, 2, 4, 2, 0xFFC0C0C0);
                    rect(image, 12, 4, 2, 4, 0xFFC0C0C0);
                    point(image, 11, 3, 0xFFFFFFFF);
                });
                // Blast furnace construction manual: steel-bound field book with a simple 3x3 furnace plan.
                saveItem(cachedOutput, "blast_furnace_construction_manual", image -> {
                    fill(image, 0x00000000);
                    rect(image, 3, 1, 12, 14, 0xFF252B31);
                    rect(image, 4, 2, 12, 13, 0xFF9B673B);
                    rect(image, 5, 3, 11, 12, 0xFFE5D6A8);
                    line(image, 5, 3, 11, 3, 0xFFFFF4CB);
                    rect(image, 6, 5, 7, 6, 0xFF68727C);
                    rect(image, 8, 5, 9, 6, 0xFFB84B36);
                    rect(image, 10, 5, 11, 6, 0xFF68727C);
                    rect(image, 6, 8, 7, 9, 0xFF68727C);
                    rect(image, 8, 8, 9, 9, 0xFF3B444D);
                    rect(image, 10, 8, 11, 9, 0xFF68727C);
                    rect(image, 6, 11, 7, 12, 0xFF68727C);
                    rect(image, 8, 11, 9, 12, 0xFF4D9EC5);
                    rect(image, 10, 11, 11, 12, 0xFF68727C);
                    line(image, 3, 2, 3, 13, 0xFFC5D1D8);
                });
                // Texture: flour, main #FFFFF0, grain #F5F5DC, shadow #E8E0D0.
                saveItem(cachedOutput, "flour", image -> {
                    fill(image, 0x00000000);
                    oval(image, 3, 5, 10, 8, 0xFFFFFFF0);
                    rect(image, 4, 10, 9, 3, 0xFFE8E0D0);
                    point(image, 6, 7, 0xFFF5F5DC);
                    point(image, 9, 8, 0xFFF5F5DC);
                });
                // Texture: animal mill active, front #8B7355, top #808080, base #5C4033.
                saveBlock(cachedOutput, "animal_power_millstone_active", image -> {
                    fill(image, 0xFF8B7355);
                    rect(image, 0, 12, 15, 3, 0xFF5C4033);
                    oval(image, 3, 2, 10, 10, 0xFF808080);
                    oval(image, 7, 6, 2, 2, 0xFF404040);
                    line(image, 2, 2, 13, 13, 0xFFDAA520);
                });
                // Texture: wooden item pipe, side #8B6914, end #5C4033.
                saveBlock(cachedOutput, "wooden_item_pipe_side", image -> {
                    fill(image, 0xFF8B6914);
                    for (int y = 2; y < 16; y += 4) line(image, 0, y, 15, y + 1, 0xFF5C4033);
                });
                saveBlock(cachedOutput, "wooden_item_pipe_end", image -> {
                    fill(image, 0xFF5C4033);
                    rect(image, 3, 3, 12, 12, 0xFF8B6914);
                    rect(image, 6, 6, 9, 9, 0xFF2A1B12);
                });
                // Texture: hand crank, body #8B6914, handle #D2B48C, axle #C0C0C0.
                saveBlock(cachedOutput, "hand_crank", image -> {
                    fill(image, 0xFF8B6914);
                    oval(image, 5, 5, 6, 6, 0xFFC0C0C0);
                    rect(image, 8, 2, 3, 12, 0xFFD2B48C);
                });
                saveBlock(cachedOutput, "hand_crank_active", image -> {
                    fill(image, 0xFF8B6914);
                    oval(image, 5, 5, 6, 6, 0xFFC0C0C0);
                    rect(image, 2, 8, 12, 3, 0xFFD2B48C);
                    line(image, 1, 1, 14, 14, 0xFFFFD700);
                });
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage one textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage One Textures";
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
