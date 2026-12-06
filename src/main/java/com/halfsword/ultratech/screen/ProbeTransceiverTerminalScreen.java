package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blockentity.ProbeLaunchTerminalBlockEntity;
import com.halfsword.ultratech.blockentity.ProbeTransceiverTerminalBlockEntity;
import com.halfsword.ultratech.content.ComputeTier;
import com.halfsword.ultratech.menu.ProbeTransceiverTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public class ProbeTransceiverTerminalScreen extends AbstractContainerScreen<ProbeTransceiverTerminalMenu> {
    public ProbeTransceiverTerminalScreen(ProbeTransceiverTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 320;
        imageHeight = 236;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = 142;
        inventoryLabelY = 141;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        g.fill(x + 6, y + 6, x + imageWidth - 6, y + imageHeight - 6, 0xFFD7D7D7);
        g.fill(x + 10, y + 10, x + imageWidth - 10, y + imageHeight - 10, 0xFFBEBEBE);
        g.fill(x + 2, y - 26, x + 150, y, 0xFF0A0A0A);
        g.fill(x + 4, y - 23, x + 147, y - 3, 0xFF171717);
        g.fill(x + 6, y - 21, x + 145, y - 20, 0xFF00D8FF);
        drawFit(g, title, x + 10, y - 19, 132, 0xFFEAF2FF);
        int px = x + 18;
        int py = y + 20;
        g.fill(px, py, px + 108, py + 178, 0xFF252525);
        g.fill(px + 2, py + 2, px + 106, py + 176, 0xFFCFCFCF);
        g.fill(px + 5, py + 6, px + 103, py + 68, 0xFF9DCEE0);
        drawFit(g, Component.translatable("gui.ultratech.probe.transceiver.panel"), px + 10, py + 12, 88, 0xFF062A2E);
        drawFit(g, Component.translatable(ProbeLaunchTerminalBlockEntity.bodyNameKey(menu.body())), px + 10, py + 31, 88, 0xFF0E4F63);
        drawFit(g, Component.translatable("gui.ultratech.probe.phase." + menu.phase()), px + 10, py + 49, 88, 0xFFE01818);

        g.fill(px + 5, py + 78, px + 103, py + 128, 0xFFE2A0A0);
        g.fill(px + 8, py + 81, px + 100, py + 125, 0xFFF4F4F4);
        drawMetric(g, Component.translatable("gui.ultratech.probe.transceiver.cost_label"),
                Component.literal(ComputeTier.formatCompute(ProbeTransceiverTerminalBlockEntity.computePerTick())), px + 13, py + 86, 80, 0xFFE01818);
        drawMetric(g, Component.translatable("gui.ultratech.probe.transceiver.cache_label"),
                Component.literal(menu.computeStoredDisplay() + "/" + menu.computeCapacityDisplay()), px + 13, py + 101, 80, 0xFFE01818);
        drawMetric(g, Component.translatable("gui.ultratech.probe.transceiver.advance_label"),
                Component.literal(formatAdvance(menu.lastAdvance())), px + 13, py + 116, 80, 0xFFE01818);

        g.fill(px + 5, py + 136, px + 103, py + 174, 0xFFE2E2E2);
        g.fill(px + 8, py + 139, px + 100, py + 171, 0xFFF4F4F4);
        drawFit(g, Component.translatable("gui.ultratech.probe.transceiver.parts_label"), px + 13, py + 142, 80, 0xFFE01818);
        drawMiniHealth(g, px + 12, py + 155, menu.hullDurability(), menu.antennaDurability(), menu.engineDurability(), menu.sensorDurability());

        int mx = x + 146;
        int my = y + 24;
        g.fill(mx - 3, my - 3, mx + 161, my + 113, 0xFFE8E8E8);
        g.fill(mx, my, mx + 158, my + 110, 0xFF050505);
        drawFit(g, Component.translatable("gui.ultratech.probe.transceiver.title"), mx + 6, my + 6, 146, 0xFFEAF2FF);
        drawFit(g, Component.translatable("gui.ultratech.probe.transceiver.status." + menu.status()), mx + 8, my + 34, 140, statusColor(menu.status()));
        drawFit(g, Component.translatable("gui.ultratech.probe.progress", menu.progress() / 100.0D), mx + 8, my + 50, 140, 0xFF57D36A);
        drawFit(g, Component.translatable("gui.ultratech.probe.signal", menu.signal()), mx + 8, my + 66, 140, 0xFF00D8FF);
        drawFit(g, Component.translatable("gui.ultratech.probe.event." + menu.lastEvent()), mx + 8, my + 82, 140, eventColor(menu.lastEvent()));

        g.fill(x + 137, y + 137, x + 309, y + 234, 0xFF9A9A9A);
        g.fill(x + 139, y + 139, x + 307, y + 232, 0xFFBEBEBE);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) slot(g, x + 142 + col * 18, y + 153 + row * 18);
        for (int col = 0; col < 9; col++) slot(g, x + 142 + col * 18, y + 211);
    }

    private int statusColor(int status) {
        return status == 1 ? 0xFF57D36A : status == 2 ? 0xFFFFD36A : status == 4 ? 0xFFFF5555 : 0xFF7B8794;
    }

    private int eventColor(int event) {
        return event == 0 ? 0xFF7B8794 : 0xFFFF8A4A;
    }

    private void drawMiniHealth(GuiGraphics g, int x, int y, int hull, int antenna, int engine, int sensor) {
        int[] values = {hull, antenna, engine, sensor};
        for (int i = 0; i < values.length; i++) {
            int barY = y + i * 6;
            int value = Math.max(0, Math.min(100, values[i]));
            int color = value > 55 ? 0xFF57D36A : value > 20 ? 0xFFFFD36A : 0xFFFF5555;
            g.fill(x, barY, x + 88, barY + 4, 0xFF5A5A5A);
            g.fill(x, barY, x + value * 88 / 100, barY + 4, color);
        }
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF3A3A3A);
        g.fill(x, y, x + 16, y + 16, 0xFF9E9E9E);
    }

    private void drawFit(GuiGraphics g, Component c, int x, int y, int w, int color) {
        String text = c.getString();
        if (font.width(text) > w) text = font.plainSubstrByWidth(text, Math.max(0, w - font.width("..."))) + "...";
        g.drawString(font, Component.literal(text), x, y, color, false);
    }

    private void drawMetric(GuiGraphics g, Component label, Component value, int x, int y, int width, int color) {
        drawFit(g, label, x, y, 26, color);
        String text = value.getString();
        int valueWidth = width - 30;
        if (font.width(text) > valueWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, valueWidth - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), x + width - font.width(text), y, color, false);
    }

    private String formatAdvance(int microAdvance) {
        double percentPerSecond = Math.max(0, microAdvance) * 20.0D / 1_000_000.0D;
        if (percentPerSecond >= 10.0D) {
            return String.format(Locale.ROOT, "%.1f%%/s", percentPerSecond);
        }
        return String.format(Locale.ROOT, "%.2f%%/s", percentPerSecond);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }
}
