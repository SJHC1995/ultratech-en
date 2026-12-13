package com.halfsword.ultratech.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.halfsword.ultratech.content.ConduitKind;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Shared authored copper mesh and conservative solids; no diagnostic render hooks. */
public final class CopperCableGeometry {
    public record Result(List<ConduitBundleGeometry.Part> bounds,List<RoundPipeGeometry.MeshFace> faces) {}
    private record Piece(List<AABB> bounds,List<RoundPipeGeometry.MeshFace> faces) {}
    private static final class Art {
        static final Piece[] BODY=new Piece[64];
        static final Piece[] TERMINAL=new Piece[6];
        static {
            try(var stream=CopperCableGeometry.class.getResourceAsStream("/assets/ultratech/geometry/copper_cable.json")) {
                if(stream==null) throw new IllegalStateException("Missing production copper geometry");
                JsonObject root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
                if(root.get("format_version").getAsInt()!=1 || root.getAsJsonObject("variants").size()!=64)
                    throw new IllegalStateException("Unsupported copper geometry catalog");
                JsonObject palette=root.getAsJsonObject("materials");
                for(int mask=0;mask<64;mask++) BODY[mask]=read(root.getAsJsonObject("variants").getAsJsonObject(""+mask),palette,null);
                for(Direction face:Direction.values()) TERMINAL[face.ordinal()]=read(root.getAsJsonObject("terminal_south"),palette,face);
            } catch(Exception error) {throw new IllegalStateException("Cannot load production copper geometry",error);}
        }
    }

    private CopperCableGeometry() {}

    public static boolean supports(ConduitVisualState state) {
        return state.count()==1 && state.tier(ConduitKind.ELECTRIC)==1
                && state.endpoints(ConduitKind.ELECTRIC)==state.electricMachineFaces();
    }

    public static Result build(ConduitVisualState state) {
        if(!supports(state)) throw new IllegalArgumentException("Copper geometry requested for an unsupported bundle");
        List<ConduitBundleGeometry.Part> solids=new ArrayList<>();
        List<RoundPipeGeometry.MeshFace> faces=new ArrayList<>();
        add(Art.BODY[state.links(ConduitKind.ELECTRIC)],solids,faces);
        for(Direction face:Direction.values()) if((state.electricMachineFaces()&ConduitVisualState.bit(face))!=0)
            add(Art.TERMINAL[face.ordinal()],solids,faces);
        return new Result(List.copyOf(solids),List.copyOf(faces));
    }

    private static void add(Piece piece,List<ConduitBundleGeometry.Part> solids,List<RoundPipeGeometry.MeshFace> faces) {
        for(AABB box:piece.bounds) solids.add(new ConduitBundleGeometry.Part(box,
                ConduitBundleGeometry.Surface.COPPER_ART,0xFFFFFF,0,ConduitKind.ELECTRIC));
        faces.addAll(piece.faces);
    }

    private static Piece read(JsonObject data,JsonObject palette,Direction face) {
        List<AABB> bounds=new ArrayList<>();
        for(var entry:data.getAsJsonArray("bounds")) {
            JsonArray b=entry.getAsJsonArray();
            Vec3 a=rotate(new Vec3(b.get(0).getAsDouble(),b.get(1).getAsDouble(),b.get(2).getAsDouble()),face);
            Vec3 z=rotate(new Vec3(b.get(3).getAsDouble(),b.get(4).getAsDouble(),b.get(5).getAsDouble()),face);
            bounds.add(new AABB(Math.min(a.x,z.x),Math.min(a.y,z.y),Math.min(a.z,z.z),
                    Math.max(a.x,z.x),Math.max(a.y,z.y),Math.max(a.z,z.z)));
        }
        List<RoundPipeGeometry.MeshFace> faces=new ArrayList<>();
        for(var entry:data.getAsJsonArray("faces")) {
            JsonObject object=entry.getAsJsonObject();List<Vec3> points=new ArrayList<>();
            for(var raw:object.getAsJsonArray("points")) {
                JsonArray a=raw.getAsJsonArray();
                Vec3 p=rotate(new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble()),face);
                if(!Double.isFinite(p.x)||!Double.isFinite(p.y)||!Double.isFinite(p.z)
                        ||p.x<0||p.x>16||p.y<0||p.y>16||p.z<0||p.z>16)
                    throw new IllegalArgumentException("Copper vertex outside unit block");
                if(bounds.stream().noneMatch(b->contains(b,p))) throw new IllegalArgumentException("Copper vertex outside authored solids");
                points.add(p);
            }
            if(points.size()!=3 && points.size()!=4) throw new IllegalArgumentException("Unsupported copper polygon");
            Vec3 normal=points.get(1).subtract(points.get(0)).cross(points.get(2).subtract(points.get(0))).normalize();
            if(normal.lengthSqr()<.99) throw new IllegalArgumentException("Degenerate copper face");
            if(points.size()==3) points.add(points.get(2));
            int color=palette.get(object.get("material").getAsString()).getAsInt();
            // Same flat-normal, per-quad AO-off contract as the reviewed OBJ art.
            faces.add(new RoundPipeGeometry.MeshFace(List.copyOf(points),normal,ConduitBundleGeometry.Surface.COPPER_ART,color,false));
        }
        return new Piece(List.copyOf(bounds),List.copyOf(faces));
    }

    private static boolean contains(AABB b,Vec3 p) {
        double e=1e-6;
        return p.x>=b.minX-e&&p.x<=b.maxX+e&&p.y>=b.minY-e&&p.y<=b.maxY+e&&p.z>=b.minZ-e&&p.z<=b.maxZ+e;
    }

    private static Vec3 rotate(Vec3 p,Direction face) {
        if(face==null||face==Direction.SOUTH)return p;
        double x=p.x-8,y=p.y-8,z=p.z-8;
        return switch(face) {
            case DOWN -> new Vec3(x,-z,y).add(8,8,8);
            case UP -> new Vec3(x,z,-y).add(8,8,8);
            case NORTH -> new Vec3(-x,y,-z).add(8,8,8);
            case WEST -> new Vec3(-z,y,x).add(8,8,8);
            case EAST -> new Vec3(z,y,-x).add(8,8,8);
            default -> p;
        };
    }
}
