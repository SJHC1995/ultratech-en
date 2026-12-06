package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.AtmosphericExtractorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class AtmosphericExtractorScreen extends AbstractContainerScreen<AtmosphericExtractorMenu> {
    private static final int TANK_X = 24;
    private static final int TANK_Y = 24;
    private static final int TANK_W = 28;
    private static final int TANK_H = 56;
    private static final int CORROSION_X = 74;
    private static final int CORROSION_Y = 62;
    private static final int CORROSION_W = 84;
    private static final int CORROSION_H = 8;

    public AtmosphericExtractorScreen(AtmosphericExtractorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 82;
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
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF1A1008, 0xFF5B3A12);
        guiGraphics.fill(x + 8, y + 18, x + 168, y + 82, 0xFF2A1A0B);
        drawTank(guiGraphics, x + TANK_X, y + TANK_Y);
        guiGraphics.fill(x + 66, y + 24, x + 162, y + 55, 0xFF140D08);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.atmospheric_extractor.production", menu.production()), x + 74, y + 30, 0xFFFFE3A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.atmospheric_extractor.status." + menu.status()), x + 74, y + 44, statusColor(), false);
        drawCorrosion(guiGraphics, x + CORROSION_X, y + CORROSION_Y);
    }

    private void drawTank(GuiGraphics guiGraphics, int x, int y) {
        int fill = menu.tankScaled(TANK_H);
        guiGraphics.fill(x - 2, y - 2, x + TANK_W + 2, y + TANK_H + 2, 0xFF050403);
        guiGraphics.fill(x, y, x + TANK_W, y + TANK_H, 0xFF36220E);
        if (fill > 0) {
            guiGraphics.fillGradient(x + 2, y + TANK_H - fill, x + TANK_W - 2, y + TANK_H - 2, 0xFFD7E68A, 0xFF7F8E36);
            guiGraphics.fill(x + 3, y + TANK_H - fill + 1, x + TANK_W - 5, y + TANK_H - fill + 2, 0xAAFFFFFF);
        }
        guiGraphics.fill(x + 1, y + 1, x + TANK_W - 1, y + 2, 0x66FFFFFF);
    }

    private void drawCorrosion(GuiGraphics guiGraphics, int x, int y) {
        int fill = menu.corrosionScaled(CORROSION_W);
        guiGraphics.fill(x - 1, y - 1, x + CORROSION_W + 1, y + CORROSION_H + 1, 0xFF050403);
        guiGraphics.fill(x, y, x + CORROSION_W, y + CORROSION_H, 0xFF3B3120);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + CORROSION_H, 0xFFFFD36A, 0xFFFF5A2A);
        }
    }

    private int statusColor() {
        return menu.status() == 5 ? 0xFF66FF99 : menu.status() == 4 ? 0xFFFF5A4A : 0xFFFFD36A;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFEFD0, false);
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(TANK_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.atmospheric_extractor.tank", menu.amount(), menu.capacity()),
                    Component.literal(menu.fluidStack().isEmpty() ? "Empty" : menu.fluidStack().getDisplayName().getString())
            ), Optional.empty(), mouseX, mouseY);
        }
        if (isHovering(CORROSION_X, CORROSION_Y, CORROSION_W, CORROSION_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.atmospheric_extractor.corrosion", menu.corrosion() * 100 / Math.max(1, menu.maxCorrosion())), mouseX, mouseY);
        }
    }
}
