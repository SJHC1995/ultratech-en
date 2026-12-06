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

public class ModVestaTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModVestaTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveBlock(cachedOutput, "vesta_regolith", image -> regolith(image));
                saveBlock(cachedOutput, "vesta_breccia", image -> rock(image, 0xFF7C746B, 0xFF3E3A36, 0xFFC9BCA9));
                saveBlock(cachedOutput, "vesta_basalt", image -> rock(image, 0xFF3B3D42, 0xFF17191D, 0xFF747A82));
                saveBlock(cachedOutput, "vesta_pyroxenite", image -> rock(image, 0xFF4B4642, 0xFF23211F, 0xFF8B8072));
                saveBlock(cachedOutput, "vesta_peridotite", image -> rock(image, 0xFF536044, 0xFF242B1F, 0xFF9BAA72));
                saveBlock(cachedOutput, "vesta_dense_rock", image -> rock(image, 0xFF3D4146, 0xFF191C20, 0xFF7F8790));
                saveBlock(cachedOutput, "vesta_iron_nickel_alloy_ore", image -> ore(image, 0xFF4A4640, 0xFFC8C0AC, 0xFFFFE2A0));
                saveBlock(cachedOutput, "vesta_chromium_cobalt_ore", image -> ore(image, 0xFF394449, 0xFF4BC0D8, 0xFFB8F7FF));
                saveBlock(cachedOutput, "vesta_tungsten_rhenium_ore", image -> ore(image, 0xFF292D33, 0xFF9EA8B8, 0xFFEAF2FF));
                saveBlock(cachedOutput, "vesta_iron_nickel_core_ore", image -> ore(image, 0xFF303034, 0xFFE0B86B, 0xFFFFD36A));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate Vesta textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Vesta Textures";
    }

    private void regolith(BufferedImage image) {
        fill(image, 0xFF7E766E);
        for (int i = 0; i < 48; i++) {
            int x = (i * 5 + 1) & 15;
            int y = (i * 9 + 3) & 15;
            int c = i % 4 == 0 ? 0xFFC9BCA9 : i % 3 == 0 ? 0xFF4A4641 : 0xFF92877C;
            point(image, x, y, c);
        }
        line(image, 1, 13, 14, 9, 0xFF5D5650);
        line(image, 2, 3, 13, 1, 0xFFB6AA9C);
    }

    private void rock(BufferedImage image, int base, int dark, int highlight) {
        fill(image, dark);
        rect(image, 1, 1, 14, 14, base);
        for (int i = 0; i < 30; i++) {
            int x = (i * 7 + 2) & 15;
            int y = (i * 11 + 5) & 15;
            point(image, x, y, i % 5 == 0 ? highlight : i % 2 == 0 ? dark : darken(base, 0.82F));
        }
        line(image, 2, 12, 13, 5, dark);
        line(image, 1, 3, 12, 1, highlight);
    }

    private void ore(BufferedImage image, int base, int vein, int bright) {
        rock(image, base, darken(base, 0.58F), lighten(base, 1.22F));
        line(image, 2, 5, 13, 8, darken(vein, 0.65F));
        line(image, 3, 5, 13, 9, vein);
        line(image, 2, 12, 10, 6, darken(vein, 0.62F));
        line(image, 3, 13, 11, 7, bright);
        point(image, 5, 5, bright);
        point(image, 12, 8, bright);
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
