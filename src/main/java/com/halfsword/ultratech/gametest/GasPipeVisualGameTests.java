package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import com.halfsword.ultratech.util.ConduitVisualState;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class GasPipeVisualGameTests {
    private static final BlockPos P=new BlockPos(2,2,2);
    private GasPipeVisualGameTests() {}

    @GameTest(template="inventory_safety",batch="gas_visual")
    public static void gasAllMasksHaveValidMeshAndBounds(GameTestHelper h) {
        for(ConduitKind kind:new ConduitKind[]{ConduitKind.GAS,ConduitKind.FLUID})
        for(int mask=0;mask<64;mask++) for(int offset:new int[]{0,mask}) {
            var state=state(mask,offset,mask & ~offset,kind);
            var geometry=ConduitBundleGeometry.get(state);
            h.assertTrue(!geometry.meshFaces().isEmpty(),"Gas still uses only box faces");
            for(var face:geometry.meshFaces()) {
                h.assertTrue(Math.abs(face.normal().length()-1)<1e-6,"Non-unit mesh normal");
                var a=face.vertices().get(0);var b=face.vertices().get(1);var c=face.vertices().get(2);
                h.assertTrue(b.subtract(a).cross(c.subtract(a)).dot(face.normal())>1e-8,"Inside-out gas face");
                for(Vec3 v:face.vertices()) {
                    h.assertTrue(Double.isFinite(v.x+v.y+v.z)&&v.x>=-1e-6&&v.y>=-1e-6&&v.z>=-1e-6
                            &&v.x<=16+1e-6&&v.y<=16+1e-6&&v.z<=16+1e-6,"Mesh escaped its owning block");
                    h.assertTrue(geometry.parts().stream().anyMatch(p->p.box().inflate(1e-6).contains(v)),
                            "Visible mesh escapes its physical envelope");
                }
            }
        }
        var tee=ConduitBundleGeometry.get(state(ConduitVisualState.bit(Direction.UP)
                |ConduitVisualState.bit(Direction.WEST)|ConduitVisualState.bit(Direction.EAST),0,0));
        h.assertTrue(tee.parts().stream().noneMatch(p->p.box().getXsize()>=7.9&&p.box().getYsize()>=7.9
                &&p.box().getZsize()>=7.9),"Old giant gas hub remains");
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="gas_visual")
    public static void gasMixedSeamsMatchAllSixFaces(GameTestHelper h) {
        for(Direction face:Direction.values()) {
            h.setBlock(P,Blocks.AIR);h.setBlock(P.relative(face),Blocks.AIR);
            var a=bundle(h,P,2);var b=bundle(h,P.relative(face),2);
            h.assertTrue(a.visualState().gasOffsetFaces()==0,"Single-single gas is unnecessarily offset");
            var centered=edge(a.visualState(),face);
            h.assertTrue(Math.abs(centered[0]-6.5)<1e-6&&Math.abs(centered[2]-9.5)<1e-6,
                    "Single gas boundary is not centered with a 3-pixel diameter");
            b.addConduit(ConduitKind.ITEM,ConduitTier.TIERS.get(1));
            h.assertTrue((a.visualState().gasOffsetFaces()&ConduitVisualState.bit(face))!=0,
                    "Mixed-neighbor add did not invalidate the gas adapter");
            double[] left=edge(a.visualState(),face),right=edge(b.visualState(),face.getOpposite());
            for(int i=0;i<4;i++)h.assertTrue(Math.abs(left[i]-right[i])<1e-6,"Mixed edge anchors/profiles disagree");
            h.assertTrue((a.visualState().gasMachineFaces()&ConduitVisualState.bit(face))==0,
                    "Mixed reducer was mislabeled as a machine flange");
            b.setSideMode(face.getOpposite(),SideModeBlockEntity.MODE_DISABLED);
            h.assertTrue((a.visualState().links(ConduitKind.GAS)&ConduitVisualState.bit(face))==0
                    &&a.visualState().gasOffsetFaces()==0,"Closed edge retained its adapter");
            h.setBlock(P.relative(face),Blocks.AIR);
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="gas_visual")
    public static void gasMachineSeatsAndTierJoinsDiffer(GameTestHelper h) {
        for(Direction face:Direction.values()) {
            h.setBlock(P,Blocks.AIR);h.setBlock(P.relative(face),Blocks.AIR);
            var a=bundle(h,P,2);
            h.setBlock(P.relative(face),ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("water_electrolyzer").get());
            ((IndustrialProcessMachineBlockEntity)h.getBlockEntity(P.relative(face))).onLoad();
            a.refreshVisualState();
            h.assertTrue((a.visualState().gasMachineFaces()&ConduitVisualState.bit(face))!=0,"Missing external machine seat");
            var seat=edge(a.visualState(),face);
            h.assertTrue(Math.abs(seat[0]-5.5)<1e-6&&Math.abs(seat[1]-5.5)<1e-6
                    &&Math.abs(seat[2]-10.5)<1e-6&&Math.abs(seat[3]-10.5)<1e-6,
                    "Machine flange does not land centered on the boundary plane");
            h.setBlock(P.relative(face),Blocks.AIR);
            bundle(h,P.relative(face),3);
            a.refreshVisualState();
            h.assertTrue(a.visualState().gasMachineFaces()==0&&a.visualState().gasOffsetFaces()==0,
                    "A tier join received a phantom machine flange or lane jog");
            h.setBlock(P.relative(face),Blocks.AIR);
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="gas_visual")
    public static void fluidMixedSeamsAndSeatsAllSixFaces(GameTestHelper h) {
        for(Direction face:Direction.values()) {
            h.setBlock(P,Blocks.AIR);h.setBlock(P.relative(face),Blocks.AIR);
            var a=bundle(h,P,1,ConduitKind.FLUID);var b=bundle(h,P.relative(face),1,ConduitKind.FLUID);
            b.addConduit(ConduitKind.ELECTRIC,ConduitTier.TIERS.get(1));
            h.assertTrue((a.visualState().pipeOffsetFaces(ConduitKind.FLUID)&ConduitVisualState.bit(face))!=0,
                    "Fluid peer did not get its own mixed-lane adapter");
            var first=edge(a.visualState(),face,ConduitKind.FLUID);
            var second=edge(b.visualState(),face.getOpposite(),ConduitKind.FLUID);
            for(int i=0;i<4;i++)h.assertTrue(Math.abs(first[i]-second[i])<1e-6,"Fluid lane seam is not continuous");
            h.assertTrue(a.visualState().equals(ConduitVisualState.read(a.visualState().write())),"Fluid metadata did not round-trip");
            h.setBlock(P.relative(face),Blocks.AIR);
            h.setBlock(P.relative(face),ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("water_electrolyzer").get());
            ((IndustrialProcessMachineBlockEntity)h.getBlockEntity(P.relative(face))).onLoad();a.refreshVisualState();
            h.assertTrue((a.visualState().pipeMachineFaces(ConduitKind.FLUID)&ConduitVisualState.bit(face))!=0
                    &&a.visualState().pipeOffsetFaces(ConduitKind.FLUID)==0,"Fluid external seat retained mixed-neighbor state");
            var seat=edge(a.visualState(),face,ConduitKind.FLUID);
            for(int i=0;i<4;i++)h.assertTrue(Math.abs(seat[i]-(i<2?5.5:10.5))<1e-6,"Fluid flange is off-center");
            h.setBlock(P.relative(face),Blocks.AIR);
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="gas_visual")
    public static void gasRenderMetadataRoundTripsAndCaches(GameTestHelper h) {
        var a=state(63,0,0);var b=state(63,1,2);var c=state(63,0,2);
        h.assertTrue(!a.equals(b)&&!a.equals(c)&&!b.equals(c),"Gas metadata is absent from the render key");
        h.assertTrue(b.equals(ConduitVisualState.read(b.write()))&&b.hashCode()==ConduitVisualState.read(b.write()).hashCode(),
                "Gas render packet round-trip changed its cache key");
        h.assertTrue(ConduitBundleGeometry.get(a)==ConduitBundleGeometry.get(ConduitVisualState.read(a.write())),"Static gas cache missed");
        var closed=new ConduitVisualState(new int[]{-1,-1,-1,-1,-1,-1,2,-1},new int[6],
                new int[]{0,0,0,0,0,0,63,0},new int[]{0,0,0,0,0,0,63,0},63,63);
        h.assertTrue(closed.gasOffsetFaces()==0&&closed.gasMachineFaces()==0,"Disabled faces leaked render metadata");
        h.succeed();
    }

    private static ConduitVisualState state(int mask,int offset,int machine) {
        return state(mask,offset,machine,ConduitKind.GAS);
    }
    private static ConduitVisualState state(int mask,int offset,int machine,ConduitKind kind) {
        int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[kind.ordinal()]=kind==ConduitKind.GAS?2:1;
        int[] links=new int[8];links[kind.ordinal()]=mask;
        return new ConduitVisualState(tiers,new int[0],links,links,kind==ConduitKind.GAS?offset:0,
                kind==ConduitKind.GAS?machine:0,kind==ConduitKind.FLUID?offset:0,kind==ConduitKind.FLUID?machine:0);
    }
    private static ConduitBundleBlockEntity bundle(GameTestHelper h,BlockPos p,int tier) {
        return bundle(h,p,tier,ConduitKind.GAS);
    }
    private static ConduitBundleBlockEntity bundle(GameTestHelper h,BlockPos p,int tier,ConduitKind kind) {
        h.setBlock(p,ModBlocks.CONDUIT_BUNDLE.get());
        var b=(ConduitBundleBlockEntity)h.getBlockEntity(p);
        h.assertTrue(b.addConduit(kind,ConduitTier.TIERS.get(tier)),"Could not prepare pipe bundle");
        return b;
    }
    static double[] edge(ConduitVisualState s,Direction face) {
        return edge(s,face,ConduitKind.GAS);
    }
    static double[] edge(ConduitVisualState s,Direction face,ConduitKind kind) {
        double[] r={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY};
        int axis=face.getAxis()==Direction.Axis.X?0:face.getAxis()==Direction.Axis.Y?1:2;
        boolean negative=face.getAxisDirection()==Direction.AxisDirection.NEGATIVE;
        for(var p:ConduitBundleGeometry.get(s).parts()) {
            if(p.kind()!=kind)continue;
            AABB box=p.box();double[] low={box.minX,box.minY,box.minZ},high={box.maxX,box.maxY,box.maxZ};
            if(Math.abs((negative?low[axis]:high[axis])-(negative?0:16))>1e-6)continue;
            int u=axis==0?2:0,v=axis==1?2:1;
            r[0]=Math.min(r[0],low[u]);r[1]=Math.min(r[1],low[v]);r[2]=Math.max(r[2],high[u]);r[3]=Math.max(r[3],high[v]);
        }
        return r;
    }
}
