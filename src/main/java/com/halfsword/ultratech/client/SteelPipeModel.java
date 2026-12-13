package com.halfsword.ultratech.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.util.ConduitBundleGeometry.Surface;
import com.halfsword.ultratech.util.SteelPipeGeometry;
import com.halfsword.ultratech.util.SteelPipeGeometry.Key;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Neighbor-aware static chunk mesh. The cache belongs to this resource reload only. */
@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SteelPipeModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Key> PROFILE = new ModelProperty<>();
    private static final Key STOCK = new Key(0, 0);
    private final Map<Key, List<BakedQuad>> cache = new LinkedHashMap<>(32, .75F, true);
    private final Map<Surface, TextureAtlasSprite> sprites;
    private final ModelState transform;
    private final ResourceLocation id;

    private SteelPipeModel(BakedModel base, TextureAtlasSprite metal, ModelState transform, ResourceLocation id) {
        super(base);
        this.sprites = Map.of(Surface.METAL, metal);
        this.transform = transform;
        this.id = id;
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterGeometryLoaders event) {
        event.register(SteelPipeGeometry.ID, new Loader());
    }

    public static ModelData withProfile(ModelData data, Key profile) {
        return data.derive().with(PROFILE, profile).build();
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return withProfile(data, SteelPipeGeometry.key(state, level, pos));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType type) {
        if (side != null || type != null && type != RenderType.solid()) return List.of();
        Key key = data.get(PROFILE);
        if (key == null) key = state == null ? STOCK : SteelPipeGeometry.key(state, null, BlockPos.ZERO);
        return mesh(key);
    }

    private synchronized List<BakedQuad> mesh(Key key) {
        List<BakedQuad> result = cache.get(key);
        if (result == null) {
            result = ConduitBundleModel.bakeGeometry(SteelPipeGeometry.get(key), sprites, transform, id);
            cache.put(key, result);
            if (cache.size() > 128) cache.remove(cache.keySet().iterator().next());
        }
        return result;
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) { return List.of(this); }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        getTransforms().getTransform(context).apply(leftHand, pose);
        return this;
    }

    private static final class Loader implements IGeometryLoader<Unbaked> {
        @Override
        public Unbaked read(JsonObject json, JsonDeserializationContext context) { return new Unbaked(); }
    }

    public static final class Unbaked implements IUnbakedGeometry<Unbaked> {
        @Override
        public BakedModel bake(IGeometryBakingContext context, ModelBaker baker,
                               Function<Material, TextureAtlasSprite> getter, ModelState state,
                               ItemOverrides overrides, ResourceLocation location) {
            BakedModel base = new SimpleBakedModel.Builder(context.useAmbientOcclusion(), context.useBlockLight(),
                    context.isGui3d(), context.getTransforms(), overrides)
                    .particle(getter.apply(context.getMaterial("particle"))).build();
            return new SteelPipeModel(base, getter.apply(context.getMaterial("metal")), state, location);
        }
    }
}
