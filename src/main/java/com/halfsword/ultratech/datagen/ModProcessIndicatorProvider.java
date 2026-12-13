package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import com.halfsword.ultratech.util.IndustrialPalette;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import javax.imageio.ImageIO;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/** A shared 14x4 bezel with a 12x2 pilot and activity window. Two texels per model unit. */
@SuppressWarnings("deprecation")
public final class ModProcessIndicatorProvider implements DataProvider {
    static final String IDLE = "block/machine_kit/indicator_idle";
    static final String RUNNING = "block/machine_kit/indicator_running";
    private final PackOutput output;

    public ModProcessIndicatorProvider(PackOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        try {
            write(cache, IDLE + ".png", tile(false));
            write(cache, RUNNING + ".png", tile(true));
            write(cache, RUNNING + ".png.mcmeta",
                    "{\"animation\":{\"frametime\":5,\"interpolate\":false}}\n".getBytes(StandardCharsets.US_ASCII));
            return CompletableFuture.completedFuture(null);
        } catch (IOException failure) {
            return CompletableFuture.failedFuture(failure);
        }
    }

    private void write(CachedOutput cache, String name, byte[] data) throws IOException {
        cache.writeIfNeeded(output.getOutputFolder().resolve("assets/ultratech/textures/" + name),
                data, Hashing.sha1().hashBytes(data));
    }

    private static byte[] tile(boolean active) throws IOException {
        int frames = active ? 4 : 1;
        var image = new BufferedImage(32, 32 * frames, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < 32; x++) {
                int color = pixel(x, y % 32, active ? y / 32 : -1);
                image.setRGB(x, y, 0xFF000000 | color);
            }
        }
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", bytes);
        return bytes.toByteArray();
    }

    private static int pixel(int x, int y, int frame) {
        if (x >= 14 || y >= 4) return IndustrialPalette.RECESS;
        if (x == 0 || y == 0) return IndustrialPalette.STEEL;
        if (x == 13 || y == 3) return IndustrialPalette.DARK;
        // The pilot is steady. The moving tick is a heartbeat, not a batch-progress gauge.
        if (x <= 2) return frame < 0 ? IndustrialPalette.CAST : IndustrialPalette.RUNNING;
        if (x < 5 || x % 2 == 0) return IndustrialPalette.INSULATION;
        return x == 5 + frame * 2 ? IndustrialPalette.RUNNING : IndustrialPalette.PANEL;
    }

    @Override public String getName() { return "UltraTech process indicator tiles"; }
}
