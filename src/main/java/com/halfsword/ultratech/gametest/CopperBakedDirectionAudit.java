package com.halfsword.ultratech.gametest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Locale;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;

/** E1 evidence export only. Does not alter quad directions, normals or colors. */
final class CopperBakedDirectionAudit {
    private CopperBakedDirectionAudit() {}

    static void export(Map<Integer, BakedModel> variants) {
        StringBuilder csv = new StringBuilder("mask,quad,direction,shade,quad_ao");
        for (int v = 0; v < 4; v++) csv.append(",x").append(v).append(",y").append(v).append(",z").append(v);
        csv.append('\n');
        int count = 0;
        for (int mask = 0; mask < 64; mask++) {
            var quads = variants.get(mask).getQuads(null, null, RandomSource.create(0), ModelData.EMPTY, null);
            for (int q = 0; q < quads.size(); q++) {
                var quad = quads.get(q);
                csv.append(mask).append(',').append(q).append(',').append(quad.getDirection().name())
                        .append(',').append(quad.isShade()).append(',').append(quad.hasAmbientOcclusion());
                int[] data = quad.getVertices();
                for (int v = 0; v < 4; v++) {
                    int p = v * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
                    for (int axis = 0; axis < 3; axis++) csv.append(',').append(String.format(Locale.ROOT,
                            "%.9f", Float.intBitsToFloat(data[p + axis])));
                }
                csv.append('\n');
                count++;
            }
        }
        try {
            Files.writeString(Path.of("copper-baked-directions.csv"), csv, StandardCharsets.US_ASCII);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot write copper E1 evidence", failure);
        }
        com.mojang.logging.LogUtils.getLogger().info("COPPER_BAKED_DIRECTION_EXPORT masks=64 quads={}", count);
    }
}
