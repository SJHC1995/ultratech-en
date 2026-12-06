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

public class ModVenusTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModVenusTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveBlock(cachedOutput, "venusian_weathered_crust", image -> rock(image, 0xFFC98B3A, 0xFF8A4F22, 0xFFE2B15B));
                saveBlock(cachedOutput, "venusian_sedimentary_rock", image -> layered(image, 0xFF9D6330, 0xFF5E351C, 0xFFE0B264));
                saveBlock(cachedOutput, "venusian_volcanic_rock", image -> rock(image, 0xFF74402A, 0xFF2B1D18, 0xFFFF8A3D));
                saveBlock(cachedOutput, "venusian_basalt", image -> rock(image, 0xFF28231F, 0xFF0E0D0B, 0xFF7A4932));
                saveBlock(cachedOutput, "venusian_solidified_lava", image -> lavaStone(image));
                saveBlock(cachedOutput, "venusian_sulfur_deposit", image -> ore(image, 0xFFC98B3A, 0xFFFFE84A, 0xFFFFF4A0));
                saveBlock(cachedOutput, "venusian_iron_oxide_ore", image -> ore(image, 0xFF9D6330, 0xFFD64A23, 0xFFFF7A42));
                saveBlock(cachedOutput, "venusian_heat_resistant_alloy_ore", image -> ore(image, 0xFF74402A, 0xFFB7BCC0, 0xFFFFD36A));
                saveBlock(cachedOutput, "venusian_sulfide_ore", image -> ore(image, 0xFF5E351C, 0xFFD9C14A, 0xFFFFF0A0));
                saveBlock(cachedOutput, "venusian_copper_tin_ore", image -> ore(image, 0xFF7B4A2A, 0xFFCD7F32, 0xFFE6D8AA));
                saveBlock(cachedOutput, "venusian_nickel_ore", image -> ore(image, 0xFF5D6042, 0xFF9FB582, 0xFFD6E2B8));
                saveBlock(cachedOutput, "venusian_platinum_group_ore", image -> ore(image, 0xFF3C3934, 0xFFCFC8B8, 0xFFFFFFFF));
                saveBlock(cachedOutput, "venusian_iron_nickel_core_ore", image -> ore(image, 0xFF393331, 0xFFB0A078, 0xFFFFD36A));
                saveBlock(cachedOutput, "atmospheric_extractor", image -> extractorSide(image));
                saveBlock(cachedOutput, "atmospheric_extractor_top", image -> extractorTop(image));
                saveBlock(cachedOutput, "atmospheric_extractor_bottom", image -> metalPanel(image, 0xFF3B3328, 0xFF17120C));
                saveItem(cachedOutput, "tier5_insulated_space_helmet", image -> suitIcon(image, 0));
                saveItem(cachedOutput, "tier5_insulated_space_chestplate", image -> suitIcon(image, 1));
                saveItem(cachedOutput, "tier5_insulated_space_leggings", image -> suitIcon(image, 2));
                saveItem(cachedOutput, "tier5_insulated_space_boots", image -> suitIcon(image, 3));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate Venus textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Venus Textures";
    }

    private void rock(BufferedImage image, int base, int dark, int highlight) {
        fill(image, base);
        rect(image, 0, 0, 15, 15, darken(base, 0.78F));
        rect(image, 1, 1, 14, 14, base);
        for (int i = 0; i < 32; i++) {
            int x = (i * 5 + 3) & 15;
            int y = (i * 11 + 1) & 15;
            int c = i % 5 == 0 ? highlight : i % 2 == 0 ? dark : darken(base, 0.65F);
            point(image, x, y, c);
            if ((i & 3) == 0 && x < 15) {
                point(image, x + 1, y, c);
            }
        }
        line(image, 2, 12, 11, 4, dark);
        line(image, 5, 15, 15, 8, darken(base, 0.58F));
        line(image, 1, 2, 12, 0, highlight);
    }

    private void layered(BufferedImage image, int base, int dark, int highlight) {
        fill(image, base);
        for (int y = 1; y < 16; y += 3) {
            line(image, 0, y, 15, y + (y % 2), dark);
            line(image, 0, y + 1, 15, y + 1, highlight);
        }
        rect(image, 3, 4, 5, 5, darken(base, 0.55F));
        rect(image, 10, 9, 12, 10, darken(base, 0.55F));
        point(image, 6, 12, 0x99FFFFFF);
    }

    private void lavaStone(BufferedImage image) {
        rock(image, 0xFF231812, 0xFF090604, 0xFFB85A22);
        line(image, 1, 11, 14, 7, 0xFFFF6A22);
        line(image, 2, 12, 15, 8, 0xFFFFB347);
        point(image, 7, 9, 0xFFFFFFFF);
    }

    private void ore(BufferedImage image, int base, int ore, int bright) {
        rock(image, base, darken(base, 0.48F), lighten(base, 1.15F));
        line(image, 3, 4, 13, 7, darken(ore, 0.62F));
        line(image, 3, 5, 13, 8, bright);
        line(image, 2, 12, 9, 6, darken(ore, 0.62F));
        line(image, 3, 13, 10, 7, ore);
        point(image, 5, 4, bright);
        point(image, 12, 8, bright);
    }

    private void metalPanel(BufferedImage image, int base, int dark) {
        fill(image, dark);
        rect(image, 1, 1, 14, 14, base);
        line(image, 1, 4, 14, 4, dark);
        line(image, 1, 11, 14, 11, dark);
        line(image, 4, 1, 4, 14, dark);
        line(image, 11, 1, 11, 14, dark);
        point(image, 3, 3, 0xFFFFD36A);
        point(image, 12, 12, 0xFFFFD36A);
    }

    private void extractorSide(BufferedImage image) {
        metalPanel(image, 0xFF5A4730, 0xFF18110A);
        rect(image, 3, 3, 12, 9, 0xFF2B2117);
        rect(image, 5, 5, 10, 7, 0xFFD7E68A);
        line(image, 2, 12, 13, 12, 0xFFFFD36A);
        point(image, 13, 3, 0xFF66FF99);
    }

    private void extractorTop(BufferedImage image) {
        metalPanel(image, 0xFF6B5635, 0xFF18110A);
        oval(image, 4, 4, 8, 8, 0xFF262015);
        oval(image, 6, 6, 4, 4, 0xFFD7E68A);
        line(image, 0, 8, 15, 8, 0xFFFFD36A);
        line(image, 8, 0, 8, 15, 0xFFFFD36A);
    }

    private void suitIcon(BufferedImage image, int part) {
        fill(image, 0x00000000);
        int shell = 0xFFE7D2A2;
        int visor = 0xFF78D7FF;
        int seal = 0xFFFF8A3D;
        if (part == 0) {
            rect(image, 4, 3, 11, 12, shell);
            rect(image, 5, 5, 10, 8, visor);
            rect(image, 3, 9, 12, 13, seal);
        } else if (part == 1) {
            rect(image, 4, 2, 11, 14, shell);
            rect(image, 3, 5, 12, 10, seal);
            rect(image, 6, 4, 9, 8, visor);
        } else if (part == 2) {
            rect(image, 4, 2, 11, 8, shell);
            rect(image, 4, 8, 7, 14, shell);
            rect(image, 8, 8, 11, 14, shell);
            rect(image, 5, 8, 10, 9, seal);
        } else {
            rect(image, 4, 8, 7, 13, shell);
            rect(image, 9, 8, 12, 13, shell);
            rect(image, 3, 13, 8, 14, seal);
            rect(image, 8, 13, 13, 14, seal);
        }
        line(image, 4, 3, 11, 3, 0xFFFFFFFF);
        point(image, 12, 5, 0xFFFFF0A0);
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
