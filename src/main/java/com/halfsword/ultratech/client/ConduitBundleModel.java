package com.halfsword.ultratech.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.util.ConduitBundleGeometry;
import com.halfsword.ultratech.util.ConduitVisualState;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/** Static chunk mesh, not a per-tick block entity renderer. Caches die with the baked model. */
@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ConduitBundleModel extends BakedModelWrapper<BakedModel> {
    private static final int CACHE_LIMIT = 128;
    private final Map<ConduitVisualState, List<BakedQuad>> quads = new LinkedHashMap<>(16, .75F, true);
    private final Map<ConduitBundleGeometry.Surface, TextureAtlasSprite> sprites;
    private final ModelState transform;
    private final ResourceLocation modelId;
    private final ConduitVisualState fixedVisual;

    private ConduitBundleModel(BakedModel base, Map<ConduitBundleGeometry.Surface, TextureAtlasSprite> sprites,
                               ModelState transform, ResourceLocation modelId, boolean copperItem) {
        super(base);
        this.sprites = sprites;
        this.transform = transform;
        this.modelId = modelId;
        if(copperItem) {
            int[] tiers=new int[8];java.util.Arrays.fill(tiers,-1);
            int index=com.halfsword.ultratech.content.ConduitKind.ELECTRIC.ordinal();tiers[index]=1;
            int[] links=new int[8];links[index]=ConduitVisualState.bit(Direction.NORTH)|ConduitVisualState.bit(Direction.SOUTH);
            int[] sockets=new int[8];sockets[index]=ConduitVisualState.bit(Direction.SOUTH);
            fixedVisual=new ConduitVisualState(tiers,new int[0],links,sockets,0,0,0,0,sockets[index]);
        } else fixedVisual=null;
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterGeometryLoaders event) {
        event.register("conduit_bundle", new Loader());
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType type) {
        if (side != null || type != null && type != RenderType.solid()) return List.of();
        ConduitVisualState visual = fixedVisual==null?data.get(ConduitVisualState.PROPERTY):fixedVisual;
        return mesh(visual == null ? ConduitVisualState.EMPTY : visual);
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) { return List.of(this); }

    @Override
    public BakedModel applyTransform(net.minecraft.world.item.ItemDisplayContext context,
                                     com.mojang.blaze3d.vertex.PoseStack pose, boolean leftHand) {
        getTransforms().getTransform(context).apply(leftHand, pose);
        return this;
    }

    private synchronized List<BakedQuad> mesh(ConduitVisualState visual) {
        List<BakedQuad> cached = quads.get(visual);
        if (cached != null) return cached;
        cached = bakeGeometry(ConduitBundleGeometry.get(visual), sprites, transform, modelId);
        quads.put(visual, cached);
        if (quads.size() > CACHE_LIMIT) quads.remove(quads.keySet().iterator().next());
        return cached;
    }

    static List<BakedQuad> bakeGeometry(ConduitBundleGeometry.Geometry geometry,
            Map<ConduitBundleGeometry.Surface, TextureAtlasSprite> sprites, ModelState transform,
            ResourceLocation modelId) {
        java.util.ArrayList<BakedQuad> result = new java.util.ArrayList<>();
        FaceBakery bakery = new FaceBakery();
        for (ConduitBundleGeometry.Face visible : geometry.faces()) {
            ConduitBundleGeometry.Part part = visible.part();
            AABB b = visible.box();
            Direction face = visible.direction();
            TextureAtlasSprite sprite = sprites.get(part.surface());
            BlockElementFace element = new BlockElementFace(null, -1, "", new BlockFaceUV(uv(b, face), 0));
            BakedQuad quad = bakery.bakeQuad(new Vector3f((float)b.minX,(float)b.minY,(float)b.minZ),
                    new Vector3f((float)b.maxX,(float)b.maxY,(float)b.maxZ), element, sprite, face,
                    transform, null, true, modelId);
            int rgb = part.color();
            int abgr = 0xFF000000 | ((rgb & 255) << 16) | (rgb & 0xFF00) | ((rgb >>> 16) & 255);
            int[] vertices = quad.getVertices();
            int stride = com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK.getIntegerSize();
            for (int i = 0; i < 4; i++) vertices[i*stride+3] = abgr;
            result.add(quad);
        }
        for (var face : geometry.meshFaces()) {
            TextureAtlasSprite sprite = sprites.get(face.surface());
            int stride = com.mojang.blaze3d.vertex.DefaultVertexFormat.BLOCK.getIntegerSize();
            int[] vertices = new int[stride*4];
            Vector3f normal = new Vector3f((float)face.normal().x,(float)face.normal().y,(float)face.normal().z);
            transform.getRotation().getNormalMatrix().transform(normal).normalize();
            int packedNormal = ((int)(normal.x*127)&255) | (((int)(normal.y*127)&255)<<8)
                    | (((int)(normal.z*127)&255)<<16);
            int rgb=face.color(), abgr=0xFF000000|((rgb&255)<<16)|(rgb&0xFF00)|((rgb>>>16)&255);
            for (int i=0;i<4;i++) {
                var v=face.vertices().get(i);
                Vector3f position=new Vector3f((float)v.x/16-.5f,(float)v.y/16-.5f,(float)v.z/16-.5f);
                transform.getRotation().getMatrix().transformPosition(position).add(.5f,.5f,.5f);
                int offset=i*stride;
                vertices[offset]=Float.floatToRawIntBits(position.x);
                vertices[offset+1]=Float.floatToRawIntBits(position.y);
                vertices[offset+2]=Float.floatToRawIntBits(position.z);
                vertices[offset+3]=abgr;
                vertices[offset+4]=Float.floatToRawIntBits(sprite.getU(i==0||i==3?0:8));
                vertices[offset+5]=Float.floatToRawIntBits(sprite.getV(i<2?0:8));
                vertices[offset+7]=packedNormal;
            }
            result.add(new BakedQuad(vertices,-1,Direction.getNearest(normal.x,normal.y,normal.z),sprite,true,face.ambientOcclusion()));
        }
        return List.copyOf(result);
    }

    private static float[] uv(AABB box, Direction face) {
        return switch (face.getAxis()) {
            case X -> new float[]{(float)box.minZ, (float)(16-box.maxY), (float)box.maxZ, (float)(16-box.minY)};
            case Y -> new float[]{(float)box.minX, (float)box.minZ, (float)box.maxX, (float)box.maxZ};
            case Z -> new float[]{(float)box.minX, (float)(16-box.maxY), (float)box.maxX, (float)(16-box.minY)};
        };
    }

    public static final class Loader implements IGeometryLoader<Unbaked> {
        @Override
        public Unbaked read(JsonObject json, JsonDeserializationContext context) {
            return new Unbaked(json.has("fixed_copper_item")&&json.get("fixed_copper_item").getAsBoolean());
        }
    }

    public static final class Unbaked implements IUnbakedGeometry<Unbaked> {
        private final boolean copperItem;
        public Unbaked() { this(false); }
        private Unbaked(boolean copperItem) { this.copperItem=copperItem; }
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                               Function<Material, TextureAtlasSprite> spriteGetter, ModelState state,
                               ItemOverrides overrides, ResourceLocation location) {
            Map<ConduitBundleGeometry.Surface, TextureAtlasSprite> sprites = new EnumMap<>(ConduitBundleGeometry.Surface.class);
            for (ConduitBundleGeometry.Surface surface : ConduitBundleGeometry.Surface.values()) {
                sprites.put(surface, spriteGetter.apply(context.getMaterial(surface.name().toLowerCase(java.util.Locale.ROOT))));
            }
            ItemTransforms transforms = context.getTransforms();
            BakedModel base = new SimpleBakedModel.Builder(context.useAmbientOcclusion(), context.useBlockLight(),
                    context.isGui3d(), transforms, overrides).particle(spriteGetter.apply(context.getMaterial("particle"))).build();
            return new ConduitBundleModel(base, sprites, state, location,copperItem);
        }
    }
}
