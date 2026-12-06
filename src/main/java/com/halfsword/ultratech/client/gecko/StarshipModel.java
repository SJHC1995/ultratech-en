package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.UltraTech;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StarshipModel extends GeoModel<StarshipAnimator> {
    private static final ResourceLocation MODEL = UltraTech.id("geo/starship_model.geo.json");
    private static final ResourceLocation TEXTURE = UltraTech.id("textures/entity/spaceship/hull.png");
    private static final ResourceLocation ANIMATION = UltraTech.id("animations/starship_model.animation.json");

    @Override
    public ResourceLocation getModelResource(StarshipAnimator animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StarshipAnimator animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(StarshipAnimator animatable) {
        return ANIMATION;
    }
}
