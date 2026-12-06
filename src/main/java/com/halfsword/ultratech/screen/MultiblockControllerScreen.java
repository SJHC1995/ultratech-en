package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.MultiblockControllerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MultiblockControllerScreen extends AbstractContainerScreen<MultiblockControllerMenu> {
    private static final int BAR_X = 56;
    private static final int BAR_W = 62;

    public MultiblockControllerScreen(MultiblockControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 202;
        titleLabelX = 8;
        titleLabelY = 8;
        inventoryLabelY = 110;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        renderHover(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF10151A, 0xFF27313A);
        graphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xDD080C10);
        graphics.fill(x + 14, y + 20, x + 162, y + 100, 0xFF161E25);
        graphics.fill(x + 16, y + 22, x + 160, y + 98, 0x663A4752);

        drawStatusLamp(graphics, x + 151, y + 13, menu.formed() ? 0xFF4DEB7A : 0xFFDE5050);
        drawBar(graphics, x + BAR_X, y + 31, BAR_W, 10, menu.progressScaled(BAR_W),
                0xFF30251B, 0xFFE38B37, 0xFFFFE4AB);
        drawBar(graphics, x + BAR_X, y + 50, BAR_W, 8, menu.energyScaled(BAR_W),
                0xFF11263A, 0xFF2FA9FF, 0xFFBFEAFF);
        drawBar(graphics, x + BAR_X, y + 67, BAR_W, 8, menu.airScaled(BAR_W),
                0xFF243541, 0xFF75D6FF, 0xFFE6FAFF);
        drawBar(graphics, x + BAR_X, y + 81, BAR_W, 8,
                menu.blastFurnaceGasCapacity() <= 0 ? 0 : menu.blastFurnaceGas() * BAR_W / menu.blastFurnaceGasCapacity(),
                0xFF2A2824, 0xFFB9A875, 0xFFFFE3A1);

        graphics.fill(x + 86, y + 41, x + 98, y + 43, 0xFFACB8C4);
        graphics.fill(x + 96, y + 39, x + 101, y + 45, 0xFFE7A34A);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF4FF, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFBBC7D4, false);
        graphics.drawString(font, Component.translatable(menu.formed()
                        ? "gui.ultratech.multiblock.formed" : "gui.ultratech.multiblock.not_formed"),
                16, 91, menu.formed() ? 0xFF65E78A : 0xFFFF7B7B, false);
    }

    private void drawBar(GuiGraphics graphics, int x, int y, int width, int height, int fill,
                         int background, int start, int end) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF040607);
        graphics.fill(x, y, x + width, y + height, background);
        if (fill > 0) {
            graphics.fillGradient(x, y, x + fill, y + height, start, end);
            graphics.fill(x, y, x + fill, y + 1, 0x99FFFFFF);
        }
    }

    private void drawStatusLamp(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x - 6, y - 6, x + 6, y + 6, 0xFF050607);
        graphics.fill(x - 4, y - 4, x + 4, y + 4, color);
        graphics.fill(x - 2, y - 2, x + 1, y + 1, 0xAAFFFFFF);
    }

    private void renderHover(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(BAR_X, 31, BAR_W, 10, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.multiblock.progress", menu.progressPercent()),
                    mouseX, mouseY);
        } else if (isHovering(BAR_X, 50, BAR_W, 8, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.multiblock.energy",
                    menu.energy(), menu.energyCapacity()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 67, BAR_W, 8, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.multiblock.compressed_air",
                    menu.compressedAir(), menu.compressedAirCapacity()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 81, BAR_W, 8, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.multiblock.blast_furnace_gas",
                    menu.blastFurnaceGas(), menu.blastFurnaceGasCapacity()), mouseX, mouseY);
        } else if (isHovering(145, 7, 14, 14, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable(menu.formed()
                    ? "gui.ultratech.multiblock.formed" : "gui.ultratech.multiblock.not_formed"), mouseX, mouseY);
        }
    }
}
