package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.CeresMiningOutpostMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class CeresMiningOutpostScreen extends AbstractContainerScreen<CeresMiningOutpostMenu> {
    private static final int TANK_X = 28;
    private static final int TANK_Y = 24;
    private static final int TANK_W = 30;
    private static final int TANK_H = 56;

    public CeresMiningOutpostScreen(CeresMiningOutpostMenu menu, Inventory playerInventory, Component title) {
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
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF111820);
        g.fill(x + 6, y + 18, x + 170, y + 84, 0xFF27343D);
        drawTank(g, x + TANK_X, y + TANK_Y);
        g.fill(x + 72, y + 26, x + 160, y + 74, 0xFF0B1118);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_outpost.water", menu.amount(), menu.capacity()), x + 80, y + 34, 0xFFBFEFFF, false);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_outpost.status." + menu.status()), x + 80, y + 50, statusColor(), false);
        g.drawString(font, Component.translatable("gui.ultratech.ceres_outpost.rate"), x + 80, y + 64, 0xFFFFD36A, false);
    }

    private void drawTank(GuiGraphics g, int x, int y) {
        int fill = menu.tankScaled(TANK_H);
        g.fill(x - 2, y - 2, x + TANK_W + 2, y + TANK_H + 2, 0xFF05080E);
        g.fill(x, y, x + TANK_W, y + TANK_H, 0xFF17202A);
        if (fill > 0) {
            g.fillGradient(x + 2, y + TANK_H - fill, x + TANK_W - 2, y + TANK_H - 2, 0xFFAEEFFF, 0xFF5FAED9);
            g.fill(x + 3, y + TANK_H - fill + 1, x + TANK_W - 6, y + TANK_H - fill + 2, 0xAAFFFFFF);
        }
        g.fill(x + 1, y + 1, x + TANK_W - 1, y + 2, 0x66FFFFFF);
    }

    private int statusColor() {
        return switch (menu.status()) {
            case 1 -> 0xFF66FFAA;
            case 2, 3 -> 0xFFFFD36A;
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
        if (isHovering(TANK_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(Component.translatable("gui.ultratech.ceres_outpost.tank", menu.amount(), menu.capacity())), Optional.empty(), mouseX, mouseY);
        }
    }
}
