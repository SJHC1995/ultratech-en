package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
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

/** Procedural pixel textures keep the concept-machine family visually coherent. */
@SuppressWarnings({"deprecation", "removal"})
public final class ModConceptMachineTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModConceptMachineTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (ConceptMachineKind kind : ConceptMachineKind.values()) {
                    saveFaces(cachedOutput, kind.id(), accent(kind));
                }
                saveItem(cachedOutput, "bose_einstein_condensate", 0xFFBFEFFF, 0xFFFFFFFF);
                saveItem(cachedOutput, "high_purity_single_crystal", 0xFF64D4FF, 0xFFF7FFFE);
                saveItem(cachedOutput, "time_displaced_material", 0xFFE16AFF, 0xFFFFD0F3);
                saveItem(cachedOutput, "shadow_matter_ingot", 0xFF29153E, 0xFFB175FF);
                saveItem(cachedOutput, "bosonized_material", 0xFF1F765A, 0xFF9CFFD3);
                saveItem(cachedOutput, "magnetic_confinement_bottle", 0xFF214B86, 0xFF75E8FF);
                saveItem(cachedOutput, "superconducting_magnet", 0xFF4369C8, 0xFFB8EDFF);
                saveItem(cachedOutput, "superconducting_cable", 0xFF1A455A, 0xFF6FE0FF);
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate concept-machine textures", exception);
            }
        });
    }

    private void saveFaces(CachedOutput output, String id, int accent) throws IOException {
        save(output, "block/" + id, image -> machine(image, accent, 1.0F));
        save(output, "block/" + id + "_left", image -> machine(image, accent, 0.82F));
        save(output, "block/" + id + "_right", image -> machine(image, accent, 0.70F));
        save(output, "block/" + id + "_back", image -> machine(image, accent, 0.56F));
        save(output, "block/" + id + "_top", image -> machine(image, accent, 1.12F));
        save(output, "block/" + id + "_bottom", image -> machine(image, accent, 0.42F));
    }

    private static void machine(BufferedImage image, int accent, float brightness) {
        int active = shade(accent, brightness);
        fill(image, 0xFF0A0E14);
        rect(image, 1, 1, 14, 14, 0xFF29333F);
        rect(image, 2, 2, 13, 13, 0xFF111923);
        rect(image, 3, 3, 12, 12, shade(active, 0.28F));
        rect(image, 5, 5, 10, 10, 0xFF0A0E14);
        oval(image, 6, 6, 4, 4, active);
        rect(image, 7, 7, 8, 8, 0xFFFFFFFF);
        for (int step = 3; step < 14; step += 4) {
            line(image, step, 2, step, 13, shade(active, 0.75F));
            line(image, 2, step, 13, step, shade(active, 0.75F));
        }
        line(image, 2, 2, 13, 2, 0xFFCAD8E7);
        line(image, 2, 13, 13, 13, 0xFF05070B);
    }

    private void saveItem(CachedOutput output, String id, int shell, int glow) throws IOException {
        save(output, "item/" + id, image -> {
            fill(image, 0x00000000);
            rect(image, 3, 3, 12, 12, shade(shell, 0.65F));
            rect(image, 4, 4, 11, 11, shell);
            rect(image, 5, 5, 10, 10, shade(glow, 0.48F));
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

    private static int accent(ConceptMachineKind kind) {
        return switch (kind) {
            case PASCAL_ENGINE -> 0xFF5BCBFF;
            case BOSON_CONDENSER -> 0xFFB9F5FF;
            case ENTROPY_REDUCER -> 0xFFFFD367;
            case AXION_CONVERTER -> 0xFF8C99FF;
            case LAMINAR_SPACETIME_COMPRESSOR -> 0xFFE8A0FF;
            case DELAYED_CHOICE_SELECTOR -> 0xFFFFD285;
            case FOUR_DIMENSIONAL_CUTTER -> 0xFFEA74FF;
            case SHADOW_MATTER_SYNTHESIZER -> 0xFF8051C6;
            case FERMION_RECOMBINER -> 0xFF67E5A8;
            case OBSERVER_CORE -> 0xFFF3FBFF;
            case COSMIC_BENCHMARK_RESETTER -> 0xFFFF896B;
        };
    }

    private static void fill(BufferedImage image, int argb) { rect(image, 0, 0, 15, 15, argb); }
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
    private static void oval(BufferedImage image, int x, int y, int width, int height, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }
    private static int shade(int argb, float factor) {
        int a = argb >>> 24 & 255;
        int r = Math.min(255, Math.round((argb >>> 16 & 255) * factor));
        int g = Math.min(255, Math.round((argb >>> 8 & 255) * factor));
        int b = Math.min(255, Math.round((argb & 255) * factor));
        return a << 24 | r << 16 | g << 8 | b;
    }

    @Override
    public String getName() {
        return "UltraTech Concept Machine Textures";
    }

    @FunctionalInterface
    private interface Painter {
        void paint(BufferedImage image);
    }
}
