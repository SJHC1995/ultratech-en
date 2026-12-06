package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.client.gecko.OrbitStateMachine.StarshipFlightState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

public final class ParticleEffectManager {
    private ParticleEffectManager() {
    }

    public static void drawGuiEffects(GuiGraphics graphics, StarshipAnimator animator, int shipX, int shipY,
                                      int planetX, int planetY, int planetSize, double tick, float shipScale,
                                      boolean returning) {
        drawOrbitHalo(graphics, animator, planetX, planetY, planetSize, tick);
        if (animator.state() == StarshipFlightState.DEORBIT_BURN || animator.state() == StarshipFlightState.LANDING_APPROACH) {
            int exhaustX = shipX + Math.round((returning ? 1.0F : -1.0F) * shipScale * 4.3F);
            int exhaustY = shipY + Math.round((returning ? -1.0F : 1.0F) * shipScale * 2.5F);
            drawPlasma(graphics, exhaustX, exhaustY, tick, returning);
        }
    }

    public static void emitWorldEffects(Minecraft minecraft, StarshipAnimator animator) {
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        Player player = minecraft.player;
        double thrust = animator.engineThrust();
        if (thrust > 0.15D && player.tickCount % 2 == 0) {
            double px = player.getX();
            double py = player.getY() + 1.2D;
            double pz = player.getZ();
            minecraft.level.addParticle(ParticleTypes.FLAME, px, py, pz, 0.0D, 0.04D + thrust * 0.04D, 0.0D);
            minecraft.level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py - 0.3D, pz, 0.0D, -0.02D, 0.0D);
        }
        if (animator.state() == StarshipFlightState.ORBIT_DRIFT && player.tickCount % 8 == 0) {
            minecraft.level.addParticle(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 0.0D, 0.02D, 0.0D);
        }
    }

    private static void drawOrbitHalo(GuiGraphics graphics, StarshipAnimator animator, int cx, int cy, int size, double tick) {
        if (animator.state() != StarshipFlightState.ORBIT_INSERTION && animator.state() != StarshipFlightState.ORBIT_DRIFT) {
            return;
        }
        int rx = size + 24;
        int ry = Math.max(18, size / 3);
        int color = animator.state() == StarshipFlightState.ORBIT_INSERTION ? 0xAA57DFFF : 0x7738D7FF;
        for (int step = 0; step < 96; step += 2) {
            double angle = step / 96.0D * Math.PI * 2.0D + tick * 0.008D;
            int x = cx + (int) Math.round(Math.cos(angle) * rx);
            int y = cy + (int) Math.round(Math.sin(angle) * ry);
            if (step % 8 != 0) {
                graphics.fill(x, y, x + 2, y + 1, color);
            }
        }
    }

    private static void drawPlasma(GuiGraphics graphics, int exhaustX, int exhaustY, double tick, boolean returning) {
        int directionX = returning ? 1 : -1;
        int directionY = returning ? -1 : 1;
        int phase = (int) Math.floor(tick * 3.0D);
        for (int i = 0; i < 18; i++) {
            int ahead = 2 + Math.floorMod(i * 3 + phase, 13);
            int lateral = Math.floorMod(i * 7 + phase, 7) - 3;
            int x = exhaustX + directionX * ahead + lateral;
            int y = exhaustY + directionY * Math.max(1, ahead / 2) + lateral / 2;
            int size = i % 5 == 0 ? 2 : 1;
            graphics.fill(x, y, x + size, y + size, i % 2 == 0 ? 0xAAFF7A35 : 0x88FFDCC0);
        }
    }
}
