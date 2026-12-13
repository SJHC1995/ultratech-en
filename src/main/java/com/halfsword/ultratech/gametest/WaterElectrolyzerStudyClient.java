package com.halfsword.ultratech.gametest;

import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Single-machine art pilot. Static chunk mesh; no world state or capability edits. */
@Mod.EventBusSubscriber(modid="ultratech", bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class WaterElectrolyzerStudyClient {
    private static final ModelProperty<Integer> PALETTE = new ModelProperty<>();

    @SubscribeEvent
    public static void bake(ModelEvent.ModifyBakingResult event) {
        if (!Boolean.getBoolean("ultratech.copperNetworkStudy")) return;
        int wrapped=0;
        for (var entry:event.getModels().entrySet()) {
            var id=entry.getKey();
            if (!id.getNamespace().equals("ultratech") || !id.getPath().equals("water_electrolyzer")) continue;
            if (id instanceof ModelResourceLocation location && location.getVariant().equals("inventory")) continue;
            var raw=entry.getValue().getQuads(null,null,RandomSource.create(0),ModelData.EMPTY,null);
            com.mojang.logging.LogUtils.getLogger().info("ELECTROLYZER_STUDY_MODEL id={} generalQuads={} nativeAo={}",
                    id,raw.size(),entry.getValue().useAmbientOcclusion());
            // Only wrap the scoped OBJ pilot, never the normal cube if the pack is absent.
            if (raw.size()<=6 || raw.stream().anyMatch(BakedQuad::hasAmbientOcclusion)) continue;
            entry.setValue(new Pilot(entry.getValue(),new CopperNormalDiffuseStudy(Map.of(0,List.copyOf(raw)))));
            wrapped++;
            com.mojang.logging.LogUtils.getLogger().info("ELECTROLYZER_PILOT_BAKED id={} quads={}",id,raw.size());
        }
        com.mojang.logging.LogUtils.getLogger().info("ELECTROLYZER_PILOT_READY wrapped={} devOnly=true",wrapped);
    }

    private static final class Pilot extends BakedModelWrapper<BakedModel> {
        private final CopperNormalDiffuseStudy diffuse;
        Pilot(BakedModel original,CopperNormalDiffuseStudy diffuse) { super(original);this.diffuse=diffuse; }
        @Override
        public ModelData getModelData(BlockAndTintGetter level,BlockPos pos,BlockState state,ModelData data) {
            return originalModel.getModelData(level,pos,state,data).derive()
                    .with(PALETTE,CopperNormalDiffuseStudy.palette(level)).build();
        }
        @Override
        public List<BakedQuad> getQuads(BlockState state,Direction side,RandomSource random,ModelData data,RenderType type) {
            Integer palette=data.get(PALETTE);
            if (side==null && (type==null || type==RenderType.solid()) && palette!=null && palette>=0)
                return (palette==0 ? diffuse.ordinary:diffuse.constantAmbient).get(0);
            return originalModel.getQuads(state,side,random,data,type);
        }
    }
}
