package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.content.SpaceBody;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AssemblyTargetBodyAnimatable implements GeoAnimatable {
    private static final RawAnimation ORBIT = RawAnimation.begin().thenLoop("animation.ultratech.assembly_target_body.orbit");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private double tick;
    private int body;
    private double speed = 1.0D;

    public void update(double tick, int body, int progress) {
        this.tick = tick + body * 11.0D;
        this.body = Math.max(0, Math.min(SpaceBody.IMPLEMENTED.size() - 1, body));
        this.speed = Math.max(0.55D, Math.min(2.2D, 0.75D + progress / 140.0D + body * 0.06D));
    }

    public int body() {
        return body;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "target_body_controller", 4, state -> {
            state.getController().setAnimation(ORBIT);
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
