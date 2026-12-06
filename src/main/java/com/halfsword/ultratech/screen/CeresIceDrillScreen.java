package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.CeresIceDrillMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class CeresIceDrillScreen extends AbstractContainerScreen<CeresIceDrillMenu> {
    private static final int PROGRESS_X = 68;
    private static final int PROGRESS_Y = 43;
    private static final int PROGRESS_W = 38;
    private static final int PROGRESS_H = 8;
    private static final int ENERGY_X = 32;
    private static final int ENERGY_Y = 72;
    private static final int ENERGY_W = 112;
    private static final int ENERGY_H = 7;

    public CeresIceDrillScreen(CeresIceDrillMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 178;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 86;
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
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF121721);
        g.fill(x + 8, y + 19, x + 168, y + 84, 0xFF2A3442);
        drawSlotFrame(g, x + 45, y + 42);
        drawSlotFrame(g, x + 116, y + 42);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_drill.bit"), x + 35, y + 28, 0xFFEAF6FF, false);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_drill.output"), x + 105, y + 28, 0xFFEAF6FF, false);
        drawProgress(g, x + PROGRESS_X, y + PROGRESS_Y);
        drawEnergy(g, x + ENERGY_X, y + ENERGY_Y);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_drill.status." + menu.status()), x + 64, y + 60, statusColor(), false);
    }

    private void drawProgress(GuiGraphics g, int x, int y) {
        int fill = menu.progressScaled(PROGRESS_W);
        g.fill(x - 1, y - 1, x + PROGRESS_W + 1, y + PROGRESS_H + 1, 0xFF05080E);
        g.fill(x, y, x + PROGRESS_W, y + PROGRESS_H, 0xFF101923);
        g.fill(x, y, x + fill, y + PROGRESS_H, 0xFF8FE7FF);
    }

    private void drawEnergy(GuiGraphics g, int x, int y) {
        int fill = menu.energyScaled(ENERGY_W);
        g.fill(x - 1, y - 1, x + ENERGY_W + 1, y + ENERGY_H + 1, 0xFF05080E);
        g.fill(x, y, x + ENERGY_W, y + ENERGY_H, 0xFF151515);
        g.fill(x, y, x + fill, y + ENERGY_H, 0xFFFFD36A);
    }

    private void drawSlotFrame(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF7FBFD5);
        g.fill(x, y, x + 16, y + 16, 0xFF8A96A3);
        g.fill(x + 1, y + 1, x + 15, y + 15, 0xFF687583);
    }

    private int statusColor() {
        return switch (menu.status()) {
            case 3 -> 0xFF66FFAA;
            case 1, 2, 4, 5 -> 0xFFFFD36A;
            default -> 0xFF88D8FF;
        };
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF6FF, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF202A33, false);
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_W, PROGRESS_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.ceres_drill.progress", menu.progress(), menu.maxProgress()), mouseX, mouseY);
        } else if (isHovering(ENERGY_X, ENERGY_Y, ENERGY_W, ENERGY_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(Component.translatable("gui.ultratech.ceres_drill.energy", menu.energy(), menu.maxEnergy())), Optional.empty(), mouseX, mouseY);
        }
    }
}
