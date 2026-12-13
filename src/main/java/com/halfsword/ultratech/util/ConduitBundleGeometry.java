package com.halfsword.ultratech.util;

import com.halfsword.ultratech.content.ConduitKind;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One pixel-coordinate description for both baked faces and physical selection. */
public final class ConduitBundleGeometry {
    public static final int CACHE_LIMIT = 256;
    private static final Map<ConduitVisualState, Geometry> CACHE = new LinkedHashMap<>(32, 0.75F, true);
    public enum Surface { JACKET, METAL, CONTACT, MARKER, COPPER_ART }
    public record Part(AABB box, Surface surface, int color, int openFaces, ConduitKind kind) {}
    public record Face(AABB box, Direction direction, Part part) {}
    public record Geometry(List<Part> parts, List<Face> faces, VoxelShape shape,
                           List<RoundPipeGeometry.MeshFace> meshFaces) {}

    private ConduitBundleGeometry() {}

    public static synchronized Geometry get(ConduitVisualState state) {
        Geometry value = CACHE.get(state);
        if (value != null) return value;
        if (CopperCableGeometry.supports(state)) {
            var copper=CopperCableGeometry.build(state);
            value=new Geometry(copper.bounds(),List.of(),exactShape(copper.bounds()),copper.faces());
        } else if (state.count()==1 && (state.tier(ConduitKind.GAS)>=0 || state.tier(ConduitKind.FLUID)>=0)) {
            RoundPipeGeometry.Result gas = RoundPipeGeometry.build(state,
                    state.tier(ConduitKind.GAS)>=0?ConduitKind.GAS:ConduitKind.FLUID);
            value = new Geometry(gas.bounds(),exteriorFaces(gas.fittings()),exactShape(gas.bounds()),gas.faces());
        } else {
            List<Part> parts = build(state);
            value = new Geometry(List.copyOf(parts), exteriorFaces(parts), exactShape(parts),List.of());
        }
        CACHE.put(state, value);
        if (CACHE.size() > CACHE_LIMIT) CACHE.remove(CACHE.keySet().iterator().next());
        return value;
    }

    public static synchronized int cachedStates() { return CACHE.size(); }

    /** Fill one exact coordinate grid instead of repeatedly merging/optimizing every detail. */
    static VoxelShape exactShape(List<Part> parts) {
        if(parts.isEmpty()) return Shapes.empty();
        java.util.TreeSet<Double> x=new java.util.TreeSet<>(),y=new java.util.TreeSet<>(),z=new java.util.TreeSet<>();
        for(Part part:parts) {
            AABB b=part.box();x.add(b.minX/16);x.add(b.maxX/16);y.add(b.minY/16);y.add(b.maxY/16);z.add(b.minZ/16);z.add(b.maxZ/16);
        }
        double[] xs=x.stream().mapToDouble(Double::doubleValue).toArray();
        double[] ys=y.stream().mapToDouble(Double::doubleValue).toArray();
        double[] zs=z.stream().mapToDouble(Double::doubleValue).toArray();
        var voxels=new net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape(xs.length-1,ys.length-1,zs.length-1);
        for(Part part:parts) {
            AABB b=part.box();
            int x0=java.util.Arrays.binarySearch(xs,b.minX/16),x1=java.util.Arrays.binarySearch(xs,b.maxX/16);
            int y0=java.util.Arrays.binarySearch(ys,b.minY/16),y1=java.util.Arrays.binarySearch(ys,b.maxY/16);
            int z0=java.util.Arrays.binarySearch(zs,b.minZ/16),z1=java.util.Arrays.binarySearch(zs,b.maxZ/16);
            for(int i=x0;i<x1;i++) for(int j=y0;j<y1;j++) for(int k=z0;k<z1;k++) voxels.fill(i,j,k);
        }
        return new ExactShape(voxels,xs,ys,zs);
    }

    private static final class ExactShape extends net.minecraft.world.phys.shapes.ArrayVoxelShape {
        private ExactShape(net.minecraft.world.phys.shapes.DiscreteVoxelShape grid,double[] x,double[] y,double[] z) {
            super(grid,x,y,z);
        }
    }

