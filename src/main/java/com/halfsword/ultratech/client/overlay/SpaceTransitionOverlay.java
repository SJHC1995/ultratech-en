package com.halfsword.ultratech.client.overlay;

import com.halfsword.ultratech.client.gecko.SpaceTravelSceneRenderer;
import com.halfsword.ultratech.content.SpaceflightMath;
import com.halfsword.ultratech.item.OxygenTankItem;
import com.halfsword.ultratech.item.OrbitalAscentDeviceItem;
import com.halfsword.ultratech.item.StarChartItem;
import com.halfsword.ultratech.client.state.ClientSpaceTravelState;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.world.SpaceTransitionHandler;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.Locale;

public final class SpaceTransitionOverlay {
    private static final double START_Y = 950.0D;
    private static final double FULL_Y = 1000.0D;
    private static final double LUNAR_RETURN_START_Y = 950.0D;
    private static final double LUNAR_RETURN_FULL_Y = 1000.0D;
    private static final double LUNAR_RETURN_MAX_ASCENT_SPEED = 0.08D;
    private static final ResourceLocation SUN = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_sun.png");
    private static final ResourceLocation EARTH = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_earth.png");
    private static final ResourceLocation MOON = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_moon.png");
    private static final ResourceLocation MERCURY = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_mercury.png");
    private static final ResourceLocation VENUS = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_venus.png");
    private static final ResourceLocation MARS = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_mars.png");
    private static final ResourceLocation CERES = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_ceres.png");
    private static final ResourceLocation VESTA = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_vesta.png");
    private static final ResourceLocation JUPITER = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_jupiter.png");
    private static final ResourceLocation SATURN = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_saturn.png");
    private static final ResourceLocation URANUS = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_uranus.png");
    private static final ResourceLocation NEPTUNE = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_neptune.png");
    private static final ResourceLocation PLUTO = com.halfsword.ultratech.UltraTech.id("textures/gui/planet_pluto.png");
    private static long lastDimensionChangeTick;
    private static String lastDimension = "";

