package com.halfsword.ultratech.gametest;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraftforge.client.model.IQuadTransformer;

/** E4: analytic jacket normals for the inspected 1.65px-radius sweeps only.
 * Geometry remains the original octagon. Junction jackets are smooth; cores stay hard.
 */
final class CopperSweepNormalStudy {
    private static final V CENTER = new V(.5, .5, .5);
    private static final double BEND_RADIUS = 4.8 / 16.;
    final Map<Integer, List<BakedQuad>> quads;
    int smoothVertices, hardVertices, untouchedJunctionQuads;

    CopperSweepNormalStudy(Map<Integer, List<BakedQuad>> raw) {
        Map<Integer, List<BakedQuad>> result = new HashMap<>();
        StringBuilder csv = new StringBuilder("mask,quad,vertex,smooth,x,y,z,old_normal,new_normal,nx,ny,nz\n");
        for (var entry : raw.entrySet()) {
            int mask = entry.getKey();
            boolean junction = Integer.bitCount(mask) > 2;
            List<V> axes = new ArrayList<>();
            for (Direction direction : Direction.values()) {
                if ((mask & (1 << direction.ordinal())) != 0)
                    axes.add(new V(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
            }
            if (axes.isEmpty()) axes.add(new V(0, 0, 1));
            boolean bend = axes.size() == 2 && axes.get(0).dot(axes.get(1)) > -.9;
            if (bend && entry.getValue().size() != 80)
                throw new IllegalStateException("E4 sweep topology changed; re-audit the generator");
            List<BakedQuad> changed = new ArrayList<>();
            for (int q = 0; q < entry.getValue().size(); q++) {
                BakedQuad original = entry.getValue().get(q);
                int[] source = original.getVertices(), vertices = source.clone();
                V jacketAxis = junction ? junctionJacketAxis(source, axes) : axes.get(0);
                if (junction && jacketAxis == null) untouchedJunctionQuads++;
                for (int vertex = 0; vertex < 4; vertex++) {
                    int offset = vertex * IQuadTransformer.STRIDE;
                    V position = new V(Float.intBitsToFloat(source[offset]),
                            Float.intBitsToFloat(source[offset+1]), Float.intBitsToFloat(source[offset+2]));
                    int normalIndex = offset + IQuadTransformer.NORMAL;
                    V oldNormal = unpack(source[normalIndex]);
                    boolean smooth = junction ? jacketAxis != null : bend || Math.abs(oldNormal.dot(axes.get(0))) < .95;
                    V normal = oldNormal;
                    if (smooth) {
                        V closest = bend ? nearestBend(position, axes.get(0), axes.get(1))
                                : CENTER.add(jacketAxis.scale(position.sub(CENTER).dot(jacketAxis)));
                        V radial = position.sub(closest);
                        if (Math.abs(radial.length() - 1.65 / 16.) > 1e-5)
                            throw new IllegalStateException("E4 vertex is not on the audited sweep");
                        normal = radial.unit();
                        if (normal.dot(oldNormal) < .85)
                            throw new IllegalStateException("E4 would smooth across an incompatible face");
                        vertices[normalIndex] = pack(normal, source[normalIndex]);
                        smoothVertices++;
                    } else {
                        hardVertices++;
                    }
                    csv.append(String.format(Locale.ROOT,
                            "%d,%d,%d,%s,%.9f,%.9f,%.9f,%d,%d,%.9f,%.9f,%.9f%n",
                            mask, q, vertex, smooth, position.x, position.y, position.z,
                            source[normalIndex], vertices[normalIndex], normal.x, normal.y, normal.z));
                }
                for (int i = 0; i < vertices.length; i++) {
                    if (i % IQuadTransformer.STRIDE != IQuadTransformer.NORMAL && vertices[i] != source[i])
                        throw new IllegalStateException("E4 changed a field other than the normal");
                }
                changed.add(new BakedQuad(vertices, original.getTintIndex(), original.getDirection(),
                        original.getSprite(), original.isShade(), original.hasAmbientOcclusion()));
            }
            result.put(mask, List.copyOf(changed));
        }
        quads = Map.copyOf(result);
        try {
            Files.writeString(Path.of("copper-sweep-normals.csv"), csv, StandardCharsets.US_ASCII);
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Cannot export E4 normal evidence", failure);
        }
    }

    private static V nearestBend(V point, V a, V b) {
        V origin = CENTER.add(a.add(b).scale(BEND_RADIUS));
        V local = point.sub(origin);
        double angle = Math.max(0, Math.min(Math.PI/2, Math.atan2(-local.dot(a), -local.dot(b))));
        V curve = origin.sub(b.scale(BEND_RADIUS*Math.cos(angle))).sub(a.scale(BEND_RADIUS*Math.sin(angle)));
        V first = CENTER.add(a.scale(Math.max(BEND_RADIUS, Math.min(.5, point.sub(CENTER).dot(a)))));
        V second = CENTER.add(b.scale(Math.max(BEND_RADIUS, Math.min(.5, point.sub(CENTER).dot(b)))));
        V nearest = point.sub(first).length() < point.sub(curve).length() ? first : curve;
        return point.sub(second).length() < point.sub(nearest).length() ? second : nearest;
    }

    /** Match only the exact swept arm radius and extent from the generator.
     * Core lathe/chamfer faces cannot qualify just by having a similar normal.
     */
    private static V junctionJacketAxis(int[] vertices, List<V> axes) {
        for (V axis : axes) {
            boolean matches = true;
            for (int v = 0; v < 4; v++) {
                int offset = v * IQuadTransformer.STRIDE;
                V local = new V(Float.intBitsToFloat(vertices[offset]),
                        Float.intBitsToFloat(vertices[offset+1]), Float.intBitsToFloat(vertices[offset+2])).sub(CENTER);
                double along = local.dot(axis);
                double radius = local.sub(axis.scale(along)).length();
                if (along < 1.7/16. - 1e-5 || Math.abs(radius - 1.65/16.) > 1e-5) matches = false;
            }
            if (matches) return axis;
        }
        return null;
    }

    private static V unpack(int packed) {
        return new V((byte) packed, (byte)(packed >>> 8), (byte)(packed >>> 16)).unit();
    }

    private static int pack(V normal, int original) {
        return original & 0xFF000000 | ((int)Math.round(normal.x*127) & 255)
                | (((int)Math.round(normal.y*127) & 255) << 8)
                | (((int)Math.round(normal.z*127) & 255) << 16);
    }

    private record V(double x, double y, double z) {
        V add(V v) { return new V(x+v.x, y+v.y, z+v.z); }
        V sub(V v) { return new V(x-v.x, y-v.y, z-v.z); }
        V scale(double s) { return new V(x*s, y*s, z*s); }
        double dot(V v) { return x*v.x+y*v.y+z*v.z; }
        double length() { return Math.sqrt(dot(this)); }
        V unit() {
            double length = length();
            if (!Double.isFinite(length) || length < 1e-9) throw new IllegalStateException("E4 invalid normal");
            return scale(1/length);
        }
    }
}