    /** Clip hidden interfaces; later coplanar trim owns its pixels, avoiding z-fighting. */
    static List<Face> exteriorFaces(List<Part> parts) {
        List<Face> result=new ArrayList<>();
        final double epsilon=1e-7;
        double[][] lows=new double[parts.size()][3],highs=new double[parts.size()][3];
        for(int i=0;i<parts.size();i++) {
            AABB b=parts.get(i).box();
            lows[i]=new double[]{b.minX,b.minY,b.minZ};highs[i]=new double[]{b.maxX,b.maxY,b.maxZ};
        }
        for(int i=0;i<parts.size();i++) {
            Part part=parts.get(i);
            double[] low=lows[i],high=highs[i];
            for(Direction face:Direction.values()) {
                if((part.openFaces() & bit(face))!=0) continue;
                int axis=face.getAxis()==Direction.Axis.X?0:face.getAxis()==Direction.Axis.Y?1:2;
                int u=(axis+1)%3,v=(axis+2)%3;
                boolean positive=face.getAxisDirection()==Direction.AxisDirection.POSITIVE;
                double plane=positive?high[axis]:low[axis];
                List<double[]> remaining=new ArrayList<>();remaining.add(new double[]{low[u],low[v],high[u],high[v]});
                for(int j=0;j<parts.size() && !remaining.isEmpty();j++) {
                    if(j==i) continue;
                    double[] ol=lows[j],oh=highs[j];
                    boolean outside=positive ? ol[axis]<=plane+epsilon && oh[axis]>plane+epsilon
                            : oh[axis]>=plane-epsilon && ol[axis]<plane-epsilon;
                    boolean coplanar=j>i && (positive ? Math.abs(oh[axis]-plane)<epsilon : Math.abs(ol[axis]-plane)<epsilon);
                    if(!outside && !coplanar) continue;
                    List<double[]> next=new ArrayList<>();
                    for(double[] r:remaining) {
                        double x0=Math.max(r[0],ol[u]),y0=Math.max(r[1],ol[v]);
                        double x1=Math.min(r[2],oh[u]),y1=Math.min(r[3],oh[v]);
                        if(x1-x0<=epsilon || y1-y0<=epsilon) {next.add(r);continue;}
                        if(x0-r[0]>epsilon) next.add(new double[]{r[0],r[1],x0,r[3]});
                        if(r[2]-x1>epsilon) next.add(new double[]{x1,r[1],r[2],r[3]});
                        if(y0-r[1]>epsilon) next.add(new double[]{x0,r[1],x1,y0});
                        if(r[3]-y1>epsilon) next.add(new double[]{x0,y1,x1,r[3]});
                    }
                    remaining=next;
                }
                for(double[] r:remaining) {
                    double[] a=low.clone(),z=high.clone();a[axis]=z[axis]=plane;
                    a[u]=r[0];a[v]=r[1];z[u]=r[2];z[v]=r[3];
                    result.add(new Face(new AABB(a[0],a[1],a[2],z[0],z[1],z[2]),face,part));
                }
            }
        }
        return List.copyOf(result);
    }

    /** Fixed catalog-independent ports: electric stays centered, seven other kinds use a ring. */
    public static int[] port(ConduitKind kind) {
        return switch (kind) {
            case ELECTRIC -> new int[]{8, 8};
            case ITEM -> new int[]{5, 5};
            case STRAIN -> new int[]{8, 5};
            case THERMAL -> new int[]{11, 5};
            case ADVANCED_ENERGY -> new int[]{11, 8};
            case FLUID -> new int[]{11, 11};
            case GAS -> new int[]{8, 11};
            case REDSTONE -> new int[]{5, 11};
        };
    }

