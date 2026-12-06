package com.halfsword.ultratech.client.gecko;

import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AssemblyClusterSceneAnimatable implements GeoAnimatable {
    private static final RawAnimation[] STAGES = {
            RawAnimation.begin().thenLoop("animation.ultratech.assembly_cluster.stage_1"),
            RawAnimation.begin().thenLoop("animation.ultratech.assembly_cluster.stage_2"),
            RawAnimation.begin().thenLoop("animation.ultratech.assembly_cluster.stage_3"),
            RawAnimation.begin().thenLoop("animation.ultratech.assembly_cluster.stage_4"),
            RawAnimation.begin().thenLoop("animation.ultratech.assembly_cluster.stage_5")
    };

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private double tick;
    private double speed = 1.0D;
    private int stage;

    public void update(double tick, int body, int progress, int robotCount, boolean accelerated) {
        this.tick = tick + body * 17.0D + progress * 0.04D + robotCount * 0.015D;
        this.speed = Math.max(0.45D, Math.min(3.5D,
                0.75D + progress / 100.0D + robotCount / 160.0D + body * 0.08D + (accelerated ? 0.85D : 0.0D)));
        this.stage = Math.max(0, Math.min(STAGES.length - 1, progress <= 0 ? 0 : (progress - 1) / 20));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "assembly_cluster_controller", 6, state -> {
            state.getController().setAnimation(STAGES[this.stage]);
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
