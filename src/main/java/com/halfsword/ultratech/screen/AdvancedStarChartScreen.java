package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.menu.AdvancedStarChartMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdvancedStarChartScreen extends AbstractContainerScreen<AdvancedStarChartMenu> {
    private static final ResourceLocation MAP = UltraTech.id("textures/gui/advanced_star_chart_map.png");
    private static final int MAP_X = 12;
    private static final int MAP_Y = 12;
    private static final int MAP_W = 368;
    private static final int MAP_H = 245;
    private static final int TEX_W = 1536;
    private static final int TEX_H = 1024;
    private static final BodyPoint[] BODIES = {
            new BodyPoint(2, 651, 420, 15),
            new BodyPoint(3, 557, 536, 20),
            new BodyPoint(1, 529, 748, 24),
            new BodyPoint(4, 770, 674, 35),
            new BodyPoint(0, 816, 654, 13),
            new BodyPoint(AdvancedStarChartMenu.CHART_CERES, 641, 281, 10),
            new BodyPoint(AdvancedStarChartMenu.CHART_VESTA, 683, 284, 9),
            new BodyPoint(5, 350, 214, 74),
            new BodyPoint(6, 1137, 188, 84),
            new BodyPoint(7, 1324, 509, 56),
            new BodyPoint(8, 307, 831, 65),
            new BodyPoint(9, 1164, 862, 35)
    };
    private static final SatellitePoint[] SATELLITES = {
            new SatellitePoint(564, 760, 8),
            new SatellitePoint(574, 788, 8),
            new SatellitePoint(274, 199, 9),
            new SatellitePoint(257, 231, 9),
            new SatellitePoint(255, 264, 9),
            new SatellitePoint(255, 296, 10),
            new SatellitePoint(1258, 158, 10),
            new SatellitePoint(1269, 192, 10),
            new SatellitePoint(1282, 229, 9),
            new SatellitePoint(1283, 264, 9),
            new SatellitePoint(1283, 297, 9),
            new SatellitePoint(1427, 435, 9),
            new SatellitePoint(1431, 472, 9),
            new SatellitePoint(1433, 510, 9),
            new SatellitePoint(1436, 552, 8),
            new SatellitePoint(113, 766, 8),
            new SatellitePoint(132, 803, 8),
            new SatellitePoint(158, 836, 8),
            new SatellitePoint(177, 870, 8),
            new SatellitePoint(1233, 833, 8),
            new SatellitePoint(1235, 867, 7),
            new SatellitePoint(1235, 895, 7),
            new SatellitePoint(1235, 923, 7)
    };
    private static final long DOUBLE_CLICK_MS = 350L;
    private int lastClickedBody = Integer.MIN_VALUE;
    private long lastClickTimeMs;

    public AdvancedStarChartScreen(AdvancedStarChartMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 392;
        imageHeight = 276;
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
        renderBodyTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF080A10);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF1C2430);
        g.fill(x + MAP_X - 3, y + MAP_Y - 3, x + MAP_X + MAP_W + 3, y + MAP_Y + MAP_H + 3, 0xFF0A0D13);
        g.pose().pushPose();
        g.pose().translate(x + MAP_X, y + MAP_Y, 0.0F);
        g.pose().scale(MAP_W / (float) TEX_W, MAP_H / (float) TEX_H, 1.0F);
        g.blit(MAP, 0, 0, 0, 0, TEX_W, TEX_H, TEX_W, TEX_H);
        g.pose().popPose();
        drawChrome(g, x, y);
        drawBodyMarkers(g, x, y, mouseX, mouseY);
    }

    private void drawChrome(GuiGraphics g, int x, int y) {
        g.fill(x + 10, y + 8, x + 185, y + 24, 0xAA030712);
        g.fill(x + 13, y + 10, x + 182, y + 11, 0xFF5ACDFF);
        drawFit(g, title, x + 16, y + 14, 160, 0xFFEAF2FF);
        g.fill(x + 184, y + 250, x + 378, y + 268, 0xCC030712);
        drawFit(g, Component.translatable(statusKey()), x + 191, y + 256, 178, statusColor());
    }

    private String statusKey() {
        return switch (menu.selectedBody()) {
            case 0 -> "gui.ultratech.advanced_star_chart.status.moon";
            case 1 -> "gui.ultratech.advanced_star_chart.status.mars";
            case 2 -> "gui.ultratech.advanced_star_chart.status.mercury";
            case 3 -> "gui.ultratech.advanced_star_chart.status.venus";
            case AdvancedStarChartMenu.CHART_CERES -> "gui.ultratech.advanced_star_chart.status.ceres";
            case AdvancedStarChartMenu.CHART_VESTA -> "gui.ultratech.advanced_star_chart.status.vesta";
            case 6 -> "gui.ultratech.advanced_star_chart.status.saturn";
            case 7 -> "gui.ultratech.advanced_star_chart.status.uranus";
            case 8 -> "gui.ultratech.advanced_star_chart.status.neptune";
            case 9 -> "gui.ultratech.advanced_star_chart.status.pluto";
            default -> menu.creativeMode()
                    ? "gui.ultratech.advanced_star_chart.status.creative_unbound"
                    : "gui.ultratech.advanced_star_chart.status.unbound";
        };
    }

    private int statusColor() {
        return menu.selectedBody() >= 0 ? 0xFF57D36A : 0xFFFFD36A;
    }

    private void drawBodyMarkers(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        BodyPoint hovered = hoveredBody(mouseX, mouseY);
        SatellitePoint hoveredSatellite = hoveredSatellite(mouseX, mouseY);
        long time = System.currentTimeMillis();
        for (BodyPoint body : BODIES) {
            int cx = x + body.guiX();
            int cy = y + body.guiY();
            int color = body.implemented() && menu.completed(body.id()) ? 0xFF57D36A : body.implemented() ? 0xFFFFD36A : 0xFF9BA8BE;
            boolean isHovered = body == hovered;
            boolean isSelected = body.id() == menu.selectedBody();
            if (isHovered) {
                drawHoverEffect(g, cx, cy, body.guiRadius(), time, body.implemented() ? 0xFF5ACDFF : 0xFFFFD36A);
            }
            if (isSelected) {
                drawSelectedEffect(g, cx, cy, body.guiRadius(), time);
            }
        }
        if (hoveredSatellite != null) {
            drawHoverEffect(g, x + hoveredSatellite.guiX(), y + hoveredSatellite.guiY(), hoveredSatellite.guiRadius(), time, 0xFFBFE7FF);
        }
    }

    private void drawHoverEffect(GuiGraphics g, int cx, int cy, int radius, long time, int color) {
        int scan = (int) ((time / 90L) % 5L);
        int r = radius + 4 + scan;
        g.fill(cx - r, cy - r, cx - r + 7, cy - r + 1, color);
        g.fill(cx - r, cy - r, cx - r + 1, cy - r + 7, color);
        g.fill(cx + r - 6, cy - r, cx + r + 1, cy - r + 1, color);
        g.fill(cx + r, cy - r, cx + r + 1, cy - r + 7, color);
        g.fill(cx - r, cy + r, cx - r + 7, cy + r + 1, color);
        g.fill(cx - r, cy + r - 6, cx - r + 1, cy + r + 1, color);
        g.fill(cx + r - 6, cy + r, cx + r + 1, cy + r + 1, color);
        g.fill(cx + r, cy + r - 6, cx + r + 1, cy + r + 1, color);
    }

    private void drawSelectedEffect(GuiGraphics g, int cx, int cy, int radius, long time) {
        int pulse = (int) ((time / 180L) % 3L);
        int r = radius + 5 + pulse;
        int color = ((time / 360L) & 1L) == 0L ? 0xFF57D36A : 0xFF9DFFB0;
        g.fill(cx - r, cy - r, cx + r + 1, cy - r + 2, color);
        g.fill(cx - r, cy + r - 1, cx + r + 1, cy + r + 1, color);
        g.fill(cx - r, cy - r, cx - r + 2, cy + r + 1, color);
        g.fill(cx + r - 1, cy - r, cx + r + 1, cy + r + 1, color);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // The star-map image carries its own labels; overlays are drawn in absolute GUI space.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            BodyPoint body = hoveredBody(mouseX, mouseY);
            if (body != null) {
                long now = System.currentTimeMillis();
                boolean doubleClick = menu.creativeMode() && body.id() == lastClickedBody && now - lastClickTimeMs <= DOUBLE_CLICK_MS;
                lastClickedBody = body.id();
                lastClickTimeMs = now;
                int buttonId = doubleClick ? AdvancedStarChartMenu.DIRECT_TELEPORT_OFFSET + body.id() : body.id();
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderBodyTooltip(GuiGraphics g, int mouseX, int mouseY) {
        BodyPoint body = hoveredBody(mouseX, mouseY);
        if (body == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(AdvancedStarChartMenu.bodyNameKey(body.id())));
        if (body.id() == AdvancedStarChartMenu.CHART_EARTH) {
            lines.add(Component.translatable("gui.ultratech.advanced_star_chart.tooltip.earth_ready"));
        } else if (body.implemented()) {
            lines.add(Component.translatable(menu.completed(body.id())
                    ? menu.creativeMode()
                    ? "gui.ultratech.advanced_star_chart.tooltip.creative_lock_ready"
                    : "gui.ultratech.advanced_star_chart.tooltip.lock_ready"
                    : "gui.ultratech.advanced_star_chart.tooltip.need_probe"));
        } else {
            lines.add(Component.translatable("gui.ultratech.advanced_star_chart.tooltip.future_body"));
        }
        g.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
    }

    private BodyPoint hoveredBody(double mouseX, double mouseY) {
        int lx = (int) mouseX - leftPos;
        int ly = (int) mouseY - topPos;
        for (BodyPoint body : BODIES) {
            int dx = lx - body.guiX();
            int dy = ly - body.guiY();
            int radius = body.guiRadius() + 5;
            if (dx * dx + dy * dy <= radius * radius) {
                return body;
            }
        }
        return null;
    }

    private SatellitePoint hoveredSatellite(double mouseX, double mouseY) {
        int lx = (int) mouseX - leftPos;
        int ly = (int) mouseY - topPos;
        for (SatellitePoint satellite : SATELLITES) {
            int dx = lx - satellite.guiX();
            int dy = ly - satellite.guiY();
            int radius = satellite.guiRadius() + 5;
            if (dx * dx + dy * dy <= radius * radius) {
                return satellite;
            }
        }
        return null;
    }

    private void drawFit(GuiGraphics g, Component component, int x, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        g.drawString(font, text, x, y, color, false);
    }

    private record BodyPoint(int id, int sourceX, int sourceY, int sourceRadius) {
        int guiX() {
            return MAP_X + sourceX * MAP_W / TEX_W;
        }

        int guiY() {
            return MAP_Y + sourceY * MAP_H / TEX_H;
        }

        int guiRadius() {
            return Math.max(4, sourceRadius * MAP_W / TEX_W);
        }

        boolean implemented() {
            return (id >= 0 && id <= 3) || id == AdvancedStarChartMenu.CHART_EARTH
                    || id == AdvancedStarChartMenu.CHART_CERES || id == AdvancedStarChartMenu.CHART_VESTA
                    || (id >= 6 && id <= 9);
        }
    }

    private record SatellitePoint(int sourceX, int sourceY, int sourceRadius) {
        int guiX() {
            return MAP_X + sourceX * MAP_W / TEX_W;
        }

        int guiY() {
            return MAP_Y + sourceY * MAP_H / TEX_H;
        }

        int guiRadius() {
            return Math.max(3, sourceRadius * MAP_W / TEX_W);
        }
    }
}
