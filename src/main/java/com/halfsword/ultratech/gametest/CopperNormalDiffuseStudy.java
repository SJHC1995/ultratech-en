package com.halfsword.ultratech.gametest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.lighting.QuadLighter;

/** Continuous diffuse in vertex RGB, never in the lightmap.
 * E3 supplies flat OBJ normals; opt-in E4 supplies audited analytic sweep normals.
 */
final class CopperNormalDiffuseStudy {
    final Map<Integer, List<BakedQuad>> ordinary;
    final Map<Integer, List<BakedQuad>> constantAmbient;

    CopperNormalDiffuseStudy(Map<Integer, List<BakedQuad>> raw) {
        ordinary = transform(raw, false);
        constantAmbient = transform(raw, true);
    }

    /** Recognize only the inspected vanilla directional palettes. Unknown ones fall back. */
    static int palette(BlockAndTintGetter level) {
        float unshaded = level.getShade(Direction.UP, false);
        int kind = close(unshaded, 1F) ? 0 : close(unshaded, .9F) ? 1 : -1;
        if (kind < 0) return -1;
        for (Direction direction : Direction.values()) {
            float expected = switch (direction) {
                case UP -> kind == 0 ? 1F : .9F;
                case DOWN -> kind == 0 ? .5F : .9F;
                case NORTH, SOUTH -> .8F;
                case WEST, EAST -> .6F;
            };
            if (!close(level.getShade(direction, true), expected)) return -1;
        }
        return kind;
    }

    private static boolean close(float a, float b) { return Math.abs(a - b) < 1e-6F; }

    private static Map<Integer, List<BakedQuad>> transform(Map<Integer, List<BakedQuad>> raw, boolean ambient) {
        Map<Integer, List<BakedQuad>> result = new HashMap<>();
        for (var entry : raw.entrySet()) {
            List<BakedQuad> quads = new ArrayList<>();
            for (BakedQuad original : entry.getValue()) {
                if (original.hasAmbientOcclusion() || !original.isShade())
                    throw new IllegalStateException("E3 requires the audited native quad flags");
                int[] vertices = original.getVertices().clone();
                for (int v = 0; v < 4; v++) {
                    int offset = v * IQuadTransformer.STRIDE;
                    int packed = vertices[offset + IQuadTransformer.NORMAL];
                    float x = (byte) packed, y = (byte) (packed >>> 8), z = (byte) (packed >>> 16);
                    float length = (float) Math.sqrt(x*x + y*y + z*z);
                    if (length < 1F) throw new IllegalStateException("E3 missing packed normal");
                    float shade = QuadLighter.calculateShade(x/length, y/length, z/length, ambient);
                    // The renderer still applies 0.9 to shade=false in constant-ambient
                    // dimensions. Compensate that factor once, not the world lightmap.
                    float factor = shade / (ambient ? .9F : 1F);
                    if (!Float.isFinite(factor) || factor < 0F || factor > 1.00001F)
                        throw new IllegalStateException("E3 invalid diffuse multiplier");
                    int index = offset + IQuadTransformer.COLOR;
                    int color = vertices[index];
                    int adjusted = color & 0xFF000000;
                    for (int channel = 0; channel < 3; channel++) {
                        int shift = 8 * channel;
                        adjusted |= Math.round(((color >>> shift) & 255) * factor) << shift;
                    }
                    vertices[index] = adjusted;
                }
                // UV, geometry, packed normals, alpha and packed light remain unchanged.
                for (int i = 0; i < vertices.length; i++) {
                    if (i % IQuadTransformer.STRIDE != IQuadTransformer.COLOR
                            && vertices[i] != original.getVertices()[i])
                        throw new IllegalStateException("E3 changed a non-color vertex field");
                }
                quads.add(new BakedQuad(vertices, original.getTintIndex(), original.getDirection(),
                        original.getSprite(), false, original.hasAmbientOcclusion()));
            }
            result.put(entry.getKey(), List.copyOf(quads));
        }
        return Map.copyOf(result);
    }
}
