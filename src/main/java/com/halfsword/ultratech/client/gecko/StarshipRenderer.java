package com.halfsword.ultratech.client.gecko;

import com.halfsword.ultratech.item.StarChartItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public class StarshipRenderer extends GeoObjectRenderer<StarshipAnimator> {
    public StarshipRenderer() {
        super(new StarshipModel());
        withScale(1.0F);
    }

    public void renderTravelScene(GuiGraphics graphics, StarshipAnimator animator, int x, int y, int width, int height,
                                  float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        double tick = (minecraft.level == null ? System.currentTimeMillis() / 50.0D : minecraft.level.getGameTime()) + partialTick;
        double progress = animator.progress();
        boolean returning = animator.returning();
        int targetX = x + (int) Math.round(width * (returning ? 0.10D : 0.90D));
        int targetY = y + (int) Math.round(height * (returning ? 0.78D : 0.15D));
        int targetSize = (int) Math.round(Math.max(46.0D, Math.min(74.0D, height * 0.135D + progress * 16.0D)));
        boolean destinationVisible = progress >= 0.90D;
        double arrivalReveal = destinationVisible ? (progress - 0.90D) / 0.10D : 0.0D;
        int visibleTargetSize = destinationVisible
                ? Math.max(12, (int) Math.round(targetSize * (0.18D + arrivalReveal * 0.82D)))
                : 0;
        double cruise = Math.min(1.0D, progress / 0.72D);
        int startX = x + (int) Math.round(width * (returning ? 0.78D : 0.18D));
        int startY = y + (int) Math.round(height * (returning ? 0.30D : 0.70D));
        int endX = targetX + (returning ? targetSize : -targetSize);
        int endY = targetY + targetSize / 3;
        int shipX = (int) Math.round(startX + (endX - startX) * cruise);
        int shipY = (int) Math.round(startY + (endY - startY) * cruise - Math.sin(cruise * Math.PI) * height * 0.08D);
        if (animator.state() == OrbitStateMachine.StarshipFlightState.ORBIT_INSERTION
                || animator.state() == OrbitStateMachine.StarshipFlightState.ORBIT_DRIFT) {
            double angle = animator.orbit().orbitAngle(tick);
            shipX = targetX + (int) Math.round(Math.cos(angle) * (visibleTargetSize + 24));
            shipY = targetY + (int) Math.round(Math.sin(angle) * Math.max(18, visibleTargetSize / 3));
        }

        if (destinationVisible) {
            drawPlanetDisc(graphics, targetX, targetY, visibleTargetSize, animator.body(), tick);
        }
        float shipScale = shipScale(width);
        ParticleEffectManager.drawGuiEffects(graphics, animator, shipX, shipY, targetX, targetY, visibleTargetSize,
                tick, shipScale, returning);
        drawTelemetry(graphics, animator, x + 16, y + height - 62);
        renderShipModel(graphics, animator, shipX, shipY, shipScale, cruise, returning);
        ParticleEffectManager.emitWorldEffects(minecraft, animator);
    }

    private void renderShipModel(GuiGraphics graphics, StarshipAnimator animator, int shipX, int shipY,
                                 float scale, double cruise, boolean returning) {
        graphics.flush();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(shipX, shipY + 4.0D, 340.0D);
        pose.mulPose(Axis.XP.rotationDegrees(28.0F));
        pose.mulPose(Axis.YP.rotationDegrees((float) (returning ? 14.0D - cruise * 10.0D : 198.0D + cruise * 10.0D)));
        pose.mulPose(Axis.ZP.rotationDegrees(returning ? -28.0F : 36.0F));
        pose.scale(scale, -scale, scale);
        render(pose, animator, graphics.bufferSource(), null, null, LightTexture.FULL_BRIGHT);
        pose.popPose();
        graphics.flush();
        RenderSystem.disableDepthTest();
    }

    private static float shipScale(int width) {
        return Math.max(20.0F, Math.min(27.0F, width / 58.0F));
    }

    private static void drawTelemetry(GuiGraphics graphics, StarshipAnimator animator, int x, int y) {
        int w = 186;
        graphics.fill(x, y, x + w, y + 52, 0x77040A12);
        graphics.fill(x + 4, y + 6, x + 4 + (int) (88 * animator.engineThrust()), y + 9, 0xFFFF8B2F);
        graphics.fill(x + 4, y + 16, x + 4 + (int) (88 * animator.speedIndicator()), y + 19, 0xFF38D7FF);
        graphics.fill(x + 96, y + 5, x + 100, y + 10, stateColor(animator.state()));
        graphics.fill(x + 103, y + 5, x + 107, y + 10, stateColor(animator.state()));
        double speedOfLightMultiplier = animator.currentSpeedOfLight();
        String speedText = speedOfLightMultiplier < 0.01D
                ? String.format(java.util.Locale.ROOT, "Current Speed: %.4f Light Speed", speedOfLightMultiplier)
                : String.format(java.util.Locale.ROOT, "Current Speed: %.2f Light Speed", speedOfLightMultiplier);
        graphics.drawString(Minecraft.getInstance().font, speedText, x + 4, y + 31, 0xFFB8FFFF, false);
    }

    private static int stateColor(OrbitStateMachine.StarshipFlightState state) {
        return switch (state) {
            case ORBIT_INSERTION, ORBIT_DRIFT -> 0xFF57D36A;
            case DEORBIT_BURN, LANDING_APPROACH -> 0xFFFF8B2F;
            case ACCELERATING, WARP_DRIVE -> 0xFFB46AFF;
            default -> 0xFF38D7FF;
        };
    }

    private static void drawPlanetDisc(GuiGraphics graphics, int cx, int cy, int size, String body, double tick) {
        int[] palette = planetPalette(body);
        int radius = Math.max(22, size / 2);
        int diameter = radius * 2;
        drawAtmosphere(graphics, cx, cy, radius, palette[2]);
        if (StarChartItem.BODY_SATURN.equals(body)) {
            drawSaturnRings(graphics, cx, cy, radius);
        }

        for (int dy = -radius; dy <= radius; dy++) {
            int halfWidth = (int) Math.round(Math.sqrt(radius * radius - dy * dy));
            int left = cx - halfWidth;
            int right = cx + halfWidth + 1;
            int lightWidth = Math.max(2, (int) Math.round(halfWidth * 0.52D));
            int coreEnd = Math.min(right, cx + lightWidth);
            int shadowStart = Math.max(left, cx + (int) Math.round(halfWidth * 0.42D
                    + Math.abs(dy) * 0.18D));
            graphics.fill(left, cy + dy, coreEnd, cy + dy + 1, shade(palette[0], 23));
            graphics.fill(coreEnd, cy + dy, shadowStart, cy + dy + 1, palette[0]);
            graphics.fill(shadowStart, cy + dy, right, cy + dy + 1, shade(palette[1], -12));
        }

        int drift = (int) Math.floor(tick / 8.0D);
        for (int band = 0; band < 5; band++) {
            int bandY = cy - radius + 10 + band * Math.max(7, diameter / 7);
            int dy = bandY - cy;
            if (Math.abs(dy) >= radius) {
                continue;
            }
            int halfWidth = (int) Math.round(Math.sqrt(radius * radius - dy * dy));
            int left = cx - halfWidth;
            int span = Math.max(8, halfWidth * 2 / 2 + band * 2);
            int offset = Math.floorMod(drift + band * 17, Math.max(1, halfWidth * 2));
            int x1 = left + offset;
            int x2 = Math.min(cx + halfWidth, x1 + span);
            graphics.fill(x1, bandY, x2, bandY + Math.max(2, radius / 12), 0x99FFFFFF & palette[2]);
        }

        int highlightRadius = Math.max(3, radius / 4);
        graphics.fill(cx - radius / 2, cy - radius / 2, cx - radius / 2 + highlightRadius, cy - radius / 2 + 2,
                0x66FFFFFF);
        graphics.fill(cx - radius / 2, cy - radius / 2, cx - radius / 2 + 2, cy - radius / 2 + highlightRadius,
                0x44FFFFFF);
        if (StarChartItem.BODY_SATURN.equals(body)) {
            drawSaturnRingForeground(graphics, cx, cy, radius);
        }
    }

    private static void drawAtmosphere(GuiGraphics graphics, int cx, int cy, int radius, int color) {
        for (int offset = 1; offset <= 3; offset++) {
            int alpha = 32 - offset * 7;
            int r = radius + offset;
            for (int dy = -r; dy <= r; dy += 2) {
                int halfWidth = (int) Math.round(Math.sqrt(r * r - dy * dy));
                int innerHalfWidth = Math.max(0, halfWidth - 1);
                int argb = (alpha << 24) | (color & 0x00FFFFFF);
                graphics.fill(cx - halfWidth, cy + dy, cx - innerHalfWidth, cy + dy + 1, argb);
                graphics.fill(cx + innerHalfWidth, cy + dy, cx + halfWidth + 1, cy + dy + 1, argb);
            }
        }
    }

    private static void drawSaturnRings(GuiGraphics graphics, int cx, int cy, int radius) {
        for (int step = -radius - 20; step <= radius + 20; step += 2) {
            double normalized = step / (double) (radius + 20);
            int y = cy + (int) Math.round(normalized * Math.max(7, radius * 0.22D));
            int alpha = Math.abs(normalized) > 0.82D ? 80 : 150;
            graphics.fill(cx + step, y, cx + step + 2, y + 1, (alpha << 24) | 0xDCC384);
        }
    }

    private static void drawSaturnRingForeground(GuiGraphics graphics, int cx, int cy, int radius) {
        for (int step = -radius - 20; step <= radius + 20; step += 2) {
            if (Math.abs(step) < radius * 0.54D) {
                continue;
            }
            int y = cy + 3 + (int) Math.round(step / (double) (radius + 20) * Math.max(7, radius * 0.22D));
            graphics.fill(cx + step, y, cx + step + 2, y + 1, 0xC0B58D57);
        }
    }

    private static int[] planetPalette(String body) {
        return switch (body) {
            case StarChartItem.BODY_MERCURY -> new int[] {0xFF9F8567, 0xFF665448, 0xFFD0B785};
            case StarChartItem.BODY_VENUS -> new int[] {0xFFD89954, 0xFF8F5638, 0xFFF0C06D};
            case StarChartItem.BODY_MARS -> new int[] {0xFFB94E38, 0xFF6E302D, 0xFFE27A4D};
            case StarChartItem.BODY_CERES -> new int[] {0xFF918A7E, 0xFF575450, 0xFFC1B8A4};
            case StarChartItem.BODY_VESTA -> new int[] {0xFFA99372, 0xFF66513E, 0xFFD6BD90};
            case StarChartItem.BODY_JUPITER, StarChartItem.BODY_IO -> new int[] {0xFFC69965, 0xFF6E5038, 0xFFE5C08A};
            case StarChartItem.BODY_SATURN -> new int[] {0xFFD7BC83, 0xFF83633D, 0xFFF0D89A};
            case StarChartItem.BODY_URANUS -> new int[] {0xFF50B9BB, 0xFF286E7A, 0xFF86E2DC};
            case StarChartItem.BODY_NEPTUNE -> new int[] {0xFF3569C8, 0xFF1E367A, 0xFF5EA2F0};
            case StarChartItem.BODY_PLUTO -> new int[] {0xFFB79C86, 0xFF6E5B55, 0xFFD9C5A9};
            default -> new int[] {0xFFB7B7AE, 0xFF696963, 0xFFE0E0D6};
        };
    }

    private static int shade(int color, int delta) {
        int r = Math.max(0, Math.min(255, ((color >> 16) & 255) + delta));
        int g = Math.max(0, Math.min(255, ((color >> 8) & 255) + delta));
        int b = Math.max(0, Math.min(255, (color & 255) + delta));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