    private static List<Part> build(ConduitVisualState state) {
        List<Part> parts = new ArrayList<>();
        if (state.count() == 0) {
            // A visibly empty mounting clip, not a phantom installed cable.
            parts.add(part(5, 5, 7, 6, 11, 9, Surface.METAL, 0x86929F, 0, null));
            parts.add(part(10, 5, 7, 11, 11, 9, Surface.METAL, 0x86929F, 0, null));
            parts.add(part(6, 5, 7, 10, 6, 9, Surface.METAL, 0x86929F, 0, null));
            return parts;
        }
        int union = 0;
        for (ConduitKind kind : ConduitKind.values()) union |= state.links(kind);
        Direction.Axis straight = straightAxis(union);
        boolean mixedJunction = state.count() > 1 && straight == null;
        if (mixedJunction) {
            chamferedHousing(parts, 8, 4, .5, Surface.METAL, 0x667582, null);
            for (Direction face : Direction.values()) {
                if ((union & bit(face)) == 0) servicePanel(parts, face, 4, 2.9, null, true);
            }
        }
        for (ConduitKind kind : ConduitKind.values()) {
            int tier = state.tier(kind);
            if (tier < 0) continue;
            int mask = state.links(kind);
            double half = kind == ConduitKind.ELECTRIC
                    ? (state.count()>1 ? Math.min(2.0,1.5+Math.max(0,tier-1)*.25)
                    : Math.min(2.75,2.25+Math.max(0,tier-1)*.25)) : .75;
            int jacket = kind == ConduitKind.ELECTRIC ? (tier > 1 ? 0x364450 : 0x46515D) : 0x34414E;
            if (straight != null) {
                int[] port = port(kind);
                double low = connected(mask, negative(straight)) ? 0 : 7;
                double high = connected(mask, positive(straight)) ? 16 : 9;
                run(parts, straight, low, high, port[0], port[1], half, jacket, mask, kind, tier);
                if (low > 0) cap(parts, negative(straight), low, port, half, kind);
                if (high < 16) cap(parts, positive(straight), high, port, half, kind);
            } else if (!mixedJunction) {
                // Electric sample remains centered. Other single kinds keep their fixed face ports.
                int[] port = port(kind);
                if (kind != ConduitKind.ELECTRIC) {
                    parts.add(part(4, 4, 4, 12, 12, 12, Surface.METAL, 0x465361, 0, kind));
                } else {
                    chamferedHousing(parts, 8, half, .375, Surface.JACKET, jacket, kind);
                    for (Direction face : Direction.values()) {
                        if (!connected(mask, face)) servicePanel(parts, face, half, half-.375, kind, tier>1);
                    }
                }
                for (Direction face : Direction.values()) {
                    if (!connected(mask, face)) continue;
                    double edge = kind == ConduitKind.ELECTRIC ? half : 4;
                    double low = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 0 : 8 + edge;
                    double high = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 8 - edge : 16;
                    run(parts, face.getAxis(), low, high, port[0], port[1], half, jacket,
                            bit(face.getOpposite()) | bit(face), kind, tier);
                    if (kind == ConduitKind.ELECTRIC) {
                        double start = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? high-.5 : low;
                        profile(parts, face.getAxis(), start, start+.5, port[0], port[1], half+.125,
                                .375, Surface.METAL, tier>1?0xA4B0BA:0x967653, 0, kind);
                    }
                }
            } else {
                int[] port = port(kind);
                for (Direction face : Direction.values()) {
                    if (!connected(mask, face)) continue;
                    boolean negative = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
                    run(parts, face.getAxis(), negative ? 0 : 12, negative ? 4 : 16,
                            port[0], port[1], half, jacket, bit(face.getOpposite()) | bit(face), kind, tier);
                }
                if (mask == 0) {
                    parts.add(part(port[0]-.5, port[1]-.5, 3.75, port[0]+.5, port[1]+.5, 4,
                            Surface.MARKER, kind.color(), 0, kind));
                }
            }
            if (state.count() > 1) {
                int[] port = port(kind);
                if (straight != null) {
                    parts.add(axisPart(straight, 7.5, 7.75, port[0], port[1], half + .0625,
                            Surface.MARKER, kind.color(), 0, kind));
                } else {
                    for (Direction face : Direction.values()) {
                        if (!connected(mask, face)) continue;
                        boolean negative = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
                        parts.add(axisPart(face.getAxis(), negative ? 3.5 : 12.25, negative ? 3.75 : 12.5,
                                port[0], port[1], half + .0625, Surface.MARKER, kind.color(), 0, kind));
                    }
                }
            }
            for (Direction face : Direction.values()) {
                if (!connected(state.endpoints(kind), face)) continue;
                if (kind == ConduitKind.ELECTRIC) {
                    terminal(parts, face, half, tier, state.count()>1);
                    continue;
                }
                int[] port = port(kind);
                boolean negative = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
                parts.add(axisPart(face.getAxis(), negative ? .125 : 15.125, negative ? .875 : 15.875,
                        port[0], port[1], half + .125, Surface.METAL, 0x9BA8B6, 0, kind));
                parts.add(axisPart(face.getAxis(), negative ? 0 : 15.875, negative ? .125 : 16,
                        port[0], port[1], half, Surface.CONTACT, 0xBD864A, bit(face.getOpposite()), kind));
            }
        }
        return parts;
    }

