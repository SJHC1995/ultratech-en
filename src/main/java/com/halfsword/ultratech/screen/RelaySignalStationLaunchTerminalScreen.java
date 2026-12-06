package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blockentity.RelaySignalStationLaunchTerminalBlockEntity;
import com.halfsword.ultratech.menu.RelaySignalStationLaunchTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class RelaySignalStationLaunchTerminalScreen extends AbstractContainerScreen<RelaySignalStationLaunchTerminalMenu> {
    private static final int MONITOR_X = 146;
    private static final int MONITOR_Y = 24;
    private static final int CYCLE_Y = MONITOR_Y + 72;
    private static final int LAUNCH_Y = MONITOR_Y + 94;
    private static final int BTN_W = 142;
    private static final int BTN_H = 18;

    public RelaySignalStationLaunchTerminalScreen(RelaySignalStationLaunchTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 320;
        imageHeight = 236;
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = 142;
        inventoryLabelY = 141;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderPanelTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        drawShell(g, x, y);
        drawTitle(g, x, y);
        drawLeft(g, x, y);
        drawMonitor(g, x, y);
        drawInventory(g, x, y);
    }

    private void drawShell(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        g.fill(x + 6, y + 6, x + imageWidth - 6, y + imageHeight - 6, 0xFFD7D7D7);
        g.fill(x + 10, y + 10, x + imageWidth - 10, y + imageHeight - 10, 0xFFBEBEBE);
    }

    private void drawTitle(GuiGraphics g, int x, int y) {
        g.fill(x + 2, y - 26, x + 162, y, 0xFF0A0A0A);
        g.fill(x + 4, y - 23, x + 159, y - 3, 0xFF171717);
        g.fill(x + 6, y - 21, x + 157, y - 20, 0xFF00D8FF);
        drawFit(g, title, x + 10, y - 19, 144, 0xFFEAF2FF);
    }

    private void drawLeft(GuiGraphics g, int x, int y) {
        int px = x + 18;
        int py = y + 20;
        g.fill(px, py, px + 108, py + 178, 0xFF252525);
        g.fill(px + 2, py + 2, px + 106, py + 176, 0xFFCFCFCF);
        g.fill(px + 5, py + 6, px + 103, py + 68, 0xFF9DCEE0);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.panel"), px + 10, py + 11, 88, 0xFF062A2E);
        drawSlotFrame(g, x + 50, y + 58, 0xFF00D8FF);
        drawSlotFrame(g, x + 82, y + 58, 0xFFFFD36A);
        drawCenteredFit(g, Component.translatable("gui.ultratech.relay_launch.relay_slot"), x + 58, y + 79, 42, 0xFF333333);
        drawCenteredFit(g, Component.translatable("gui.ultratech.probe.slot.fuel"), x + 90, y + 79, 42, 0xFF333333);

        g.fill(px + 5, py + 78, px + 103, py + 132, 0xFFE2A0A0);
        g.fill(px + 8, py + 81, px + 100, py + 129, 0xFFF4F4F4);
        drawMetric(g, Component.translatable("gui.ultratech.relay_launch.compute_label"),
                Component.literal(menu.launchComputeCostDisplay()), px + 13, py + 86, 80, 0xFFE01818);
        drawMetric(g, Component.translatable("gui.ultratech.relay_launch.fuel_label"),
                Component.literal(menu.fuelHeat() + "/" + menu.launchFuelCost()), px + 13, py + 101, 80,
                menu.fuelHeat() >= menu.launchFuelCost() ? 0xFF0E4F63 : 0xFFE01818);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.cache_label"), px + 13, py + 116, 34, 0xFFE01818);
        drawFit(g, Component.literal(menu.computeStoredDisplay() + "/" + menu.computeCapacityDisplay()), px + 49, py + 116, 44, 0xFFE01818);

        g.fill(px + 5, py + 138, px + 103, py + 172, 0xFFD7D7D7);
        drawMetric(g, Component.translatable("gui.ultratech.relay_launch.earth_relay_label"),
                Component.literal(String.valueOf(menu.relayCount(0))), px + 13, py + 145, 80, 0xFF333333);
        drawMetric(g, Component.translatable("gui.ultratech.relay_launch.body_relay_label"),
                Component.literal(String.valueOf(menu.relayCount(menu.selectedTarget()))), px + 13, py + 160, 80, 0xFF333333);
    }

    private void drawMonitor(GuiGraphics g, int x, int y) {
        int mx = x + MONITOR_X;
        int my = y + MONITOR_Y;
        g.fill(mx - 3, my - 3, mx + 161, my + 119, 0xFFE8E8E8);
        g.fill(mx, my, mx + 158, my + 116, 0xFF050505);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.monitor"), mx + 6, my + 6, 146, 0xFFEAF2FF);
        drawFit(g, selectedTargetName(), mx + 6, my + 18, 146, 0xFF00D8FF);
        sep(g, mx + 6, my + 32, 146);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.rule_earth"), mx + 8, my + 40, 140, 0xFFBFE7FF);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.rule_planet"), mx + 8, my + 51, 140, 0xFFBFE7FF);
        drawFit(g, Component.translatable("gui.ultratech.relay_launch.status." + menu.status()), mx + 8, my + 63, 140, statusColor(menu.status()));
        button(g, mx + 8, my + 72, "gui.ultratech.relay_launch.cycle_button", true);
        button(g, mx + 8, my + 94, "gui.ultratech.relay_launch.launch_button", menu.targetEligible());
    }

    private Component selectedTargetName() {
        return Component.translatable("gui.ultratech.relay_launch.selected", Component.translatable(RelaySignalStationLaunchTerminalBlockEntity.targetNameKey(menu.selectedTarget())));
    }

    private void drawInventory(GuiGraphics g, int x, int y) {
        g.fill(x + 137, y + 137, x + 309, y + 234, 0xFF9A9A9A);
        g.fill(x + 139, y + 139, x + 307, y + 232, 0xFFBEBEBE);
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++) drawSlotFrame(g, x + 142 + col * 18, y + 153 + row * 18, 0xFF3A3A3A);
        for (int col = 0; col < 9; col++) drawSlotFrame(g, x + 142 + col * 18, y + 211, 0xFF3A3A3A);
    }

    private void button(GuiGraphics g, int x, int y, String key, boolean enabled) {
        g.fill(x, y, x + BTN_W, y + BTN_H, 0xFF02050A);
        g.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, enabled ? 0xFF00D8FF : 0xFF2B2B2B);
        g.drawCenteredString(font, Component.translatable(key), x + BTN_W / 2, y + 5, enabled ? 0xFF06101A : 0xFFEAF2FF);
    }

    private void drawSlotFrame(GuiGraphics g, int x, int y, int glow) {
        g.fill(x - 1, y - 1, x + 17, y + 17, glow);
        g.fill(x, y, x + 16, y + 16, 0xFF8F8F8F);
        g.fill(x + 1, y + 1, x + 15, y + 15, 0xFF9E9E9E);
    }

    private void sep(GuiGraphics g, int x, int y, int w) {
        for (int i = 0; i < w; i += 5) g.fill(x + i, y, x + i + 3, y + 1, 0xFF00D8FF);
    }

    private int statusColor(int status) {
        return status >= 4 && status <= 14 ? 0xFF57D36A : status == 0 ? 0xFF7B8794 : 0xFFFFD36A;
    }

    private void drawFit(GuiGraphics g, Component c, int x, int y, int w, int color) {
        String text = c.getString();
        if (font.width(text) > w) text = font.plainSubstrByWidth(text, Math.max(0, w - font.width("..."))) + "...";
        g.drawString(font, Component.literal(text), x, y, color, false);
    }

    private void drawCenteredFit(GuiGraphics g, Component c, int centerX, int y, int w, int color) {
        String text = c.getString();
        if (font.width(text) > w) {
            text = font.plainSubstrByWidth(text, Math.max(0, w - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), centerX - font.width(text) / 2, y, color, false);
    }

    private void drawMetric(GuiGraphics g, Component label, Component value, int x, int y, int width, int color) {
        drawFit(g, label, x, y, 42, color);
        String text = value.getString();
        int valueWidth = Math.max(0, width - 44);
        if (font.width(text) > valueWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, valueWidth - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), x + width - font.width(text), y, color, false);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int lx = (int) mouseX - leftPos;
            int ly = (int) mouseY - topPos;
            int bx = MONITOR_X + 8;
            if (lx >= bx && lx < bx + BTN_W && ly >= CYCLE_Y && ly < CYCLE_Y + BTN_H) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
                return true;
            }
            if (lx >= bx && lx < bx + BTN_W && ly >= LAUNCH_Y && ly < LAUNCH_Y + BTN_H) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderPanelTooltip(GuiGraphics g, int mouseX, int mouseY) {
        if ((isHovering(18, 20, 108, 178, mouseX, mouseY) || isHovering(MONITOR_X, MONITOR_Y, 158, 116, mouseX, mouseY))
                && (hoveredSlot == null || !hoveredSlot.hasItem())) {
            g.renderTooltip(font, List.of(Component.translatable("gui.ultratech.relay_launch.tooltip")), Optional.empty(), mouseX, mouseY);
        }
    }
}
