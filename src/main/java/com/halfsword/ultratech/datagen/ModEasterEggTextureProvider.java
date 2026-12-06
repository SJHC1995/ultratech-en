package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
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

@SuppressWarnings({"deprecation", "removal"})

public final class ModEasterEggTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModEasterEggTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                save(cachedOutput, "old_gear", ModEasterEggTextureProvider::oldGear);
                save(cachedOutput, "void_potato", ModEasterEggTextureProvider::voidPotato);
                save(cachedOutput, "void_note", image -> note(image, 0xFFE5D7B3, 0xFF5A3F6E, 0xFF7D4D9A));
                save(cachedOutput, "mini_black_hole_replica", ModEasterEggTextureProvider::miniBlackHole);
                save(cachedOutput, "void_delivery_receipt", image -> note(image, 0xFFD8E9F3, 0xFF285775, 0xFF3B9CBD));
                save(cachedOutput, "distilled_cactus_juice", ModEasterEggTextureProvider::cactusJuice);
                save(cachedOutput, "charred_cactus_slice", ModEasterEggTextureProvider::charredCactus);
                save(cachedOutput, "cat_ore", ModEasterEggTextureProvider::catOre);
                save(cachedOutput, "fluffy_coil", ModEasterEggTextureProvider::fluffyCoil);
                save(cachedOutput, "not_found_ingot", image -> errorIngot(image, 0xFFF0C34E, 0xFF4A4A4A, false));
                save(cachedOutput, "segmentation_fault_ingot", image -> errorIngot(image, 0xFFE96A64, 0xFF5B1C28, true));
                save(cachedOutput, "old_version_part", ModEasterEggTextureProvider::legacyPart);
                save(cachedOutput, "perfect_calculator", ModEasterEggTextureProvider::perfectCalculator);
                save(cachedOutput, "signal_flare", ModEasterEggTextureProvider::signalFlare);
                save(cachedOutput, "mantle_coat", ModEasterEggTextureProvider::mantleCoat);
                save(cachedOutput, "mantle_logistics_note", image -> note(image, 0xFFE7D6AE, 0xFF75431D, 0xFFD06E2B));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate Easter egg item textures", exception);
            }
        });
    }

    private static void oldGear(BufferedImage image) {
        clear(image);
        rect(image, 6, 1, 9, 14, 0xFF6F4C2A);
        rect(image, 1, 6, 14, 9, 0xFF6F4C2A);
        rect(image, 3, 3, 12, 12, 0xFFB47A39);
        oval(image, 4, 4, 8, 8, 0xFFC8924C);
        oval(image, 6, 6, 4, 4, 0xFF2C2622);
        line(image, 4, 4, 7, 7, 0xFF3A2B25);
        line(image, 9, 8, 12, 11, 0xFF3A2B25);
    }

    private static void voidPotato(BufferedImage image) {
        clear(image);
        oval(image, 3, 4, 10, 9, 0xFF241842);
        oval(image, 4, 3, 8, 10, 0xFF56327D);
        oval(image, 5, 5, 6, 7, 0xFF8D55B4);
        point(image, 6, 6, 0xFFE2C8FF);
        point(image, 10, 9, 0xFFE2C8FF);
        line(image, 6, 11, 10, 5, 0xFF31204F);
        line(image, 7, 2, 9, 4, 0xFF6CF0FF);
    }

    private static void note(BufferedImage image, int paper, int ink, int seal) {
        clear(image);
        rect(image, 3, 1, 12, 14, 0xFF6D5540);
        rect(image, 4, 2, 11, 13, paper);
        line(image, 5, 5, 10, 5, ink);
        line(image, 5, 7, 10, 7, ink);
        line(image, 5, 9, 9, 9, ink);
        oval(image, 8, 10, 3, 3, seal);
    }

    private static void miniBlackHole(BufferedImage image) {
        clear(image);
        oval(image, 2, 2, 12, 12, 0xFF533D91);
        oval(image, 3, 4, 10, 8, 0xFF9A80DB);
        oval(image, 5, 5, 7, 7, 0xFF090A12);
        oval(image, 7, 7, 3, 3, 0xFF000000);
        point(image, 4, 5, 0xFFF4E5FF);
        point(image, 11, 9, 0xFFDED0FF);
    }

    private static void cactusJuice(BufferedImage image) {
        clear(image);
        rect(image, 6, 2, 9, 4, 0xFFB6E2E1);
        rect(image, 4, 4, 11, 13, 0xFF2D6652);
        rect(image, 5, 5, 10, 12, 0xFF57C887);
        rect(image, 6, 7, 9, 11, 0xFF8CFFB8);
        line(image, 5, 5, 10, 5, 0xFFE4FFF5);
        point(image, 7, 8, 0xFFFFFFFF);
    }

    private static void charredCactus(BufferedImage image) {
        clear(image);
        rect(image, 4, 3, 11, 12, 0xFF2D302F);
        rect(image, 5, 2, 10, 13, 0xFF484B45);
        line(image, 4, 5, 11, 10, 0xFF161A19);
        line(image, 6, 3, 9, 12, 0xFF77705A);
        point(image, 8, 5, 0xFFFFB04D);
    }

    private static void catOre(BufferedImage image) {
        clear(image);
        rect(image, 3, 5, 12, 12, 0xFF866728);
        rect(image, 4, 4, 11, 11, 0xFFD5AA48);
        rect(image, 4, 2, 6, 5, 0xFFD5AA48);
        rect(image, 9, 2, 11, 5, 0xFFD5AA48);
        point(image, 6, 7, 0xFF7E4D16);
        point(image, 9, 7, 0xFF7E4D16);
        rect(image, 7, 9, 8, 9, 0xFFFFD176);
        point(image, 5, 12, 0xFFFFE88A);
        point(image, 10, 12, 0xFFFFE88A);
    }

    private static void fluffyCoil(BufferedImage image) {
        clear(image);
        for (int x = 3; x <= 11; x += 3) {
            oval(image, x, 4, 4, 8, 0xFF875334);
            oval(image, x + 1, 5, 2, 6, 0xFFE2B48C);
        }
        point(image, 2, 5, 0xFFF7E0C2);
        point(image, 13, 7, 0xFFF7E0C2);
        point(image, 3, 12, 0xFFF7E0C2);
        point(image, 11, 3, 0xFFF7E0C2);
    }

    private static void errorIngot(BufferedImage image, int body, int warning, boolean fractured) {
        clear(image);
        rect(image, 2, 5, 13, 11, 0xFF4C4F56);
        rect(image, 3, 4, 12, 10, body);
        line(image, 3, 4, 12, 4, 0xFFFFF5C6);
        if (fractured) {
            line(image, 5, 4, 7, 10, warning);
            line(image, 10, 4, 8, 10, warning);
        } else {
            rect(image, 7, 6, 8, 8, warning);
            point(image, 8, 9, warning);
        }
    }

    private static void legacyPart(BufferedImage image) {
        clear(image);
        rect(image, 3, 3, 12, 12, 0xFF46505A);
        rect(image, 5, 5, 10, 10, 0xFF7D8A8D);
        oval(image, 6, 6, 4, 4, 0xFF273039);
        line(image, 3, 4, 12, 11, 0xFF985D35);
        point(image, 4, 10, 0xFFD5934E);
        point(image, 11, 5, 0xFFD5934E);
    }

    private static void perfectCalculator(BufferedImage image) {
        clear(image);
        rect(image, 3, 1, 12, 14, 0xFF2B313B);
        rect(image, 4, 2, 11, 5, 0xFFB8F8CF);
        rect(image, 5, 3, 10, 4, 0xFF2D7059);
        for (int y = 7; y <= 11; y += 2) {
            for (int x = 5; x <= 10; x += 3) {
                rect(image, x, y, x + 1, y + 1, 0xFFB7C2CE);
            }
        }
        point(image, 10, 12, 0xFFFFD55D);
    }

    private static void signalFlare(BufferedImage image) {
        clear(image);
        rect(image, 7, 5, 9, 14, 0xFF6E6E73);
        rect(image, 6, 3, 10, 7, 0xFFCC3432);
        rect(image, 7, 1, 9, 4, 0xFFFFD25E);
        point(image, 6, 1, 0xFFFF7043);
        point(image, 10, 2, 0xFFFF7043);
        point(image, 5, 4, 0xFFFFE07A);
    }

    private static void mantleCoat(BufferedImage image) {
        clear(image);
        rect(image, 5, 1, 10, 4, 0xFF8B542D);
        rect(image, 3, 4, 12, 13, 0xFFC0773C);
        rect(image, 2, 5, 4, 11, 0xFF9E5D30);
        rect(image, 11, 5, 13, 11, 0xFF9E5D30);
        line(image, 7, 4, 7, 12, 0xFF6A3C24);
        point(image, 9, 7, 0xFFFFB34D);
    }

    private void save(CachedOutput cachedOutput, String id, Painter painter) throws IOException {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        painter.paint(image);
        Path path = output.getOutputFolder().resolve("assets/ultratech/textures/item/" + id + ".png");
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        byte[] bytes = stream.toByteArray();
        cachedOutput.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
    }

    private static void clear(BufferedImage image) {
        rect(image, 0, 0, 15, 15, 0x00000000);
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

    private static void oval(BufferedImage image, int x, int y, int width, int height, int argb) {
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(new Color(argb, true));
        graphics.fillOval(x, y, width, height);
        graphics.dispose();
    }

    private static void point(BufferedImage image, int x, int y, int argb) {
        image.setRGB(x, y, argb);
    }

    @Override
    public String getName() {
        return "UltraTech Easter Egg Textures";
    }

    @FunctionalInterface
    private interface Painter {
        void paint(BufferedImage image);
    }
}
