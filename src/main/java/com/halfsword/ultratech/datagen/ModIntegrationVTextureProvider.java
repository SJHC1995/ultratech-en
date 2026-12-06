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
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the small set of original Integration V material icons that are
 * not represented by one of the broader industrial material texture families.
 */
@SuppressWarnings({"deprecation", "removal"})
public class ModIntegrationVTextureProvider implements DataProvider {
    private static final List<IntegrationMaterial> MATERIALS = List.of(
            new IntegrationMaterial("terminal_preform", 0xFF8D6FC2, Shape.INGOT),
            new IntegrationMaterial("hematic_polymer_substrate", 0xFFC94A58, Shape.SHEET),
            new IntegrationMaterial("factory_subnet_controller", 0xFF3D9DCE, Shape.CONTROLLER),
            new IntegrationMaterial("monster_essence_catalyst", 0xFF75C35C, Shape.VIAL),
            new IntegrationMaterial("draconic_mineral_substrate", 0xFFD27332, Shape.CRYSTAL),
            new IntegrationMaterial("triple_domain_circuit", 0xFF60C8B0, Shape.CIRCUIT),
            new IntegrationMaterial("industrial_network_core", 0xFF4A8EDE, Shape.CORE),
            new IntegrationMaterial("sealed_migration_recovery_crate", 0xFFB99555, Shape.CRATE),
            new IntegrationMaterial("quantum_bridge_anchor", 0xFF6FD9E8, Shape.ANCHOR),
            new IntegrationMaterial("infusion_substrate", 0xFFA36DD0, Shape.SHEET),
            new IntegrationMaterial("controlled_energy_transformer", 0xFFE3B34C, Shape.CONTROLLER),
            new IntegrationMaterial("botanic_metal_substrate", 0xFF79B85C, Shape.INGOT),
            new IntegrationMaterial("infinity_feedback_matrix", 0xFFE36EAF, Shape.CORE),
            new IntegrationMaterial("infusion_failure_fragment", 0xFF8B5965, Shape.FRAGMENT)
    );

    private final PackOutput output;

