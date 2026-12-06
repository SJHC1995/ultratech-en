package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AssemblyClusterSceneModel extends GeoModel<AssemblyClusterSceneAnimatable> {
    private static final ResourceLocation MODEL = UltraTech.id("geo/assembly_cluster_scene.geo.json");
    private static final ResourceLocation TEXTURE = UltraTech.id("textures/gui/assembly_cluster_scene.png");
    private static final ResourceLocation ANIMATION = UltraTech.id("animations/assembly_cluster_scene.animation.json");

    @Override
    public ResourceLocation getModelResource(AssemblyClusterSceneAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(AssemblyClusterSceneAnimatable animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(AssemblyClusterSceneAnimatable animatable) {
        return ANIMATION;
    }
}
