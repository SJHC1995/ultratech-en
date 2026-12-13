package com.halfsword.ultratech.datagen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** Original cut-metal yokes and seated collars, exported in Forge OBJ block units. */
final class CreativePowerShellMesh {
    private record UV(double u,double v) {}
    private record Face(List<Vec3> points,List<UV> uv,String material,String group) {}
    private final List<Face> faces=new ArrayList<>();
    private String group="shell";

    static CreativePowerShellMesh shell() {
        CreativePowerShellMesh mesh=new CreativePowerShellMesh();
        for(Direction face:Direction.values()) mesh.port(face);
        // Twelve folded load paths connect adjacent port shoulders. No corner posts.
        for(int a=0;a<3;a++) for(int b=a+1;b<3;b++)
            for(int sa:new int[]{-1,1}) for(int sb:new int[]{-1,1}) {
                mesh.group="yoke_"+a+"_"+sa+"_"+b+"_"+sb;
                Vec3 p=offset(a,sa*6.6,b,sb*2.6);
                Vec3 q=offset(a,sa*5.7,b,sb*5.7);
                Vec3 r=offset(a,sa*2.6,b,sb*6.6);
                Vec3 normal=axis(3-a-b,1);
                mesh.beam(List.of(p,q,r),normal,1.45,1.1,"graphite",true);
                // A continuous pale ceramic inset follows the bend, not loose cubes.
                mesh.beam(List.of(p.lerp(q,.65).add(normal.scale(.59)),q.add(normal.scale(.59)),
                        r.lerp(q,.65).add(normal.scale(.59))),normal,.58,.08,"ceramic",false);
            }
        return mesh;
    }

