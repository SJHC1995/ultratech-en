package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.menu.MiningRobotCollectionTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

public class MiningRobotCollectionTerminalScreen extends AbstractContainerScreen<MiningRobotCollectionTerminalMenu> {
    private static final ResourceLocation STAR_CHART = UltraTech.id("textures/gui/advanced_star_chart_map.png");
    private static final int TEX_W = 1536;
    private static final int TEX_H = 1024;
    private static final int MAP_X = 18;
    private static final int MAP_Y = 54;
    private static final int MAP_W = 360;
    private static final int MAP_H = 240;
    private static final int SUMMARY_X = 18;
    private static final int SUMMARY_Y = 302;
    private static final int SUMMARY_W = 360;
    private static final int SUMMARY_H = 58;
    private static final int RIGHT_X = 388;
    private static final int RIGHT_Y = 30;
    private static final int RIGHT_W = 154;
    private static final int RIGHT_H = 330;
    private static final int TAB_X = 20;
    private static final int TAB_Y = 16;
    private static final int TAB_W = 46;
    private static final int TAB_H = 13;
    private static final int TAB_GAP = 3;
    private static final int TAB_SLIDER_X = 18;
    private static final int TAB_SLIDER_Y = 35;
    private static final int TAB_SLIDER_W = 360;
    private static final int TAB_SLIDER_H = 8;
    private static final int BODY_COUNT = SpaceBody.IMPLEMENTED.size();
    private static final int ROW_HEIGHT = 11;
    private static final int ROW_X_PAD = 8;
    private static final int SCROLL_X = RIGHT_X + RIGHT_W - 9;
    private static final int SCROLL_Y = RIGHT_Y + 31;
    private static final int SCROLL_H = RIGHT_H - 42;
    private static final BodyMarker[] BODY_MARKERS = {
            new BodyMarker(0, 816, 654, 13),
            new BodyMarker(1, 529, 748, 24),
            new BodyMarker(2, 651, 420, 15),
            new BodyMarker(3, 557, 536, 20),
            new BodyMarker(4, 641, 281, 10),
            new BodyMarker(5, 683, 284, 9),
            new BodyMarker(6, 1137, 188, 84),
            new BodyMarker(7, 1324, 509, 56),
            new BodyMarker(8, 307, 831, 65),
            new BodyMarker(9, 1164, 862, 35)
    };

    private int scrollOffset;
    private boolean draggingSlider;
    private boolean draggingTabSlider;

    public MiningRobotCollectionTerminalScreen(MiningRobotCollectionTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 560;
        imageHeight = 376;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = 0;
        inventoryLabelY = 0;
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
        drawTabs(g, x, y);
        drawTabSlider(g, x, y);
        drawStarChart(g, x, y, partialTick, mouseX, mouseY);
        drawSummary(g, x + SUMMARY_X, y + SUMMARY_Y);
        drawRightPanel(g, x + RIGHT_X, y + RIGHT_Y);
    }

