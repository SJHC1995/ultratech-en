package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.Helium3CollectorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class Helium3CollectorScreen extends AbstractContainerScreen<Helium3CollectorMenu> {
    private static final int BAR_X = 84;
    private static final int BAR_Y = 39;
    private static final int BAR_W = 30;
    private static final int BAR_H = 8;

    public Helium3CollectorScreen(Helium3CollectorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 166;
        titleLabelX = 10;
        titleLabelY = 8;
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
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF08101A, 0xFF243044);
        guiGraphics.fill(x + 7, y + 18, x + 169, y + 76, 0xFF101826);
        drawSlotFrame(guiGraphics, x + 36, y + 35, 0xFF6D6D68);
        drawSlotFrame(guiGraphics, x + 62, y + 35, 0xFF3D6585);
        drawSlotFrame(guiGraphics, x + 124, y + 35, 0xFF6AD7FF);
        drawBar(guiGraphics, x + BAR_X, y + BAR_Y);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.helium3_collector.status." + menu.status()), x + 10, y + 64, statusColor(), false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.helium3_collector.moon_only"), x + 92, y + 20, 0xFFB8C8E8, false);
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int x, int y, int accent) {
        guiGraphics.fill(x - 2, y - 2, x + 18, y + 18, 0xFF02050A);
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, accent);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xFF07101C);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y) {
        int fill = menu.progressScaled(BAR_W);
        guiGraphics.fill(x - 1, y - 1, x + BAR_W + 1, y + BAR_H + 1, 0xFF02050A);
        guiGraphics.fill(x, y, x + BAR_W, y + BAR_H, 0xFF182438);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + BAR_H, 0xFF6AD7FF, 0xFFB388FF);
            guiGraphics.fill(x, y, x + fill, y + 1, 0xAAFFFFFF);
        }
    }

    private int statusColor() {
        return menu.status() == 4 ? 0xFF55FF99 : 0xFFFFD36A;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF2FF, false);
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.helium3_collector.progress", menu.progressPercent()),
                    Component.translatable("gui.ultratech.helium3_collector.logic")
            ), Optional.empty(), mouseX, mouseY);
        }
    }
}
