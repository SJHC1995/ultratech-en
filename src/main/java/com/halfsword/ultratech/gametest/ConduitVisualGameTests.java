package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.content.ConduitTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import com.halfsword.ultratech.util.ConduitVisualState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;

/** Dedicated-server contracts for snapshot/geometry. Does not load client renderer classes. */
@net.minecraftforge.gametest.GameTestHolder(UltraTech.MODID)
@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ConduitVisualGameTests {
    private static final BlockPos POS = new BlockPos(2,2,2);
    private static final ConduitKind E = ConduitKind.ELECTRIC;

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void allSixtyFourMasksShareExactShapeAndPartBounds(GameTestHelper h) {
        for (int mask=0;mask<64;mask++) {
            var geometry = ConduitBundleGeometry.get(state(1, mask, 0, E));
            var expected = Shapes.empty();
            for (var part : geometry.parts()) {
                AABB b = part.box();
                h.assertTrue(b.minX>=0 && b.minY>=0 && b.minZ>=0 && b.maxX<=16 && b.maxY<=16 && b.maxZ<=16, "Part escapes block bounds");
                h.assertTrue(b.getXsize()>0 && b.getYsize()>0 && b.getZsize()>0, "Degenerate model part");
                expected = Shapes.joinUnoptimized(expected, net.minecraft.world.level.block.Block.box(b.minX,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ),BooleanOp.OR);
            }
            h.assertTrue(!Shapes.joinIsNotEmpty(expected,geometry.shape(),BooleanOp.NOT_SAME), "Render geometry and collision differ: "+mask);
        }
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void straightElectricCableHasNoOversizedCenter(GameTestHelper h) {
        var geometry=ConduitBundleGeometry.get(state(1,bit(Direction.WEST)|bit(Direction.EAST),0,E));
        h.assertTrue(geometry.parts().stream().allMatch(p->p.box().minX==0 && p.box().maxX==16),
                "Straight cable grew a repeated central coupling or discontinuous rail");
        h.assertTrue(geometry.parts().size()==1 && geometry.meshFaces().size()==8,
                "Straight copper lost its single swept envelope/eight-sided profile");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void steelChangesPhysicalJacketWithoutChangingTransportTier(GameTestHelper h) {
        int mask=bit(Direction.NORTH)|bit(Direction.SOUTH);
        var copper=ConduitBundleGeometry.get(state(1,mask,0,E));
        var steel=ConduitBundleGeometry.get(state(2,mask,0,E));
        h.assertTrue(steel.shape().bounds().getXsize()>copper.shape().bounds().getXsize(), "Tier changed only hue, not jacket geometry");
        h.assertTrue(steel.parts().stream().filter(p->p.surface()==ConduitBundleGeometry.Surface.METAL).count()
                >copper.parts().stream().filter(p->p.surface()==ConduitBundleGeometry.Surface.METAL).count(),"Steel lacks distinct protective rails");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void socketCollarsExistOnlyAtActualInterfaces(GameTestHelper h) {
        int mask=bit(Direction.WEST)|bit(Direction.EAST);
        var plain=ConduitBundleGeometry.get(state(1,mask,0,E));
        var socket=ConduitBundleGeometry.get(state(1,mask,bit(Direction.EAST),E));
        h.assertTrue(socket.parts().size()>plain.parts().size(), "A socket lacks its layered collar/contact");
        h.assertTrue(socket.parts().stream().anyMatch(p -> p.surface()==ConduitBundleGeometry.Surface.CONTACT), "No functional contact surface");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void everyFourKindCombinationHasDisjointStraightLanes(GameTestHelper h) {
        var kinds=ConduitKind.values();
        int checked=0;
        for(int a=0;a<kinds.length;a++) for(int b=a+1;b<kinds.length;b++)
            for(int c=b+1;c<kinds.length;c++) for(int d=c+1;d<kinds.length;d++) {
                for(Direction.Axis axis:Direction.Axis.values()) {
                    int mask=bit(Direction.get(Direction.AxisDirection.NEGATIVE,axis))|bit(Direction.get(Direction.AxisDirection.POSITIVE,axis));
                    var parts=ConduitBundleGeometry.get(validState(mask,kinds[a],kinds[b],kinds[c],kinds[d])).parts();
                    for(var first:parts) for(var second:parts) {
                        if(first.kind()!=second.kind()) h.assertTrue(!first.box().intersects(second.box()), "Distinct conduit lanes overlap");
                    }
                    checked++;
                }
            }
        h.assertTrue(checked==210,"Missing mixed-lane combinations");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void kindOrderDoesNotMoveLanesAndPeerPortsStayAligned(GameTestHelper h) {
        ConduitKind[] kinds={E,ConduitKind.ITEM,ConduitKind.FLUID,ConduitKind.GAS};
        var forward=validState(63,kinds);
        var reverse=validState(63,ConduitKind.GAS,ConduitKind.FLUID,ConduitKind.ITEM,E);
        h.assertTrue(forward.equals(reverse),"Insertion order changed snapshot identity");
        h.assertTrue(ConduitBundleGeometry.get(forward)==ConduitBundleGeometry.get(reverse),"Equivalent snapshots missed the geometry cache");
        for(ConduitKind kind:kinds) {
            for(Direction.Axis axis:Direction.Axis.values()) {
                if (kind == ConduitKind.GAS || kind == ConduitKind.FLUID) {
                    Direction positive=Direction.get(Direction.AxisDirection.POSITIVE,axis);
                    CompoundTag adapted=validState(bit(positive),kind).write();
                    adapted.putInt(kind==ConduitKind.GAS?"visual_gas_offset_faces":"visual_fluid_offset_faces",bit(positive));
                    var first=GasPipeVisualGameTests.edge(ConduitVisualState.read(adapted),positive,kind);
                    var second=GasPipeVisualGameTests.edge(validState(bit(positive.getOpposite()),kinds),positive.getOpposite(),kind);
                    for(int i=0;i<4;i++)h.assertTrue(Math.abs(first[i]-second[i])<1e-6,
                            "Neighbor-aware gas adapter missed the existing mixed lane");
                    continue;
                }
                var one=ConduitBundleGeometry.get(validState(bit(Direction.get(Direction.AxisDirection.POSITIVE,axis)),kind)).parts();
                var mixed=ConduitBundleGeometry.get(validState(bit(Direction.get(Direction.AxisDirection.NEGATIVE,axis)),kinds)).parts();
                AABB a=jacketBounds(one,kind),b=jacketBounds(mixed,kind);
                var first=section(a,axis);var second=section(b,axis);
                h.assertTrue(first.get(0)+first.get(1)==second.get(0)+second.get(1)
                        && first.get(2)+first.get(3)==second.get(2)+second.get(3),"Different peer contents moved a face port: "+kind+axis);
            }
        }
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void snapshotIsDefensiveAndSanitizesMalformedArrays(GameTestHelper h) {
        int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[E.ordinal()]=1;
        int[] links=new int[8];links[E.ordinal()]=255;
        var snapshot=new ConduitVisualState(tiers,new int[0],links,links);
        tiers[E.ordinal()]=7;links[E.ordinal()]=0;
        h.assertTrue(snapshot.tier(E)==1 && snapshot.links(E)==63,"Caller arrays mutated immutable state");
        CompoundTag tag=snapshot.write();tag.putIntArray("conduit_tiers",new int[0]);
        h.assertTrue(snapshot.tier(E)==1,"Exported tag mutated the cached state");
        h.assertTrue(ConduitVisualState.read(snapshot.write()).equals(snapshot),"Snapshot round trip differs");
        var corrupt=ConduitVisualState.read(tag);
        h.assertTrue(corrupt.count()==0,"Malformed snapshot invented valid installed conduits");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void initialAndDeltaPacketsCarryNoTransportCounters(GameTestHelper h) {
        var bundle=bundle(h,POS,1);
        CompoundTag before=bundle.saveWithoutMetadata().copy();
        CompoundTag tag=bundle.getUpdateTag();
        h.assertTrue(tag.getAllKeys().equals(java.util.Set.of("conduit_tiers","side_modes","visual_links","visual_endpoints",
                "visual_gas_offset_faces","visual_gas_machine_faces","visual_fluid_offset_faces","visual_fluid_machine_faces",
                "visual_electric_machine_faces")),
                "Render packet leaks unrelated saved state");
        var copy=new ConduitBundleBlockEntity(BlockPos.ZERO,bundle.getBlockState());
        copy.handleUpdateTag(tag);
        h.assertTrue(copy.visualState().equals(bundle.visualState()),"Initial snapshot differs from server state");
        bundle.setSideMode(Direction.NORTH,SideModeBlockEntity.MODE_DISABLED);
        var packet=bundle.getUpdatePacket();copy.onDataPacket(null,packet);
        h.assertTrue(copy.visualState().equals(bundle.visualState()),"Delta packet differs from server state");
        h.assertTrue(copy.getModelData().get(ConduitVisualState.PROPERTY).equals(copy.visualState()),"Model data did not receive the delta");
        var unchanged = copy.getModelData();
        copy.onDataPacket(null,packet);
        h.assertTrue(copy.getModelData()==unchanged,"An identical snapshot rebuilt model data");
        h.assertTrue(before.getIntArray("item_remainders").length==bundle.saveWithoutMetadata().getIntArray("item_remainders").length,"Render packet changed saved timer layout");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void neighborOppositeModesAndTierCouplingUpdateSnapshots(GameTestHelper h) {
        var a=bundle(h,POS,1);var b=bundle(h,POS.east(),1);
        a.refreshVisualState();
        h.assertTrue((a.visualState().links(E)&bit(Direction.EAST))!=0,"Bundle link absent from render state");
        h.assertTrue(a.visualState().endpoints(E)==0,"Equal-tier straight join grew a socket");
        b.setSideMode(Direction.WEST,SideModeBlockEntity.MODE_DISABLED);
        h.assertTrue((a.visualState().links(E)&bit(Direction.EAST))==0,"Disabled opposite face still draws an arm");
        b.setSideMode(Direction.WEST,SideModeBlockEntity.MODE_BOTH);
        b.addConduit(E,ConduitTier.TIERS.get(2));
        h.assertTrue((a.visualState().endpoints(E)&bit(Direction.EAST))!=0,"Tier transition lacks a coupling");
        h.assertTrue((b.visualState().endpoints(E)&bit(Direction.WEST))!=0,"Tier coupling is not symmetric");
        h.setBlock(POS.east(),Blocks.AIR);
        h.assertTrue((a.visualState().links(E)&bit(Direction.EAST))==0,"Removed neighbor left a stale visible arm");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void transferTicksDoNotReplaceStaticModelData(GameTestHelper h) {
        var bundle=bundle(h,POS,1);
        h.setBlock(POS.west(),ModBlocks.CREATIVE_ENERGY_CORE.get());
        bundle.refreshVisualState();
        var model=bundle.getModelData();var visual=bundle.visualState();
        for(int i=0;i<25;i++) ConduitBundleBlockEntity.serverTick(h.getLevel(),bundle.getBlockPos(),bundle.getBlockState(),bundle);
        h.assertTrue(bundle.getModelData()==model && bundle.visualState()==visual,"Ordinary transfer polling rebuilt immutable model data");
        h.assertTrue(!bundle.refreshVisualState(),"Unchanged static state reports a new snapshot");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void actualSelectionAndCollisionUseTheSameGeometry(GameTestHelper h) {
        var bundle=bundle(h,POS,2);
        h.setBlock(POS.north(),ModBlocks.CREATIVE_ENERGY_CORE.get());
        bundle.refreshVisualState();
        var state=bundle.getBlockState();
        var shape=state.getShape(h.getLevel(),bundle.getBlockPos(),CollisionContext.empty());
        var collision=state.getCollisionShape(h.getLevel(),bundle.getBlockPos(),CollisionContext.empty());
        h.assertTrue(shape==collision && shape==ConduitBundleGeometry.get(bundle.visualState()).shape(),"Selection/collision use a different source from the mesh");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void compactBundleTransitionGetsAnArmorReducer(GameTestHelper h) {
        var armored=bundle(h,POS,1);var compact=bundle(h,POS.east(),1);
        compact.addConduit(ConduitKind.ITEM,ConduitTier.TIERS.get(1));
        h.assertTrue((armored.visualState().endpoints(E)&bit(Direction.EAST))!=0,"Armored-to-compact transition lacks a reducer");
        h.assertTrue((compact.visualState().endpoints(E)&bit(Direction.WEST))!=0,"Compact reducer is asymmetric");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void boundedCacheCannotGrowPerWorldPosition(GameTestHelper h) {
        for(int i=0;i<600;i++) {
            int[] modes={i%4,(i/4)%4,(i/16)%4,(i/64)%4,(i/256)%4,3};
            int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[E.ordinal()]=1;
            int[] links=new int[8];links[E.ordinal()]=63;
            ConduitBundleGeometry.get(new ConduitVisualState(tiers,modes,links,new int[8]));
        }
        h.assertTrue(ConduitBundleGeometry.cachedStates()<=ConduitBundleGeometry.CACHE_LIMIT,"Geometry cache grows without a bound");
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void exposedFaceCentersMatchThePhysicalUnion(GameTestHelper h) {
        for(int mask=0;mask<64;mask++) for(int tier:new int[]{1,2}) {
            var geometry=ConduitBundleGeometry.get(state(tier,mask,mask,E));
            for(var face:geometry.faces()) {
                var b=face.box();double x=(b.minX+b.maxX)/2,y=(b.minY+b.maxY)/2,z=(b.minZ+b.maxZ)/2;
                var d=face.direction();double e=1e-5;
                boolean inside=inParts(geometry.parts(),x-d.getStepX()*e,y-d.getStepY()*e,z-d.getStepZ()*e);
                boolean outside=inParts(geometry.parts(),x+d.getStepX()*e,y+d.getStepY()*e,z+d.getStepZ()*e);
                h.assertTrue(inside && !outside,"Rendered an internal or detached surface: "+face);
            }
        }
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void detailedMixedLanesRemainDisjointAcrossValidElectricTiers(GameTestHelper h) {
        for(var tier:ConduitTier.TIERS) {
            if(!E.isAvailableFor(tier)) continue;
            var base=validState(bit(Direction.WEST)|bit(Direction.EAST),E,ConduitKind.ITEM,ConduitKind.FLUID,ConduitKind.GAS).write();
            int[] tiers=base.getIntArray("conduit_tiers");tiers[E.ordinal()]=ConduitTier.TIERS.indexOf(tier);base.putIntArray("conduit_tiers",tiers);
            int[] sockets=base.getIntArray("visual_links");base.putIntArray("visual_endpoints",sockets);
            var parts=ConduitBundleGeometry.get(ConduitVisualState.read(base)).parts();
            for(var a:parts) for(var b:parts) if(a.kind()!=null && b.kind()!=null && a.kind()!=b.kind())
                h.assertTrue(!a.box().intersects(b.box()),"Armoring or socket overlaps another lane: "+tier.id());
        }
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void straightRunsHaveABoundedVisibleFaceBudget(GameTestHelper h) {
        for(int tier:new int[]{1,2}) {
            var geometry=ConduitBundleGeometry.get(state(tier,bit(Direction.WEST)|bit(Direction.EAST),0,E));
            h.assertTrue(geometry.faces().size()+geometry.meshFaces().size()<=80,"Simple cable mesh exceeded its detail budget");
        }
        h.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void socketHasASeparateRecessAndCopperContact(GameTestHelper h) {
        var geometry=ConduitBundleGeometry.get(state(1,bit(Direction.WEST),bit(Direction.WEST),E));
        var contacts=geometry.parts().stream().filter(p->p.surface()==ConduitBundleGeometry.Surface.CONTACT).toList();
        h.assertTrue(contacts.size()==1,"Socket did not isolate its copper contact");
        h.assertTrue(contacts.get(0).box().getYsize()<geometry.shape().bounds().getYsize()*.6,"Contact fills the whole gland instead of a dielectric recess");
        h.succeed();
    }

    private static boolean inParts(List<ConduitBundleGeometry.Part> parts,double x,double y,double z) {
        return parts.stream().anyMatch(p->p.box().contains(x,y,z));
    }

    @GameTest(template = "inventory_safety", batch = "conduit_visual")
    public static void exportCodeGeometryForOfflineInspection(GameTestHelper h) throws java.io.IOException {
        writePreview(java.nio.file.Path.of("conduit-preview/geometry.json"));
        h.succeed();
    }

    public static void writePreview(java.nio.file.Path path) throws java.io.IOException {
        var rows=new com.google.gson.JsonArray();
        addPreview(rows,"Copper straight",state(1,bit(Direction.WEST)|bit(Direction.EAST),0,E));
        addPreview(rows,"Steel straight",state(2,bit(Direction.WEST)|bit(Direction.EAST),0,E));
        addPreview(rows,"Copper elbow",state(1,bit(Direction.NORTH)|bit(Direction.EAST),0,E));
        addPreview(rows,"Steel T junction",state(2,bit(Direction.NORTH)|bit(Direction.EAST)|bit(Direction.WEST),0,E));
        addPreview(rows,"Socket",state(2,bit(Direction.NORTH),bit(Direction.NORTH),E));
        addPreview(rows,"Mixed straight",validState(bit(Direction.WEST)|bit(Direction.EAST),E,ConduitKind.ITEM,ConduitKind.FLUID,ConduitKind.GAS));
        addPreview(rows,"Mixed junction",validState(bit(Direction.NORTH)|bit(Direction.EAST)|bit(Direction.WEST),E,ConduitKind.ITEM,ConduitKind.FLUID,ConduitKind.GAS));
        addPreview(rows,"Empty clip",ConduitVisualState.EMPTY);
        java.nio.file.Files.createDirectories(path.getParent());
        java.nio.file.Files.writeString(path,new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows),java.nio.charset.StandardCharsets.US_ASCII);
    }

    private static void addPreview(com.google.gson.JsonArray rows,String name,ConduitVisualState state) {
        var row=new com.google.gson.JsonObject();row.addProperty("name",name);
        var parts=new com.google.gson.JsonArray();
        for(var p:ConduitBundleGeometry.get(state).parts()) {
            var part=new com.google.gson.JsonObject();part.addProperty("color",p.color());part.addProperty("open",p.openFaces());
            var box=new com.google.gson.JsonArray();for(double n:new double[]{p.box().minX,p.box().minY,p.box().minZ,p.box().maxX,p.box().maxY,p.box().maxZ})box.add(n);
            part.addProperty("surface",p.surface().name().toLowerCase(java.util.Locale.ROOT));
            part.add("box",box);parts.add(part);
        }
        row.add("parts",parts);rows.add(row);
        var faces=new com.google.gson.JsonArray();
        for(var f:ConduitBundleGeometry.get(state).faces()) {
            var face=new com.google.gson.JsonObject();face.addProperty("color",f.part().color());
            face.addProperty("surface",f.part().surface().name().toLowerCase(java.util.Locale.ROOT));
            face.addProperty("direction",f.direction().ordinal());
            var box=new com.google.gson.JsonArray();
            for(double n:new double[]{f.box().minX,f.box().minY,f.box().minZ,f.box().maxX,f.box().maxY,f.box().maxZ})box.add(n);
            face.add("box",box);faces.add(face);
        }
        row.add("faces",faces);
    }

    private static int bit(Direction d){return ConduitVisualState.bit(d);}
    private static ConduitVisualState state(int tier,int mask,int endpoints,ConduitKind kind) {
        int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[kind.ordinal()]=tier;
        int[] links=new int[8];links[kind.ordinal()]=mask;int[] sockets=new int[8];sockets[kind.ordinal()]=endpoints;
        return new ConduitVisualState(tiers,new int[0],links,sockets);
    }
    private static ConduitVisualState validState(int mask,ConduitKind... kinds) {
        int[] tiers=new int[8];Arrays.fill(tiers,-1);int[] links=new int[8];
        for(var kind:kinds) {tiers[kind.ordinal()]=ConduitTier.TIERS.indexOf(ConduitTier.TIERS.stream().filter(kind::isAvailableFor).filter(t->t.stage()>=4).findFirst().orElseThrow());links[kind.ordinal()]=mask;}
        return new ConduitVisualState(tiers,new int[0],links,new int[8]);
    }
    private static List<Double> section(AABB b,Direction.Axis axis) {
        return switch(axis) {case X->List.of(b.minY,b.maxY,b.minZ,b.maxZ);case Y->List.of(b.minX,b.maxX,b.minZ,b.maxZ);case Z->List.of(b.minX,b.maxX,b.minY,b.maxY);};
    }
    private static AABB jacketBounds(List<ConduitBundleGeometry.Part> parts,ConduitKind kind) {
        AABB result=null;
        for(var p:parts) if(p.kind()==kind && (p.surface()==ConduitBundleGeometry.Surface.JACKET
                ||p.surface()==ConduitBundleGeometry.Surface.COPPER_ART)) {
            AABB b=p.box();
            result=result==null?b:new AABB(Math.min(result.minX,b.minX),Math.min(result.minY,b.minY),Math.min(result.minZ,b.minZ),
                    Math.max(result.maxX,b.maxX),Math.max(result.maxY,b.maxY),Math.max(result.maxZ,b.maxZ));
        }
        if(result==null) throw new IllegalStateException("Missing conduit jacket");
        return result;
    }
    private static ConduitBundleBlockEntity bundle(GameTestHelper h,BlockPos pos,int tier) {
        h.setBlock(pos,ModBlocks.CONDUIT_BUNDLE.get());
        var b=(ConduitBundleBlockEntity)h.getBlockEntity(pos);h.assertTrue(b.addConduit(E,ConduitTier.TIERS.get(tier)),"Fixture install failed");return b;
    }
}
