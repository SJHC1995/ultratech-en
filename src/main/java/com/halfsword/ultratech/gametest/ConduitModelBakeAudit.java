package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.client.ConduitBundleModel;
import com.halfsword.ultratech.client.SteelPipeModel;
import com.halfsword.ultratech.util.SteelPipeGeometry;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import com.halfsword.ultratech.util.ConduitVisualState;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Transformation;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;

/** Opt-in DataGen mesh test: transformed Forge bootstrap, no game client or GL context. */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = "ultratech",
        bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD,
        value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class ConduitModelBakeAudit {
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void gather(net.minecraftforge.data.event.GatherDataEvent event) {
        if (!Boolean.getBoolean("ultratech.conduitModelAudit")) return;
        event.getGenerator().addProvider(event.includeClient(), new net.minecraft.data.DataProvider() {
            public String getName() { return "UltraTech conduit model audit"; }
            public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput output) {
                audit();
                return java.util.concurrent.CompletableFuture.completedFuture(null);
            }
        });
    }

    // Without machine seats only the eight edges at each connected block boundary may be open.
    private static void checkCasting(SteelPipeGeometry.Key key, ConduitBundleGeometry.Geometry geometry) {
        record Edge(Vec3 from, Vec3 to) {}
        var edges = new HashSet<Edge>();
        for (var face : geometry.meshFaces()) {
            for (int i = 0; i < 4; i++) {
                var edge = new Edge(face.vertices().get(i), face.vertices().get((i + 1) & 3));
                if (!edges.add(edge)) throw new AssertionError("Duplicate casting edge " + key + edge);
            }
        }
        for (Direction d : Direction.values()) {
            if ((key.links() & ConduitVisualState.bit(d)) == 0) continue;
            var axis = Vec3.atLowerCornerOf(d.getNormal());
            int before = edges.size();
            edges.removeIf(e -> e.from().subtract(8, 8, 8).dot(axis) == 8
                    && e.to().subtract(8, 8, 8).dot(axis) == 8);
            if (before - edges.size() != 8) throw new AssertionError("Bad casting outlet " + d + key);
        }
        for (var edge : edges) {
            if (!edges.contains(new Edge(edge.to(), edge.from()))) {
                throw new AssertionError("Open casting seam " + key + edge);
            }
        }
    }

    private static void audit() {
        ResourceLocation id = new ResourceLocation("ultratech", "model_audit");
        try (SpriteContents contents = new SpriteContents(id, new FrameSize(16,16),
                new NativeImage(16,16,true), AnimationMetadataSection.EMPTY)) {
            TextureAtlasSprite sprite = new AuditSprite(contents);
            var model = new ConduitBundleModel.Unbaked().bake(new Context(), null, material -> sprite,
                    BlockModelRotation.X0_Y0, ItemOverrides.EMPTY, id);
            var steel = new SteelPipeModel.Unbaked().bake(new Context(), null, material -> sprite,
                    BlockModelRotation.X0_Y0, ItemOverrides.EMPTY, id);
            int profiles = 0;
            // Exclude tint and sprite identity so a palette pass can be compared across runs.
            var fingerprint = com.google.common.hash.Hashing.sha256().newHasher();
            var random = RandomSource.create(0);
            // Each side is closed, pipe-to-pipe or seated: 3^6 distinct profiles.
            for (int links=0; links<64; links++) for (int seats=0; seats<64; seats++) {
                if ((seats & ~links) != 0) continue;
                var key = new SteelPipeGeometry.Key(links,seats);
                var geometry = SteelPipeGeometry.get(key);
                if (seats == 0 && Integer.bitCount(links) >= 3) checkCasting(key, geometry);
                var data = SteelPipeModel.withProfile(ModelData.EMPTY,key);
                var mesh = steel.getQuads(null,null,random,data,null);
                fingerprint.putInt(links).putInt(seats).putInt(mesh.size());
                var boxes = geometry.shape().toAabbs();
                fingerprint.putInt(boxes.size());
                for (var box : boxes) {
                    fingerprint.putDouble(box.minX).putDouble(box.minY).putDouble(box.minZ)
                            .putDouble(box.maxX).putDouble(box.maxY).putDouble(box.maxZ);
                }
                if (mesh.isEmpty() || mesh.size()!=geometry.faces().size()+geometry.meshFaces().size()
                        || mesh!=steel.getQuads(null,null,random,data,null))
                    throw new AssertionError("Missing or uncached steel geometry: "+key);
                for (var face : geometry.meshFaces()) {
                    var v=face.vertices();
                    if (v.get(1).subtract(v.get(0)).cross(v.get(2).subtract(v.get(0))).dot(face.normal())<=1e-8)
                        throw new AssertionError("Bad pipe winding: "+key);
                }
                int index = 0;
                for (var quad : mesh) {
                    int[] v=quad.getVertices();
                    int stride = v.length / 4;
                    fingerprint.putInt(quad.getDirection().ordinal()).putBoolean(quad.isShade());
                    for (int i = 0; i < v.length; i++) if (i % stride != 3) fingerprint.putInt(v[i]);
                    if (links == (ConduitVisualState.bit(Direction.WEST) | ConduitVisualState.bit(Direction.EAST))
                            && seats == 0) {
                        StringBuilder uv = new StringBuilder();
                        for (int i = 0; i < 4; i++) {
                            uv.append(' ').append(Float.intBitsToFloat(v[i * stride + 4]))
                                    .append('/').append(Float.intBitsToFloat(v[i * stride + 5]));
                        }
                        System.out.println("STEEL_STRAIGHT_QUAD " + index++ + " direction=" + quad.getDirection()
                                + " shade=" + quad.isShade() + " normalizedUV=" + uv);
                    }
                    for (int i=0;i<4;i++) for (int axis=0;axis<3;axis++) {
                        float value=Float.intBitsToFloat(v[i*(v.length/4)+axis]);
                        if (!Float.isFinite(value) || value<0 || value>1)
                            throw new AssertionError("Steel mesh leaves block: "+key);
                    }
                }
                // A smaller neighbor must not expose the sky through a flange.
                for (Direction d : Direction.values()) {
                    if ((seats & ConduitVisualState.bit(d)) == 0) continue;
                    var axis = net.minecraft.world.phys.Vec3.atLowerCornerOf(d.getNormal());
                    long backFaces = geometry.meshFaces().stream()
                            .filter(f -> f.normal().dot(axis) > .999999)
                            .filter(f -> f.vertices().stream().allMatch(v -> {
                                double distance = v.subtract(8, 8, 8).dot(axis);
                                return distance > 7.75 && distance < 8;
                            })).count();
                    if (backFaces != 3) throw new AssertionError("Unsealed steel seat: " + d + " " + key);
                }
                profiles++;
            }
            if (profiles!=729) throw new AssertionError("Incomplete steel pipe sweep");
            System.out.println("STEEL_MESH_AND_SHAPE_SHA256=" + fingerprint.hash());
            System.out.println("STEEL_PIPE_MODEL_AUDIT_PASS profiles="+profiles);
            int cases=0, quads=0;
            var states = new java.util.ArrayList<ConduitVisualState>();
            for(int tier=1;tier<=2;tier++) for(int mask=0;mask<64;mask++) for(int sockets : new int[]{0,mask}) {
                int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[ConduitKind.ELECTRIC.ordinal()]=tier;
                int[] links=new int[8];links[ConduitKind.ELECTRIC.ordinal()]=mask;
                int[] endpoints=new int[8];endpoints[ConduitKind.ELECTRIC.ordinal()]=sockets;
                states.add(new ConduitVisualState(tiers,new int[0],links,endpoints));
            }
            for(int mask=0;mask<64;mask++) for(int sockets:new int[]{0,mask}) {
                int[] tiers=new int[8];Arrays.fill(tiers,-1);
                int[] links=new int[8], endpoints=new int[8];
                for(var kind:new ConduitKind[]{ConduitKind.ELECTRIC,ConduitKind.ITEM,ConduitKind.FLUID,ConduitKind.GAS}) {
                    tiers[kind.ordinal()]=kind==ConduitKind.GAS?2:1;
                    links[kind.ordinal()]=mask;endpoints[kind.ordinal()]=sockets;
                }
                states.add(new ConduitVisualState(tiers,new int[0],links,endpoints));
            }
            states.add(ConduitVisualState.EMPTY);
            for(int mask=0;mask<64;mask++) {
                int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[ConduitKind.ELECTRIC.ordinal()]=1;
                int[] links=new int[8];links[ConduitKind.ELECTRIC.ordinal()]=mask;
                states.add(new ConduitVisualState(tiers,new int[0],links,links,0,0,0,0,mask));
            }
            for(var kind:new ConduitKind[]{ConduitKind.GAS,ConduitKind.FLUID})
            for(int mask=0;mask<64;mask++) for(int offset:new int[]{0,mask}) {
                int[] tiers=new int[8];Arrays.fill(tiers,-1);tiers[kind.ordinal()]=kind==ConduitKind.GAS?2:1;
                int[] links=new int[8];links[kind.ordinal()]=mask;
                states.add(new ConduitVisualState(tiers,new int[0],links,links,kind==ConduitKind.GAS?offset:0,
                        kind==ConduitKind.GAS?mask & ~offset:0,kind==ConduitKind.FLUID?offset:0,
                        kind==ConduitKind.FLUID?mask & ~offset:0));
            }
            for(var state:states) {
                var data=ModelData.builder().with(ConduitVisualState.PROPERTY,state).build();
                var actual=model.getQuads(null,null,RandomSource.create(0),data,null);
                Map<String,Integer> wanted=new HashMap<>(),got=new HashMap<>();
                for(var visible:ConduitBundleGeometry.get(state).faces()) {
                        var part=visible.part();var b=visible.box();var face=visible.direction();
                        double[] box={b.minX/16,b.minY/16,b.minZ/16,b.maxX/16,b.maxY/16,b.maxZ/16};
                        int axis=face.getAxis()==Direction.Axis.X?0:face.getAxis()==Direction.Axis.Y?1:2;
                        if(face.getAxisDirection()==Direction.AxisDirection.POSITIVE) box[axis]=box[axis+3];
                        else box[axis+3]=box[axis];
                        wanted.merge(key(face,box,abgr(part.color())),1,Integer::sum);
                }
                for(var face:ConduitBundleGeometry.get(state).meshFaces()) {
                    double[] box={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,
                            Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY};
                    for(var vertex:face.vertices()) {
                        double[] values={vertex.x/16,vertex.y/16,vertex.z/16};
                        for(int axis=0;axis<3;axis++){box[axis]=Math.min(box[axis],values[axis]);box[axis+3]=Math.max(box[axis+3],values[axis]);}
                    }
                    wanted.merge(key(Direction.getNearest((float)face.normal().x,(float)face.normal().y,(float)face.normal().z),
                            box,abgr(face.color())),1,Integer::sum);
                }
                for(var quad:actual) {
                    int[] v=quad.getVertices();int stride=v.length/4;
                    double[] box={Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,
                            Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY};
                    for(int i=0;i<4;i++) for(int axis=0;axis<3;axis++) {
                        float n=Float.intBitsToFloat(v[i*stride+axis]);
                        if(!Float.isFinite(n)||n<0||n>1) throw new AssertionError("Invalid baked vertex");
                        box[axis]=Math.min(box[axis],n);box[axis+3]=Math.max(box[axis+3],n);
                    }
                    for(int i=1;i<4;i++) if(v[i*stride+3]!=v[3]) throw new AssertionError("Inconsistent face colors");
                    got.merge(key(quad.getDirection(),box,v[3]),1,Integer::sum);
                }
                if(!wanted.equals(got)) throw new AssertionError("Baked faces differ from physical geometry: "+state.write());
                if(actual!=model.getQuads(null,null,RandomSource.create(0),data,null)) throw new AssertionError("Static quad cache missed");
                for(Direction face:Direction.values()) if(!model.getQuads(null,face,RandomSource.create(0),data,null).isEmpty()) throw new AssertionError("Faces submitted twice");
                cases++;quads+=actual.size();
            }
            System.out.println("CONDUIT_MODEL_AUDIT_PASS cases="+cases+" quads="+quads);
            try {
                ConduitVisualGameTests.writePreview(java.nio.file.Path.of("conduit-preview/geometry.json"));
            } catch (java.io.IOException error) {
                throw new java.io.UncheckedIOException(error);
            }
        }
    }

    private static int abgr(int rgb) { return 0xFF000000|((rgb&255)<<16)|(rgb&0xFF00)|((rgb>>>16)&255); }
    private static String key(Direction face,double[] box,int color) {
        StringBuilder key=new StringBuilder(face.name());
        for(double n:box) key.append('/').append(Math.round(n*256));
        return key.append('/').append(color).toString();
    }
    private static final class AuditSprite extends TextureAtlasSprite {
        private AuditSprite(SpriteContents contents) { super(TextureAtlas.LOCATION_BLOCKS,contents,16,16,0,0); }
    }
    private static final class Context implements IGeometryBakingContext {
        public String getModelName(){return "ultratech:model_audit";}
        public boolean hasMaterial(String name){return true;}
        public Material getMaterial(String name){return new Material(TextureAtlas.LOCATION_BLOCKS,new ResourceLocation("minecraft","block/white_concrete"));}
        public boolean isGui3d(){return true;}
        public boolean useBlockLight(){return true;}
        public boolean useAmbientOcclusion(){return true;}
        public ItemTransforms getTransforms(){return ItemTransforms.NO_TRANSFORMS;}
        public Transformation getRootTransform(){return Transformation.identity();}
        public ResourceLocation getRenderTypeHint(){return null;}
        public boolean isComponentVisible(String component,boolean fallback){return fallback;}
    }
}
