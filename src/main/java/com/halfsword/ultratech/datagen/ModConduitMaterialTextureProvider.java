package com.halfsword.ultratech.datagen;

import com.google.common.hash.Hashing;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.imageio.ImageIO;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

/** Original pixel-scale surface finishes, not imported third-party model textures. */
@SuppressWarnings("deprecation")
public final class ModConduitMaterialTextureProvider implements DataProvider {
    private final PackOutput output;

    public ModConduitMaterialTextureProvider(PackOutput output) { this.output = output; }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (String surface : new String[]{"jacket","metal","steel_finish","contact","marker","particle","copper_art"}) {
                    BufferedImage image = new BufferedImage(32,32,BufferedImage.TYPE_INT_ARGB);
                    for (int y=0;y<32;y++) for (int x=0;x<32;x++) image.setRGB(x,y,pixel(surface,x,y));
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    ImageIO.write(image,"PNG",stream);
                    byte[] bytes=stream.toByteArray();
                    cache.writeIfNeeded(output.getOutputFolder().resolve("assets/ultratech/textures/block/conduit/"+surface+".png"),
                            bytes,Hashing.sha1().hashBytes(bytes));
                }
            } catch (IOException error) {
                throw new CompletionException(error);
            }
        });
    }

    private static int pixel(String surface,int x,int y) {
        int grain=(x*17+y*11)%31;
        int value=switch(surface) {
            case "jacket" -> grain==0?213:grain<5?225:231;
            case "metal" -> y%6==0?222:grain<3?232:244;
            // A half-tile repeats on every octagonal facet. Keep its edges neutral
            // and avoid continuous rows, especially on short elbow segments.
            case "steel_finish" -> {
                int u = x % 16, v = y % 16;
                int fleck = (u * 31 + v * 43 + u * v * 11) % 37;
                yield u == 0 || u == 15 || v == 0 || v == 15 ? 244 :
                        fleck < 3 ? 234 : fleck < 6 ? 252 : 244;
            }
            case "contact" -> x%6==0?157:x%6==1?205:242;
            case "marker" -> (x+y)%8==0?224:248;
            case "particle" -> 0;
            case "copper_art" -> 255;
            default -> throw new IllegalArgumentException(surface);
        };
        if (surface.equals("particle")) {
            int color=grain<4?0x60707D:0x3D4B59;
            return 0xFF000000|color;
        }
        return 0xFF000000|(value<<16)|(value<<8)|value;
    }

    @Override
    public String getName() { return "UltraTech conduit industrial material surfaces"; }
}
