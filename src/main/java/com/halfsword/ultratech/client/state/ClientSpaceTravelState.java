package com.halfsword.ultratech.client.state;

import net.minecraft.client.Minecraft;

public final class ClientSpaceTravelState {
    private static boolean active;
    private static boolean returning;
    private static String body = "moon";
    private static long ticks;
    private static long duration = 1L;
    private static int clientTickAtSync;

    private ClientSpaceTravelState() {
    }

    public static void apply(boolean active, boolean returning, String body, long ticks, long duration) {
        String normalizedBody = body == null || body.isBlank() ? "moon" : body;
        long normalizedDuration = Math.max(1L, duration);
        long currentInterpolatedTicks = interpolatedTicks();
        double currentProgress = ClientSpaceTravelState.duration <= 0L ? 0.0D : currentInterpolatedTicks / (double) ClientSpaceTravelState.duration;
        boolean sameTravel = ClientSpaceTravelState.active && active
                && ClientSpaceTravelState.returning == returning
                && ClientSpaceTravelState.body.equals(normalizedBody);
        ClientSpaceTravelState.active = active;
        ClientSpaceTravelState.returning = returning;
        ClientSpaceTravelState.body = normalizedBody;
        ClientSpaceTravelState.duration = normalizedDuration;
        long packetTicks = Math.max(0L, ticks);
        if (sameTravel) {
            double packetProgress = packetTicks / (double) normalizedDuration;
            ClientSpaceTravelState.ticks = Math.round(Math.max(packetProgress, currentProgress) * normalizedDuration);
        } else {
            ClientSpaceTravelState.ticks = packetTicks;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientSpaceTravelState.clientTickAtSync = minecraft.player == null ? 0 : minecraft.player.tickCount;
    }

    public static Snapshot snapshot() {
        return new Snapshot(active, returning, body, interpolatedTicks(), duration);
    }

    private static long interpolatedTicks() {
        Minecraft minecraft = Minecraft.getInstance();
        long interpolatedTicks = ticks;
        if (active && minecraft.player != null) {
            interpolatedTicks += Math.max(0, minecraft.player.tickCount - clientTickAtSync);
        }
        return Math.min(Math.max(0L, interpolatedTicks), duration);
    }

    public record Snapshot(boolean active, boolean returning, String body, long ticks, long duration) {
        public double progress() {
            return duration <= 0L ? 0.0D : Math.min(1.0D, Math.max(0.0D, ticks / (double) duration));
        }
    }
}
