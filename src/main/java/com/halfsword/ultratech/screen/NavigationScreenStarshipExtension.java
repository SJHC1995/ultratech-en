package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.client.gecko.OrbitParameters;
import com.halfsword.ultratech.client.gecko.OrbitStateMachine;
import net.minecraft.client.gui.GuiGraphics;

public final class NavigationScreenStarshipExtension {
    private NavigationScreenStarshipExtension() {
    }

    public static void drawAutolandStatus(GuiGraphics graphics, int x, int y, int width, int bodyIndex, long tick) {
        double phase = (tick % 360L) / 360.0D;
        int barWidth = width - 12;
        int insertion = (int) (barWidth * Math.min(1.0D, phase / 0.95D));
        int deorbit = phase < 0.95D ? 0 : (int) (barWidth * Math.min(1.0D, (phase - 0.95D) / 0.05D));
        graphics.fill(x, y, x + width, y + 24, 0x88030B14);
        graphics.fill(x + 6, y + 6, x + 6 + barWidth, y + 9, 0xFF102130);
        graphics.fill(x + 6, y + 6, x + 6 + insertion, y + 9, 0xFF38D7FF);
        graphics.fill(x + 6, y + 14, x + 6 + barWidth, y + 17, 0xFF20150D);
        graphics.fill(x + 6, y + 14, x + 6 + deorbit, y + 17, 0xFFFF8B2F);
        int beacon = x + 6 + (int) Math.round((barWidth - 4) * phase);
        graphics.fill(beacon, y + 4, beacon + 4, y + 19, phase < 0.95D ? 0xFF57DFFF : 0xFFFFD36A);
        drawOrbitGlyph(graphics, x + width - 24, y + 6, bodyIndex, tick);
    }

    public static OrbitStateMachine.StarshipFlightState stateForProgress(double progress) {
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        if (clamped < 0.025D) {
            return OrbitStateMachine.StarshipFlightState.ENGINE_STARTUP;
        }
        if (clamped < 0.05D) {
            return OrbitStateMachine.StarshipFlightState.ACCELERATING;
        }
        if (clamped < 0.90D) {
            return OrbitStateMachine.StarshipFlightState.IN_FLIGHT;
        }
        if (clamped < 0.95D) {
            return OrbitStateMachine.StarshipFlightState.DECELERATING;
        }
        if (clamped < 0.97D) {
            return OrbitStateMachine.StarshipFlightState.ORBIT_INSERTION;
        }
        if (clamped < 0.98D) {
            return OrbitStateMachine.StarshipFlightState.ORBIT_DRIFT;
        }
        if (clamped < 0.99D) {
            return OrbitStateMachine.StarshipFlightState.DEORBIT_BURN;
        }
        return OrbitStateMachine.StarshipFlightState.LANDING_APPROACH;
    }

    private static void drawOrbitGlyph(GuiGraphics graphics, int x, int y, int bodyIndex, long tick) {
        int planet = 0xFF8FAFC8 + (bodyIndex * 0x00070703);
        graphics.fill(x + 6, y + 6, x + 14, y + 14, planet);
        int px = x + 10 + (int) Math.round(Math.cos(tick * 0.08D) * 11.0D);
        int py = y + 10 + (int) Math.round(Math.sin(tick * 0.08D) * 4.0D);
        for (int i = 0; i < 28; i += 2) {
            double angle = i / 28.0D * Math.PI * 2.0D;
            int ox = x + 10 + (int) Math.round(Math.cos(angle) * 12.0D);
            int oy = y + 10 + (int) Math.round(Math.sin(angle) * 5.0D);
            graphics.fill(ox, oy, ox + 1, oy + 1, 0x6638D7FF);
        }
        graphics.fill(px, py, px + 2, py + 2, 0xFFEAFBFF);
    }
}
