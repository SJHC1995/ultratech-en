package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.menu.SpacecraftNavigationConsoleMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class SpacecraftNavigationConsoleScreen extends AbstractContainerScreen<SpacecraftNavigationConsoleMenu> {
    private static final int LEFT_X = 18;
    private static final int LEFT_Y = 20;
    private static final int LEFT_W = 108;
    private static final int LEFT_H = 178;
    private static final int MONITOR_X = 146;
    private static final int MONITOR_Y = 24;
    private static final int MONITOR_W = 158;
    private static final int MONITOR_H = 126;
    private static final int INV_X = 142;
    private static final int INV_Y = 153;
    private static final int HOTBAR_Y = 211;
    private static final int SLOT_SIZE = 18;
    private static final int CHART_SLOT_X = 66;
    private static final int CHART_SLOT_Y = 58;
    private static final int BTN_COLS = 5;
    private static final int BTN_W = 29;
    private static final int BTN_H = 11;
    private static final int BTN_GAP = 2;

    public SpacecraftNavigationConsoleScreen(SpacecraftNavigationConsoleMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 320;
        imageHeight = 236;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = INV_X;
        inventoryLabelY = INV_Y - 12;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderPanelTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        drawShell(guiGraphics, x, y);
        drawTitleTab(guiGraphics, x, y);
        drawLeftPanel(guiGraphics, x, y);
        drawMonitor(guiGraphics, x, y);
        drawInventoryDock(guiGraphics, x, y);
    }

    private void drawShell(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        guiGraphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        guiGraphics.fill(x + 6, y + 6, x + imageWidth - 6, y + imageHeight - 6, 0xFFD7D7D7);
        guiGraphics.fill(x + 10, y + 10, x + imageWidth - 10, y + imageHeight - 10, 0xFFBEBEBE);
    }

    private void drawTitleTab(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + 2, y - 26, x + 138, y, 0xFF0A0A0A);
        guiGraphics.fill(x + 4, y - 23, x + 135, y - 3, 0xFF171717);
        drawFittedString(guiGraphics, title, x + 10, y - 19, 120, 0xFFEAF2FF);
    }

    private void drawLeftPanel(GuiGraphics guiGraphics, int x, int y) {
        int px = x + LEFT_X;
        int py = y + LEFT_Y;
        guiGraphics.fill(px, py, px + LEFT_W, py + LEFT_H, 0xFF252525);
        guiGraphics.fill(px + 2, py + 2, px + LEFT_W - 2, py + LEFT_H - 2, 0xFFCFCFCF);
        guiGraphics.fill(px + 5, py + 6, px + LEFT_W - 5, py + 68, 0xFF9DCEE0);
        guiGraphics.fill(px + 5, py + 72, px + LEFT_W - 5, py + 122, 0xFFE2E2E2);
        guiGraphics.fill(px + 5, py + 126, px + LEFT_W - 5, py + LEFT_H - 5, 0xFFD7D7D7);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.chart"), px + 10, py + 11, 88, 0xFF062A2E);
        drawSlotFrame(guiGraphics, x + CHART_SLOT_X, y + CHART_SLOT_Y, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.chart_slot"), px + 42, py + 62, 48, 0xFF333333);
        drawOrbitMap(guiGraphics, px + 18, py + 88);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.status." + menu.status()), px + 12, py + 142, 86, statusColor());
    }

    private void drawMonitor(GuiGraphics guiGraphics, int x, int y) {
        int mx = x + MONITOR_X;
        int my = y + MONITOR_Y;
        guiGraphics.fill(mx - 3, my - 3, mx + MONITOR_W + 3, my + MONITOR_H + 3, 0xFFE8E8E8);
        guiGraphics.fill(mx, my, mx + MONITOR_W, my + MONITOR_H, 0xFF050505);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_title"), mx + 6, my + 6, MONITOR_W - 12, 0xFFEAF2FF);
        drawFittedString(guiGraphics, selectedBodyName(), mx + 6, my + 18, MONITOR_W - 12, 0xFF00D8FF);
        drawSeparator(guiGraphics, mx + 6, my + 32, MONITOR_W - 12);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_status", Component.translatable("gui.ultratech.spacecraft_console.status." + menu.status())), mx + 8, my + 38, MONITOR_W - 16, statusColor());
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_cost", menu.computeCostDisplay()), mx + 8, my + 50, MONITOR_W - 16, 0xFFFFD36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_req", menu.minProbeTier(), menu.minRelayTier()), mx + 8, my + 62, MONITOR_W - 16, 0xFFBFE7FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_eta", menu.etaDisplay()), mx + 8, my + 74, MONITOR_W - 16, 0xFF57D36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.spacecraft_console.monitor_ruins",
                menu.knownRuinCount(menu.selectedBody()), menu.exploredRuinCount(menu.selectedBody())),
                mx + 8, my + 86, MONITOR_W - 16, 0xFFFFD36A);
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            drawButton(guiGraphics, mx + buttonLocalX(body), my + buttonLocalY(body),
                    SpaceBody.byIndex(body).nameKey(), menu.selectedBody() == body, menu.bodyExplored(body));
        }
    }

    private Component selectedBodyName() {
        return Component.translatable(menu.selectedBodyNameKey());
    }

    private int statusColor() {
        return switch (menu.status()) {
            case 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 -> 0xFF55FF99;
            case 1, 2, 3, 4, 5 -> 0xFFFFD36A;
            default -> 0xFF00D8FF;
        };
    }

    private void drawOrbitMap(GuiGraphics guiGraphics, int x, int y) {
        long tick = minecraft == null || minecraft.level == null ? System.currentTimeMillis() / 50L : minecraft.level.getGameTime();
        NavigationScreenStarshipExtension.drawAutolandStatus(guiGraphics, x, y - 2, 72, menu.selectedBody(), tick);
        guiGraphics.fill(x, y + 18, x + 72, y + 19, 0x5538D7FF);
        guiGraphics.fill(x + 10, y + 13, x + 14, y + 17, 0xFFD6D6D6);
        guiGraphics.fill(x + 35, y + 8, x + 41, y + 14, 0xFFD66A42);
        guiGraphics.fill(x + 58, y + 23, x + 64, y + 29, 0xFFC7B48A);
    }

    private void drawButton(GuiGraphics guiGraphics, int x, int y, String key, boolean selected, boolean enabled) {
        guiGraphics.fill(x, y, x + BTN_W, y + BTN_H, 0xFF02050A);
        int fill = !enabled ? 0xFF1E1E1E : selected ? 0xFF00D8FF : 0xFF2B2B2B;
        int text = !enabled ? 0xFF777777 : selected ? 0xFF06101A : 0xFFEAF2FF;
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, fill);
        drawCenteredFit(guiGraphics, Component.translatable(key), x + BTN_W / 2, y + 2, BTN_W - 4, text);
    }

    private int buttonLocalX(int body) {
        return 5 + Math.floorMod(body, BTN_COLS) * (BTN_W + BTN_GAP);
    }

    private int buttonLocalY(int body) {
        return 98 + body / BTN_COLS * (BTN_H + BTN_GAP);
    }

    private void drawInventoryDock(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + INV_X - 5, y + INV_Y - 16, x + INV_X + 9 * SLOT_SIZE + 5, y + HOTBAR_Y + SLOT_SIZE + 5, 0xFF9A9A9A);
        guiGraphics.fill(x + INV_X - 3, y + INV_Y - 14, x + INV_X + 9 * SLOT_SIZE + 3, y + HOTBAR_Y + SLOT_SIZE + 3, 0xFFBEBEBE);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlotFrame(guiGraphics, x + INV_X + column * SLOT_SIZE, y + INV_Y + row * SLOT_SIZE, 0xFF3A3A3A);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlotFrame(guiGraphics, x + INV_X + column * SLOT_SIZE, y + HOTBAR_Y, 0xFF3A3A3A);
        }
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int x, int y, int glow) {
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, glow);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xFF8F8F8F);
        guiGraphics.fill(x + 1, y + 1, x + 15, y + 15, 0xFF9E9E9E);
    }

    private void drawSeparator(GuiGraphics guiGraphics, int x, int y, int width) {
        for (int i = 0; i < width; i += 5) {
            guiGraphics.fill(x + i, y, x + i + 3, y + 1, 0xFF00D8FF);
        }
    }

    private void drawFittedString(GuiGraphics guiGraphics, Component component, int x, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        guiGraphics.drawString(font, Component.literal(text), x, y, color, false);
    }

    private void drawCenteredFit(GuiGraphics guiGraphics, Component component, int centerX, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        guiGraphics.drawString(font, Component.literal(text), centerX - font.width(text) / 2, y, color, false);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Custom terminal shell renders labels directly.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
                if (inside(localX, localY, MONITOR_X + buttonLocalX(body), MONITOR_Y + buttonLocalY(body), BTN_W, BTN_H)
                        && menu.bodyExplored(body)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, body);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderPanelTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        int localX = mouseX - leftPos;
        int localY = mouseY - topPos;
        for (int body = 0; body < SpaceBody.IMPLEMENTED.size(); body++) {
            if (inside(localX, localY, MONITOR_X + buttonLocalX(body), MONITOR_Y + buttonLocalY(body), BTN_W, BTN_H)) {
                renderBodyTooltip(guiGraphics, mouseX, mouseY, body, SpaceBody.byIndex(body).nameKey() + "_hint");
                return;
            }
        }
    }

    private void renderBodyTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY, int body, String hintKey) {
        if (menu.bodyExplored(body)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable(hintKey),
                    Component.translatable("gui.ultratech.spacecraft_console.monitor_ruins",
                            menu.knownRuinCount(body), menu.exploredRuinCount(body)),
                    ruinCoordinate(body)
            ), Optional.empty(), mouseX, mouseY);
        } else {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable(hintKey),
                    Component.translatable("gui.ultratech.spacecraft_console.unexplored_hint"),
                    Component.translatable("gui.ultratech.spacecraft_console.monitor_ruins",
                            menu.knownRuinCount(body), menu.exploredRuinCount(body)),
                    ruinCoordinate(body)
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    private Component ruinCoordinate(int body) {
        if (menu.knownRuinCount(body) <= 0) {
            return Component.translatable("gui.ultratech.spacecraft_console.ruin_coordinates_unknown");
        }
        return Component.translatable("gui.ultratech.spacecraft_console.ruin_coordinates",
                menu.knownRuinX(body), menu.knownRuinZ(body));
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }
}
