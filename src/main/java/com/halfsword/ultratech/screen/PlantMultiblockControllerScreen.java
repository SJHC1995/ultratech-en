package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.PlantMultiblockControllerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class PlantMultiblockControllerScreen extends AbstractContainerScreen<PlantMultiblockControllerMenu> {
    private static final int BAR_X = 56;
    private static final int BAR_W = 62;

    public PlantMultiblockControllerScreen(PlantMultiblockControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 204;
        titleLabelX = 8;
        titleLabelY = 8;
        inventoryLabelY = 112;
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
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF11171A, 0xFF283A35);
        graphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xDF070B0D);
        graphics.fill(x + 14, y + 20, x + 162, y + 102, 0xFF17231F);
        graphics.fill(x + 16, y + 22, x + 160, y + 100, 0x5D4A7655);
        lamp(graphics, x + 151, y + 13, menu.formed() ? 0xFF5DEB93 : 0xFFE35B5B);
        bar(graphics, x + BAR_X, y + 31, BAR_W, 10, menu.progressScaled(BAR_W), 0xFF30251B, 0xFFE3983B, 0xFFFFE7AB);
        bar(graphics, x + BAR_X, y + 50, BAR_W, 8, menu.energyScaled(BAR_W), 0xFF10283B, 0xFF38B8FF, 0xFFC4EDFF);
        bar(graphics, x + BAR_X, y + 67, BAR_W, 7, menu.inputFluidScaled(BAR_W), 0xFF173846, 0xFF5EC6E8, 0xFFE0FCFF);
        bar(graphics, x + BAR_X, y + 81, BAR_W, 7, menu.outputFluidScaled(BAR_W), 0xFF173B2B, 0xFF55DD8C, 0xFFD8FFE7);
        graphics.fill(x + 87, y + 41, x + 97, y + 43, 0xFFB5C2C7);
        graphics.fill(x + 95, y + 39, x + 102, y + 45, 0xFFE4A247);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF6EF, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFB9CBC0, false);
        graphics.drawString(font, Component.translatable(menu.formed()
                        ? "gui.ultratech.multiblock.formed" : "gui.ultratech.multiblock.not_formed"),
                16, 93, menu.formed() ? 0xFF6CE99B : 0xFFFF8080, false);
    }

    private void bar(GuiGraphics graphics, int x, int y, int width, int height, int fill,
                     int background, int start, int end) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF040607);
        graphics.fill(x, y, x + width, y + height, background);
        if (fill > 0) {
            graphics.fillGradient(x, y, x + fill, y + height, start, end);
            graphics.fill(x, y, x + fill, y + 1, 0x99FFFFFF);
        }
    }

    private void lamp(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x - 6, y - 6, x + 6, y + 6, 0xFF040607);
        graphics.fill(x - 4, y - 4, x + 4, y + 4, color);
        graphics.fill(x - 2, y - 2, x + 1, y + 1, 0xAAFFFFFF);
    }

    private void renderHover(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(BAR_X, 31, BAR_W, 10, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.multiblock.progress", menu.progressPercent()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 50, BAR_W, 8, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.plant_multiblock.energy",
                    menu.energy(), menu.energyCapacity(), menu.energyPerTick()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 67, BAR_W, 7, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.plant_multiblock.input_fluid",
                    menu.inputFluid(), menu.inputFluidCapacity()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 81, BAR_W, 7, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.plant_multiblock.output_fluid",
                    menu.outputFluid(), menu.outputFluidCapacity()), mouseX, mouseY);
        }
    }
}