    private static Vec3 offset(int a,double va,int b,double vb) {
        return new Vec3(8,8,8).add(axis(a,va)).add(axis(b,vb));
    }
    private static Vec3 axis(int index,double value) {
        return switch(index) { case 0 -> new Vec3(value,0,0);case 1 -> new Vec3(0,value,0);default -> new Vec3(0,0,value); };
    }
    private static Vec3 point(Direction face,double depth,double u,double v) {
        double a=face.getAxisDirection()==Direction.AxisDirection.NEGATIVE?depth:16-depth;
        return switch(face.getAxis()) {case X -> new Vec3(a,v,u);case Y -> new Vec3(u,a,v);case Z -> new Vec3(u,v,a);};
    }
    private static Vec3 center(Direction face,double depth) { return point(face,depth,8,8); }
    private static Vec3[] ring(Direction face,double depth,double radius) {
        Vec3[] out=new Vec3[8];
        for(int i=0;i<8;i++) {
            double angle=(i+.5)*Math.PI/4,r=radius/Math.cos(Math.PI/8);
            out[i]=point(face,depth,8+Math.cos(angle)*r,8+Math.sin(angle)*r);
        }
        return out;
    }
    private void port(Direction face) {
        group="port_"+face.getSerializedName();
        double[] depths={0,.25,.25,.75,1.2,1.6};
        double[] radii={2.5,2.5,3.3,3.3,2.85,2.8};
        String[] materials={"graphite","titanium","steel","titanium","graphite"};
        Vec3[][] rings=new Vec3[depths.length][];
        for(int i=0;i<rings.length;i++) rings[i]=ring(face,depths[i],radii[i]);
        Vec3 outward=new Vec3(face.getStepX(),face.getStepY(),face.getStepZ());
        for(int s=1;s<rings.length;s++) for(int i=0;i<8;i++) {
            int n=(i+1)%8;
            Vec3 hint=rings[s-1][i].add(rings[s-1][n]).add(rings[s][n]).add(rings[s][i]).scale(.25)
                    .subtract(center(face,(depths[s]+depths[s-1])*.5));
            if(depths[s]==depths[s-1]) hint=outward;
            face(List.of(rings[s-1][i],rings[s-1][n],rings[s][n],rings[s][i]),materials[s-1],hint);
        }
        cap(face,rings[0],0,outward,"contact",true);
        cap(face,rings[rings.length-1],1.6,outward.scale(-1),"graphite",false);
        // Small keyed inserts occupy the shoulder, leaving the 5px cable seat clear.
        faceBox(face,-.7,2.9,.8,.7,3.35,1.12,"amber");
        faceBox(face,-.5,-3.35,.8,.5,-2.98,1.04,"signal");
    }
    private void cap(Direction face,Vec3[] ring,double depth,Vec3 normal,String material,boolean planarUV) {
        for(int i=0;i<8;i+=2) {
            List<Vec3> points=List.of(center(face,depth),ring[i],ring[(i+1)%8],ring[(i+2)%8]);
            List<UV> uv=null;
            if(planarUV) {
                uv=new ArrayList<>();
                for(Vec3 p:points) {
                    double u=switch(face.getAxis()) {case X -> p.z;default -> p.x;};
                    double v=switch(face.getAxis()) {case Y -> p.z;default -> p.y;};
                    uv.add(new UV((u-5.5)/5,(v-5.5)/5));
                }
            }
            face(points,uv,material,normal);
        }
    }
    private void faceBox(Direction face,double u0,double v0,double d0,double u1,double v1,double d1,String material) {
        Vec3 a=point(face,d0,8+u0,8+v0),b=point(face,d1,8+u1,8+v1);
        box(new Vec3(Math.min(a.x,b.x),Math.min(a.y,b.y),Math.min(a.z,b.z)),
                new Vec3(Math.max(a.x,b.x),Math.max(a.y,b.y),Math.max(a.z,b.z)),material);
    }
    private void beam(List<Vec3> path,Vec3 normal,double width,double height,String material,boolean bevel) {
        List<Vec3[]> rings=new ArrayList<>();
        double w=width/2,h=height/2,c=Math.min(w,h)*.4;
        double[][] profile={{-w,-h+c},{-w+c,-h},{w-c,-h},{w,-h+c},{w,h-c},{w-c,h},{-w+c,h},{-w,h-c}};
        for(int i=0;i<path.size();i++) {
            Vec3 tangent=path.get(Math.min(path.size()-1,i+1)).subtract(path.get(Math.max(0,i-1))).normalize();
            Vec3 u=normal.cross(tangent).normalize();
            Vec3[] ring=new Vec3[8];
            for(int k=0;k<8;k++) ring[k]=path.get(i).add(u.scale(profile[k][0])).add(normal.scale(profile[k][1]));
            rings.add(ring);
        }
        for(int s=1;s<rings.size();s++) for(int i=0;i<8;i++) {
            Vec3[] a=rings.get(s-1),b=rings.get(s);int n=(i+1)%8;
            Vec3 hint=a[i].add(a[n]).add(b[n]).add(b[i]).scale(.25).subtract(path.get(s-1).lerp(path.get(s),.5));
            face(List.of(a[i],a[n],b[n],b[i]),bevel&&i%2==0?"titanium":material,hint);
        }
        for(int end:new int[]{0,path.size()-1}) {
            Vec3[] ring=rings.get(end);
            Vec3 hint=path.get(end).subtract(path.get(end==0?1:end-1));
            for(int i=0;i<8;i+=2) face(List.of(path.get(end),ring[i],ring[(i+1)%8],ring[(i+2)%8]),material,hint);
        }
    }
    private void box(Vec3 a,Vec3 b,String material) {
        Vec3[] p={a,new Vec3(b.x,a.y,a.z),new Vec3(b.x,b.y,a.z),new Vec3(a.x,b.y,a.z),
                new Vec3(a.x,a.y,b.z),new Vec3(b.x,a.y,b.z),b,new Vec3(a.x,b.y,b.z)};
        int[][] sides={{0,3,2,1},{5,6,7,4},{4,7,3,0},{1,2,6,5},{3,7,6,2},{4,0,1,5}};
        Vec3 center=a.lerp(b,.5);
        for(int[] side:sides) {
            List<Vec3> points=new ArrayList<>();for(int index:side) points.add(p[index]);
            face(points,material,points.get(0).lerp(points.get(2),.5).subtract(center));
        }
    }
    void inventoryCore() {
        group="inventory_core";
        Vec3 top=new Vec3(8,11.6,8),bottom=new Vec3(8,4.4,8);
        Vec3[] rim={new Vec3(10.32,8,8),new Vec3(8,8,10.32),new Vec3(5.68,8,8),new Vec3(8,8,5.68)};
        for(int i=0;i<4;i++) {
            Vec3 a=rim[i],b=rim[(i+1)%4];
            face(List.of(top,a,b),"core",a.add(b).add(top).scale(1.0/3).subtract(new Vec3(8,8,8)));
            face(List.of(bottom,b,a),"core",a.add(b).add(bottom).scale(1.0/3).subtract(new Vec3(8,8,8)));
        }
        group="inventory_cage";
        for(double a:new double[]{4.72,11.28}) for(double b:new double[]{4.72,11.28}) {
            box(new Vec3(a-.16,b-.16,4.56),new Vec3(a+.16,b+.16,11.44),"steel");
            box(new Vec3(a-.16,4.56,b-.16),new Vec3(a+.16,11.44,b+.16),"steel");
            box(new Vec3(4.56,a-.16,b-.16),new Vec3(11.44,a+.16,b+.16),"steel");
        }
    }
    private void face(List<Vec3> points,String material,Vec3 hint) { face(points,null,material,hint); }
    private void face(List<Vec3> input,List<UV> inputUV,String material,Vec3 hint) {
        List<Vec3> p=new ArrayList<>(input);
        List<UV> uv=inputUV==null?new ArrayList<>():new ArrayList<>(inputUV);
        if(inputUV==null) for(int i=0;i<p.size();i++) uv.add(new UV(i==1||i==2?1:0,i>=2?1:0));
        if(p.get(1).subtract(p.get(0)).cross(p.get(2).subtract(p.get(0))).dot(hint)<0) {
            Collections.reverse(p);Collections.reverse(uv);
        }
        // Triangles avoid non-planar quads on the folded yoke's bevel faces.
        for(int i=1;i+1<p.size();i++) {
            List<Vec3> tri=List.of(p.get(0),p.get(i),p.get(i+1));
            Vec3 normal=tri.get(1).subtract(tri.get(0)).cross(tri.get(2).subtract(tri.get(0))).normalize();
            if(normal.lengthSqr()<.99) throw new IllegalArgumentException("Degenerate shell triangle");
            for(Vec3 v:tri) if(v.x<0||v.x>16||v.y<0||v.y>16||v.z<0||v.z>16)
                throw new IllegalArgumentException("Shell left unit block: "+v);
            faces.add(new Face(tri,List.of(uv.get(0),uv.get(i),uv.get(i+1)),material,group));
        }
    }
    String obj() {
        StringBuilder out=new StringBuilder("# Original UltraTech faceted containment shell.\nmtllib creative_power_shell.mtl\n");
        int vertex=1,normal=1;String previous="";
        for(Face f:faces) {
            if(!previous.equals(f.group)) {out.append("g ").append(f.group).append('\n');previous=f.group;}
            Vec3 n=f.points.get(1).subtract(f.points.get(0)).cross(f.points.get(2).subtract(f.points.get(0))).normalize();
            for(Vec3 p:f.points) out.append(String.format(Locale.ROOT,"v %.9f %.9f %.9f%n",p.x/16,p.y/16,p.z/16));
            for(UV uv:f.uv) out.append(String.format(Locale.ROOT,"vt %.9f %.9f%n",uv.u,uv.v));
            out.append(String.format(Locale.ROOT,"vn %.9f %.9f %.9f%n",n.x,n.y,n.z));
            out.append("usemtl ").append(f.material).append("\nf");
            for(int i=0;i<3;i++) out.append(' ').append(vertex+i).append('/').append(vertex+i).append('/').append(normal);
            out.append('\n');vertex+=3;normal++;
        }
        return out.toString();
    }
    static String materials() {
        String[] names={"graphite","steel","titanium","ceramic","amber","signal","contact","core"};
        int[] colors={0x344552,0x6C8393,0xA4B6C0,0xBEC6BB,0xBC8948,0x6ABBCD,0xFFFFFF,0xFFFFFF};
        StringBuilder out=new StringBuilder("# Original palette, native diffuse lighting only.\n");
        for(int i=0;i<names.length;i++) {
            int c=colors[i];String texture=i==6?"socket":i==7?"core":"shell";
            out.append("newmtl ").append(names[i]).append("\nKa 0 0 0\n")
                    .append(String.format(Locale.ROOT,"Kd %.6f %.6f %.6f%n",((c>>16)&255)/255.,((c>>8)&255)/255.,(c&255)/255.))
                    .append("map_Kd ultratech:block/creative_power/").append(texture).append("\n\n");
        }
        return out.toString();
    }
}
