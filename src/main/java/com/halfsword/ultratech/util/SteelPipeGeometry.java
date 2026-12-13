package com.halfsword.ultratech.util;

import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.util.ConduitBundleGeometry.Geometry;
import com.halfsword.ultratech.util.ConduitBundleGeometry.Part;
import com.halfsword.ultratech.util.ConduitBundleGeometry.Surface;
import com.halfsword.ultratech.util.RoundPipeGeometry.MeshFace;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Standard steel only. The same eight-sided sections drive the chunk mesh and hit envelope. */
public final class SteelPipeGeometry {
    public static final String ID = "steel_standard_pipe";
    private static final Direction[] SIDES = Direction.values();
    private static final Vec3 CENTER = new Vec3(8, 8, 8);
    private static final double RADIUS = 1.875;
    private static final double BEND = 4.5;
    private static final double ROOT = 2.25;
    private static final double CORNER = Math.sqrt(2) - 1;
    private static final int STEEL = IndustrialPalette.STEEL, CAST = IndustrialPalette.CAST;
    private static final int EDGE = IndustrialPalette.LIP, SEAL = IndustrialPalette.DARK;
    private static final Map<Key, Geometry> CACHE = new LinkedHashMap<>(32, .75F, true);

    public record Key(int links, int seats) {
        public Key {
            links &= 63;
            seats &= links;
        }

        boolean seated(Direction d) { return (seats & ConduitVisualState.bit(d)) != 0; }
    }

    /** Only inspect the neighbor's block identity. Never query a capability from the mesh thread. */
    public static Key key(BlockState state, BlockGetter view, BlockPos pos) {
        int links = 0, seats = 0;
        for (Direction d : SIDES) {
            if (!state.getValue(ConnectedPipeBlock.propertyFor(d))) continue;
            int bit = ConduitVisualState.bit(d);
            links |= bit;
            if (view == null) continue;
            BlockPos next = pos.relative(d);
            if (view instanceof Level level && !level.hasChunkAt(next)) continue;
            BlockState neighbor = view.getBlockState(next);
            if (!neighbor.isAir() && !neighbor.is(state.getBlock())) seats |= bit;
        }
        return new Key(links, seats);
    }

    public static synchronized Geometry get(Key key) {
        Geometry geometry = CACHE.get(key);
        if (geometry == null) {
            geometry = new SteelPipeGeometry().build(key);
            CACHE.put(key, geometry);
            if (CACHE.size() > 128) CACHE.remove(CACHE.keySet().iterator().next());
        }
        return geometry;
    }

    private final List<Part> bounds = new ArrayList<>();
    private final List<MeshFace> faces = new ArrayList<>();

    private SteelPipeGeometry() {}

    private Geometry build(Key key) {
        List<Direction> active = new ArrayList<>(6);
        for (Direction d : SIDES) if ((key.links & ConduitVisualState.bit(d)) != 0) active.add(d);
        if (active.isEmpty()) {
            // Stock spool: unlike a connected run the loose item needs two closed ends.
            arm(Direction.EAST, true, 0, 5.5, true);
            arm(Direction.WEST, true, 0, 5.5, true);
        } else if (active.size() == 1) {
            Direction d = active.get(0);
            arm(d, key.seated(d), -2, 8, false);
            cap(axial(d.getOpposite(), 2, RADIUS), unit(d.getOpposite()));
        } else if (active.size() == 2) {
            Direction a = active.get(0), b = active.get(1);
            boolean turn = a.getAxis() != b.getAxis();
            arm(a, key.seated(a), turn ? BEND : 0, 8, false);
            arm(b, key.seated(b), turn ? BEND : 0, 8, false);
            if (turn) elbow(unit(a), unit(b));
        } else {
            manifold(key, active);
        }
        return new Geometry(List.copyOf(bounds), List.of(),
                ConduitBundleGeometry.exactShape(bounds), List.copyOf(faces));
    }

    private record Section(Vec3 center, Vec3[] vertices) {}

    private static Vec3 unit(Direction d) { return Vec3.atLowerCornerOf(d.getNormal()); }

    private static Section axial(Direction d, double offset, double radius) {
        Vec3 tangent = unit(d);
        Vec3 u = d.getAxis() == Direction.Axis.Y ? unit(Direction.EAST) : unit(Direction.UP);
        return section(CENTER.add(tangent.scale(offset)), u, tangent.cross(u), radius);
    }

    private static Section section(Vec3 center, Vec3 u, Vec3 v, double radius) {
        Vec3[] ring = new Vec3[8];
        double corner = radius * CORNER;
        for (int i = 0; i < 8; i++) {
            double a = switch (i) {
                case 0, 7 -> radius;
                case 1, 6 -> corner;
                case 2, 5 -> -corner;
                default -> -radius;
            };
            double b = switch (i) {
                case 0, 3 -> corner;
                case 1, 2 -> radius;
                case 4, 7 -> -corner;
                default -> -radius;
            };
            ring[i] = center.add(u.scale(a)).add(v.scale(b));
        }
        return new Section(center, ring);
    }

