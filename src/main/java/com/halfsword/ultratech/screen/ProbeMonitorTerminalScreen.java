package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.menu.ProbeMonitorTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class ProbeMonitorTerminalScreen extends AbstractContainerScreen<ProbeMonitorTerminalMenu> {
    private static final ResourceLocation STAR_CHART = UltraTech.id("textures/gui/advanced_star_chart_map.png");
    private static final ResourceLocation EARTH_ICON = UltraTech.id("textures/gui/planet_earth.png");
    private static final ResourceLocation MOON_ICON = UltraTech.id("textures/gui/planet_moon.png");
    private static final ResourceLocation MARS_ICON = UltraTech.id("textures/gui/planet_mars.png");
    private static final ResourceLocation MERCURY_ICON = UltraTech.id("textures/gui/planet_mercury.png");
    private static final ResourceLocation VENUS_ICON = UltraTech.id("textures/gui/planet_venus.png");
    private static final ResourceLocation CERES_ICON = UltraTech.id("textures/gui/planet_ceres.png");
    private static final ResourceLocation VESTA_ICON = UltraTech.id("textures/gui/planet_vesta.png");
    private static final ResourceLocation SATURN_ICON = UltraTech.id("textures/gui/planet_saturn.png");
    private static final ResourceLocation URANUS_ICON = UltraTech.id("textures/gui/planet_uranus.png");
    private static final ResourceLocation NEPTUNE_ICON = UltraTech.id("textures/gui/planet_neptune.png");
    private static final ResourceLocation PLUTO_ICON = UltraTech.id("textures/gui/planet_pluto.png");

    private static final int FRAME = 0xFF1C1C1C;
    private static final int PAPER = 0xFFBDBDBD;
    private static final int PANEL = 0xFFBEBEBE;
    private static final int PANEL_INSET = 0xFFCFCFCF;
    private static final int INK = 0xFF333333;
    private static final int DIM = 0xFF515151;
    private static final int SPACE = 0xFF020610;
    private static final int SPACE_EDGE = 0xFF0B1220;

    private static final int STAR_X = 28;
    private static final int STAR_Y = 34;
    private static final int STAR_W = 206;
    private static final int STAR_H = 112;
    private static final int STAR_TEX_W = 1536;
    private static final int STAR_TEX_H = 1024;
    private static final BodyPoint[] OVERVIEW_BODIES = {
            new BodyPoint(0, 816, 654, 13),
            new BodyPoint(1, 529, 748, 24),
            new BodyPoint(2, 651, 420, 15),
            new BodyPoint(3, 557, 536, 20),
            new BodyPoint(4, 641, 281, 10),
            new BodyPoint(5, 683, 284, 9),
            new BodyPoint(6, 1137, 188, 84),
            new BodyPoint(7, 1324, 509, 56),
            new BodyPoint(8, 307, 831, 65),
            new BodyPoint(9, 1164, 862, 35)
    };

    private static final int STATUS_X = 248;
    private static final int STATUS_Y = 34;
    private static final int STATUS_W = 100;
    private static final int STATUS_H = 112;

    private static final int INV_X = 18;
    private static final int INV_Y = 154;
    private static final int INV_W = 176;
    private static final int INV_H = 88;

    private static final int PARTS_X = 204;
    private static final int PARTS_Y = 154;
    private static final int PARTS_W = 132;
    private static final int PARTS_H = 88;
    private static final int BODY_BTN_X = STAR_X;
    private static final int BODY_BTN_Y = 18;
    private static final int BODY_BTN_W = 27;
    private static final int BODY_BTN_H = 12;
    private static final int BODY_BTN_GAP = 2;
    private static final int BODY_PAGE_COUNT = SpaceBody.IMPLEMENTED.size() + 1;
    private static final int BODY_TRACK_Y = BODY_BTN_Y - 5;
    private static final int BODY_TRACK_W = BODY_PAGE_COUNT * BODY_BTN_W + (BODY_PAGE_COUNT - 1) * BODY_BTN_GAP;
    private boolean draggingBodySelector;
    private int draggedBodyPage = -1;
    private int lastSentBodyPage = -1;

    public ProbeMonitorTerminalScreen(ProbeMonitorTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 360;
        imageHeight = 248;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = INV_X + 8;
        inventoryLabelY = INV_Y + 6;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderInfo(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        drawShell(g, x, y);
        drawBodySelector(g, x, y);
        drawStarMonitor(g, x + STAR_X, y + STAR_Y, partialTick, mouseX, mouseY);
        drawStatusPanel(g, x + STATUS_X, y + STATUS_Y);
        drawInventoryPanel(g, x + INV_X, y + INV_Y);
        drawPartsPanel(g, x + PARTS_X, y + PARTS_Y);
    }

    private void drawShell(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, FRAME);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, PAPER);
        g.fill(x + 6, y + 6, x + imageWidth - 6, y + imageHeight - 6, 0xFFD7D7D7);
        g.fill(x + 10, y + 10, x + imageWidth - 10, y + imageHeight - 10, PANEL);
        g.fill(x + 2, y - 26, x + 150, y, 0xFF0A0A0A);
        g.fill(x + 4, y - 23, x + 147, y - 3, 0xFF171717);
        g.fill(x + 6, y - 21, x + 145, y - 20, 0xFF00D8FF);
        drawFit(g, title, x + 10, y - 19, 132, 0xFFEAF2FF);
    }

    private void drawBodySelector(GuiGraphics g, int x, int y) {
        int sliderY = y + BODY_TRACK_Y;
        g.fill(x + BODY_BTN_X, sliderY, x + BODY_BTN_X + BODY_TRACK_W, sliderY + 2, 0xFF3E3E3E);
        for (int page = 0; page < BODY_PAGE_COUNT; page++) {
            int bx = x + BODY_BTN_X + page * (BODY_BTN_W + BODY_BTN_GAP);
            int by = y + BODY_BTN_Y;
            boolean overview = page == 0;
            int body = page - 1;
            boolean selected = draggingBodySelector && draggedBodyPage >= 0
                    ? page == draggedBodyPage
                    : overview ? menu.isOverviewPage() : menu.selectedBody() == body;
            boolean available = overview || canOpenBody(body);
            int border = selected ? 0xFF00D8FF : available ? 0xFF57D36A : 0xFF5B5B5B;
            int fill = selected ? 0xFF102E3A : available ? 0xFF242F35 : 0xFF1A1A1A;
            if (selected) {
                g.fill(bx + 4, sliderY - 2, bx + BODY_BTN_W - 4, sliderY + 4, draggingBodySelector ? 0xFFFFD36A : 0xFF00D8FF);
            }
            g.fill(bx, by, bx + BODY_BTN_W, by + BODY_BTN_H, border);
            g.fill(bx + 1, by + 1, bx + BODY_BTN_W - 1, by + BODY_BTN_H - 1, fill);
            Component name = overview ? Component.translatable("gui.ultratech.probe.monitor.overview") : Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(body));
            drawFit(g, name, bx + 3, by + 2, BODY_BTN_W - 6, available ? 0xFFEAF2FF : 0xFF8A8A8A, false);
        }
    }

    private void drawStarMonitor(GuiGraphics g, int x, int y, float partialTick, int mouseX, int mouseY) {
        if (menu.isOverviewPage()) {
            drawOverviewStarChart(g, x, y, partialTick, mouseX, mouseY);
            return;
        }
        double time = animationTime(partialTick);
        g.fill(x - 6, y - 6, x + STAR_W + 6, y + STAR_H + 6, 0xFFE8E8E8);
        g.fill(x - 3, y - 3, x + STAR_W + 3, y + STAR_H + 3, 0xFF050505);
        g.fill(x, y, x + STAR_W, y + STAR_H, SPACE);
        g.fill(x + 2, y + 2, x + STAR_W - 2, y + STAR_H - 2, SPACE_EDGE);
        drawStars(g, x + 4, y + 4, STAR_W - 8, STAR_H - 8, time);
        drawOrbitPath(g, x, y, time);
        drawRelayNetwork(g, x, y, time);
        drawPlanets(g, x, y);
        drawProbe(g, x, y, time);
        drawTelemetryOverlay(g, x, y, time);
        drawFit(g, phaseComponent(), x + 8, y + STAR_H - 18, STAR_W - 16, phaseColor(), false);
    }

    private void drawOverviewStarChart(GuiGraphics g, int x, int y, float partialTick, int mouseX, int mouseY) {
        double time = animationTime(partialTick);
        g.fill(x - 6, y - 6, x + STAR_W + 6, y + STAR_H + 6, 0xFFE8E8E8);
        g.fill(x - 3, y - 3, x + STAR_W + 3, y + STAR_H + 3, 0xFF050505);
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(STAR_W / (float) STAR_TEX_W, STAR_H / (float) STAR_TEX_H, 1.0F);
        g.blit(STAR_CHART, 0, 0, 0, 0, STAR_TEX_W, STAR_TEX_H, STAR_TEX_W, STAR_TEX_H);
        g.pose().popPose();
        BodyPoint hovered = hoveredOverviewBody(mouseX, mouseY);
        for (BodyPoint body : OVERVIEW_BODIES) {
            int cx = x + body.guiX();
            int cy = y + body.guiY();
            boolean online = canOpenBody(body.body());
            if (online) {
                drawMapFrame(g, cx, cy, body.guiRadius() + 5, body == hovered ? 0xFF00D8FF : 0xFF57D36A, time);
            }
        }
        drawFit(g, Component.translatable("gui.ultratech.probe.monitor.overview"), x + 8, y + STAR_H - 18, STAR_W - 16, 0xFFEAF2FF, true);
    }

    private void drawMapFrame(GuiGraphics g, int cx, int cy, int radius, int color, double time) {
        int pulse = (int) (Math.sin(time / 6.0D) * 2.0D);
        int r = radius + pulse;
        g.fill(cx - r, cy - r, cx - r + 7, cy - r + 1, color);
        g.fill(cx - r, cy - r, cx - r + 1, cy - r + 7, color);
        g.fill(cx + r - 6, cy - r, cx + r + 1, cy - r + 1, color);
        g.fill(cx + r, cy - r, cx + r + 1, cy - r + 7, color);
        g.fill(cx - r, cy + r, cx - r + 7, cy + r + 1, color);
        g.fill(cx - r, cy + r - 6, cx - r + 1, cy + r + 1, color);
        g.fill(cx + r - 6, cy + r, cx + r + 1, cy + r + 1, color);
        g.fill(cx + r, cy + r - 6, cx + r + 1, cy + r + 1, color);
    }

    private double animationTime(float partialTick) {
        if (minecraft != null && minecraft.level != null) {
            return minecraft.level.getGameTime() + partialTick;
        }
        return System.currentTimeMillis() / 50.0D;
    }

    private void drawStars(GuiGraphics g, int x, int y, int width, int height, double time) {
        int drift = (int) Math.floor(time / 6.0D);
        for (int i = 0; i < 64; i++) {
            int sx = x + Math.floorMod(i * 47 + 11 - drift, width);
            int sy = y + Math.floorMod(i * 31 + 7 + drift / 3, height);
            int color = i % 7 == 0 ? 0xFFFFFFFF : i % 3 == 0 ? 0xFF91B7FF : 0xFF5C6D8F;
            g.fill(sx, sy, sx + 1, sy + 1, color);
        }
        for (int i = 0; i < 9; i++) {
            int sx = x + Math.floorMod(12 + i * 21 - drift / 2, width);
            int sy = y + 18 + (i * 29) % 72;
            int blink = ((int) time + i * 9) % 40 < 20 ? 0x776EA8FF : 0x336EA8FF;
            g.fill(sx, sy, sx + 2, sy + 1, blink);
        }
    }

    private void drawOrbitPath(GuiGraphics g, int x, int y, double time) {
        int startX = x + 34;
        int startY = y + 64;
        int endX = x + STAR_W - 42;
        int endY = y + 54;
        for (int i = 0; i <= 24; i++) {
            int px = startX + (endX - startX) * i / 24;
            double t = i / 24.0D;
            int py = (int) Math.round(startY + (endY - startY) * t - Math.sin(t * Math.PI) * 28.0D);
            boolean pulse = ((int) time / 3 + i) % 9 == 0;
            g.fill(px, py, px + (pulse ? 3 : 2), py + (pulse ? 2 : 1), pulse ? 0xFFEAF2FF : i % 2 == 0 ? 0xFF8DBDFF : 0xFF304D70);
        }
        if (displayPhase() == 5 || displayPhase() == 8) {
            int cx = endX + 16;
            int cy = endY + 4;
            int ring = ((int) time / 6) % 4;
            g.fill(cx - 18 - ring, cy - 8 - ring, cx + 18 + ring, cy - 7 - ring, 0x667AB0FF);
            g.fill(cx - 18 - ring, cy + 8 + ring, cx + 18 + ring, cy + 9 + ring, 0x667AB0FF);
            g.fill(cx - 20 - ring, cy - 3 - ring, cx - 19 - ring, cy + 4 + ring, 0x667AB0FF);
            g.fill(cx + 19 + ring, cy - 3 - ring, cx + 20 + ring, cy + 4 + ring, 0x667AB0FF);
        }
    }

    private void drawPlanets(GuiGraphics g, int x, int y) {
        int originSize = 32;
        int targetSize = 34;
        g.blit(originIcon(menu.body()), x + 18, y + 42 + (42 - originSize) / 2, 0, 0, originSize, originSize, 64, 64);
        g.blit(bodyIcon(menu.body()), x + STAR_W - 62 + (48 - targetSize) / 2, y + 34 + (48 - targetSize) / 2, 0, 0, targetSize, targetSize, 64, 64);
        drawFit(g, originName(menu.body()), x + 18, y + 86, 46, 0xFFCFE8FF, false);
        drawFit(g, Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(menu.body())), x + STAR_W - 68, y + 84, 60, 0xFFCFE8FF, false);
    }

    private void drawRelayNetwork(GuiGraphics g, int x, int y, double time) {
        int originRelays = Math.max(0, menu.originRelayCount());
        int targetRelays = Math.max(0, menu.targetRelayCount());
        int originX = x + 72;
        int originY = y + 37;
        int targetX = x + STAR_W - 78;
        int targetY = y + 29;
        if (originRelays > 0) {
            drawRelayStation(g, originX, originY, originRelays, time, 0xFF57D36A);
            drawSignalArc(g, x + 40, y + 48, originX, originY, time, 0x8857D36A);
        }
        if (targetRelays > 0) {
            drawRelayStation(g, targetX, targetY, targetRelays, time + 11.0D, 0xFF00D8FF);
            drawSignalArc(g, targetX, targetY, x + STAR_W - 38, y + 48, time + 7.0D, 0x8800D8FF);
        }
        if (originRelays > 0 && targetRelays > 0) {
            drawSignalArc(g, originX + 8, originY - 1, targetX - 8, targetY - 1, time + 17.0D, 0x77EAF2FF);
        }
    }

    private void drawRelayStation(GuiGraphics g, int x, int y, int count, double time, int color) {
        int pulse = ((int) time / 8) % 2;
        g.fill(x - 7 - pulse, y - 5 - pulse, x + 8 + pulse, y + 6 + pulse, 0xAA050505);
        g.fill(x - 3, y - 3, x + 4, y + 4, 0xFFE8E8E8);
        g.fill(x - 2, y - 2, x + 3, y + 3, color);
        g.fill(x - 9, y - 1, x - 3, y + 1, 0xFFE8E8E8);
        g.fill(x + 4, y - 1, x + 10, y + 1, 0xFFE8E8E8);
        g.fill(x - 11, y - 3, x - 8, y + 3, color);
        g.fill(x + 9, y - 3, x + 12, y + 3, color);
        drawFit(g, Component.literal("x" + Math.min(99, count)), x + 8, y + 5, 22, 0xFFEAF2FF, false);
    }

    private void drawSignalArc(GuiGraphics g, int sx, int sy, int ex, int ey, double time, int color) {
        int phase = Math.floorMod((int) time, 18);
        for (int i = 0; i <= 18; i++) {
            if ((i + phase) % 3 != 0) {
                continue;
            }
            double t = i / 18.0D;
            int px = (int) Math.round(sx + (ex - sx) * t);
            int py = (int) Math.round(sy + (ey - sy) * t - Math.sin(t * Math.PI) * 12.0D);
            g.fill(px, py, px + 2, py + 2, color);
        }
    }

    private void drawProbe(GuiGraphics g, int x, int y, double time) {
        int progress = Math.max(0, Math.min(10000, menu.progress()));
        double t = progress / 10000.0D;
        int startX = x + 66;
        int startY = y + 64;
        int endX = x + STAR_W - 78;
        int endY = y + 58;
        int px = (int) Math.round(startX + (endX - startX) * t);
        int py = (int) Math.round(startY + (endY - startY) * t - Math.sin(t * Math.PI) * 28.0D);
        int color = menu.status() == 4 ? 0xFFFF4B4B : menu.status() == 2 ? 0xFFFFD36A : 0xFFEFEFEF;
        int pulse = ((int) time / 5) % 2;
        g.fill(px - 2 - pulse, py - 2 - pulse, px + 3 + pulse, py + 3 + pulse, 0xFF050505);
        g.fill(px - 1, py - 1, px + 2, py + 2, color);
        g.fill(px + 2, py, px + 7, py + 1, color);
        if (menu.status() == 1) {
            int flame = ((int) time / 2) % 3;
            g.fill(px - 5 - flame, py + 2, px - 2, py + 3, flame == 0 ? 0xFFFFD36A : 0xFFFF8A4A);
        }
    }

    private void drawTelemetryOverlay(GuiGraphics g, int x, int y, double time) {
        int accent = statusAccent();
        int scanY = y + 20 + Math.floorMod((int) time, STAR_H - 42);
        g.fill(x + 6, scanY, x + STAR_W - 6, scanY + 1, accent & 0x66FFFFFF);
        g.fill(x + 6, y + 24, x + 8, y + 24 + Math.max(1, menu.signal() * 58 / 100), accent);
        g.fill(x + STAR_W - 9, y + 24, x + STAR_W - 7, y + 24 + Math.max(1, menu.progress() * 58 / 10000), 0xFF57D36A);
        if (menu.lastEvent() > 0 && ((int) time / 8) % 2 == 0) {
            g.fill(x + STAR_W - 58, y + 10, x + STAR_W - 10, y + 20, 0xAA331010);
            drawFit(g, Component.translatable("gui.ultratech.probe.monitor.alert"), x + STAR_W - 55, y + 11, 42, 0xFFFFD36A, false);
        }
        if (menu.status() == 3) {
            int sweep = 8 + Math.floorMod((int) time / 2, 30);
            g.fill(x + STAR_W - 65 - sweep, y + 31 - sweep / 3, x + STAR_W - 25 + sweep, y + 32 - sweep / 3, 0x4457D36A);
        }
    }

    private int statusAccent() {
        return switch (menu.status()) {
            case 1 -> 0xFF57D36A;
            case 2 -> 0xFFFFD36A;
            case 3 -> 0xFF00D8FF;
            case 4 -> 0xFFFF5555;
            default -> 0xFF6EA8FF;
        };
    }

    private void drawStatusPanel(GuiGraphics g, int x, int y) {
        drawBox(g, x, y, STATUS_W, STATUS_H);
        int lineY = y + 9;
        drawFit(g, Component.translatable("gui.ultratech.probe.status." + menu.status()), x + 10, lineY, STATUS_W - 20, statusColor(menu.status()));
        lineY += 18;
        drawStatusLine(g, x, lineY, Component.literal(label("gui.ultratech.probe.monitor.target")), pageName());
        lineY += 15;
        drawStatusLine(g, x, lineY, Component.translatable("gui.ultratech.probe.monitor.phase"), phaseComponent());
        lineY += 15;
        drawStatusLine(g, x, lineY, Component.literal(label("gui.ultratech.probe.monitor.link")), linkText());
        lineY += 15;
        drawStatusLine(g, x, lineY, Component.literal(label("gui.ultratech.probe.monitor.signal")), Component.literal(menu.signal() + "%"));
        lineY += 15;
        drawStatusLine(g, x, lineY, Component.literal(label("gui.ultratech.probe.monitor.progress_short")), Component.literal(String.format(java.util.Locale.ROOT, "%.2f%%", menu.progress() / 100.0D)));
        lineY += 15;
        drawStatusLine(g, x, lineY, Component.literal(label("gui.ultratech.probe.monitor.threads")), Component.literal(menu.activeThreadCount() + "/" + menu.maxActiveThreads()));
    }

    private void drawStatusLine(GuiGraphics g, int x, int y, Component label, Component value) {
        int innerX = x + 10;
        int innerW = STATUS_W - 20;
        drawFit(g, label, innerX, y, 38, INK, false);
        drawFit(g, value, innerX + 40, y, innerW - 40, DIM, false);
    }

    private Component linkText() {
        if (menu.linkStatus() == 5) {
            return Component.translatable("gui.ultratech.probe.monitor.link_need_relay");
        }
        if (menu.status() == 0) {
            return Component.translatable("gui.ultratech.probe.monitor.link_none");
        }
        if (menu.status() == 2 || menu.signal() <= 0) {
            return Component.translatable("gui.ultratech.probe.monitor.link_lost");
        }
        if (menu.linkStatus() == 2) {
            return Component.translatable("gui.ultratech.probe.monitor.link_compute_low");
        }
        if (menu.status() == 4) {
            return Component.translatable("gui.ultratech.probe.monitor.link_damaged");
        }
        return Component.translatable("gui.ultratech.probe.monitor.link_synced");
    }

    private void drawInventoryPanel(GuiGraphics g, int x, int y) {
        drawBox(g, x, y, INV_W, INV_H);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slot(g, leftPos + 24 + col * 18, topPos + 164 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slot(g, leftPos + 24 + col * 18, topPos + 222);
        }
    }

    private void drawPartsPanel(GuiGraphics g, int x, int y) {
        drawBox(g, x, y, PARTS_W, PARTS_H);
        drawFit(g, Component.translatable("gui.ultratech.probe.monitor.parts"), x + 10, y + 10, PARTS_W - 20, INK);
        if (!menu.hasSelectedProbe()) {
            drawFit(g, Component.translatable("gui.ultratech.probe.monitor.no_probe_here"), x + 15, y + 42, PARTS_W - 30, DIM, false);
            return;
        }
        drawProbeSchematic(g, x + 12, y + 30);
        drawHealth(g, x + 57, y + 31, "gui.ultratech.probe.part.hull", menu.hullDurability());
        drawHealth(g, x + 57, y + 43, "gui.ultratech.probe.part.antenna", menu.antennaDurability());
        drawHealth(g, x + 57, y + 55, "gui.ultratech.probe.part.engine", menu.engineDurability());
        drawHealth(g, x + 57, y + 67, "gui.ultratech.probe.part.sensor", menu.sensorDurability());
    }

    private void drawProbeSchematic(GuiGraphics g, int x, int y) {
        int hullColor = partColor(menu.hullDurability());
        int antennaColor = partColor(menu.antennaDurability());
        int engineColor = partColor(menu.engineDurability());
        int sensorColor = partColor(menu.sensorDurability());
        g.fill(x + 11, y + 8, x + 30, y + 24, 0xFF101010);
        g.fill(x + 13, y + 10, x + 28, y + 22, hullColor);
        g.fill(x + 4, y + 13, x + 13, y + 17, 0xFF101010);
        g.fill(x + 30, y + 13, x + 39, y + 17, 0xFF101010);
        g.fill(x + 6, y + 14, x + 13, y + 16, sensorColor);
        g.fill(x + 30, y + 14, x + 37, y + 16, sensorColor);
        g.fill(x + 18, y, x + 21, y + 10, 0xFF101010);
        g.fill(x + 19, y + 1, x + 20, y + 9, antennaColor);
        g.fill(x + 14, y + 22, x + 19, y + 31, 0xFF101010);
        g.fill(x + 23, y + 22, x + 28, y + 31, 0xFF101010);
        g.fill(x + 15, y + 23, x + 18, y + 29, engineColor);
        g.fill(x + 24, y + 23, x + 27, y + 29, engineColor);
    }

    private void drawHealth(GuiGraphics g, int x, int y, String key, int value) {
        int percent = Math.max(0, Math.min(100, value));
        drawFit(g, Component.translatable(key), x, y, 18, INK);
        g.fill(x + 21, y + 1, x + 48, y + 9, 0xFF151515);
        int width = Math.max(0, Math.min(25, percent * 25 / 100));
        g.fill(x + 22, y + 2, x + 22 + width, y + 8, partColor(percent));
        drawFit(g, Component.literal(percent + "%"), x + 51, y, 24, INK);
    }

    private void drawBox(GuiGraphics g, int x, int y, int width, int height) {
        g.fill(x, y, x + width, y + height, 0xFF252525);
        g.fill(x + 2, y + 2, x + width - 2, y + height - 2, PANEL_INSET);
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF3A3A3A);
        g.fill(x, y, x + 16, y + 16, 0xFF8F8F8F);
        g.fill(x + 1, y + 1, x + 15, y + 15, 0xFF9E9E9E);
    }

    private ResourceLocation bodyIcon(int body) {
        return switch (body) {
            case 1 -> MARS_ICON;
            case 2 -> MERCURY_ICON;
            case 3 -> VENUS_ICON;
            case 4 -> CERES_ICON;
            case 5 -> VESTA_ICON;
            case 6 -> SATURN_ICON;
            case 7 -> URANUS_ICON;
            case 8 -> NEPTUNE_ICON;
            case 9 -> PLUTO_ICON;
            default -> MOON_ICON;
        };
    }

    private ResourceLocation originIcon(int body) {
        return switch (body) {
            case 1 -> MOON_ICON;
            case 2 -> MARS_ICON;
            case 3 -> MERCURY_ICON;
            case 4 -> VENUS_ICON;
            case 5 -> CERES_ICON;
            case 6 -> VESTA_ICON;
            case 7 -> SATURN_ICON;
            case 8 -> URANUS_ICON;
            case 9 -> NEPTUNE_ICON;
            default -> EARTH_ICON;
        };
    }

    private Component originName(int body) {
        return switch (body) {
            case 1 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(0));
            case 2 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(1));
            case 3 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(2));
            case 4 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(3));
            case 5 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(4));
            case 6 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(5));
            case 7 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(6));
            case 8 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(7));
            case 9 -> Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(8));
            default -> Component.translatable("gui.ultratech.probe.monitor.earth");
        };
    }

    private int statusColor(int status) {
        return switch (status) {
            case 1 -> 0xFF146C2E;
            case 2 -> 0xFF9B6E00;
            case 3 -> 0xFF1060A8;
            case 4 -> 0xFFAA1E1E;
            default -> DIM;
        };
    }

    private int phaseColor() {
        return menu.status() == 4 ? 0xFFFF6B6B : menu.status() == 2 ? 0xFFFFD36A : 0xFFBFE7FF;
    }

    private int displayPhase() {
        if (!menu.hasSelectedProbe()) {
            return menu.status() == 3 ? 6 : 0;
        }
        if (menu.status() == 4) {
            return 7;
        }
        int progress = Math.max(0, Math.min(10000, menu.progress()));
        if (progress >= 10000) {
            return 6;
        }
        if (progress < 1500) {
            return 1;
        }
        if (progress < 7000) {
            return switch (menu.body()) {
                case 1 -> 3;
                case 2 -> 4;
                case 3 -> 9;
                case 4 -> 10;
                case 5 -> 11;
                case 6 -> 12;
                case 7 -> 13;
                case 8 -> 14;
                case 9 -> 15;
                default -> 2;
            };
        }
        if (progress < 9000) {
            return 5;
        }
        return 8;
    }

    private Component phaseComponent() {
        int phase = displayPhase();
        if (phase == 1) {
            return Component.translatable("gui.ultratech.probe.phase.departure", originName(menu.body()));
        }
        return Component.translatable("gui.ultratech.probe.phase." + phase);
    }

    private int partColor(int value) {
        return value > 55 ? 0xFF35A852 : value > 20 ? 0xFFD8A72E : 0xFFC83B3B;
    }

    private Component pageName() {
        return menu.isOverviewPage()
                ? Component.translatable("gui.ultratech.probe.monitor.overview")
                : Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(menu.selectedBody()));
    }

    private String label(String key) {
        String text = Component.translatable(key).getString();
        return text.endsWith(":") || text.endsWith(": ") ? text : text + ":";
    }

    private void drawFit(GuiGraphics g, Component component, int x, int y, int maxWidth, int color) {
        drawFit(g, component, x, y, maxWidth, color, true);
    }

    private void drawFit(GuiGraphics g, Component component, int x, int y, int maxWidth, int color, boolean shadow) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), x, y, color, shadow);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // All labels are drawn in absolute coordinates by the custom panel renderer.
    }

    private void renderInfo(GuiGraphics g, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(STATUS_X, STATUS_Y, STATUS_W, STATUS_H, mouseX, mouseY)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.probe.monitor.coords", menu.x(), menu.y(), menu.z()),
                    Component.translatable("gui.ultratech.probe.monitor.link", linkText()),
                    Component.translatable("gui.ultratech.probe.monitor.relays", menu.originRelayCount(), menu.targetRelayCount())
            ), Optional.empty(), mouseX, mouseY);
        } else if (menu.isOverviewPage()) {
            BodyPoint body = hoveredOverviewBody(mouseX, mouseY);
            if (body != null) {
                g.renderTooltip(font, List.of(
                        Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(body.body())),
                        canOpenBody(body.body())
                                ? Component.translatable("gui.ultratech.probe.monitor.switch_ready", menu.relayCount(body.body()))
                                : Component.translatable("gui.ultratech.probe.monitor.switch_need_relay")
                ), Optional.empty(), mouseX, mouseY);
            }
        } else if (isHovering(STAR_X, STAR_Y, STAR_W, STAR_H, mouseX, mouseY)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.probe.monitor.title"),
                    phaseComponent(),
                    Component.translatable("gui.ultratech.probe.monitor.coords", menu.x(), menu.y(), menu.z()),
                    Component.translatable("gui.ultratech.probe.monitor.relays", menu.originRelayCount(), menu.targetRelayCount())
            ), Optional.empty(), mouseX, mouseY);
        } else {
            int localX = mouseX - leftPos;
            int localY = mouseY - topPos;
            for (int page = 0; page < BODY_PAGE_COUNT; page++) {
                int bx = BODY_BTN_X + page * (BODY_BTN_W + BODY_BTN_GAP);
                if (inside(localX, localY, bx, BODY_BTN_Y, BODY_BTN_W, BODY_BTN_H)) {
                    int body = page - 1;
                    boolean overview = page == 0;
                    g.renderTooltip(font, List.of(
                            overview ? Component.translatable("gui.ultratech.probe.monitor.overview") : Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(body)),
                            overview
                                    ? Component.translatable("gui.ultratech.probe.monitor.overview_tooltip", menu.activeThreadCount(), menu.maxActiveThreads())
                                    : canOpenBody(body)
                                    ? Component.translatable("gui.ultratech.probe.monitor.switch_ready", menu.relayCount(body))
                                    : Component.translatable("gui.ultratech.probe.monitor.switch_need_relay"),
                            Component.translatable("gui.ultratech.probe.monitor.coords", menu.x(), menu.y(), menu.z())
                    ), Optional.empty(), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            if (menu.isOverviewPage()) {
                BodyPoint body = hoveredOverviewBody(mouseX, mouseY);
                if (body != null && canOpenBody(body.body())) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, body.body() + 1);
                    return true;
                }
            }
            if (inside(localX, localY, BODY_BTN_X, BODY_TRACK_Y - 4, BODY_TRACK_W, BODY_BTN_H + 9)) {
                draggingBodySelector = true;
                lastSentBodyPage = -1;
                selectBodyPageFromMouse(localX);
                return true;
            }
            for (int page = 0; page < BODY_PAGE_COUNT; page++) {
                int bx = BODY_BTN_X + page * (BODY_BTN_W + BODY_BTN_GAP);
                if (inside(localX, localY, bx, BODY_BTN_Y, BODY_BTN_W, BODY_BTN_H)) {
                    if (canOpenPage(page)) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, page);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (!menu.isOverviewPage() && isHovering(STAR_X, STAR_Y, STAR_W, STAR_H, mouseX, mouseY) && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && draggingBodySelector) {
            selectBodyPageFromMouse((int) mouseX - leftPos);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingBodySelector) {
            draggingBodySelector = false;
            draggedBodyPage = -1;
            lastSentBodyPage = -1;
            selectBodyPageFromMouse((int) mouseX - leftPos);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void selectBodyPageFromMouse(int localX) {
        if (minecraft == null || minecraft.gameMode == null) {
            return;
        }
        int clamped = Math.max(0, Math.min(BODY_TRACK_W - 1, localX - BODY_BTN_X));
        int page = Math.max(0, Math.min(BODY_PAGE_COUNT - 1, clamped * BODY_PAGE_COUNT / BODY_TRACK_W));
        if (!canOpenPage(page)) {
            return;
        }
        draggedBodyPage = page;
        if (page == lastSentBodyPage) {
            return;
        }
        lastSentBodyPage = page;
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, page);
    }

    private boolean canOpenPage(int page) {
        return page == 0 || canOpenBody(page - 1);
    }

    private boolean canOpenBody(int body) {
        return body >= 0 && menu.relayCount(body) > 0;
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    private BodyPoint hoveredOverviewBody(double mouseX, double mouseY) {
        int lx = (int) mouseX - leftPos;
        int ly = (int) mouseY - topPos;
        for (BodyPoint body : OVERVIEW_BODIES) {
            int dx = lx - (STAR_X + body.guiX());
            int dy = ly - (STAR_Y + body.guiY());
            int radius = body.guiRadius() + 5;
            if (dx * dx + dy * dy <= radius * radius) {
                return body;
            }
        }
        return null;
    }

    private record BodyPoint(int body, int sourceX, int sourceY, int sourceRadius) {
        int guiX() {
            return sourceX * STAR_W / STAR_TEX_W;
        }

        int guiY() {
            return sourceY * STAR_H / STAR_TEX_H;
        }

        int guiRadius() {
            return Math.max(3, sourceRadius * STAR_W / STAR_TEX_W);
        }
    }
}