    private static void cap(List<Part> parts, Direction face, double end, int[] port, double half, ConduitKind kind) {
        boolean negative = face.getAxisDirection() == Direction.AxisDirection.NEGATIVE;
        if (kind == ConduitKind.ELECTRIC) {
            profile(parts, face.getAxis(), negative ? end-.1875 : end, negative ? end : end+.1875,
                    port[0],port[1],half,.375,Surface.METAL,0x61717E,bit(face.getOpposite()),kind);
            return;
        }
        parts.add(axisPart(face.getAxis(), negative ? end-.125 : end, negative ? end : end+.125,
                port[0], port[1], half, Surface.CONTACT, kind == ConduitKind.ELECTRIC ? 0xBD864A : kind.color(), bit(face.getOpposite()), kind));
    }

    private static Part axisPart(Direction.Axis axis, double low, double high, double u, double v, double half,
                                 Surface surface, int color, int open, ConduitKind kind) {
        return rectangle(axis,low,high,u-half,v-half,u+half,v+half,surface,color,open,kind);
    }

    /** Three disjoint slices form a pixel-stepped chamfer, not a shaded square beam. */
    private static void profile(List<Part> parts, Direction.Axis axis, double low, double high,
                                double u,double v,double half,double cut,Surface surface,int color,int open,ConduitKind kind) {
        parts.add(rectangle(axis,low,high,u-half+cut,v-half,u+half-cut,v-half+cut,surface,color,open,kind));
        parts.add(rectangle(axis,low,high,u-half,v-half+cut,u+half,v+half-cut,surface,color,open,kind));
        parts.add(rectangle(axis,low,high,u-half+cut,v+half-cut,u+half-cut,v+half,surface,color,open,kind));
    }

    private static void run(List<Part> parts,Direction.Axis axis,double low,double high,double u,double v,
                            double half,int color,int open,ConduitKind kind,int tier) {
        if (kind != ConduitKind.ELECTRIC) {
            parts.add(axisPart(axis,low,high,u,v,half,Surface.JACKET,color,open,kind));
            return;
        }
        int boundary = (low == 0 ? bit(negative(axis)) : 0) | (high == 16 ? bit(positive(axis)) : 0);
        profile(parts,axis,low,high,u,v,half,.375,Surface.JACKET,color,open & boundary,kind);
        if (tier > 1) {
            // Continuous side shields, not an enlarged coupling repeated every block.
            parts.add(rectangle(axis,low,high,u-half-.125,v-.5,u-half+.1875,v+.5,Surface.METAL,0xA6B3BE,open & boundary,kind));
            parts.add(rectangle(axis,low,high,u+half-.1875,v-.5,u+half+.125,v+.5,Surface.METAL,0xA6B3BE,open & boundary,kind));
            parts.add(rectangle(axis,low,high,u-.4375,v+half-.125,u+.4375,v+half+.125,Surface.METAL,0x879AA8,open & boundary,kind));
        } else {
            parts.add(rectangle(axis,low,high,u-.25,v+half-.0625,u+.25,v+half+.0625,Surface.METAL,0x7C7569,open & boundary,kind));
        }
    }

    static void chamferedHousing(List<Part> parts,double center,double half,double cut,
                                         Surface surface,int color,ConduitKind kind) {
        double[] stops={center-half,center-half+cut,center+half-cut,center+half};
        for(int y=0;y<3;y++) for(int z=0;z<3;z++) {
            double inset=(y!=1 || z!=1)?cut:0;
            parts.add(part(center-half+inset,stops[y],stops[z],center+half-inset,stops[y+1],stops[z+1],surface,color,0,kind));
        }
    }

    private static void servicePanel(List<Part> parts,Direction face,double radius,double half,ConduitKind kind,boolean steel) {
        double plane=8+(face.getAxisDirection()==Direction.AxisDirection.NEGATIVE?-radius:radius);
        double sign=face.getAxisDirection()==Direction.AxisDirection.NEGATIVE?-1:1;
        double a=plane, b=plane+sign*.1875;
        parts.add(rectangle(face.getAxis(),Math.min(a,b),Math.max(a,b),8-half,8-half,8+half,8+half,
                Surface.METAL,steel?0x889BA9:0x8F795F,0,kind));
        double front=plane+sign*.25;
        double bolt=half-.25;
        for(int u:new int[]{-1,1}) for(int v:new int[]{-1,1}) {
            parts.add(rectangle(face.getAxis(),Math.min(b,front),Math.max(b,front),8+u*bolt-.125,8+v*bolt-.125,
                    8+u*bolt+.125,8+v*bolt+.125,Surface.METAL,0x202D37,0,kind));
        }
        parts.add(rectangle(face.getAxis(),Math.min(b,front),Math.max(b,front),7.5,7.875,8.5,8.125,
                Surface.MARKER,steel?0x55A7BA:0xB28A53,0,kind));
    }

