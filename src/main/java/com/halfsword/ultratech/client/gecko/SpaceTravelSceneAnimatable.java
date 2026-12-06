package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.item.StarChartItem;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SpaceTravelSceneAnimatable implements GeoAnimatable {
    private static final RawAnimation CRUISE = RawAnimation.begin().thenLoop("animation.ultratech.space_travel_scene.cruise");
    private static final RawAnimation ORBIT = RawAnimation.begin().thenLoop("animation.ultratech.space_travel_scene.orbit");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private String body = StarChartItem.BODY_MOON;
    private double tick;
    private double speed = 1.0D;
    private boolean orbiting;

    public void update(double gameTick, String body, double progress, boolean returning) {
        this.body = body == null || body.isBlank() ? StarChartItem.BODY_MOON : body;
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        this.orbiting = clamped >= 0.82D;
        double cruiseFrame = gameTick * (0.55D + clamped * 0.35D);
        double orbitFrame = gameTick * 0.72D + (returning ? 3.0D : 0.0D);
        this.tick = this.orbiting ? orbitFrame : cruiseFrame;
        this.speed = this.orbiting ? 0.85D + clamped * 0.55D : 0.65D + clamped * 0.35D;
    }

    public String body() {
        return body;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "space_travel_controller", 4, state -> {
            state.getController().setAnimation(this.orbiting ? ORBIT : CRUISE);
            state.getController().setAnimationSpeed(this.speed);
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tick;
    }
}
