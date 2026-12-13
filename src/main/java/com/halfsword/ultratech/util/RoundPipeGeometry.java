package com.halfsword.ultratech.util;

import com.halfsword.ultratech.content.ConduitKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Static octagonal single fluid/gas line; mixed bundles retain their narrow lanes. */
public final class RoundPipeGeometry {
    public record MeshFace(List<Vec3> vertices, Vec3 normal, ConduitBundleGeometry.Surface surface, int color,
                           boolean ambientOcclusion) {
        public MeshFace(List<Vec3> vertices,Vec3 normal,ConduitBundleGeometry.Surface surface,int color) {
            this(vertices,normal,surface,color,true);
        }
    }
    record Result(List<ConduitBundleGeometry.Part> bounds, List<ConduitBundleGeometry.Part> fittings,
                  List<MeshFace> faces) {}
    private record Ring(double axis, double u, double v, double radius, boolean square) {
        Ring(double axis,double u,double v,double radius) { this(axis,u,v,radius,false); }
    }
    private static final int SEGMENTS = 16; // Eight planes, split to share a square adapter's corners.
    private final ConduitKind kind;
    private final List<ConduitBundleGeometry.Part> bounds = new ArrayList<>(), fittings = new ArrayList<>();
    private final List<MeshFace> faces = new ArrayList<>();
    private final int body;

    private RoundPipeGeometry(int tier,ConduitKind kind) {
        this.kind=kind;
        body=kind==ConduitKind.FLUID?(tier>=4?0x718E9E:0x829FAB):(tier>=4?0x8299A7:0xA0B1BA);
    }

    static Result build(ConduitVisualState state,ConduitKind kind) {
        RoundPipeGeometry g = new RoundPipeGeometry(state.tier(kind),kind);
        int mask = state.links(kind);
        Direction.Axis straight = null;
        for (Direction.Axis axis : Direction.Axis.values()) {
            int pair = bit(Direction.get(Direction.AxisDirection.NEGATIVE, axis))
                    | bit(Direction.get(Direction.AxisDirection.POSITIVE, axis));
            if ((mask & ~pair) == 0) { straight = axis; break; }
        }
        if (straight != null && state.pipeOffsetFaces(kind) == 0) {
            Direction negative = Direction.get(Direction.AxisDirection.NEGATIVE, straight);
            Direction positive = negative.getOpposite();
            boolean low = (mask & bit(negative)) != 0, high = (mask & bit(positive)) != 0;
            List<Ring> rings = new ArrayList<>();
            rings.add(new Ring(low ? 0 : 5,8,8,low && machine(state,negative,kind) ? 2.5 : 1.5));
            if (low && machine(state,negative,kind)) {
                rings.add(new Ring(.75,8,8,2.5)); rings.add(new Ring(.75,8,8,1.875));
                rings.add(new Ring(1.5,8,8,1.875)); rings.add(new Ring(2,8,8,1.5));
                g.bolts(negative);
            }
            if (high && machine(state,positive,kind)) {
                rings.add(new Ring(14,8,8,1.5)); rings.add(new Ring(14.5,8,8,1.875));
                rings.add(new Ring(15.25,8,8,1.875)); rings.add(new Ring(15.25,8,8,2.5));
                g.bolts(positive);
            }
            rings.add(new Ring(high ? 16 : 11,8,8,high && machine(state,positive,kind) ? 2.5 : 1.5));
            g.loft(straight,rings,!low,!high);
        } else {
            // Compact cast fitting: 3.75 across, not the old 8-pixel cube.
            ConduitBundleGeometry.chamferedHousing(g.fittings,8,1.875,.375,
                    ConduitBundleGeometry.Surface.METAL,0x758A96,kind);
            for (Direction face : Direction.values()) {
                if ((mask & bit(face)) == 0) continue;
                List<Ring> rings = new ArrayList<>();
                if ((state.pipeOffsetFaces(kind) & bit(face)) != 0) {
                    // Match the existing mixed-bundle plane exactly, then jog
                    // and widen inside THIS cell. No overlap with its other lanes.
                    int[] port=ConduitBundleGeometry.port(kind);
                    Ring edge=ring(face,0,port[0],port[1],.75);
                    rings.add(new Ring(edge.axis,edge.u,edge.v,edge.radius,true));
                    rings.add(ring(face,1.5,port[0],port[1],.75));
                    rings.add(ring(face,4,(8+port[0])/2.0,(8+port[1])/2.0,1.25));
                    rings.add(ring(face,6,8,8,1.5));
                } else if (machine(state,face,kind)) {
                    rings.add(ring(face,0,8,8,2.5)); rings.add(ring(face,.75,8,8,2.5));
                    rings.add(ring(face,.75,8,8,1.875)); rings.add(ring(face,1.5,8,8,1.875));
                    rings.add(ring(face,2,8,8,1.5)); g.bolts(face);
                } else rings.add(ring(face,0,8,8,1.5));
                rings.add(ring(face,6.5,8,8,1.5));
                g.loft(face.getAxis(),rings,false,false);
            }
        }
        g.bounds.addAll(g.fittings);
        return new Result(List.copyOf(g.bounds),List.copyOf(g.fittings),List.copyOf(g.faces));
    }