    private static void terminal(List<Part> parts,Direction face,double half,int tier,boolean mixed) {
        double collar=half+(mixed?.125:.5);
        int metal=tier>1?0xA7B7C4:0xAA967B;
        endProfile(parts,face,1.25,2.25,half+.0625,.375,Surface.JACKET,0x24323C);
        endProfile(parts,face,.5,1.25,collar,.375,Surface.METAL,metal);
        endProfile(parts,face,.3125,.5,collar-.125,.375,Surface.JACKET,0x16232C);
        endProfile(parts,face,.1875,.3125,collar-.125,.375,Surface.JACKET,0x364A57);
        double outer=collar-.125, inner=half*.55;
        // Recessed metal bezel surrounding a separate copper contact and dielectric gap.
        endRect(parts,face,.0625,.1875,8-outer,8-outer,8+outer,8-inner,Surface.METAL,metal);
        endRect(parts,face,.0625,.1875,8-outer,8+inner,8+outer,8+outer,Surface.METAL,metal);
        endRect(parts,face,.0625,.1875,8-outer,8-inner,8-inner,8+inner,Surface.METAL,metal);
        endRect(parts,face,.0625,.1875,8+inner,8-inner,8+outer,8+inner,Surface.METAL,metal);
        endRect(parts,face,0,.1875,8-half*.45,8-half*.45,8+half*.45,8+half*.45,Surface.CONTACT,0xD4A46A);
        double bolt=collar-.5;
        for(int u:new int[]{-1,1}) for(int v:new int[]{-1,1}) {
            endRect(parts,face,0,.0625,8+u*bolt-.125,8+v*bolt-.125,8+u*bolt+.125,8+v*bolt+.125,Surface.METAL,0x26333C);
        }
        double high=half+(mixed?.125:.25);
        // Static ceramic identification inset; not an invented powered-state indicator.
        endRect(parts,face,1.5,2.125,7.6875,8+half+.0625,8.3125,8+high,Surface.MARKER,tier>1?0x55A7BA:0xB28A53);
    }

    private static void endProfile(List<Part> parts,Direction face,double near,double far,double half,double cut,Surface surface,int color) {
        boolean negative=face.getAxisDirection()==Direction.AxisDirection.NEGATIVE;
        profile(parts,face.getAxis(),negative?near:16-far,negative?far:16-near,8,8,half,cut,surface,color,0,ConduitKind.ELECTRIC);
    }

    private static void endRect(List<Part> parts,Direction face,double near,double far,double u1,double v1,double u2,double v2,Surface surface,int color) {
        boolean negative=face.getAxisDirection()==Direction.AxisDirection.NEGATIVE;
        parts.add(rectangle(face.getAxis(),negative?near:16-far,negative?far:16-near,u1,v1,u2,v2,surface,color,0,ConduitKind.ELECTRIC));
    }

    private static Part rectangle(Direction.Axis axis,double low,double high,double u1,double v1,double u2,double v2,
                                   Surface surface,int color,int open,ConduitKind kind) {
        return switch (axis) {
            case X -> part(low,v1,u1,high,v2,u2,surface,color,open,kind);
            case Y -> part(u1,low,v1,u2,high,v2,surface,color,open,kind);
            case Z -> part(u1,v1,low,u2,v2,high,surface,color,open,kind);
        };
    }

    private static Part part(double x1,double y1,double z1,double x2,double y2,double z2,
                             Surface surface,int color,int open,ConduitKind kind) {
        return new Part(new AABB(x1,y1,z1,x2,y2,z2), surface, color, open, kind);
    }

    private static int bit(Direction face) { return ConduitVisualState.bit(face); }
    private static boolean connected(int mask, Direction face) { return (mask & bit(face)) != 0; }
    private static Direction negative(Direction.Axis axis) { return Direction.get(Direction.AxisDirection.NEGATIVE, axis); }
    private static Direction positive(Direction.Axis axis) { return Direction.get(Direction.AxisDirection.POSITIVE, axis); }
    private static Direction.Axis straightAxis(int mask) {
        for (Direction.Axis axis : Direction.Axis.values()) {
            int allowed = bit(negative(axis)) | bit(positive(axis));
            if ((mask & ~allowed) == 0) return axis;
        }
        return null;
    }
}
