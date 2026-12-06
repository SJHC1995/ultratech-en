package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.ComputeBroadcastTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class ComputeBroadcastTerminalScreen extends AbstractContainerScreen<ComputeBroadcastTerminalMenu> {
    private static final int LEFT_X = 18;
    private static final int LEFT_Y = 20;
    private static final int LEFT_W = 108;
    private static final int LEFT_H = 178;
    private static final int MONITOR_X = 146;
    private static final int MONITOR_Y = 24;
    private static final int MONITOR_W = 158;
    private static final int MONITOR_H = 110;
    private static final int INV_X = 142;
    private static final int INV_Y = 153;
    private static final int HOTBAR_Y = 211;
    private static final int SLOT_SIZE = 18;
    private static final int BAR_X = 38;
    private static final int BAR_Y = LEFT_Y + 158;
    private static final int BAR_W = 76;
    private static final int BAR_H = 8;

    public ComputeBroadcastTerminalScreen(ComputeBroadcastTerminalMenu menu, Inventory playerInventory, Component title) {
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
        renderInfo(guiGraphics, mouseX, mouseY);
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
        guiGraphics.fill(x + 2, y - 26, x + 126, y, 0xFF0A0A0A);
        guiGraphics.fill(x + 4, y - 23, x + 123, y - 3, 0xFF171717);
        drawFittedString(guiGraphics, title, x + 10, y - 19, 108, 0xFFEAF2FF);
    }

    private void drawLeftPanel(GuiGraphics guiGraphics, int x, int y) {
        int px = x + LEFT_X;
        int py = y + LEFT_Y;
        guiGraphics.fill(px, py, px + LEFT_W, py + LEFT_H, 0xFF252525);
        guiGraphics.fill(px + 2, py + 2, px + LEFT_W - 2, py + LEFT_H - 2, 0xFFCFCFCF);
        guiGraphics.fill(px + 5, py + 6, px + LEFT_W - 5, py + LEFT_H - 5, 0xFFD7D7D7);
        guiGraphics.fill(px + 8, py + 10, px + LEFT_W - 8, py + 82, 0xFF9DCEE0);
        guiGraphics.fill(px + 10, py + 91, px + LEFT_W - 16, py + 122, 0xFFF4F4F4);
        guiGraphics.fill(px + 10, py + 130, px + LEFT_W - 10, py + 174, 0xFFD7D7D7);
        drawNetworkGlyph(guiGraphics, px + 22, py + 31);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.broadcast_panel"), px + 42, py + 22, 60, 0xFF062A2E);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.online_short"), px + 42, py + 36, 60, 0xFF0E4F63);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.cache"), px + 14, py + 98, 72, 0xFFE01818);
        drawFittedString(guiGraphics, Component.literal(menu.storedDisplay()), px + 14, py + 112, 72, 0xFFE01818);
        drawMetric(guiGraphics, Component.translatable("gui.ultratech.compute_network.demand_label"),
                Component.literal(menu.demandDisplay()), px + 14, py + 134);
        drawMetric(guiGraphics, Component.translatable("gui.ultratech.compute_network.request_label"),
                Component.literal(menu.broadcastRequestDisplay()), px + 14, py + 146);
        drawBar(guiGraphics, x + BAR_X, y + BAR_Y, BAR_W, BAR_H, menu.requestScaled(BAR_W), 0xFF7C7C7C, 0xFFFFD36A, 0xFFB8FFFF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.stage", menu.unlockedStage()), px + 14, py + 167, 86, 0xFF333333);
    }

    private void drawNetworkGlyph(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 5, y - 5, x + 15, y + 15, 0xFF1F1F1F);
        guiGraphics.fill(x, y + 4, x + 10, y + 6, 0xFF00D8FF);
        guiGraphics.fill(x + 4, y, x + 6, y + 10, 0xFF00D8FF);
        guiGraphics.fill(x + 1, y + 1, x + 4, y + 4, 0xFF57D36A);
        guiGraphics.fill(x + 6, y + 6, x + 9, y + 9, 0xFFFFD36A);
    }

    private void drawMonitor(GuiGraphics guiGraphics, int x, int y) {
        int mx = x + MONITOR_X;
        int my = y + MONITOR_Y;
        guiGraphics.fill(mx - 3, my - 3, mx + MONITOR_W + 3, my + MONITOR_H + 3, 0xFFE8E8E8);
        guiGraphics.fill(mx, my, mx + MONITOR_W, my + MONITOR_H, 0xFF050505);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_title"), mx + 6, my + 6, MONITOR_W - 12, 0xFFEAF2FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_database"), mx + 6, my + 18, MONITOR_W - 12, 0xFF00D8FF);
        drawSeparator(guiGraphics, mx + 6, my + 32, MONITOR_W - 12);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_status"), mx + 8, my + 42, MONITOR_W - 16, 0xFF57D36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.stored", menu.storedDisplay(), menu.capacityDisplay()), mx + 8, my + 54, MONITOR_W - 16, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_request", menu.broadcastRequestDisplay()), mx + 8, my + 66, MONITOR_W - 16, 0xFFFFD36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_known", menu.knownKnowledgeCount()), mx + 8, my + 78, MONITOR_W - 16, 0xFF00D8FF);
        drawSeparator(guiGraphics, mx + 6, my + MONITOR_H - 20, MONITOR_W - 12);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.compute_network.monitor_footer"), mx + 6, my + MONITOR_H - 14, MONITOR_W - 12, 0xFFEAF2FF);
    }

    private void drawInventoryDock(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + INV_X - 5, y + INV_Y - 16, x + INV_X + 9 * SLOT_SIZE + 5, y + HOTBAR_Y + SLOT_SIZE + 5, 0xFF9A9A9A);
        guiGraphics.fill(x + INV_X - 3, y + INV_Y - 14, x + INV_X + 9 * SLOT_SIZE + 3, y + HOTBAR_Y + SLOT_SIZE + 3, 0xFFBEBEBE);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlotFrame(guiGraphics, x + INV_X + column * SLOT_SIZE, y + INV_Y + row * SLOT_SIZE);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlotFrame(guiGraphics, x + INV_X + column * SLOT_SIZE, y + HOTBAR_Y);
        }
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF3A3A3A);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xFF8F8F8F);
        guiGraphics.fill(x + 1, y + 1, x + 15, y + 15, 0xFF9E9E9E);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF333333);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
        }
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

    private void drawMetric(GuiGraphics guiGraphics, Component label, Component value, int x, int y) {
        drawFittedString(guiGraphics, label, x, y, 54, 0xFF333333);
        String valueText = value.getString();
        int valueX = x + 88 - font.width(valueText);
        guiGraphics.drawString(font, Component.literal(valueText), Math.max(x + 56, valueX), y, 0xFF065E70, false);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Custom terminal shell renders labels directly.
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.compute_network.monitor_request", menu.broadcastRequestDisplay()),
                    Component.translatable("gui.ultratech.compute_network.provided", menu.providedDisplay())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(LEFT_X + 5, LEFT_Y + 6, LEFT_W - 10, 36, mouseX, mouseY)
                || isHovering(MONITOR_X, MONITOR_Y, MONITOR_W, MONITOR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.compute_network.player_bound_hint"), mouseX, mouseY);
        }
    }
}
