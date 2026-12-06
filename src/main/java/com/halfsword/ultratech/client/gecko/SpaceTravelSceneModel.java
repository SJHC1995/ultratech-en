package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.item.StarChartItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SpaceTravelSceneModel extends GeoModel<SpaceTravelSceneAnimatable> {
    private static final ResourceLocation MODEL = UltraTech.id("geo/space_travel_scene.geo.json");
    private static final ResourceLocation ANIMATION = UltraTech.id("animations/space_travel_scene.animation.json");

    @Override
    public ResourceLocation getModelResource(SpaceTravelSceneAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SpaceTravelSceneAnimatable animatable) {
        return switch (animatable.body()) {
            case StarChartItem.BODY_MERCURY -> UltraTech.id("textures/gui/space_travel_scene_mercurian.png");
            case StarChartItem.BODY_VENUS -> UltraTech.id("textures/gui/space_travel_scene_venusian.png");
            case StarChartItem.BODY_MARS -> UltraTech.id("textures/gui/space_travel_scene_martian.png");
            case StarChartItem.BODY_CERES -> UltraTech.id("textures/gui/space_travel_scene_ceres.png");
            case StarChartItem.BODY_VESTA -> UltraTech.id("textures/gui/space_travel_scene_vesta.png");
            case StarChartItem.BODY_JUPITER, StarChartItem.BODY_IO -> UltraTech.id("textures/gui/space_travel_scene_jovian.png");
            case StarChartItem.BODY_SATURN -> UltraTech.id("textures/gui/space_travel_scene_saturnian.png");
            case StarChartItem.BODY_URANUS -> UltraTech.id("textures/gui/space_travel_scene_uranian.png");
            case StarChartItem.BODY_NEPTUNE -> UltraTech.id("textures/gui/space_travel_scene_neptunian.png");
            case StarChartItem.BODY_PLUTO -> UltraTech.id("textures/gui/space_travel_scene_plutonian.png");
            default -> UltraTech.id("textures/gui/space_travel_scene_moon.png");
        };
    }

    @Override
    public ResourceLocation getAnimationResource(SpaceTravelSceneAnimatable animatable) {
        return ANIMATION;
    }
}
