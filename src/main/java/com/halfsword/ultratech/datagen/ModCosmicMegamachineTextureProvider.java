package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/** Pixel textures for the standalone cosmic-scale facilities and their outputs. */
@SuppressWarnings({"deprecation", "removal"})
public final class ModCosmicMegamachineTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModCosmicMegamachineTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (CosmicMegamachineKind kind : CosmicMegamachineKind.values()) {
                    saveFaces(cachedOutput, kind.id(), accent(kind));
                }
                saveItem(cachedOutput, "entanglement_link", 0xFF236A9B, 0xFFB8F2FF);
                saveItem(cachedOutput, "timelike_particle", 0xFFE7EEF8, 0xFFFFFFFF);
                saveItem(cachedOutput, "cosmic_string_wire", 0xFF8B3721, 0xFFFFC477);
                saveItem(cachedOutput, "black_hole_matter", 0xFF160B2B, 0xFF9B73FF);
                saveItem(cachedOutput, "dimensional_stripping", 0xFF4B2D74, 0xFFFFB5F0);
                saveItem(cachedOutput, "dimensional_fragment", 0xFF4F4A7E, 0xFFA5B8FF);
                saveItem(cachedOutput, "temporal_completion_capsule", 0xFF836128, 0xFFFFE5A3);
                saveItem(cachedOutput, "stable_wormhole", 0xFF183451, 0xFF74E8FF);
                saveItem(cachedOutput, "warp_drive_core", 0xFF263A7D, 0xFFB7D5FF);
                saveItem(cachedOutput, "dimension_barrier_projector", 0xFF4F2B79, 0xFFF17AE1);
                saveItem(cachedOutput, "universe_reset_device", 0xFF533327, 0xFFFFD36A);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate cosmic megamachine textures", exception);
            }
        });
    }

    private void saveFaces(CachedOutput output, String id, int accent) throws IOException {
        save(output, "block/" + id, image -> machine(image, accent, 1.0F));
        save(output, "block/" + id + "_left", image -> machine(image, accent, 0.82F));
        save(output, "block/" + id + "_right", image -> machine(image, accent, 0.70F));
        save(output, "block/" + id + "_back", image -> machine(image, accent, 0.52F));
        save(output, "block/" + id + "_top", image -> machine(image, accent, 1.10F));
        save(output, "block/" + id + "_bottom", image -> machine(image, accent, 0.40F));
    }

    private static void machine(BufferedImage image, int accent, float brightness) {
        int glow = shade(accent, brightness);
        fill(image, 0xFF070A10);
        rect(image, 1, 1, 14, 14, 0xFF202B39);
        rect(image, 2, 2, 13, 13, 0xFF101722);
        rect(image, 3, 3, 12, 12, shade(glow, 0.24F));
        for (int step = 3; step <= 12; step += 3) {
            line(image, step, 2, step, 13, shade(glow, 0.72F));
            line(image, 2, step, 13, step, shade(glow, 0.72F));
        }
        rect(image, 5, 5, 10, 10, 0xFF070A10);
        oval(image, 6, 6, 4, 4, glow);
        rect(image, 7, 7, 8, 8, 0xFFFFFFFF);
        line(image, 2, 2, 13, 2, 0xFFD9E7F5);
        line(image, 2, 13, 13, 13, 0xFF030406);
    }

    private void saveItem(CachedOutput output, String id, int shell, int glow) throws IOException {
        save(output, "item/" + id, image -> {
            fill(image, 0x00000000);
            rect(image, 3, 3, 12, 12, shade(shell, 0.65F));
            rect(image, 4, 4, 11, 11, shell);
            rect(image, 5, 5, 10, 10, shade(glow, 0.52F));
            line(image, 4, 4, 11, 4, glow);
            line(image, 4, 11, 11, 11, shade(shell, 0.28F));
            rect(image, 6, 6, 7, 7, 0xFFFFFFFF);
        });
    }

    private void save(CachedOutput cachedOutput, String relativePath, Painter painter) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        painter.paint(image);
        Path path = output.getOutputFolder().resolve("assets/ultratech/textures/" + relativePath + ".png");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static int accent(CosmicMegamachineKind kind) {
        return switch (kind) {
            case QUANTUM_ENTANGLEMENT_NETWORK_CORE -> 0xFF69D7FF;
            case FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR -> 0xFFFFFFFF;
            case COSMIC_STRING_FORGE -> 0xFFFFA767;
            case BLACK_HOLE_FARM -> 0xFF7F58E8;
            case DIMENSIONAL_ERODER -> 0xFFA375FF;
            case TEMPORAL_TRANSLOCATOR -> 0xFFFFD36F;
        };
    }

    private static void fill(BufferedImage image, int color) { rect(image, 0, 0, 15, 15, color); }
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
    private static int shade(int color, float factor) {
        int a = color >>> 24 & 255;
        int r = Math.min(255, Math.round((color >>> 16 & 255) * factor));
        int g = Math.min(255, Math.round((color >>> 8 & 255) * factor));
        int b = Math.min(255, Math.round((color & 255) * factor));
        return a << 24 | r << 16 | g << 8 | b;
    }

    @Override
    public String getName() {
        return "UltraTech Cosmic Megamachine Textures";
    }

    @FunctionalInterface
    private interface Painter {
        void paint(BufferedImage image);
    }
}
