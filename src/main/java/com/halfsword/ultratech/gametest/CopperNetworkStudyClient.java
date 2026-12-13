package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.ConduitKind;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.util.ConduitVisualState;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Opt-in live visual study, excluded from release jars with the other GameTest classes.
 * Transport, selection shapes, tiers, side modes, and save data are not replaced.
 */
@Mod.EventBusSubscriber(modid = UltraTech.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CopperNetworkStudyClient {
    private static final Set<Integer> OBSERVED = ConcurrentHashMap.newKeySet();
    private static final ModelProperty<Integer> LIGHTING_PALETTE = new ModelProperty<>();
    private static final ModelProperty<Integer> EXTERNAL_SOCKETS = new ModelProperty<>();

    private CopperNetworkStudyClient() {}

    private static boolean enabled() { return Boolean.getBoolean("ultratech.copperNetworkStudy"); }

    private static ResourceLocation model(int mask) {
        return new ResourceLocation("ultratech_cable_study", "block/copper_network_" + String.format(java.util.Locale.ROOT, "%02d", mask));
    }

    private static ResourceLocation socketModel(int direction) {
        return new ResourceLocation("ultratech_cable_study", "block/copper_endpoint_" + String.format(java.util.Locale.ROOT, "%02d", direction));
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        if (!enabled()) return;
        for (int mask = 0; mask < 64; mask++) event.register(model(mask));
        for (int direction = 0; direction < 6; direction++) event.register(socketModel(direction));
    }

    @SubscribeEvent
    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        if (!enabled()) return;
        Map<Integer, BakedModel> variants = new HashMap<>();
        for (int mask = 0; mask < 64; mask++) {
            BakedModel baked = event.getModels().get(model(mask));
            if (baked == null) throw new IllegalStateException("Missing copper study model " + model(mask));
            variants.put(mask, baked);
        }
        Map<Integer, BakedModel> immutable = Map.copyOf(variants);
        if (Boolean.getBoolean("ultratech.copperBakedAudit")) CopperBakedDirectionAudit.export(immutable);
        CopperE2Experiment experiment = CopperE2Experiment.load();
        Map<Integer, List<BakedQuad>> selected = new HashMap<>();
        for (int mask = 0; mask < 64; mask++) {
            var raw = immutable.get(mask).getQuads(null, null, RandomSource.create(0), ModelData.EMPTY, null);
            var changed = new java.util.ArrayList<BakedQuad>();
            for (var quad : raw) {
                boolean quadAO = experiment.quadAO.equals("keep") ? quad.hasAmbientOcclusion() : Boolean.parseBoolean(experiment.quadAO);
                var copy = new BakedQuad(quad.getVertices().clone(), quad.getTintIndex(), quad.getDirection(),
                        quad.getSprite(), !experiment.shadeOff && quad.isShade(), quadAO);
                if (!java.util.Arrays.equals(quad.getVertices(), copy.getVertices())) throw new IllegalStateException("E2 changed vertices");
                changed.add(copy);
            }
            selected.put(mask, List.copyOf(changed));
            experiment.quads += changed.size();
        }
        experiment.lists = selected.size();
        Map<Integer, List<BakedQuad>> selectedImmutable = Map.copyOf(selected);
        Map<Integer, List<BakedQuad>> diffuseInput = selectedImmutable;
        if (experiment.smoothSweeps) {
            CopperSweepNormalStudy smooth = new CopperSweepNormalStudy(selectedImmutable);
            diffuseInput = smooth.quads;
            experiment.smoothVertices = smooth.smoothVertices;
            experiment.hardVertices = smooth.hardVertices;
            experiment.untouchedJunctionQuads = smooth.untouchedJunctionQuads;
        }
        CopperNormalDiffuseStudy normalDiffuse = experiment.normalDiffuse
                ? new CopperNormalDiffuseStudy(diffuseInput) : null;
        Map<Integer, List<BakedQuad>> socketQuads = new HashMap<>();
        for (int direction = 0; direction < 6; direction++) {
            BakedModel socket = event.getModels().get(socketModel(direction));
            if (socket == null) throw new IllegalStateException("Missing socket " + socketModel(direction));
            List<BakedQuad> copied = new java.util.ArrayList<>();
            for (var quad : socket.getQuads(null, null, RandomSource.create(0), ModelData.EMPTY, null)) {
                boolean quadAO = experiment.quadAO.equals("keep") ? quad.hasAmbientOcclusion() : Boolean.parseBoolean(experiment.quadAO);
                copied.add(new BakedQuad(quad.getVertices().clone(), quad.getTintIndex(), quad.getDirection(),
                        quad.getSprite(), !experiment.shadeOff && quad.isShade(), quadAO));
            }
            socketQuads.put(direction, List.copyOf(copied));
        }
        CopperEndpointStudy endpoints = new CopperEndpointStudy(socketQuads, experiment);
        int wrapped = 0;
        for (Map.Entry<ResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
            ResourceLocation id = entry.getKey();
            if (id.getNamespace().equals(UltraTech.MODID) && id.getPath().equals("conduit_bundle")) {
                entry.setValue(new StudyModel(entry.getValue(), immutable, selectedImmutable, experiment, normalDiffuse, endpoints));
                wrapped++;
            }
        }
        OBSERVED.clear();
        LogUtils.getLogger().info("COPPER_NETWORK_STUDY_READY masks={} wrapped={} devOnly=true case={} aoOff={} shadeOff={} quadAO={}",
                variants.size(), wrapped, experiment.label, experiment.aoOff, experiment.shadeOff, experiment.quadAO);
    }

    private static final class StudyModel extends BakedModelWrapper<BakedModel> {
        private final Map<Integer, BakedModel> variants;
        private final Map<Integer, List<BakedQuad>> selected;
        private final CopperE2Experiment experiment;
        private final CopperNormalDiffuseStudy normalDiffuse;
        private final CopperEndpointStudy endpoints;

        StudyModel(BakedModel original, Map<Integer, BakedModel> variants, Map<Integer, List<BakedQuad>> selected,
                   CopperE2Experiment experiment, CopperNormalDiffuseStudy normalDiffuse, CopperEndpointStudy endpoints) {
            super(original);
            this.variants = variants;
            this.selected = selected;
            this.experiment = experiment;
            this.normalDiffuse = normalDiffuse;
            this.endpoints = endpoints;
        }

        @Override
        public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
            ModelData original = originalModel.getModelData(level, pos, state, data);
            var builder = original.derive();
            if (normalDiffuse != null) builder.with(LIGHTING_PALETTE, CopperNormalDiffuseStudy.palette(level));
            ConduitVisualState visual = original.get(ConduitVisualState.PROPERTY);
            int sockets = 0;
            if (visual != null) {
                for (Direction direction : Direction.values()) {
                    int bit = 1 << direction.ordinal();
                    if ((visual.endpoints(ConduitKind.ELECTRIC) & bit) == 0) continue;
                    var neighbor = level.getBlockEntity(pos.relative(direction));
                    // Tier reducers and unresolved neighbors retain the original model.
                    if (neighbor == null || neighbor instanceof ConduitBundleBlockEntity) { sockets = -1; break; }
                    sockets |= bit;
                }
            }
            return builder.with(EXTERNAL_SOCKETS, sockets).build();
        }

        @Override public boolean useAmbientOcclusion() { return experiment.outerAO(originalModel.useAmbientOcclusion()); }
        @Override public boolean useAmbientOcclusion(BlockState state) { return experiment.outerAO(originalModel.useAmbientOcclusion(state)); }
        @Override public boolean useAmbientOcclusion(BlockState state, RenderType type) { return experiment.outerAO(originalModel.useAmbientOcclusion(state, type)); }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                       RandomSource random, ModelData data, @Nullable RenderType type) {
            ConduitVisualState visual = data.get(ConduitVisualState.PROPERTY);
            if (visual != null && visual.count() == 1 && visual.tier(ConduitKind.ELECTRIC) == 1) {
                int mask = visual.links(ConduitKind.ELECTRIC);
                int requested = visual.endpoints(ConduitKind.ELECTRIC);
                Integer sockets = data.get(EXTERNAL_SOCKETS);
                if (requested != 0 && (sockets == null || sockets != requested)) {
                    experiment.endpointFallbacks.incrementAndGet();
                    return originalModel.getQuads(state, side, random, data, type);
                }
                if (side == null && OBSERVED.add(mask)) {
                    LogUtils.getLogger().info("COPPER_NETWORK_STUDY_OBSERVED mask={} branches={}", mask, Integer.bitCount(mask));
                }
                if (side == null && (type == null || type == RenderType.solid())) {
                    List<BakedQuad> body = selected.get(mask);
                    int effectivePalette = -1;
                    if (normalDiffuse != null) {
                        Integer palette = data.get(LIGHTING_PALETTE);
                        if (palette != null && (palette == 0 || palette == 1)) {
                            experiment.normalSelections.incrementAndGet();
                            experiment.paletteBits.getAndUpdate(bits -> bits | (1 << palette));
                            body = (palette == 0 ? normalDiffuse.ordinary : normalDiffuse.constantAmbient).get(mask);
                            effectivePalette = palette;
                        } else {
                            experiment.normalFallbacks.incrementAndGet();
                        }
                    }
                    return requested == 0 ? body : endpoints.compose(mask, requested, effectivePalette, body);
                }
                return variants.get(mask).getQuads(state, side, random, data, type);
            }
            return originalModel.getQuads(state, side, random, data, type);
        }

    }
}
