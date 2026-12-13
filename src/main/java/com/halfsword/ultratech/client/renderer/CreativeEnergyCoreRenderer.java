package com.halfsword.ultratech.client.renderer;

import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Local visual clock only: no new server ticks, energy state, packets or particles. */
public final class CreativeEnergyCoreRenderer implements BlockEntityRenderer<CreativeEnergyCoreBlockEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation("ultratech","textures/block/creative_power/core.png");
    private static final RenderType TYPE = RenderType.entityCutoutNoCull(TEXTURE);
    private record Face(Vec3 a,Vec3 b,Vec3 c,Vec3 d,Vec3 normal,int color) {}
    private static final List<Face> CORE = diamond();
    private static final List<Face> CAGE = cage();
    private static final List<Face> SPARK = cube(-.012,-.012,-.012,.012,.012,.012,0xC3ECFF);

    public CreativeEnergyCoreRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CreativeEnergyCoreBlockEntity core,float partialTick,PoseStack stack,
                       MultiBufferSource buffers,int packedLight,int overlay) {
        if(core.getLevel()==null) return;
        // All component periods divide 7200 ticks, including the wrap seam.
        double t=(core.getLevel().getGameTime()%7200)+partialTick;
        VertexConsumer out=buffers.getBuffer(TYPE);
        stack.pushPose();stack.translate(.5,.5,.5);
        stack.pushPose();
        stack.mulPose(Axis.XP.rotationDegrees(28));stack.mulPose(Axis.ZP.rotationDegrees(24));
        stack.mulPose(Axis.YP.rotationDegrees((float)(-t*.5)));
        draw(CAGE,stack,out,packedLight);
        stack.popPose();stack.pushPose();
        stack.translate(0,Math.sin(t*Math.PI/40)*.012,0);
        stack.mulPose(Axis.YP.rotationDegrees((float)(t*1.25)));
        stack.mulPose(Axis.ZP.rotationDegrees(17));
        draw(CORE,stack,out,LightTexture.FULL_BRIGHT);
        stack.popPose();
        for(int i=0;i<4;i++) {
            double a=t*Math.PI/90+i*Math.PI/2;
            stack.pushPose();stack.translate(Math.cos(a)*.27,Math.sin(a*2)*.08,Math.sin(a)*.27);
            draw(SPARK,stack,out,LightTexture.FULL_BRIGHT);stack.popPose();
        }
        stack.popPose();
    }

    @Override public int getViewDistance() { return 32; }

    private static void draw(List<Face> faces,PoseStack stack,VertexConsumer out,int light) {
        var pose=stack.last();
        for(Face f:faces) {
            vertex(out,pose,f.a,f.normal,f.color,0,0,light);
            vertex(out,pose,f.b,f.normal,f.color,1,0,light);
            vertex(out,pose,f.c,f.normal,f.color,1,1,light);
            vertex(out,pose,f.d,f.normal,f.color,0,1,light);
        }
    }
    private static void vertex(VertexConsumer out,PoseStack.Pose pose,Vec3 p,Vec3 n,int color,float u,float v,int light) {
        out.vertex(pose.pose(),(float)p.x,(float)p.y,(float)p.z)
                .color((color>>16)&255,(color>>8)&255,color&255,255).uv(u,v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
    private static Face face(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color) {
        return new Face(a,b,c,d,b.subtract(a).cross(c.subtract(a)).normalize(),color);
    }
    private static List<Face> diamond() {
        List<Face> faces=new ArrayList<>();
        Vec3 top=new Vec3(0,.225,0),bottom=new Vec3(0,-.225,0);
        Vec3[] rim={new Vec3(.145,0,0),new Vec3(0,0,.145),new Vec3(-.145,0,0),new Vec3(0,0,-.145)};
        for(int i=0;i<4;i++) {
            Vec3 a=rim[i],b=rim[(i+1)%4];
            faces.add(face(top,b,a,a,i%2==0?0xA4EFFF:0x529BCB));
            faces.add(face(bottom,a,b,b,i%2==0?0x297FB0:0x77CFE7));
        }
        return List.copyOf(faces);
    }
    private static List<Face> cage() {
        List<Face> faces=new ArrayList<>();
        double r=.205,w=.010;
        for(double a:new double[]{-r,r}) for(double b:new double[]{-r,r}) {
            faces.addAll(cube(a-w,b-w,-r-w,a+w,b+w,r+w,0x537C91));
            faces.addAll(cube(a-w,-r-w,b-w,a+w,r+w,b+w,0x6E9CB0));
            faces.addAll(cube(-r-w,a-w,b-w,r+w,a+w,b+w,0x496E86));
        }
        return List.copyOf(faces);
    }
    private static List<Face> cube(double x0,double y0,double z0,double x1,double y1,double z1,int color) {
        Vec3 a=new Vec3(x0,y0,z0),b=new Vec3(x1,y0,z0),c=new Vec3(x1,y1,z0),d=new Vec3(x0,y1,z0);
        Vec3 e=new Vec3(x0,y0,z1),f=new Vec3(x1,y0,z1),g=new Vec3(x1,y1,z1),h=new Vec3(x0,y1,z1);
        return List.of(face(a,d,c,b,color),face(f,g,h,e,color),face(e,h,d,a,color),
                face(b,c,g,f,color),face(d,h,g,c,color),face(e,a,b,f,color));
    }
}
