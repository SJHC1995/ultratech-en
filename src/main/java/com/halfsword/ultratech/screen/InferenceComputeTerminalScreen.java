package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.InferenceComputeTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class InferenceComputeTerminalScreen extends AbstractContainerScreen<InferenceComputeTerminalMenu> {
    private static final int LEFT_X = 18;
    private static final int LEFT_Y = 20;
    private static final int LEFT_W = 108;
    private static final int LEFT_H = 188;
    private static final int MONITOR_X = 146;
    private static final int MONITOR_Y = 24;
    private static final int MONITOR_W = 158;
    private static final int MONITOR_H = 110;
    private static final int INV_X = 142;
    private static final int INV_Y = 153;
    private static final int HOTBAR_Y = 211;
    private static final int SLOT_SIZE = 18;
    private static final int PROCESSOR_X = 50;
    private static final int PROCESSOR_Y = 58;
    private static final int STORAGE_X = 82;
    private static final int STORAGE_Y = 58;
    private static final int SLOT_LABEL_Y = PROCESSOR_Y + 21;
    private static final int SLOT_DURABILITY_Y = PROCESSOR_Y + 34;
    private static final int ENERGY_VALUE_X = LEFT_X + 13;
    private static final int ENERGY_VALUE_Y = LEFT_Y + 104;
    private static final int ENERGY_VALUE_W = 90;
    private static final int ENERGY_VALUE_H = 18;
    private static final int COMPUTE_BAR_X = LEFT_X + 8;
    private static final int COMPUTE_BAR_Y = LEFT_Y + 151;
    private static final int BAR_W = 92;
    private static final int BAR_H = 8;
    private static final int MINI_BAR_W = 30;

    public InferenceComputeTerminalScreen(InferenceComputeTerminalMenu menu, Inventory playerInventory, Component title) {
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
        guiGraphics.fill(px + 5, py + 6, px + LEFT_W - 5, py + 72, 0xFF9DCEE0);
        guiGraphics.fill(px + 5, py + 76, px + LEFT_W - 5, py + 160, 0xFFE2E2E2);
        guiGraphics.fill(px + 5, py + 156, px + LEFT_W - 5, py + LEFT_H - 5, 0xFFD7D7D7);

        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.processor"), px + 10, py + 11, 88, 0xFF062A2E);
        drawSlotFrame(guiGraphics, x + PROCESSOR_X, y + PROCESSOR_Y, 0xFF00D8FF);
        drawSlotFrame(guiGraphics, x + STORAGE_X, y + STORAGE_Y, 0xFF57D36A);
        drawCenteredFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.processor_slot"), x + PROCESSOR_X + 8, y + SLOT_LABEL_Y, 34, 0xFF333333);
        drawCenteredFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.storage_slot"), x + STORAGE_X + 8, y + SLOT_LABEL_Y, 34, 0xFF333333);
        drawMiniBar(guiGraphics, x + PROCESSOR_X + 8 - MINI_BAR_W / 2, y + SLOT_DURABILITY_Y, MINI_BAR_W, menu.processorDurabilityPercent(), 0xFF00D8FF);
        drawMiniBar(guiGraphics, x + STORAGE_X + 8 - MINI_BAR_W / 2, y + SLOT_DURABILITY_Y, MINI_BAR_W, menu.storageDurabilityPercent(), 0xFF57D36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.energy_label"), px + 12, py + 80, 86, 0xFF333333);
        drawSeparator(guiGraphics, px + 14, py + 98, 84, 0xFF6A8CA0);
        guiGraphics.fill(px + 13, py + 104, px + 103, py + 122, 0xFFF6F6F6);
        drawFittedString(guiGraphics, Component.literal(menu.energyDisplay() + "/" + menu.maxEnergyDisplay()), px + 15, py + 109, 86, 0xFFFF2020);
        drawMetric(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.output_label"),
                Component.literal(menu.productionDisplay()), px + 12, py + 134);
        drawBar(guiGraphics, x + COMPUTE_BAR_X, y + COMPUTE_BAR_Y, BAR_W, BAR_H, menu.outputScaled(BAR_W), 0xFF7C7C7C, 0xFF57D36A, 0xFFB8FFFF);
        guiGraphics.fill(px + 8, py + 166, px + 100, py + 184, 0xFFD7D7D7);
        drawMetric(guiGraphics, Component.translatable("gui.ultratech.compute_network.demand_label"),
                Component.literal(menu.demandDisplay()), px + 12, py + 168);
        drawMetric(guiGraphics, Component.translatable("gui.ultratech.compute_network.request_label"),
                Component.literal(menu.requestDisplay()), px + 12, py + 178);
    }

    private void drawMonitor(GuiGraphics guiGraphics, int x, int y) {
        int mx = x + MONITOR_X;
        int my = y + MONITOR_Y;
        guiGraphics.fill(mx - 3, my - 3, mx + MONITOR_W + 3, my + MONITOR_H + 3, 0xFFE8E8E8);
        guiGraphics.fill(mx, my, mx + MONITOR_W, my + MONITOR_H, 0xFF050505);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_title"), mx + 6, my + 6, MONITOR_W - 12, 0xFFEAF2FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_controller"), mx + 6, my + 18, MONITOR_W - 12, 0xFF00D8FF);
        drawSeparator(guiGraphics, mx + 6, my + 32, MONITOR_W - 12);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_energy_label"), mx + 8, my + 40, MONITOR_W - 16, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.literal(menu.energyDisplay() + " / " + menu.maxEnergyDisplay()), mx + 18, my + 50, MONITOR_W - 26, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_compute", menu.storedDisplay(), menu.capacityDisplay()), mx + 8, my + 62, MONITOR_W - 16, 0xFF57D36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_output", menu.productionDisplay()), mx + 8, my + 74, MONITOR_W - 16, 0xFFFFD36A);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_processor_durability", menu.processorDurabilityPercent()), mx + 8, my + 86, MONITOR_W - 16, 0xFF00D8FF);
        drawFittedString(guiGraphics, Component.translatable("gui.ultratech.inference_compute_terminal.monitor_storage_durability", menu.storageDurabilityPercent()), mx + 8, my + 98, MONITOR_W - 16, 0xFF00D8FF);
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

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF333333);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
        }
    }

    private void drawMiniBar(GuiGraphics guiGraphics, int x, int y, int width, int percent, int fillColor) {
        int value = Math.max(0, Math.min(100, percent));
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + 4, 0xFF333333);
        guiGraphics.fill(x, y, x + width, y + 3, 0xFF7C7C7C);
        guiGraphics.fill(x, y, x + value * width / 100, y + 3, fillColor);
    }

    private void drawSeparator(GuiGraphics guiGraphics, int x, int y, int width) {
        drawSeparator(guiGraphics, x, y, width, 0xFF00D8FF);
    }

    private void drawSeparator(GuiGraphics guiGraphics, int x, int y, int width, int color) {
        for (int i = 0; i < width; i += 5) {
            guiGraphics.fill(x + i, y, x + i + 3, y + 1, color);
        }
    }

    private void drawFittedString(GuiGraphics guiGraphics, Component component, int x, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        guiGraphics.drawString(font, Component.literal(text), x, y, color, false);
    }

    private void drawCenteredFittedString(GuiGraphics guiGraphics, Component component, int centerX, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        guiGraphics.drawString(font, Component.literal(text), centerX - font.width(text) / 2, y, color, false);
    }

    private void drawMetric(GuiGraphics guiGraphics, Component label, Component value, int x, int y) {
        drawFittedString(guiGraphics, label, x, y, 46, 0xFF333333);
        String valueText = value.getString();
        int valueX = x + 88 - font.width(valueText);
        guiGraphics.drawString(font, Component.literal(valueText), Math.max(x + 48, valueX), y, 0xFF065E70, false);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Custom terminal shell renders labels directly.
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(ENERGY_VALUE_X, ENERGY_VALUE_Y, ENERGY_VALUE_W, ENERGY_VALUE_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.research_terminal.energy", menu.energyDisplay(), menu.maxEnergyDisplay()),
                    Component.translatable("gui.ultratech.inference_compute_terminal.energy_hint")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(COMPUTE_BAR_X, COMPUTE_BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.compute_network.stored", menu.storedDisplay(), menu.capacityDisplay()),
                    Component.translatable("gui.ultratech.inference_compute_terminal.network_hint")
            ), Optional.empty(), mouseX, mouseY);
        }
    }
}
