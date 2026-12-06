package com.halfsword.ultratech.client.gecko;

public class OrbitStateMachine {
    public static final int ORBIT_INSERTION_TICKS = 240;

    private StarshipFlightState state = StarshipFlightState.IN_FLIGHT;
    private StarshipAction requestedAction = StarshipAction.NONE;
    private int stateTicks;
    private String body = "moon";
    private OrbitParameters parameters = OrbitParameters.forBody("moon");

    public void update(String body, double progress, boolean returning) {
        this.body = body == null || body.isBlank() ? "moon" : body;
        this.parameters = OrbitParameters.forBody(this.body);
        StarshipFlightState previous = state;
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        if (clamped < 0.025D) {
            state = StarshipFlightState.ENGINE_STARTUP;
        } else if (clamped < 0.05D) {
            state = StarshipFlightState.ACCELERATING;
        } else if (clamped < 0.90D) {
            state = StarshipFlightState.IN_FLIGHT;
        } else if (clamped < 0.95D) {
            state = StarshipFlightState.DECELERATING;
        } else if (returning && clamped < 0.98D) {
            state = StarshipFlightState.DEORBIT_BURN;
        } else if (returning) {
            state = StarshipFlightState.LANDING_APPROACH;
        } else if (clamped < 0.97D) {
            state = StarshipFlightState.ORBIT_INSERTION;
        } else if (clamped < 0.98D) {
            state = StarshipFlightState.ORBIT_DRIFT;
        } else if (clamped < 0.99D || requestedAction == StarshipAction.LAND) {
            state = StarshipFlightState.DEORBIT_BURN;
        } else {
            state = StarshipFlightState.LANDING_APPROACH;
        }
        stateTicks = previous == state ? stateTicks + 1 : 0;
    }

    public void request(StarshipAction action) {
        this.requestedAction = action == null ? StarshipAction.NONE : action;
    }

    public StarshipFlightState state() {
        return state;
    }

    public StarshipAction requestedAction() {
        return requestedAction;
    }

    public int stateTicks() {
        return stateTicks;
    }

    public String body() {
        return body;
    }

    public OrbitParameters parameters() {
        return parameters;
    }

    public double orbitAngle(double gameTick) {
        return gameTick / parameters.compressedOrbitTicks() * Math.PI * 2.0D;
    }

    public enum StarshipFlightState {
        IDLE,
        ENGINE_STARTUP,
        IN_FLIGHT,
        ACCELERATING,
        DECELERATING,
        ORBIT_INSERTION,
        ORBIT_DRIFT,
        DEORBIT_BURN,
        LANDING_APPROACH,
        DOCKING,
        WARP_DRIVE,
        LANDED
    }

    public enum StarshipAction {
        NONE,
        LAND,
        DEPLOY_ORBITAL_FACILITY,
        FLY_TO_NEXT_TARGET
    }
}