    /** One continuous casting. Each octagon is either a blank face or an open weld neck. */
    private void manifold(Key key, List<Direction> active) {
        double h = 3.125 + (active.size() - 3) * .125;
        double k = ROOT * CORNER;
        // Bridge adjacent octagons with twelve bevels. No box underneath the sockets.
        for (Direction a : SIDES) {
            for (Direction b : SIDES) {
                if (a.ordinal() >= b.ordinal() || a.getAxis() == b.getAxis()) continue;
                Vec3 u = unit(a), v = unit(b);
                Vec3 span = u.cross(v).scale(k);
                Vec3 p = CENTER.add(u.scale(h)).add(v.scale(ROOT));
                Vec3 q = CENTER.add(v.scale(h)).add(u.scale(ROOT));
                faces.add(RoundPipeGeometry.outward(List.of(p.add(span), q.add(span),
                        q.subtract(span), p.subtract(span)), u.add(v), STEEL));
            }
        }
        // Each remaining corner is a planar hexagon: |x| + |y| + |z| = h + ROOT + k.
        for (int x = -1; x <= 1; x += 2) for (int y = -1; y <= 1; y += 2) for (int z = -1; z <= 1; z += 2) {
            Vec3 n = new Vec3(x, y, z);
            Vec3 a = CENTER.add(n.multiply(h, ROOT, k));
            Vec3 b = CENTER.add(n.multiply(ROOT, h, k));
            Vec3 c = CENTER.add(n.multiply(k, h, ROOT));
            Vec3 d = CENTER.add(n.multiply(k, ROOT, h));
            Vec3 e = CENTER.add(n.multiply(ROOT, k, h));
            Vec3 f = CENTER.add(n.multiply(h, k, ROOT));
            faces.add(RoundPipeGeometry.outward(List.of(a, b, c, d), n, CAST));
            faces.add(RoundPipeGeometry.outward(List.of(d, e, f, a), n, CAST));
        }
        // At most one coordinate can exceed the bevel midpoint. Three slabs cover the shell.
        double mid = (h + ROOT) / 2;
        for (Direction axis : List.of(Direction.EAST, Direction.UP, Direction.SOUTH)) {
            Vec3 half = unit(axis).scale(h - mid).add(mid, mid, mid);
            bounds.add(new Part(new AABB(CENTER.subtract(half), CENTER.add(half)),
                    Surface.METAL, CAST, 0, ConduitKind.FLUID));
        }
        for (Direction d : SIDES) {
            Section root = axial(d, h, ROOT);
            if (!active.contains(d)) {
                cap(root, unit(d));
                continue;
            }
            Section neck = axial(d, h + .625, 2.0625);
            Section weld = axial(d, h + 1, 2.0625);
            join(root, neck, STEEL);
            join(neck, weld, CAST);
            join(weld, axial(d, h + 1.25, RADIUS), IndustrialPalette.BRUSHED);
            arm(d, key.seated(d), h + 1.25, 8, false);
        }
    }

    private void arm(Direction d, boolean seat, double start, double end, boolean close) {
        Section from = axial(d, start, RADIUS);
        if (!seat) {
            join(from, axial(d, end, RADIUS), STEEL);
            return;
        }
        // A short weld taper, locking band, flared flange and dark mating gasket.
        Section neck = axial(d, end - 2.375, RADIUS);
        join(from, neck, STEEL);
        Section weld = axial(d, end - 2, 2.25);
        join(neck, weld, EDGE);
        Section sleeve = axial(d, end - 1.375, 2.25);
        join(weld, sleeve, CAST);
        Section lock = axial(d, end - 1.125, 2.25);
        join(sleeve, lock, IndustrialPalette.BRONZE);
        Section flange = axial(d, end - .875, 3);
        join(lock, flange, EDGE);
        Section lip = axial(d, end - .375, 3);
        join(flange, lip, IndustrialPalette.HIGHLIGHT);
        Section gasket = axial(d, end - .1875, 2.5);
        join(lip, gasket, CAST);
        // A legacy 4x4 square arm cannot cover the whole octagonal gasket.
        // Close the flange behind the contact plane to avoid coplanar faces.
        Section last = axial(d, end, close ? 2.5 : RADIUS);
        join(gasket, last, SEAL);
        cap(close ? last : gasket, unit(d));
    }

    /** A quarter arc tangent to both straight arms. Its cross section never changes diameter. */
    private void elbow(Vec3 a, Vec3 b) {
        Vec3 pivot = CENTER.add(a.add(b).scale(BEND));
        Vec3 binormal = a.cross(b);
        Section previous = null;
        for (int i = 0; i <= 6; i++) {
            double angle = Math.PI * i / 12;
            Vec3 radial = i == 6 ? a : b.scale(Math.cos(angle)).add(a.scale(Math.sin(angle)));
            Section current = section(pivot.subtract(radial.scale(BEND)), radial, binormal, RADIUS);
            if (previous != null) join(previous, current, STEEL);
            previous = current;
        }
    }

    private void join(Section a, Section b, int color) {
        Vec3 center = a.center.add(b.center).scale(.5);
        AABB box = new AABB(a.center, b.center);
        for (int i = 0; i < 8; i++) {
            int n = (i + 1) & 7;
            Vec3 p = a.vertices[i], q = b.vertices[i];
            box = box.minmax(new AABB(p, q));
            Vec3 hint = p.add(a.vertices[n]).add(q).add(b.vertices[n]).scale(.25).subtract(center);
            faces.add(RoundPipeGeometry.outward(List.of(p, a.vertices[n], b.vertices[n], q), hint, color));
        }
        bounds.add(new Part(box, Surface.METAL, color, 0, ConduitKind.FLUID));
    }

    private void cap(Section end, Vec3 normal) {
        // Three convex quads close the octagon without degenerate triangles.
        for (int i = 1; i < 7; i += 2) {
            Vec3[] v = end.vertices;
            faces.add(RoundPipeGeometry.outward(List.of(v[0], v[i], v[i+1], v[i+2]), normal, CAST));
        }
    }
}