    private SpaceTransitionOverlay() {
    }

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            return;
        }
        String currentDimension = minecraft.level.dimension().location().toString();
        if (!currentDimension.equals(lastDimension)) {
            lastDimension = currentDimension;
            lastDimensionChangeTick = minecraft.player.tickCount;
        }

        boolean inOverworld = minecraft.level.dimension().equals(Level.OVERWORLD);
        boolean inSpaceTransit = minecraft.level.dimension().equals(UltraTechDimensions.SPACE);
        boolean onMoon = minecraft.level.dimension().equals(UltraTechDimensions.MOON)
                || minecraft.level.dimension().equals(UltraTechDimensions.LUNAR);
        boolean inSpaceDimension = onMoon
                || minecraft.level.dimension().equals(UltraTechDimensions.MARTIAN)
                || minecraft.level.dimension().equals(UltraTechDimensions.MERCURIAN)
                || minecraft.level.dimension().equals(UltraTechDimensions.VENUSIAN)
                || minecraft.level.dimension().equals(UltraTechDimensions.CERES)
                || minecraft.level.dimension().equals(UltraTechDimensions.VESTA)
                || inSpaceTransit;
        if (inSpaceTransit) {
            renderSpaceTravel(graphics, width, height, partialTick);
            return;
        }
        if (inSpaceDimension) {
            renderOxygenHud(graphics, width, height);
        }
        int arrivalTicks = minecraft.player.tickCount - (int) lastDimensionChangeTick;
        boolean arrivalOverlay = arrivalTicks >= 0 && arrivalTicks < 80 && inSpaceDimension;
        boolean stableMoonReturn = inSpaceDimension
                && minecraft.player.getY() >= LUNAR_RETURN_START_Y
                && minecraft.player.getDeltaMovement().y <= LUNAR_RETURN_MAX_ASCENT_SPEED;
        boolean transitionZone = inOverworld && minecraft.player.getY() >= START_Y
                || stableMoonReturn;
        if (!transitionZone && !arrivalOverlay) {
            return;
        }

        double startY = inSpaceDimension ? LUNAR_RETURN_START_Y : START_Y;
        double fullY = inSpaceDimension ? LUNAR_RETURN_FULL_Y : FULL_Y;
        double heightProgress = Math.max(0.0D, Math.min(1.0D, (minecraft.player.getY() - startY) / (fullY - startY)));
        boolean ready = hasCalibratedChart() && minecraft.player.getInventory().contains(ModItems.SPACECRAFT_NAVIGATION_CORE.get().getDefaultInstance());
        float pulse = (float) (0.55D + 0.25D * Math.sin((minecraft.player.tickCount + partialTick) * 0.18D));
        int alpha = (int) (Math.max(arrivalOverlay ? 0.55D : 0.0D, heightProgress * 0.72D) * 255.0D);
        if (alpha <= 0) {
            return;
        }

        int tint = inSpaceDimension ? 0xAA181020 : 0xAA061024;
        graphics.fill(0, 0, width, height, (alpha << 24) | (tint & 0x00FFFFFF));
        drawStars(graphics, width, height, minecraft.player.tickCount);

        int panelW = 210;
        int panelH = 54;
        int x = (width - panelW) / 2;
        int y = height / 2 - 42;
        graphics.fill(x, y, x + panelW, y + panelH, 0xCC07101C);
        graphics.fill(x + 2, y + 2, x + panelW - 2, y + 4, ready ? 0xFF38D7FF : 0xFFFFD36A);
        Component title = inSpaceDimension
                ? Component.translatable(returnTitleKey(minecraft.level))
                : Component.translatable("overlay.ultratech.space_transition.launch_title");
        graphics.drawCenteredString(minecraft.font, title, width / 2, y + 10, 0xFFEAF6FF);
        int barW = 160;
        int barX = width / 2 - barW / 2;
        int barY = y + 28;
        int fill = arrivalOverlay ? barW : (int) (barW * heightProgress);
        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + 8, 0xFF02050A);
        graphics.fill(barX, barY, barX + barW, barY + 7, 0xFF102030);
        graphics.fill(barX, barY, barX + fill, barY + 7, ready ? 0xFF38D7FF : 0xFFFFD36A);
        graphics.fill(barX, barY, barX + Math.max(1, (int) (fill * pulse)), barY + 1, 0xAAFFFFFF);
        Component status = ready
                ? Component.translatable("overlay.ultratech.space_transition.ready")
                : Component.translatable("overlay.ultratech.space_transition.need_navigation");
        graphics.drawCenteredString(minecraft.font, status, width / 2, y + 40, ready ? 0xFFB8FFFF : 0xFFFFD36A);
    }

    private static boolean hasCalibratedChart() {
        Minecraft minecraft = Minecraft.getInstance();
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (stack.getItem() instanceof StarChartItem && StarChartItem.isSpacecraftCalibrated(stack)) {
                return true;
            }
        }
        return false;
    }

    private static void renderSpaceTravel(GuiGraphics graphics, int width, int height, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientSpaceTravelState.Snapshot synced = ClientSpaceTravelState.snapshot();
        CompoundTag data = minecraft.player.getPersistentData();
        String body = synced.active() ? synced.body() : data.contains(SpaceTransitionHandler.SPACE_TRAVEL_BODY_TAG)
                ? data.getString(SpaceTransitionHandler.SPACE_TRAVEL_BODY_TAG)
                : chartBody();
        boolean returning = synced.active() ? synced.returning() : data.getBoolean(SpaceTransitionHandler.SPACE_TRAVEL_RETURN_TAG);
        long ticks = synced.active() ? synced.ticks() : data.getLong(SpaceTransitionHandler.SPACE_TRAVEL_TICKS_TAG);
        long duration = Math.max(1L, synced.active() ? synced.duration() : data.getLong(SpaceTransitionHandler.SPACE_TRAVEL_DURATION_TAG));
        boolean hasSyncedTravelData = synced.active() || data.getBoolean(SpaceTransitionHandler.SPACE_TRAVEL_ACTIVE_TAG)
                && data.contains(SpaceTransitionHandler.SPACE_TRAVEL_DURATION_TAG)
                && duration > 1L;
        double progress = hasSyncedTravelData
                ? Math.max(0.0D, Math.min(1.0D, ticks / (double) duration))
                : spacePositionProgress(body);
        double time = minecraft.player.tickCount + partialTick;
        double cruiseSpeedOfLight = SpaceflightMath.speedOfLightMultiplier(body, minecraft.level.getGameTime(), duration,
                hasCreativeSpaceflight(minecraft));

        graphics.fill(0, 0, width, height, 0xFF01030A);
        drawDeepSpace(graphics, width, height, time, progress, returning, cruiseSpeedOfLight);
        SpaceTravelSceneRenderer.render(graphics, 0, 0, width, height, partialTick, body, progress, returning, cruiseSpeedOfLight);

        int panelW = Math.min(300, width - 28);
        int panelH = 64;
        int px = (width - panelW) / 2;
        int py = 18;
        graphics.fill(px, py, px + panelW, py + panelH, 0xAA061024);
        graphics.fill(px + 2, py + 2, px + panelW - 2, py + 4, returning ? 0xFF57D36A : 0xFF38D7FF);
        Component title = returning
                ? Component.translatable("overlay.ultratech.space_transition.space_return_title")
                : Component.translatable("overlay.ultratech.space_transition.space_travel_title", Component.translatable(StarChartItem.bodyTranslationKey(body)));
        graphics.drawCenteredString(minecraft.font, title, width / 2, py + 10, 0xFFEAF6FF);
        int barW = panelW - 38;
        int barX = px + 19;
        int barY = py + 31;
        int fill = (int) Math.round(barW * progress);
        graphics.fill(barX - 1, barY - 1, barX + barW + 1, barY + 9, 0xFF02050A);
        graphics.fill(barX, barY, barX + barW, barY + 8, 0xFF102030);
        graphics.fill(barX, barY, barX + fill, barY + 8, returning ? 0xFF57D36A : 0xFF38D7FF);
        graphics.drawCenteredString(minecraft.font,
                Component.translatable("overlay.ultratech.space_transition.space_eta", String.format(Locale.ROOT, "%.2f", Math.min(100.0D, progress * 100.0D))),
                width / 2, py + 44, 0xFFB8FFFF);
        graphics.drawCenteredString(minecraft.font,
                Component.translatable("overlay.ultratech.space_transition.space_ticks", ticks, duration),
                width / 2, py + 55, 0xFF7896B8);
    }

    private static void drawDeepSpace(GuiGraphics graphics, int width, int height, double time, double progress,
                                      boolean returning, double cruiseSpeedOfLight) {
        double speed = travelSpeed(progress, returning) * Math.max(0.02D, Math.min(1.0D, cruiseSpeedOfLight / 5.0D));
        double pixelsPerTick = 2.0D + speed * 52.0D;
        int streakLength = Math.max(1, (int) Math.round(1.0D + speed * speed * 24.0D));
        for (int i = 0; i < 120; i++) {
            double parallax = 0.45D + (i % 5) * 0.22D;
            int driftX = (int) Math.round(time * pixelsPerTick * parallax);
            int driftY = (int) Math.round(time * pixelsPerTick * 0.38D * parallax);
            int x = Math.floorMod(i * 73 + (returning ? driftX : -driftX), Math.max(1, width));
            int y = Math.floorMod(i * 41 + (returning ? -driftY : driftY), Math.max(1, height));
            int color = i % 8 == 0 ? 0xFFEAF6FF : i % 3 == 0 ? 0xAA88CCFF : 0x885A7CBB;
            for (int segment = 0; segment < streakLength; segment++) {
                int sx = x + (returning ? segment : -segment);
                int sy = y + (returning ? -segment / 3 : segment / 3);
                if (sx >= 0 && sx < width && sy >= 0 && sy < height) {
                    graphics.fill(sx, sy, sx + 1, sy + 1, color);
                }
            }
        }
    }

    private static double travelSpeed(double progress, boolean returning) {
        double clamped = Math.max(0.0D, Math.min(1.0D, progress));
        if (clamped < 0.025D) {
            return 0.10D + clamped / 0.025D * 0.35D;
        }
        if (clamped < 0.05D) {
            return 0.45D + (clamped - 0.025D) / 0.025D * 0.55D;
        }
        if (clamped < 0.90D) {
            return 0.82D;
        }
        if (clamped < 0.95D) {
            return 0.82D - (clamped - 0.90D) / 0.05D * 0.52D;
        }
        return returning ? 0.18D : 0.12D;
    }

    private static boolean hasCreativeSpaceflight(Minecraft minecraft) {
        if (minecraft.player == null || minecraft.player.isCreative() || minecraft.player.isSpectator()) {
            return true;
        }
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (stack.is(ModItems.ORBITAL_ASCENT_DEVICE.get()) && OrbitalAscentDeviceItem.isCreativeSpaceflight(stack)) {
                return true;
            }
        }
        return false;
    }

    private static double spacePositionProgress(String body) {
        Minecraft minecraft = Minecraft.getInstance();
        double distance = Math.max(1.0D, SpaceTransitionHandler.spacePathDistanceForBody(body));
        return Math.max(0.0D, Math.min(1.0D, (minecraft.player.getZ() - 0.5D) / distance));
    }

    private static void drawTravelPath(GuiGraphics graphics, int width, int height, double progress, double time) {
        int startX = 58;
        int startY = height - 42;
        int endX = width - 54;
        int endY = height / 2;
        for (int i = 0; i <= 56; i++) {
            double t = i / 56.0D;
            int x = (int) Math.round(startX + (endX - startX) * t);
            int y = (int) Math.round(startY + (endY - startY) * t - Math.sin(t * Math.PI) * 52.0D);
            int color = t <= progress ? 0xFF38D7FF : 0x5538D7FF;
            graphics.fill(x, y, x + 2, y + 1, color);
        }
        int shipX = (int) Math.round(startX + (endX - startX) * progress);
        int shipY = (int) Math.round(startY + (endY - startY) * progress - Math.sin(progress * Math.PI) * 52.0D);
        int pulse = ((int) time / 5) % 2;
        graphics.fill(shipX - 3 - pulse, shipY - 2 - pulse, shipX + 4 + pulse, shipY + 3 + pulse, 0xFFEAF6FF);
        graphics.fill(shipX - 8, shipY + 2, shipX - 3, shipY + 3, 0xFFFF8A4A);
    }

    private static void drawApproachFrame(GuiGraphics graphics, int x, int y, int size, double time) {
        int pulse = ((int) time / 7) % 4;
        int r = 4 + pulse;
        int color = 0xFF38D7FF;
        graphics.fill(x - r, y - r, x + 18, y - r + 1, color);
        graphics.fill(x - r, y - r, x - r + 1, y + 18, color);
        graphics.fill(x + size - 18, y - r, x + size + r, y - r + 1, color);
        graphics.fill(x + size + r - 1, y - r, x + size + r, y + 18, color);
        graphics.fill(x - r, y + size + r - 1, x + 18, y + size + r, color);
        graphics.fill(x - r, y + size - 18, x - r + 1, y + size + r, color);
        graphics.fill(x + size - 18, y + size + r - 1, x + size + r, y + size + r, color);
        graphics.fill(x + size + r - 1, y + size - 18, x + size + r, y + size + r, color);
    }

    private static void blitSquare(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size) {
        graphics.blit(texture, x, y, size, size, 0.0F, 0.0F, 64, 64, 64, 64);
    }

    private static void drawPlanetChip(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size, int accent) {
        graphics.fill(x - 3, y - 3, x + size + 3, y + size + 3, 0xCC02050A);
        graphics.fill(x - 2, y - 2, x + size + 2, y - 1, accent);
        graphics.fill(x - 2, y + size + 1, x + size + 2, y + size + 2, accent);
        graphics.fill(x - 2, y - 2, x - 1, y + size + 2, accent);
        graphics.fill(x + size + 1, y - 2, x + size + 2, y + size + 2, accent);
        drawPlanetIcon(graphics, texture, x, y, size);
    }

    private static void drawPlanetIcon(GuiGraphics graphics, ResourceLocation texture, int x, int y, int size) {
        if (MOON.equals(texture)) {
            drawProceduralMoon(graphics, x, y, size);
            return;
        }
        blitSquare(graphics, texture, x, y, size);
    }

    private static void drawProceduralMoon(GuiGraphics graphics, int x, int y, int size) {
        graphics.fill(x, y, x + size, y + size, 0xFF05070C);
        int cx = x + size / 2;
        int cy = y + size / 2;
        int radius = Math.max(6, size / 2 - 3);
        for (int py = -radius; py <= radius; py++) {
            int row = (int) Math.sqrt(Math.max(0, radius * radius - py * py));
            int shade = 210 - Math.max(0, py + radius) * 26 / Math.max(1, radius);
            int color = 0xFF000000 | (shade << 16) | (shade << 8) | shade;
            graphics.fill(cx - row, cy + py, cx + row + 1, cy + py + 1, color);
        }
        int crater = Math.max(2, size / 10);
        drawCrater(graphics, cx - size / 6, cy - size / 5, crater + 1);
        drawCrater(graphics, cx + size / 5, cy + size / 8, crater);
        drawCrater(graphics, cx - size / 12, cy + size / 4, Math.max(1, crater - 1));
        graphics.fill(x + 2, y + 2, x + size - 2, y + 3, 0x33FFFFFF);
    }

    private static void drawCrater(GuiGraphics graphics, int cx, int cy, int radius) {
        for (int py = -radius; py <= radius; py++) {
            int row = (int) Math.sqrt(Math.max(0, radius * radius - py * py));
            graphics.fill(cx - row, cy + py, cx + row + 1, cy + py + 1, 0x554A4A4A);
        }
    }

    private static String chartBody() {
        Minecraft minecraft = Minecraft.getInstance();
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (stack.getItem() instanceof StarChartItem && StarChartItem.isSpacecraftCalibrated(stack)) {
                return StarChartItem.targetBody(stack);
            }
        }
        return StarChartItem.BODY_MOON;
    }

    private static ResourceLocation planetTexture(String body) {
        return switch (body) {
            case StarChartItem.BODY_MERCURY -> MERCURY;
            case StarChartItem.BODY_VENUS -> VENUS;
            case StarChartItem.BODY_MARS -> MARS;
            case StarChartItem.BODY_CERES -> CERES;
            case StarChartItem.BODY_VESTA -> VESTA;
            case StarChartItem.BODY_JUPITER -> JUPITER;
            case StarChartItem.BODY_SATURN -> SATURN;
            case StarChartItem.BODY_URANUS -> URANUS;
            case StarChartItem.BODY_NEPTUNE -> NEPTUNE;
            case StarChartItem.BODY_PLUTO -> PLUTO;
            default -> MOON;
        };
    }

    private static int sunSizeFor(String body) {
        return switch (body) {
            case StarChartItem.BODY_MERCURY -> 78;
            case StarChartItem.BODY_VENUS -> 66;
            case StarChartItem.BODY_MARS -> 42;
            case StarChartItem.BODY_CERES -> 32;
            case StarChartItem.BODY_VESTA -> 31;
            case StarChartItem.BODY_JUPITER -> 24;
            case StarChartItem.BODY_SATURN -> 18;
            case StarChartItem.BODY_URANUS -> 12;
            case StarChartItem.BODY_NEPTUNE -> 10;
            case StarChartItem.BODY_PLUTO -> 8;
            default -> 54;
        };
    }

    private static int destinationSizeFor(String body) {
        return switch (body) {
            case StarChartItem.BODY_MOON -> 44;
            case StarChartItem.BODY_JUPITER -> 110;
            case StarChartItem.BODY_SATURN -> 104;
            case StarChartItem.BODY_URANUS, StarChartItem.BODY_NEPTUNE -> 86;
            case StarChartItem.BODY_CERES, StarChartItem.BODY_VESTA -> 52;
            case StarChartItem.BODY_PLUTO -> 48;
            default -> 74;
        };
    }

    private static String returnTitleKey(net.minecraft.client.multiplayer.ClientLevel level) {
        if (level.dimension().equals(UltraTechDimensions.MARTIAN)) {
            return "overlay.ultratech.space_transition.return_title_mars";
        }
        if (level.dimension().equals(UltraTechDimensions.MERCURIAN)) {
            return "overlay.ultratech.space_transition.return_title_mercury";
        }
        if (level.dimension().equals(UltraTechDimensions.VENUSIAN)) {
            return "overlay.ultratech.space_transition.return_title_venus";
        }
        if (level.dimension().equals(UltraTechDimensions.CERES)) {
            return "overlay.ultratech.space_transition.return_title_ceres";
        }
        if (level.dimension().equals(UltraTechDimensions.VESTA)) {
            return "overlay.ultratech.space_transition.return_title_vesta";
        }
        return "overlay.ultratech.space_transition.return_title_moon";
    }

    private static void renderOxygenHud(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        int oxygen = 0;
        int capacity = OxygenTankItem.CAPACITY;
        for (ItemStack stack : minecraft.player.getInventory().items) {
            if (stack.is(ModItems.OXYGEN_TANK.get())) {
                oxygen = Math.max(oxygen, OxygenTankItem.oxygen(stack));
            }
        }
        int barW = 86;
        int x = width - barW - 12;
        int y = height - 58;
        int fill = capacity <= 0 ? 0 : oxygen * barW / capacity;
        graphics.fill(x - 2, y - 2, x + barW + 2, y + 12, 0xAA05080E);
        graphics.fill(x, y, x + barW, y + 8, 0xFF102030);
        graphics.fill(x, y, x + fill, y + 8, oxygen > capacity / 5 ? 0xFF62D7FF : 0xFFFF5F5F);
        graphics.drawString(minecraft.font, Component.translatable("overlay.ultratech.oxygen", oxygen, capacity), x, y - 11, 0xFFEAF6FF, false);
    }

    private static void drawStars(GuiGraphics graphics, int width, int height, int tick) {
        for (int i = 0; i < 36; i++) {
            int x = Math.floorMod(i * 47 + tick / 2, Math.max(1, width));
            int y = Math.floorMod(i * 29 + tick / 3, Math.max(1, height));
            int color = (i % 4 == 0) ? 0xFFFFFFFF : 0xAA88CCFF;
            graphics.fill(x, y, x + 1, y + 1, color);
        }
    }
}
