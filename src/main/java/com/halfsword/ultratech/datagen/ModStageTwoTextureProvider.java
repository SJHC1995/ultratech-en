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

public class ModStageTwoTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModStageTwoTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Texture: wooden water wheel blade, curved wood grain, main #8B6914, edge #5C4033, highlight #D2B48C.
                saveItem(cachedOutput, "wooden_water_wheel_blade", image -> {
                    fill(image, 0x00000000);
                    for (int i = 0; i < 9; i++) rect(image, 4 + i / 3, 3 + i, 11 + i / 4, 4 + i, 0xFF8B6914);
                    line(image, 4, 3, 8, 13, 0xFF5C4033);
                    line(image, 6, 4, 13, 7, 0xFFD2B48C);
                });
                // Texture: wooden rotor, center iron disk #C0C0C0, spokes #8B6914, highlight #FFFFFF.
                saveItem(cachedOutput, "wooden_rotor", image -> {
                    fill(image, 0x00000000);
                    rect(image, 7, 1, 8, 15, 0xFF8B6914);
                    rect(image, 1, 7, 15, 8, 0xFF8B6914);
                    line(image, 3, 3, 13, 13, 0xFF8B6914);
                    line(image, 13, 3, 3, 13, 0xFF8B6914);
                    oval(image, 4, 4, 8, 8, 0xFFC0C0C0);
                    line(image, 5, 5, 10, 5, 0xFFFFFFFF);
                });
                // Texture: water flow sensor, sealed brass/steel gauge, glass lens, water vane and redstone pins.
                saveItem(cachedOutput, "water_flow_sensor", image -> sensor(image));
                saveBlock(cachedOutput, "water_flow_sensor", image -> {
                    fill(image, 0xFF1A2026);
                    rect(image, 0, 0, 15, 15, 0xFF2B333A);
                    rect(image, 1, 1, 14, 14, 0xFF6F7A83);
                    rect(image, 3, 3, 12, 12, 0xFF17212B);
                    oval(image, 4, 2, 8, 8, 0xFFB87333);
                    oval(image, 5, 3, 6, 6, 0xFF4DA8FF);
                    line(image, 6, 6, 10, 4, 0xFFFFFFFF);
                    rect(image, 7, 9, 8, 15, 0xFFC0C0C0);
                    line(image, 3, 12, 12, 12, 0xFFFF3030);
                    point(image, 4, 12, 0xFFFFB0B0);
                    point(image, 11, 12, 0xFFFFB0B0);
                });
                // Texture: wooden aqueduct, reinforced U-trough with iron bands, wet wood grain and animated-looking water channel.
                saveBlock(cachedOutput, "wooden_aqueduct", image -> {
                    fill(image, 0xFF1B120A);
                    rect(image, 0, 2, 15, 15, 0xFF5C4033);
                    rect(image, 2, 1, 5, 14, 0xFF8B6914);
                    rect(image, 10, 1, 13, 14, 0xFF8B6914);
                    rect(image, 3, 12, 12, 15, 0xFF7A5523);
                    rect(image, 4, 5, 11, 12, 0xFF123B5C);
                    rect(image, 4, 7, 11, 12, 0xCC1E90FF);
                    line(image, 4, 6, 11, 5, 0xFF8FE9FF);
                    line(image, 5, 9, 10, 8, 0xAAFFFFFF);
                    rect(image, 1, 3, 14, 4, 0xFF3B3F46);
                    rect(image, 1, 11, 14, 12, 0xFF3B3F46);
                    point(image, 2, 3, 0xFFC8D0D6);
                    point(image, 13, 3, 0xFFC8D0D6);
                    point(image, 2, 11, 0xFFC8D0D6);
                    point(image, 13, 11, 0xFFC8D0D6);
                    line(image, 3, 2, 3, 13, 0xFFD2B48C);
                    line(image, 11, 2, 11, 13, 0xFF4A2E16);
                });
                // Texture: wet gear, blue metal gloss #4682B4, teeth #2E5A7A, highlight #87CEEB.
                saveItem(cachedOutput, "wet_gear", image -> {
                    fill(image, 0x00000000);
                    rect(image, 7, 1, 8, 15, 0xFF2E5A7A);
                    rect(image, 1, 7, 15, 8, 0xFF2E5A7A);
                    oval(image, 3, 3, 10, 10, 0xFF4682B4);
                    oval(image, 7, 7, 2, 2, 0xFF102638);
                    line(image, 4, 4, 11, 4, 0xFF87CEEB);
                });
                // Texture: basic kinetic buffer, flywheel #A9A9A9, spring #D3D3D3, highlight #F5F5F5.
                saveBlock(cachedOutput, "basic_kinetic_buffer", image -> {
                    fill(image, 0xFF3C332A);
                    oval(image, 2, 2, 12, 12, 0xFFA9A9A9);
                    oval(image, 6, 6, 4, 4, 0xFF555555);
                    for (int y = 3; y < 14; y += 3) line(image, 2, y, 14, y + 1, 0xFFD3D3D3);
                    line(image, 4, 3, 10, 3, 0xFFF5F5F5);
                });
                // Texture: kinetic output shaft side, wet bronze axle with dark wood grain and torque highlight.
                saveBlock(cachedOutput, "kinetic_output_shaft_side", image -> {
                    fill(image, 0xFF21160C);
                    rect(image, 0, 5, 15, 10, 0xFF6A3D13);
                    rect(image, 0, 6, 15, 8, 0xFFC58A32);
                    line(image, 0, 5, 15, 5, 0xFFFFD36A);
                    line(image, 0, 10, 15, 10, 0xFF3A210B);
                    for (int x = -8; x < 16; x += 4) {
                        line(image, x, 10, x + 5, 5, 0xFF432A10);
                        line(image, x + 1, 10, x + 6, 5, 0xFFFFC47A);
                    }
                });
                // Texture: kinetic output shaft end, bolted bearing face and centered bronze shaft socket.
                saveBlock(cachedOutput, "kinetic_output_shaft_end", image -> {
                    fill(image, 0x00000000);
                    oval(image, 1, 1, 14, 14, 0xFF2B333A);
                    oval(image, 2, 2, 12, 12, 0xFF6F7A83);
                    oval(image, 4, 4, 8, 8, 0xFFB87333);
                    oval(image, 6, 6, 4, 4, 0xFF3A210B);
                    point(image, 3, 3, 0xFFEAF2FF);
                    point(image, 12, 3, 0xFFC8D0D6);
                    point(image, 3, 12, 0xFF050607);
                    point(image, 12, 12, 0xFF050607);
                    point(image, 7, 7, 0xFFFFD36A);
                    point(image, 8, 8, 0xFFFFFFFF);
                });
                // Texture: kinetic output shaft mount, reinforced timber block with metal bearing straps.
                saveBlock(cachedOutput, "kinetic_output_shaft_mount", image -> {
                    fill(image, 0xFF5C4033);
                    rect(image, 1, 1, 14, 14, 0xFF8B6914);
                    line(image, 1, 4, 14, 4, 0xFFD2B48C);
                    line(image, 1, 11, 14, 11, 0xFF3B2110);
                    rect(image, 2, 6, 13, 9, 0xFF3B3F46);
                    line(image, 2, 6, 13, 6, 0xFFC8D0D6);
                    line(image, 2, 9, 13, 9, 0xFF101418);
                    for (int x = 3; x <= 12; x += 3) {
                        point(image, x, 7, 0xFFEAF2FF);
                        point(image, x, 8, 0xFF080A0C);
                    }
                });
                // Texture: water wheel block, circular wheel #8B6914/#C0C0C0, side supports #5C4033.
                // Texture: water_wheel idle is supplied by the existing stage machine assets; only generate the active variant.
                saveBlock(cachedOutput, "water_wheel_active", image -> waterWheel(image, true));
                // Texture: wooden fluid pipe, side #8B6914, end blue ring #0000FF.
                saveBlock(cachedOutput, "wooden_fluid_pipe_side", image -> {
                    fill(image, 0xFF8B6914);
                    rect(image, 0, 6, 15, 10, 0xFF5C4033);
                    rect(image, 0, 7, 15, 9, 0xAA0000FF);
                });
                saveBlock(cachedOutput, "wooden_fluid_pipe_end", image -> {
                    fill(image, 0xFF5C4033);
                    oval(image, 2, 2, 12, 12, 0xFF8B6914);
                    oval(image, 5, 5, 6, 6, 0xAA0000FF);
                    oval(image, 6, 6, 4, 4, 0xFF87CEEB);
                });
                // Texture: water-powered conveyor, black belt #2F2F2F, rollers #A9A9A9, wooden support #8B6914.
                saveBlock(cachedOutput, "water_powered_conveyor", image -> {
                    fill(image, 0xFF8B6914);
                    rect(image, 1, 5, 14, 11, 0xFF2F2F2F);
                    oval(image, 2, 5, 5, 6, 0xFFA9A9A9);
                    oval(image, 9, 5, 5, 6, 0xFFA9A9A9);
                    line(image, 2, 4, 13, 4, 0xFF87CEEB);
                });
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate stage two textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Stage Two Textures";
    }

    private void sensor(BufferedImage image) {
        fill(image, 0x00000000);
        rect(image, 2, 4, 13, 13, 0xFF22272E);
        rect(image, 3, 3, 12, 12, 0xFF6F7A83);
        rect(image, 4, 4, 11, 11, 0xFF17212B);
        oval(image, 4, 2, 8, 8, 0xFFB87333);
        oval(image, 5, 3, 6, 6, 0xFF4DA8FF);
        line(image, 6, 6, 10, 4, 0xFFFFFFFF);
        rect(image, 7, 9, 8, 15, 0xFFC0C0C0);
        rect(image, 6, 13, 9, 15, 0xFF3B3F46);
        line(image, 3, 12, 12, 12, 0xFFFF3030);
        point(image, 4, 12, 0xFFFFB0B0);
        point(image, 11, 12, 0xFFFFB0B0);
        point(image, 8, 6, 0xFF00101D);
    }

    private void waterWheel(BufferedImage image, boolean active) {
        fill(image, 0xFF5C4033);
        oval(image, 1, 1, 14, 14, 0xFF8B6914);
        rect(image, 7, 1, 8, 15, 0xFFC0C0C0);
        rect(image, 1, 7, 15, 8, 0xFFC0C0C0);
        line(image, 3, 3, 13, 13, active ? 0xFF87CEEB : 0xFF8B6914);
        line(image, 13, 3, 3, 13, active ? 0xFF87CEEB : 0xFF8B6914);
        oval(image, 6, 6, 4, 4, 0xFF2F2F2F);
        if (active) line(image, 0, 13, 15, 10, 0xAA0000FF);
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