    private void drawShell(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF16191E);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFB7BDC4);
        g.fill(x + 8, y + 8, x + imageWidth - 8, y + imageHeight - 8, 0xFFD8DBDE);
        g.fill(x + 12, y + 12, x + imageWidth - 12, y + imageHeight - 12, 0xFFC2C8CF);
        drawFit(g, title, x + 24, y + 7, 260, 0xFF111111, false);
    }

    private void drawTabs(GuiGraphics g, int x, int y) {
        for (int tab = 0; tab <= BODY_COUNT; tab++) {
            int bx = x + TAB_X + tab * (TAB_W + TAB_GAP);
            int by = y + TAB_Y;
            boolean selected = tab == selectedTab();
            g.fill(bx, by, bx + TAB_W, by + TAB_H, selected ? 0xFF00D8FF : 0xFF20252B);
            g.fill(bx + 1, by + 1, bx + TAB_W - 1, by + TAB_H - 1, selected ? 0xFF102E3A : 0xFFE4E6E8);
            drawFit(g, tabName(tab), bx + 3, by + 3, TAB_W - 6, selected ? 0xFFEAF2FF : 0xFF222222, false);
        }
    }

    private void drawTabSlider(GuiGraphics g, int x, int y) {
        int sx = x + TAB_SLIDER_X;
        int sy = y + TAB_SLIDER_Y;
        g.fill(sx, sy, sx + TAB_SLIDER_W, sy + TAB_SLIDER_H, 0xFF15191F);
        g.fill(sx + 2, sy + 2, sx + TAB_SLIDER_W - 2, sy + TAB_SLIDER_H - 2, 0xFFB8BDC2);
        int max = BODY_COUNT;
        int selected = selectedTab();
        int thumbW = 20;
        int thumbX = sx + selected * (TAB_SLIDER_W - thumbW) / Math.max(1, max);
        g.fill(thumbX - 1, sy - 2, thumbX + thumbW + 1, sy + TAB_SLIDER_H + 2, 0xFF00D8FF);
        g.fill(thumbX + 1, sy, thumbX + thumbW - 1, sy + TAB_SLIDER_H, 0xFFEAF2FF);
    }

    private void drawStarChart(GuiGraphics g, int x, int y, float partialTick, int mouseX, int mouseY) {
        int mapX = x + MAP_X;
        int mapY = y + MAP_Y;
        g.fill(mapX - 3, mapY - 3, mapX + MAP_W + 3, mapY + MAP_H + 3, 0xFF070A10);
        g.fill(mapX - 1, mapY - 1, mapX + MAP_W + 1, mapY + MAP_H + 1, 0xFF25303C);
        g.pose().pushPose();
        g.pose().translate(mapX, mapY, 0.0F);
        g.pose().scale(MAP_W / (float) TEX_W, MAP_H / (float) TEX_H, 1.0F);
        g.blit(STAR_CHART, 0, 0, 0, 0, TEX_W, TEX_H, TEX_W, TEX_H);
        g.pose().popPose();
        drawMiningMarkers(g, x, y, partialTick, hoveredBody(mouseX, mouseY));
        drawFit(g, menu.overview()
                ? Component.translatable("gui.ultratech.mining_robot_collection.map_overview")
                : Component.translatable("gui.ultratech.mining_robot_collection.map_body", bodyName(menu.selectedBody())),
                mapX + 8, mapY + MAP_H - 14, MAP_W - 16, 0xFFEAF2FF, true);
    }

    private void drawMiningMarkers(GuiGraphics g, int x, int y, float partialTick, BodyMarker hovered) {
        long time = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : System.currentTimeMillis() / 50L;
        for (BodyMarker marker : BODY_MARKERS) {
            int cx = x + marker.guiX();
            int cy = y + marker.guiY();
            boolean active = (menu.activityBits() & (1 << marker.body())) != 0;
            boolean selected = !menu.overview() && marker.body() == menu.selectedBody();
            boolean hot = hovered == marker;
            if (!active && !selected && !hot) {
                continue;
            }
            int radius = marker.guiRadius() + (active ? 5 : 3);
            int pulse = (int) (Math.sin((time + partialTick) / 5.0D) * 2.0D);
            int color = selected ? 0xFF00D8FF : active ? 0xFFFFD36A : 0xFFEAF2FF;
            drawFrame(g, cx - radius - pulse, cy - radius - pulse, radius * 2 + pulse * 2, radius * 2 + pulse * 2, color);
            if (active) {
                g.fill(cx + radius + 2, cy - 3, cx + radius + 8, cy + 3, 0xFF1A1E24);
                g.fill(cx + radius + 3, cy - 2, cx + radius + 7, cy + 2, 0xFF57D36A);
            }
        }
    }

    private void drawSummary(GuiGraphics g, int x, int y) {
        panel(g, x, y, SUMMARY_W, SUMMARY_H);
        int cardW = (SUMMARY_W - 18) / 4;
        drawMetric(g, x + 6, y + 6, cardW, Component.translatable("gui.ultratech.mining_robot_collection.total_robots", compact(menu.totalRobots())));
        drawMetric(g, x + 8 + cardW, y + 6, cardW, Component.translatable("gui.ultratech.mining_robot_collection.transit", compact(menu.transitBuffer())));
        drawMetric(g, x + 10 + cardW * 2, y + 6, cardW, Component.translatable("gui.ultratech.mining_robot_collection.stat_compute"), Component.literal(formatCompute(menu.computeCost())));
        drawMetric(g, x + 12 + cardW * 3, y + 6, cardW, Component.translatable("gui.ultratech.mining_robot_collection.stat_throughput"), Component.literal(compact(menu.transferThroughput()) + "/t"));
    }

    private void drawRightPanel(GuiGraphics g, int x, int y) {
        panel(g, x, y, RIGHT_W, RIGHT_H);
        drawFit(g, menu.overview()
                ? Component.translatable("gui.ultratech.mining_robot_collection.stats_overview")
                : Component.translatable("gui.ultratech.mining_robot_collection.stats_body", bodyName(menu.selectedBody())),
                x + 8, y + 8, RIGHT_W - 20, 0xFF062A2E, false);
        line(g, x + 8, y + 23, RIGHT_W - 20);
        List<Component> rows = dataRows();
        int visibleRows = visibleRows();
        int maxScroll = maxScroll(rows);
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
        int first = Math.min(scrollOffset, Math.max(0, rows.size() - 1));
        int rowY = y + 32;
        for (int i = 0; i < visibleRows && first + i < rows.size(); i++) {
            int color = rowColor(rows.get(first + i), i);
            drawFit(g, rows.get(first + i), x + ROW_X_PAD, rowY + i * ROW_HEIGHT, RIGHT_W - 24, color, false);
        }
        drawSlider(g, leftPos, topPos, rows.size(), visibleRows);
    }

    private List<Component> dataRows() {
        List<Component> rows = new ArrayList<>();
        rows.add(Component.translatable("gui.ultratech.mining_robot_collection.total_robots", compact(menu.totalRobots())));
        rows.add(Component.translatable("gui.ultratech.space_industry.solid", compact(menu.solidRobots()), compact(menu.solidVirtual())));
        rows.add(Component.translatable("gui.ultratech.space_industry.liquid", compact(menu.liquidRobots()), compact(menu.liquidVirtual())));
        rows.add(Component.translatable("gui.ultratech.space_industry.gas", compact(menu.gasRobots()), compact(menu.gasVirtual())));
        rows.add(Component.translatable("gui.ultratech.mining_robot_collection.discovered", menu.discoveredBodies() + "/" + BODY_COUNT));
        rows.add(labelValue("gui.ultratech.mining_robot_collection.stat_yield", compact(menu.yieldPerTick()) + "/t"));
        rows.add(labelValue("gui.ultratech.mining_robot_collection.stat_compute", formatCompute(menu.computeCost())));
        rows.add(Component.translatable("gui.ultratech.space_industry.compute_station", menu.spaceComputeStationLevel()));
        rows.add(Component.translatable("gui.ultratech.space_industry.earth_transfer", menu.earthTransferScale()));
        rows.add(labelValue("gui.ultratech.mining_robot_collection.stat_relays", menu.earthRelays() + "/" + menu.targetRelays()));
        if (!menu.overview()) {
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.map_resource", menu.resourcePercent()));
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.body_robots", compact(menu.bodyRobots())));
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.ore_buffer", compact(menu.oreBuffer())));
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.transit", compact(menu.transitBuffer())));
            rows.add(Component.translatable("gui.ultratech.space_industry.ground_station", menu.groundStationLevel()));
            rows.add(Component.translatable("gui.ultratech.space_industry.orbit_station", menu.orbitStationLevel()));
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.quality", menu.quality()));
            rows.add(Component.translatable(resourceKey(menu.selectedBody())));
        } else {
            rows.add(labelValue("gui.ultratech.mining_robot_collection.stat_stage", String.valueOf(menu.researchStage())));
            rows.add(labelValue("gui.ultratech.mining_robot_collection.stat_transit", compact(menu.transitBuffer())));
            rows.add(Component.translatable("gui.ultratech.mining_robot_collection.tooltip_virtual"));
        }
        return rows;
    }

    private void drawSlider(GuiGraphics g, int x, int y, int rowCount, int visibleRows) {
        int trackX = x + SCROLL_X;
        int trackY = y + SCROLL_Y;
        g.fill(trackX, trackY, trackX + 5, trackY + SCROLL_H, 0xFF6E747B);
        g.fill(trackX + 1, trackY + 1, trackX + 4, trackY + SCROLL_H - 1, 0xFFC9CDD1);
        int maxScroll = Math.max(0, rowCount - visibleRows);
        int thumbH = maxScroll == 0 ? SCROLL_H : Math.max(22, SCROLL_H * visibleRows / rowCount);
        int thumbY = trackY + (maxScroll == 0 ? 0 : (SCROLL_H - thumbH) * scrollOffset / maxScroll);
        g.fill(trackX - 2, thumbY, trackX + 7, thumbY + thumbH, 0xFF1A1E24);
        g.fill(trackX - 1, thumbY + 1, trackX + 6, thumbY + thumbH - 1, 0xFF00D8FF);
    }

    private Component labelValue(String key, String value) {
        return Component.literal(Component.translatable(key).getString() + ": " + value);
    }

    private void setScrollFromMouse(double mouseY) {
        List<Component> rows = dataRows();
        int visibleRows = visibleRows();
        int maxScroll = maxScroll(rows);
        if (maxScroll <= 0) {
            scrollOffset = 0;
            return;
        }
        int localY = (int) mouseY - topPos;
        int clamped = Math.max(SCROLL_Y, Math.min(SCROLL_Y + SCROLL_H, localY));
        scrollOffset = Math.max(0, Math.min(maxScroll, (clamped - SCROLL_Y) * maxScroll / Math.max(1, SCROLL_H)));
    }

    private int visibleRows() {
        return Math.max(1, (RIGHT_H - 42) / ROW_HEIGHT);
    }

    private int maxScroll(List<Component> rows) {
        return Math.max(0, rows.size() - visibleRows());
    }

    private void drawMetric(GuiGraphics g, int x, int y, int w, Component line) {
        g.fill(x, y, x + w, y + 22, 0xFFEEF0F2);
        drawFit(g, line, x + 4, y + 7, w - 8, 0xFF20242A, false);
    }

    private void drawMetric(GuiGraphics g, int x, int y, int w, Component label, Component value) {
        g.fill(x, y, x + w, y + 22, 0xFFEEF0F2);
        drawFit(g, label, x + 4, y + 3, w - 8, 0xFF333333, false);
        drawFit(g, value, x + 4, y + 13, w - 8, 0xFF065E70, false);
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF252525);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFE2E4E6);
    }

    private void line(GuiGraphics g, int x, int y, int w) {
        g.fill(x, y, x + w, y + 1, 0xFF00D8FF);
    }

    private void drawFrame(GuiGraphics g, int x, int y, int w, int h, int color) {
        int l = Math.max(4, Math.min(12, w / 3));
        g.fill(x, y, x + l, y + 2, color);
        g.fill(x, y, x + 2, y + l, color);
        g.fill(x + w - l, y, x + w, y + 2, color);
        g.fill(x + w - 2, y, x + w, y + l, color);
        g.fill(x, y + h - 2, x + l, y + h, color);
        g.fill(x, y + h - l, x + 2, y + h, color);
        g.fill(x + w - l, y + h - 2, x + w, y + h, color);
        g.fill(x + w - 2, y + h - l, x + w, y + h, color);
    }

    private Component bodyName(int body) {
        return Component.translatable(SpaceBody.byIndex(body).nameKey());
    }

    private Component tabName(int tab) {
        return tab == 0 ? Component.translatable("gui.ultratech.mining_robot_collection.tab_overview") : bodyName(tab - 1);
    }

    private int selectedTab() {
        return menu.overview() ? 0 : menu.selectedBody() + 1;
    }

    private String resourceKey(int body) {
        return switch (Math.max(0, Math.min(BODY_COUNT - 1, body))) {
            case 1 -> "gui.ultratech.mining_robot_collection.resource.mars";
            case 2 -> "gui.ultratech.mining_robot_collection.resource.mercury";
            case 3 -> "gui.ultratech.mining_robot_collection.resource.venus";
            case 4 -> "gui.ultratech.mining_robot_collection.resource.ceres";
            case 5 -> "gui.ultratech.mining_robot_collection.resource.vesta";
            case 6 -> "gui.ultratech.mining_robot_collection.resource.saturn";
            case 7 -> "gui.ultratech.mining_robot_collection.resource.uranus";
            case 8 -> "gui.ultratech.mining_robot_collection.resource.neptune";
            case 9 -> "gui.ultratech.mining_robot_collection.resource.pluto";
            default -> "gui.ultratech.mining_robot_collection.resource.moon";
        };
    }

    private static String compact(int value) {
        int abs = Math.abs(value);
        if (abs >= 1_000_000_000) return String.format("%.1fG", value / 1_000_000_000.0D);
        if (abs >= 1_000_000) return String.format("%.1fM", value / 1_000_000.0D);
        if (abs >= 1_000) return String.format("%.1fK", value / 1_000.0D);
        return String.valueOf(value);
    }

    private static String formatCompute(int value) {
        return ComputeTier.formatCompute(BigInteger.valueOf(Math.max(0, value)));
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
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            if (inside(localX, localY, TAB_SLIDER_X, TAB_SLIDER_Y - 3, TAB_SLIDER_W, TAB_SLIDER_H + 6)) {
                draggingTabSlider = true;
                setTabFromMouse(localX);
                return true;
            }
            for (int tab = 0; tab <= BODY_COUNT; tab++) {
                int bx = TAB_X + tab * (TAB_W + TAB_GAP);
                if (inside(localX, localY, bx, TAB_Y, TAB_W, TAB_H)) {
                    scrollOffset = 0;
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, tab);
                    return true;
                }
            }
            BodyMarker marker = hoveredBody(mouseX, mouseY);
            if (marker != null) {
                scrollOffset = 0;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, marker.body() + 1);
                return true;
            }
            if (inside(localX, localY, SCROLL_X - 3, SCROLL_Y, 11, SCROLL_H)) {
                draggingSlider = true;
                setScrollFromMouse(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingSlider && button == 0) {
            setScrollFromMouse(mouseY);
            return true;
        }
        if (draggingTabSlider && button == 0) {
            setTabFromMouse((int) mouseX - leftPos);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSlider) {
            draggingSlider = false;
            return true;
        }
        if (button == 0 && draggingTabSlider) {
            draggingTabSlider = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        List<Component> rows = dataRows();
        int maxScroll = maxScroll(rows);
        if (!menu.overview() && isHovering(MAP_X, MAP_Y, MAP_W, MAP_H, mouseX, mouseY) && minecraft != null && minecraft.gameMode != null) {
            scrollOffset = 0;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            return true;
        }
        if (maxScroll > 0 && isHovering(RIGHT_X, RIGHT_Y, RIGHT_W, RIGHT_H, mouseX, mouseY)) {
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(delta)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private void renderInfo(GuiGraphics g, int mouseX, int mouseY) {
        BodyMarker hovered = hoveredBody(mouseX, mouseY);
        if (hovered != null) {
            boolean active = (menu.activityBits() & (1 << hovered.body())) != 0;
            g.renderTooltip(font, List.of(
                    bodyName(hovered.body()),
                    Component.translatable(active
                            ? "gui.ultratech.mining_robot_collection.tooltip_mining_active"
                            : "gui.ultratech.mining_robot_collection.tooltip_mining_empty")
            ), Optional.empty(), mouseX, mouseY);
            return;
        }
        if (isHovering(MAP_X, MAP_Y, MAP_W, MAP_H, mouseX, mouseY)) {
            g.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.mining_robot_collection.tooltip_map"),
                    Component.translatable("gui.ultratech.mining_robot_collection.tooltip_virtual")
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    private void setTabFromMouse(int localX) {
        int relative = Math.max(0, Math.min(TAB_SLIDER_W, localX - TAB_SLIDER_X));
        int tab = Math.max(0, Math.min(BODY_COUNT, Math.round(relative * BODY_COUNT / (float) Math.max(1, TAB_SLIDER_W))));
        if (tab != selectedTab() && minecraft != null && minecraft.gameMode != null) {
            scrollOffset = 0;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, tab);
        }
    }

    private BodyMarker hoveredBody(double mouseX, double mouseY) {
        int lx = (int) mouseX - leftPos;
        int ly = (int) mouseY - topPos;
        for (BodyMarker marker : BODY_MARKERS) {
            int dx = lx - marker.guiX();
            int dy = ly - marker.guiY();
            int radius = marker.guiRadius() + 7;
            if (dx * dx + dy * dy <= radius * radius) {
                return marker;
            }
        }
        return null;
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    private int selectedBodyIndex() {
        return menu.overview() ? 0 : menu.selectedBody();
    }

    private int rowColor(Component row, int index) {
        String text = row.getString();
        if (text.contains("Compute") || text.contains("Energy") || text.contains("Signal")
                || text.contains("Compute") || text.contains("Energy") || text.contains("Relay")) {
            return 0xFF065E70;
        }
        return index % 2 == 0 ? 0xFF222222 : 0xFF333333;
    }

    private record BodyMarker(int body, int sourceX, int sourceY, int sourceRadius) {
        int guiX() {
            return MAP_X + sourceX * MAP_W / TEX_W;
        }

        int guiY() {
            return MAP_Y + sourceY * MAP_H / TEX_H;
        }

        int guiRadius() {
            return Math.max(4, sourceRadius * MAP_W / TEX_W);
        }
    }
}
