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

public class ModOuterPlanetTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModOuterPlanetTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveBlock(cachedOutput, "saturnian_ice_crust", image -> ice(image, 0xFFE7F4F1, 0xFF9DAFB5, 0xFFFFFFFF));
                saveBlock(cachedOutput, "saturnian_ammonia_ice", image -> ice(image, 0xFFDFF8F4, 0xFF7BA9A5, 0xFFF9FFF0));
                saveBlock(cachedOutput, "saturnian_ammonia_ice_ore", image -> ore(image, 0xFFDFF8F4, 0xFFC6FF9A, 0xFFFFFFD0));
                saveBlock(cachedOutput, "saturnian_methane_ice_ore", image -> ore(image, 0xFFC7E9FF, 0xFF7BB6FF, 0xFFE8FBFF));
                saveBlock(cachedOutput, "saturnian_ilmenite_ore", image -> ore(image, 0xFF4E4E52, 0xFF242428, 0xFFB8B2A4));
                saveBlock(cachedOutput, "saturnian_nickel_cobalt_ore", image -> ore(image, 0xFF3B4C4C, 0xFF5AD0A8, 0xFFA8F0FF));
                saveBlock(cachedOutput, "uranian_water_ice_crust", image -> ice(image, 0xFFDAF7FF, 0xFF78BBD0, 0xFFFFFFFF));
                saveBlock(cachedOutput, "uranian_methane_ice", image -> ice(image, 0xFF94E8EE, 0xFF3A9BA8, 0xFFD7FFFF));
                saveBlock(cachedOutput, "uranian_methane_ice_ore", image -> ore(image, 0xFF74CBD2, 0xFFB8FFFF, 0xFFFFFFFF));
                saveBlock(cachedOutput, "uranian_helium3_ore", image -> ore(image, 0xFF95DBF0, 0xFFE8FFFF, 0xFFFFFFFF));
                saveBlock(cachedOutput, "uranian_rare_earth_ore", image -> ore(image, 0xFF4D777E, 0xFFFFD36A, 0xFFFFF1A8));
                saveBlock(cachedOutput, "uranian_iron_nickel_core_ore", image -> ore(image, 0xFF333A3E, 0xFFD7C08A, 0xFFFFE2A8));
                saveBlock(cachedOutput, "neptunian_nitrogen_ice", image -> ice(image, 0xFFDCEBFF, 0xFF5D7FD0, 0xFFFFFFFF));
                saveBlock(cachedOutput, "neptunian_methane_ice", image -> ice(image, 0xFF4F7CE8, 0xFF1C347A, 0xFFAEC8FF));
                saveBlock(cachedOutput, "neptunian_nitrogen_ice_ore", image -> ore(image, 0xFF98B4F4, 0xFFE8F4FF, 0xFFFFFFFF));
                saveBlock(cachedOutput, "neptunian_methane_ice_ore", image -> ore(image, 0xFF315EBF, 0xFF9BC5FF, 0xFFE4F0FF));
                saveBlock(cachedOutput, "neptunian_platinum_group_ore", image -> ore(image, 0xFF26314A, 0xFFD8D8E8, 0xFFFFFFFF));
                saveBlock(cachedOutput, "neptunian_iridium_ore", image -> ore(image, 0xFF22263C, 0xFFB7B8FF, 0xFFEAEAFF));
                saveBlock(cachedOutput, "plutonian_nitrogen_ice", image -> ice(image, 0xFFE9E4D8, 0xFF9E9388, 0xFFFFFFFF));
                saveBlock(cachedOutput, "plutonian_methane_ice", image -> ice(image, 0xFFD7DAF8, 0xFF847DAE, 0xFFFFFFFF));
                saveBlock(cachedOutput, "plutonian_water_ice_rock", image -> rock(image, 0xFFB8B7AE, 0xFF5E5B57, 0xFFE8E3D5));
                saveBlock(cachedOutput, "plutonian_carbonaceous_chondrite", image -> rock(image, 0xFF2A2928, 0xFF111111, 0xFF7A6F62));
                saveBlock(cachedOutput, "plutonian_pluto_stone_ore", image -> ore(image, 0xFF3D333F, 0xFFC7A8FF, 0xFFFFE8FF));
                saveBlock(cachedOutput, "plutonian_iron_nickel_sulfide_ore", image -> ore(image, 0xFF33312F, 0xFFD8B262, 0xFFFFE09A));
                saveBlock(cachedOutput, "ionian_sulfur_block", image -> sulfur(image));
                saveBlock(cachedOutput, "ionian_volcanic_rock", image -> rock(image, 0xFF17130F, 0xFF070604, 0xFF4B3A2A));
                saveBlock(cachedOutput, "ionian_sulfide_ore", image -> ore(image, 0xFF2B2117, 0xFFFFB42C, 0xFFFFFF82));
                saveBlock(cachedOutput, "ionian_volcanic_glass", image -> volcanicGlass(image));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate outer planet textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Outer Planet Textures";
    }

    private void rock(BufferedImage image, int base, int dark, int highlight) {
        fill(image, dark);
        rect(image, 1, 1, 14, 14, base);
        for (int i = 0; i < 32; i++) {
            int x = (i * 7 + 3) & 15;
            int y = (i * 11 + 4) & 15;
            point(image, x, y, i % 5 == 0 ? highlight : i % 2 == 0 ? dark : darken(base, 0.82F));
        }
        line(image, 2, 13, 13, 4, dark);
        line(image, 1, 4, 12, 1, highlight);
    }

    private void ice(BufferedImage image, int base, int shadow, int highlight) {
        fill(image, shadow);
        rect(image, 1, 1, 14, 14, base);
        line(image, 1, 5, 14, 2, highlight);
        line(image, 0, 12, 12, 4, shadow);
        line(image, 6, 15, 15, 8, darken(shadow, 0.82F));
        for (int i = 0; i < 20; i++) {
            point(image, (i * 5 + 2) & 15, (i * 9 + 1) & 15, i % 3 == 0 ? highlight : 0x88FFFFFF);
        }
    }

    private void ore(BufferedImage image, int base, int vein, int bright) {
        rock(image, base, darken(base, 0.58F), lighten(base, 1.20F));
        line(image, 2, 5, 13, 8, darken(vein, 0.60F));
        line(image, 3, 5, 13, 9, vein);
        line(image, 2, 12, 10, 6, darken(vein, 0.62F));
        line(image, 3, 13, 11, 7, bright);
        point(image, 5, 5, bright);
        point(image, 12, 8, bright);
    }

    private void sulfur(BufferedImage image) {
        rock(image, 0xFFE4B32E, 0xFF8A5C16, 0xFFFFF08A);
        line(image, 1, 3, 14, 1, 0xFFFFD85F);
        line(image, 0, 11, 13, 15, 0xFF9A6715);
        point(image, 5, 8, 0xFFFFFFB2);
        point(image, 10, 4, 0xFFFFFFB2);
    }

    private void volcanicGlass(BufferedImage image) {
        fill(image, 0xFF07070A);
        rect(image, 1, 1, 14, 14, 0xFF111116);
        line(image, 2, 12, 12, 2, 0xFF453E5A);
        line(image, 4, 14, 14, 6, 0xFF1F1B2D);
        line(image, 1, 4, 9, 1, 0xFF86784A);
        point(image, 6, 5, 0xFFFFD15A);
        point(image, 11, 10, 0xFFFF8A24);
    }

    private void saveBlock(CachedOutput cachedOutput, String name, TexturePainter painter) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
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
