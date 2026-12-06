package com.halfsword.ultratech.client.gecko;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.halfsword.ultratech.item.StarChartItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public final class SpaceTravelSceneRenderer {
    private static final SpaceTravelSceneAnimatable SCENE = new SpaceTravelSceneAnimatable();
    private static final GeoObjectRenderer<SpaceTravelSceneAnimatable> RENDERER =
            new GeoObjectRenderer<>(new SpaceTravelSceneModel()).withScale(1.0F);
    private static final StarshipAnimator STARSHIP = new StarshipAnimator();
    private static final StarshipRenderer STARSHIP_RENDERER = new StarshipRenderer();

    private SpaceTravelSceneRenderer() {
    }

    public static void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTick,
                              String body, double progress, boolean returning, double cruiseSpeedOfLight) {
        Minecraft minecraft = Minecraft.getInstance();
        long gameTime = minecraft.level == null ? System.currentTimeMillis() / 50L : minecraft.level.getGameTime();
        double tick = gameTime + partialTick;
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        STARSHIP.update(tick, body, clamped, returning, cruiseSpeedOfLight);

        graphics.enableScissor(x, y, x + width, y + height);
        STARSHIP_RENDERER.renderTravelScene(graphics, STARSHIP, x, y, width, height, partialTick);
        graphics.disableScissor();
        return;
        /*
        SCENE.update(tick, body, clamped, returning);

        graphics.enableScissor(x, y, x + width, y + height);
        int targetX = x + (int) Math.round(width * (returning ? 0.28D : 0.72D));
        int targetY = y + (int) Math.round(height * 0.47D);
        int targetSize = (int) Math.round(Math.max(58.0D, Math.min(96.0D, height * 0.17D + clamped * 24.0D)));
        double cruise = Math.min(1.0D, clamped / 0.82D);
        int startX = x + (int) Math.round(width * (returning ? 0.78D : 0.20D));
        int startY = y + (int) Math.round(height * 0.70D);
        int endX = targetX + (returning ? targetSize : -targetSize);
        int endY = targetY + targetSize / 3;
        double arc = Math.sin(cruise * Math.PI);
        int shipX = (int) Math.round(startX + (endX - startX) * cruise);
        int shipY = (int) Math.round(startY + (endY - startY) * cruise - arc * height * 0.08D);
        if (clamped >= 0.82D) {
            double a = tick * 0.035D;
            shipX = targetX + (int) Math.round(Math.cos(a) * targetSize * 0.92D);
            shipY = targetY + (int) Math.round(Math.sin(a) * targetSize * 0.38D);
        }
        drawTravelRoute(graphics, startX, startY, endX, endY, targetSize, cruise, height);
        drawOrbit(graphics, targetX, targetY, targetSize, tick, clamped);
        drawBlockPlanet(graphics, targetX, targetY, targetSize, body, tick);

        graphics.flush();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        double approach = Math.max(0.0D, (clamped - 0.62D) / 0.38D);
        pose.translate(shipX, shipY, 300.0D);
        pose.mulPose(Axis.XP.rotationDegrees(18.0F - (float) (approach * 3.0D)));
        pose.mulPose(Axis.YP.rotationDegrees((float) (returning ? 174.0D - cruise * 18.0D : 6.0D + cruise * 18.0D)));
        pose.mulPose(Axis.ZP.rotationDegrees((float) (returning ? -8.0D : 8.0D)));
        float baseScale = Math.max(3.2F, Math.min(5.2F, width / 190.0F));
        float zoom = (float) (1.0D - cruise * 0.16D + approach * 0.08D);
        pose.scale(baseScale * zoom, -baseScale * zoom, baseScale * zoom);
        RENDERER.render(pose, SCENE, graphics.bufferSource(), null, null, LightTexture.FULL_BRIGHT);
        pose.popPose();

        graphics.flush();
        RenderSystem.disableDepthTest();
        graphics.disableScissor();
        */
    }

    private static void drawTravelRoute(GuiGraphics graphics, int startX, int startY, int endX, int endY,
                                        int targetSize, double progress, int height) {
        int steps = 34;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            int px = (int) Math.round(startX + (endX - startX) * t);
            int py = (int) Math.round(startY + (endY - startY) * t - Math.sin(t * Math.PI) * height * 0.08D);
            int color = t <= progress ? 0xCC39DFFF : 0x3339DFFF;
            int size = t <= progress ? 2 : 1;
            if (Math.abs(px - endX) < targetSize / 2 && Math.abs(py - endY) < targetSize / 3) {
                continue;
            }
            graphics.fill(px, py, px + size, py + size, color);
        }
    }

    private static void drawOrbit(GuiGraphics graphics, int cx, int cy, int size, double tick, double progress) {
        int alpha = progress < 0.45D ? 0x44 : 0x88;
        int color = (alpha << 24) | 0x39DFFF;
        int rx = size + 16;
        int ry = Math.max(18, size / 3);
        for (int i = 0; i < 72; i += 2) {
            double a = (i / 72.0D) * Math.PI * 2.0D + tick * 0.01D;
            int x = cx + (int) Math.round(Math.cos(a) * rx);
            int y = cy + (int) Math.round(Math.sin(a) * ry);
            if (i % 6 != 0) {
                graphics.fill(x, y, x + 2, y + 1, color);
            }
        }
    }

    private static void drawBlockPlanet(GuiGraphics graphics, int cx, int cy, int size, String body, double tick) {
        int[] palette = planetPalette(body);
        int half = size / 2;
        int depth = Math.max(8, size / 7);
        graphics.fill(cx - half + depth, cy - half - depth, cx + half + depth, cy - half, shade(palette[0], 32));
        graphics.fill(cx + half, cy - half, cx + half + depth, cy + half - depth, shade(palette[1], -24));
        graphics.fill(cx - half, cy - half, cx + half, cy + half, palette[0]);
        graphics.fill(cx - half + 3, cy - half + 3, cx + half - 3, cy - half + 5, 0x66FFFFFF);
        int drift = (int) Math.floor(tick / 9.0D) % Math.max(1, size);
        for (int i = 0; i < 5; i++) {
            int y = cy - half + 10 + i * Math.max(8, size / 7);
            int left = cx - half + 5 + Math.floorMod(drift + i * 13, Math.max(1, size / 3));
            int right = Math.min(cx + half - 4, left + size / 3 + i * 3);
            graphics.fill(left, y, right, y + Math.max(3, size / 18), palette[2]);
        }
        graphics.fill(cx + half - size / 5, cy - half + size / 8, cx + half - size / 14, cy + half - size / 10, 0x33000000);
        if (StarChartItem.BODY_SATURN.equals(body)) {
            graphics.fill(cx - half - depth, cy - 2, cx + half + depth * 2, cy + 1, 0xCCDEC18A);
            graphics.fill(cx - half, cy + 3, cx + half + depth, cy + 4, 0x998E7148);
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
