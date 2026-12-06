package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AssemblyTargetBodyModel extends GeoModel<AssemblyTargetBodyAnimatable> {
    private static final ResourceLocation MODEL = UltraTech.id("geo/assembly_target_body.geo.json");
    private static final ResourceLocation ANIMATION = UltraTech.id("animations/assembly_target_body.animation.json");
    private static final ResourceLocation[] TEXTURES = {
            UltraTech.id("textures/gui/assembly_target_body_moon.png"),
            UltraTech.id("textures/gui/assembly_target_body_mars.png"),
            UltraTech.id("textures/gui/assembly_target_body_mercury.png"),
            UltraTech.id("textures/gui/assembly_target_body_venus.png"),
            UltraTech.id("textures/gui/assembly_target_body_ceres.png"),
            UltraTech.id("textures/gui/assembly_target_body_vesta.png"),
            UltraTech.id("textures/gui/planet_saturn.png"),
            UltraTech.id("textures/gui/planet_uranus.png"),
            UltraTech.id("textures/gui/planet_neptune.png"),
            UltraTech.id("textures/gui/planet_pluto.png")
    };

    @Override
    public ResourceLocation getModelResource(AssemblyTargetBodyAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(AssemblyTargetBodyAnimatable animatable) {
        int body = Math.max(0, Math.min(TEXTURES.length - 1, animatable.body()));
        return TEXTURES[body];
    }

    @Override
    public ResourceLocation getAnimationResource(AssemblyTargetBodyAnimatable animatable) {
        return ANIMATION;
    }
}