    private static boolean machine(ConduitVisualState state, Direction face,ConduitKind kind) {
        return (state.pipeMachineFaces(kind) & bit(face)) != 0;
    }
    private static int bit(Direction face) { return ConduitVisualState.bit(face); }
    private static Ring ring(Direction face,double depth,double u,double v,double radius) {
        return new Ring(face.getAxisDirection()==Direction.AxisDirection.NEGATIVE ? depth : 16-depth,u,v,radius);
    }
    private static Vec3 point(Direction.Axis axis,double a,double u,double v) {
        return switch (axis) { case X -> new Vec3(a,v,u); case Y -> new Vec3(u,a,v); case Z -> new Vec3(u,v,a); };
    }
    private static Vec3 point(Direction.Axis axis,Ring ring,int vertex) {
        double angle=vertex*Math.PI*2/SEGMENTS,x=Math.cos(angle),y=Math.sin(angle);
        double radius=ring.radius/Math.max(Math.abs(x),Math.abs(y));
        if (!ring.square) radius=Math.min(radius,ring.radius*Math.sqrt(2)/(Math.abs(x)+Math.abs(y)));
        return point(axis,ring.axis,ring.u+x*radius,ring.v+y*radius);
    }
    private void loft(Direction.Axis axis,List<Ring> rings,boolean capFirst,boolean capLast) {
        for (int r=1;r<rings.size();r++) {
            Ring a=rings.get(r-1),b=rings.get(r);
            Vec3 ca=point(axis,a.axis,a.u,a.v),cb=point(axis,b.axis,b.u,b.v);
            double low=Math.min(a.axis,b.axis),high=Math.max(a.axis,b.axis);
            if (high-low>1e-8) {
                // Conservative physical envelope from the same loft rings;
                // VoxelShape cannot represent a true oblique octagon.
                Vec3 p=point(axis,low,Math.min(a.u-a.radius,b.u-b.radius),Math.min(a.v-a.radius,b.v-b.radius));
                Vec3 q=point(axis,high,Math.max(a.u+a.radius,b.u+b.radius),Math.max(a.v+a.radius,b.v+b.radius));
                bounds.add(new ConduitBundleGeometry.Part(new AABB(p,q),ConduitBundleGeometry.Surface.METAL,body,0,kind));
            }
            for (int i=0;i<SEGMENTS;i++) {
                int n=(i+1)%SEGMENTS;
                List<Vec3> v=List.of(point(axis,a,i),point(axis,a,n),point(axis,b,n),point(axis,b,i));
                Vec3 hint=v.get(0).add(v.get(1)).add(v.get(2)).add(v.get(3)).scale(.25)
                        .subtract(ca.add(cb).scale(.5));
                if (Math.abs(a.axis-b.axis)<1e-8) {
                    double sign=rings.get(rings.size()-1).axis>rings.get(0).axis?1:-1;
                    hint=point(axis,sign*(a.radius-b.radius),0,0);
                }
                face(v,hint,Math.max(a.radius,b.radius)>=1.875?0xBDCAD1:body);
            }
        }
        if (capFirst) cap(axis,rings.get(0),rings.get(0).axis<rings.get(rings.size()-1).axis?-1:1);
        if (capLast) cap(axis,rings.get(rings.size()-1),rings.get(0).axis<rings.get(rings.size()-1).axis?1:-1);
    }
    private void cap(Direction.Axis axis,Ring ring,int sign) {
        Vec3 center=point(axis,ring.axis,ring.u,ring.v),hint=point(axis,sign,0,0);
        for (int i=0;i<SEGMENTS;i+=2) face(List.of(center,point(axis,ring,i),point(axis,ring,(i+1)%SEGMENTS),
                point(axis,ring,(i+2)%SEGMENTS)),hint,0x697D89);
    }
    private void face(List<Vec3> vertices,Vec3 hint,int color) {
        faces.add(outward(vertices, hint, color));
    }

    static MeshFace outward(List<Vec3> vertices, Vec3 hint, int color) {
        Vec3 normal=vertices.get(1).subtract(vertices.get(0)).cross(vertices.get(2).subtract(vertices.get(0))).normalize();
        if (normal.lengthSqr()<.9) throw new IllegalArgumentException("Degenerate pipe face");
        if (normal.dot(hint)<0) {
            vertices=List.of(vertices.get(0),vertices.get(3),vertices.get(2),vertices.get(1));
            normal=normal.scale(-1);
        }
        return new MeshFace(vertices,normal,ConduitBundleGeometry.Surface.METAL,color);
    }
    private void bolts(Direction face) {
        for (int u:new int[]{-1,1}) for (int v:new int[]{-1,1}) {
            Vec3 a=point(face.getAxis(),face.getAxisDirection()==Direction.AxisDirection.NEGATIVE?.75:15,
                    8+u*1.55-.125,8+v*1.55-.125);
            Vec3 b=point(face.getAxis(),face.getAxisDirection()==Direction.AxisDirection.NEGATIVE?1:15.25,
                    8+u*1.55+.125,8+v*1.55+.125);
            fittings.add(new ConduitBundleGeometry.Part(new AABB(a,b),ConduitBundleGeometry.Surface.METAL,0x425664,0,kind));
        }
    }
}
