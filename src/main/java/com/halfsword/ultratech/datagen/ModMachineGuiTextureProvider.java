package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.UltraTech;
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

/** Generates the shared panel used by container-backed industrial GUIs. */
@SuppressWarnings({"deprecation", "removal"})
public final class ModMachineGuiTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModMachineGuiTextureProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        return CompletableFuture.runAsync(() -> {
            try {
                BufferedImage image = new BufferedImage(176, 166, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setColor(new Color(0xFF0C141D, true));
                graphics.fillRect(0, 0, 176, 166);
                graphics.setColor(new Color(0xFF1D2B37, true));
                graphics.fillRect(2, 2, 172, 162);
                graphics.setColor(new Color(0xFF071018, true));
                graphics.fillRect(5, 5, 166, 156);
                graphics.setColor(new Color(0xFF13212D, true));
                graphics.fillRect(8, 18, 160, 62);
                graphics.setColor(new Color(0xFF223A49, true));
                graphics.fillRect(9, 19, 158, 1);
                graphics.setColor(new Color(0xFF0A1017, true));
                graphics.fillRect(18, 82, 140, 2);
                graphics.setColor(new Color(0xFF121D27, true));
                graphics.fillRect(18, 83, 140, 1);
                for (int row = 0; row < 3; row++) {
                    for (int column = 0; column < 3; column++) {
                        slotFrame(graphics, 24 + column * 18, 26 + row * 18);
                        slotFrame(graphics, 132 + column * 18, 26 + row * 18);
                    }
                }
                graphics.dispose();
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                ImageIO.write(image, "png", bytes);
                Path target = output.getOutputFolder().resolve("assets/" + UltraTech.MODID + "/textures/gui/machine_base.png");
                cachedOutput.writeIfNeeded(target, bytes.toByteArray(), Hashing.sha1().hashBytes(bytes.toByteArray()));
            } catch (IOException exception) {
                throw new IllegalStateException("Failed to generate base machine GUI texture", exception);
            }
        });
    }

    private static void slotFrame(Graphics2D graphics, int x, int y) {
        graphics.setColor(new Color(0xFF05090D, true));
        graphics.fillRect(x, y, 18, 18);
        graphics.setColor(new Color(0xFF334958, true));
        graphics.fillRect(x + 1, y + 1, 16, 1);
        graphics.fillRect(x + 1, y + 1, 1, 16);
        graphics.setColor(new Color(0xFF101A22, true));
        graphics.fillRect(x + 2, y + 2, 14, 14);
    }

    @Override
    public String getName() {
        return "UltraTech Base Machine GUI Texture";
    }
}
