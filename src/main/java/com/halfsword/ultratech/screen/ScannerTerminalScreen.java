package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.ScannerTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class ScannerTerminalScreen extends AbstractContainerScreen<ScannerTerminalMenu> {
    private static final int LEFT_X = 18;
    private static final int LEFT_Y = 20;
    private static final int LEFT_W = 108;
    private static final int LEFT_H = 178;
    private static final int MONITOR_X = 146;
    private static final int MONITOR_Y = 24;
    private static final int MONITOR_W = 158;
    private static final int MONITOR_H = 110;
    private static final int INV_X = 142;
    private static final int INV_Y = 145;
    private static final int HOTBAR_Y = 203;
    private static final int SLOT_SIZE = 18;
    private static final int DATA_SLOT_X = 50;
    private static final int DATA_SLOT_Y = 58;
    private static final int SOURCE_SLOT_X = 82;
    private static final int SOURCE_SLOT_Y = 58;
    private static final int BTN_SCAN_X = MONITOR_X + 105;
    private static final int BTN_SCAN_Y = MONITOR_Y + 82;
    private static final int BTN_W = 42;
    private static final int BTN_H = 18;

    public ScannerTerminalScreen(ScannerTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 320;
        imageHeight = 226;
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
        renderPanelTooltips(guiGraphics, mouseX, mouseY);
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
        guiGraphics.fill(px + 5, py + 6, px + LEFT_W - 5, py + 68, 0xFF9DCEE0);
        guiGraphics.fill(px + 5, py + 72, px + LEFT_W - 5, py + 120, 0xFFE2E2E2);
        guiGraphics.fill(px + 5, py + 124, px + LEFT_W - 5, py + LEFT_H - 5, 0xFFD7D7D7);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.decode_panel"), px + 10, py + 11, 88, 0xFF062A2E);
        drawSlotFrame(guiGraphics, x + DATA_SLOT_X, y + DATA_SLOT_Y, 0xFF00D8FF);
        drawSlotFrame(guiGraphics, x + SOURCE_SLOT_X, y + SOURCE_SLOT_Y, 0xFF57D36A);
        drawFittedString(guiGraphics, Component.translatable(menu.knowledgeBookMode()
                ? "gui.ultratech.scanner_terminal.knowledge_book" : "gui.ultratech.scanner_terminal.data"),
                px + 14, py + 62, 40, 0xFF333333);
        drawFittedString(guiGraphics, Component.translatable(menu.knowledgeBookMode()
                ? "gui.ultratech.scanner_terminal.buffer" : "gui.ultratech.scanner_terminal.source"),
                px + 62, py + 62, 42, 0xFF333333);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.stage", menu.targetStage(), menu.unlockedStage()), px + 12, py + 92, 86, 0xFF333333);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.status." + menu.status()), px + 12, py + 137, 86, statusColor());
    }

    private void drawMonitor(GuiGraphics guiGraphics, int x, int y) {
        int mx = x + MONITOR_X;
        int my = y + MONITOR_Y;
        guiGraphics.fill(mx - 3, my - 3, mx + MONITOR_W + 3, my + MONITOR_H + 3, 0xFFE8E8E8);
        guiGraphics.fill(mx, my, mx + MONITOR_W, my + MONITOR_H, 0xFF050505);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.monitor_title"), mx + 6, my + 6, MONITOR_W - 12, 0xFFEAF2FF);
        drawFittedString(guiGraphics, Component.translatable(menu.knowledgeBookMode()
                        ? "gui.ultratech.scanner_terminal.monitor_knowledge"
                        : "gui.ultratech.scanner_terminal.monitor_decoder"),
                mx + 6, my + 18, MONITOR_W - 12, 0xFF00D8FF);
        drawSeparator(guiGraphics, mx + 6, my + 32, MONITOR_W - 12);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.monitor_status", Component.translatable("gui.ultratech.scanner_terminal.status." + menu.status())), mx + 8, my + 42, MONITOR_W - 16, statusColor());
        drawFittedString(guiGraphics, Component.translatable(menu.knowledgeBookMode()
                        ? "gui.ultratech.scanner_terminal.monitor_credit"
                        : "gui.ultratech.scanner_terminal.monitor_target", menu.targetStage()),
                mx + 8, my + 54, MONITOR_W - 16, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.scanner_terminal.monitor_player", menu.unlockedStage()), mx + 8, my + 66, MONITOR_W - 16, 0xFF57D36A);
        drawButton(guiGraphics, mx + 105, my + 82);
    }

    private int statusColor() {
        return switch (menu.status()) {
            case 7, 10 -> 0xFF55FF99;
            case 1, 2, 3, 4, 5, 6, 8, 9 -> 0xFFFFD36A;
            default -> 0xFF00D8FF;
        };
    }

    private void drawButton(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x, y, x + BTN_W, y + BTN_H, 0xFF02050A);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, 0xFF00D8FF);
        guiGraphics.drawCenteredString(font, Component.translatable("gui.ultratech.scanner_terminal.scan_button"), x + BTN_W / 2, y + 5, 0xFF06101A);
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

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Custom terminal shell renders labels directly.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            if (inside(localX, localY, BTN_SCAN_X, BTN_SCAN_Y, BTN_W, BTN_H)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderPanelTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        int localX = mouseX - leftPos;
        int localY = mouseY - topPos;
        if (inside(localX, localY, BTN_SCAN_X, BTN_SCAN_Y, BTN_W, BTN_H)) {
            guiGraphics.renderTooltip(font, List.of(Component.translatable(menu.knowledgeBookMode()
                    ? "gui.ultratech.scanner_terminal.knowledge_scan_hint"
                    : "gui.ultratech.scanner_terminal.scan_hint")), Optional.empty(), mouseX, mouseY);
        }
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }
}
