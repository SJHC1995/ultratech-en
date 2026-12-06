package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.client.gecko.OrbitStateMachine.StarshipFlightState;
import com.halfsword.ultratech.item.StarChartItem;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumMap;
import java.util.Map;

public class StarshipAnimator implements GeoAnimatable {
    private static final Map<StarshipFlightState, RawAnimation> STATE_ANIMATIONS = new EnumMap<>(StarshipFlightState.class);

    static {
        STATE_ANIMATIONS.put(StarshipFlightState.IDLE, loop("idle"));
        STATE_ANIMATIONS.put(StarshipFlightState.ENGINE_STARTUP, play("engine_startup"));
        STATE_ANIMATIONS.put(StarshipFlightState.IN_FLIGHT, loop("cruise"));
        STATE_ANIMATIONS.put(StarshipFlightState.ACCELERATING, loop("accelerate"));
        STATE_ANIMATIONS.put(StarshipFlightState.DECELERATING, loop("decelerate"));
        STATE_ANIMATIONS.put(StarshipFlightState.ORBIT_INSERTION, play("orbit_insertion"));
        STATE_ANIMATIONS.put(StarshipFlightState.ORBIT_DRIFT, loop("orbit_drift"));
        STATE_ANIMATIONS.put(StarshipFlightState.DEORBIT_BURN, loop("deorbit_burn"));
        STATE_ANIMATIONS.put(StarshipFlightState.LANDING_APPROACH, loop("landing_approach"));
        STATE_ANIMATIONS.put(StarshipFlightState.DOCKING, play("docking"));
        STATE_ANIMATIONS.put(StarshipFlightState.WARP_DRIVE, loop("warp_drive"));
        STATE_ANIMATIONS.put(StarshipFlightState.LANDED, loop("idle"));
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final OrbitStateMachine orbit = new OrbitStateMachine();
    private StarshipFlightState state = StarshipFlightState.IDLE;
    private String body = StarChartItem.BODY_MOON;
    private double tick;
    private double progress;
    private boolean returning;
    private double engineThrust;
    private double speedIndicator;
    private double cruiseSpeedOfLight;

    public void update(double gameTick, String body, double progress, boolean returning, double cruiseSpeedOfLight) {
        this.tick = gameTick;
        this.body = body == null || body.isBlank() ? StarChartItem.BODY_MOON : body;
        this.progress = Math.max(0.0D, Math.min(1.0D, progress));
        this.returning = returning;
        this.cruiseSpeedOfLight = Math.max(0.0D, cruiseSpeedOfLight);
        orbit.update(this.body, this.progress, returning);
        state = orbit.state();
        updateTelemetry();
    }

    public void request(OrbitStateMachine.StarshipAction action) {
        orbit.request(action);
    }

    private void updateTelemetry() {
        double insertion = state == StarshipFlightState.ORBIT_INSERTION
                ? Math.min(1.0D, orbit.stateTicks() / (double) OrbitStateMachine.ORBIT_INSERTION_TICKS)
                : 0.0D;
        engineThrust = switch (state) {
            case ENGINE_STARTUP -> Math.min(1.0D, orbit.stateTicks() / 40.0D);
            case IN_FLIGHT -> 0.74D + Math.sin(tick * 0.12D) * 0.08D;
            case ACCELERATING, WARP_DRIVE -> 1.0D;
            case ORBIT_INSERTION -> Math.max(0.0D, 1.0D - insertion);
            case ORBIT_DRIFT -> 0.16D + Math.sin(tick * 0.07D) * 0.04D;
            case DEORBIT_BURN -> 0.88D;
            case LANDING_APPROACH -> 0.34D;
            default -> 0.0D;
        };
        speedIndicator = switch (state) {
            case IN_FLIGHT -> 0.52D + progress * 0.35D;
            case ACCELERATING, WARP_DRIVE -> 1.0D;
            case DECELERATING -> 0.42D;
            case ORBIT_INSERTION -> Math.max(0.20D, 1.0D - insertion * 0.72D);
            case ORBIT_DRIFT -> 0.22D;
            case DEORBIT_BURN -> 0.58D;
            case LANDING_APPROACH -> 0.20D;
            default -> 0.0D;
        };
    }

    public StarshipFlightState state() {
        return state;
    }

    public String body() {
        return body;
    }

    public boolean returning() {
        return returning;
    }

    public double progress() {
        return progress;
    }

    public double engineThrust() {
        return engineThrust;
    }

    public double speedIndicator() {
        return speedIndicator;
    }

    public double currentSpeedOfLight() {
        return switch (state) {
            case IDLE, LANDED -> 0.0D;
            default -> cruiseSpeedOfLight;
        };
    }

    public OrbitStateMachine orbit() {
        return orbit;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "starship_flight_controller", 4, animationState -> {
            animationState.getController().setAnimation(STATE_ANIMATIONS.getOrDefault(state, STATE_ANIMATIONS.get(StarshipFlightState.IDLE)));
            animationState.getController().setAnimationSpeed(animationSpeed());
            return PlayState.CONTINUE;
        }));
    }

    private double animationSpeed() {
        return switch (state) {
            case ORBIT_INSERTION -> 1.0D;
            case ORBIT_DRIFT -> 0.75D;
            case ACCELERATING -> 1.35D;
            case WARP_DRIVE -> 1.8D;
            case LANDING_APPROACH -> 0.82D;
            default -> 1.0D;
        };
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tick;
    }

    private static RawAnimation loop(String name) {
        return RawAnimation.begin().thenLoop("animation.ultratech.starship." + name);
    }

    private static RawAnimation play(String name) {
        return RawAnimation.begin().thenPlay("animation.ultratech.starship." + name);
    }
}