    public ModIntegrationVTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (IntegrationMaterial material : MATERIALS) {
                    save(cachedOutput, material);
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate Integration V material textures", exception);
            }
        });
    }

    @Override
    public String getName() {
        return "UltraTech Integration V Textures";
    }

    private void save(CachedOutput cachedOutput, IntegrationMaterial material) throws IOException {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        graphics.dispose();
        paint(image, material);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        Path path = output.getOutputFolder().resolve("assets/ultratech/textures/item/" + material.id() + ".png");
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static void paint(BufferedImage image, IntegrationMaterial material) {
        int base = material.color();
        int dark = shade(base, 0.42F);
        int mid = shade(base, 0.76F);
        int light = shade(base, 1.36F);
        int frame = 0xFF111820;
        int deep = 0xFF070B10;

        switch (material.shape()) {
            case INGOT -> {
                polygon(image, new int[]{11, 22, 51, 57, 43, 14}, new int[]{42, 21, 25, 40, 50, 47}, dark);
                polygon(image, new int[]{14, 23, 49, 54, 41, 17}, new int[]{39, 24, 28, 39, 47, 44}, base);
                polygon(image, new int[]{23, 49, 54, 41, 18}, new int[]{24, 28, 39, 43, 38}, light);
                line(image, 17, 44, 42, 48, dark);
            }
            case SHEET -> {
                polygon(image, new int[]{14, 24, 52, 43, 12}, new int[]{16, 10, 26, 52, 44}, deep);
                polygon(image, new int[]{17, 25, 49, 40, 15}, new int[]{18, 13, 27, 48, 41}, base);
                line(image, 23, 16, 43, 27, light);
                line(image, 18, 38, 38, 48, dark);
            }
            case CONTROLLER -> {
                rect(image, 12, 12, 51, 51, deep);
                rect(image, 15, 15, 48, 48, dark);
                rect(image, 18, 18, 45, 45, base);
                rect(image, 23, 23, 40, 40, frame);
                for (int pin = 0; pin < 5; pin++) {
                    rect(image, 8 + pin * 10, 8, 12 + pin * 10, 13, mid);
                    rect(image, 8 + pin * 10, 50, 12 + pin * 10, 55, mid);
                }
                rect(image, 26, 26, 37, 37, light);
                rect(image, 29, 29, 34, 34, 0xFFE9F7FF);
            }
            case VIAL -> {
                rect(image, 27, 9, 37, 15, light);
                rect(image, 25, 14, 39, 21, dark);
                polygon(image, new int[]{20, 44, 46, 42, 23}, new int[]{22, 22, 48, 55, 55}, deep);
                polygon(image, new int[]{23, 41, 43, 39, 26}, new int[]{24, 24, 47, 52, 52}, mid);
                polygon(image, new int[]{26, 39, 40, 37, 29}, new int[]{34, 34, 46, 49, 49}, base);
                oval(image, 29, 37, 7, 8, light);
            }
            case CRYSTAL -> {
                polygon(image, new int[]{32, 48, 47, 35, 19, 16}, new int[]{7, 28, 48, 58, 48, 28}, dark);
                polygon(image, new int[]{32, 44, 44, 34, 21, 20}, new int[]{10, 29, 46, 54, 46, 29}, base);
                polygon(image, new int[]{32, 44, 34, 26}, new int[]{10, 29, 54, 46}, light);
                line(image, 32, 11, 32, 52, mid);
            }
            case CIRCUIT -> {
                rect(image, 11, 11, 52, 52, deep);
                rect(image, 14, 14, 49, 49, base);
                rect(image, 19, 19, 44, 44, frame);
                line(image, 14, 23, 25, 23, light);
                line(image, 39, 23, 49, 23, light);
                line(image, 14, 40, 25, 40, light);
                line(image, 39, 40, 49, 40, light);
                rect(image, 27, 26, 36, 36, mid);
                rect(image, 30, 29, 33, 33, 0xFFE9F7FF);
            }
            case CORE -> {
                oval(image, 12, 12, 40, 40, deep);
                oval(image, 15, 15, 34, 34, dark);
                oval(image, 19, 19, 26, 26, base);
                oval(image, 24, 24, 16, 16, light);
                oval(image, 29, 29, 6, 6, 0xFFF6FCFF);
                line(image, 9, 32, 18, 32, mid);
                line(image, 46, 32, 55, 32, mid);
                line(image, 32, 9, 32, 18, mid);
                line(image, 32, 46, 32, 55, mid);
            }
            case CRATE -> {
                rect(image, 12, 14, 51, 51, deep);
                rect(image, 15, 17, 48, 48, dark);
                rect(image, 18, 20, 45, 45, base);
                line(image, 18, 20, 45, 45, light);
                line(image, 45, 20, 18, 45, light);
                rect(image, 27, 28, 36, 37, frame);
                rect(image, 29, 30, 34, 35, mid);
            }
            case ANCHOR -> {
                line(image, 32, 10, 32, 51, dark);
                rect(image, 28, 13, 36, 46, base);
                polygon(image, new int[]{12, 52, 45, 19}, new int[]{47, 47, 55, 55}, dark);
                polygon(image, new int[]{15, 49, 43, 21}, new int[]{44, 44, 51, 51}, mid);
                oval(image, 20, 14, 24, 24, dark);
                oval(image, 23, 17, 18, 18, base);
                oval(image, 28, 22, 8, 8, light);
            }
            case FRAGMENT -> {
                polygon(image, new int[]{11, 27, 33, 21, 15}, new int[]{38, 12, 30, 54, 51}, dark);
                polygon(image, new int[]{15, 27, 31, 20, 18}, new int[]{38, 17, 31, 49, 47}, base);
                polygon(image, new int[]{27, 31, 22}, new int[]{17, 31, 47}, light);
                polygon(image, new int[]{35, 51, 54, 42}, new int[]{38, 30, 50, 55}, mid);
            }
        }
        outline(image, dark);
    }

    private static void rect(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillRect(x1, y1, x2 - x1 + 1, y2 - y1 + 1);
        graphics.dispose();
    }

    private static void oval(BufferedImage image, int x, int y, int width, int height, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }

    private static void line(BufferedImage image, int x1, int y1, int x2, int y2, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.drawLine(x1, y1, x2, y2);
        graphics.dispose();
    }

    private static void polygon(BufferedImage image, int[] xs, int[] ys, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillPolygon(xs, ys, Math.min(xs.length, ys.length));
        graphics.dispose();
    }

    private static void outline(BufferedImage image, int color) {
        for (int y = 1; y < image.getHeight() - 1; y++) {
            for (int x = 1; x < image.getWidth() - 1; x++) {
                if ((image.getRGB(x, y) >>> 24) == 0) {
                    continue;
                }
                if ((image.getRGB(x - 1, y) >>> 24) == 0 || (image.getRGB(x + 1, y) >>> 24) == 0
                        || (image.getRGB(x, y - 1) >>> 24) == 0 || (image.getRGB(x, y + 1) >>> 24) == 0) {
                    image.setRGB(x, y, color);
                }
            }
        }
    }

    private static int shade(int argb, float factor) {
        int red = Math.min(255, Math.max(0, Math.round(((argb >> 16) & 255) * factor)));
        int green = Math.min(255, Math.max(0, Math.round(((argb >> 8) & 255) * factor)));
        int blue = Math.min(255, Math.max(0, Math.round((argb & 255) * factor)));
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private record IntegrationMaterial(String id, int color, Shape shape) {
    }

    private enum Shape {
        INGOT,
        SHEET,
        CONTROLLER,
        VIAL,
        CRYSTAL,
        CIRCUIT,
        CORE,
        CRATE,
        ANCHOR,
        FRAGMENT
    }
}
