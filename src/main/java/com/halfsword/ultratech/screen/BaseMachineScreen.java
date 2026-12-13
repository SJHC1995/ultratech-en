package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.menu.BaseMachineContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

/**
 * Standard 176x166 machine screen with shared energy/progress widgets.
 * Concrete screens add their instruments through {@link #renderCustomElements}.
 */
public abstract class BaseMachineScreen<M extends BaseMachineContainer> extends AbstractContainerScreen<M> {
    protected static final ResourceLocation MACHINE_BACKGROUND = UltraTech.id("textures/gui/machine_base.png");
    protected static final int ENERGY_X = 48;
    protected static final int ENERGY_Y = 24;
    protected static final int ENERGY_W = 100;
    protected static final int ENERGY_H = 8;
    protected static final int PROGRESS_X = 48;
    protected static final int PROGRESS_Y = 62;
    protected static final int PROGRESS_W = 80;
    protected static final int PROGRESS_H = 10;

    protected BaseMachineScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = 72;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        renderMachineTooltips(graphics, mouseX, mouseY);
    }

    @Override
    protected final void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderPanel(graphics);
        if (showsBaseMeters()) {
            drawStandardBar(graphics, leftPos + ENERGY_X, topPos + ENERGY_Y, ENERGY_W, ENERGY_H,
                    menu.energyScaled(ENERGY_W), 0xFF102634, 0xFF31BFE6, 0xFFB7F8FF);
            drawStandardBar(graphics, leftPos + PROGRESS_X, topPos + PROGRESS_Y, PROGRESS_W, PROGRESS_H,
                    menu.progressScaled(PROGRESS_W), 0xFF3B2A18, 0xFFF0A342, 0xFFFFE7A3);
        }
        renderCustomElements(graphics, partialTick, mouseX, mouseY);
    }

    protected void renderPanel(GuiGraphics graphics) {
        graphics.blit(MACHINE_BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFE5F2F8, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFB6C9D4, false);
    }

    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    }

    protected boolean showsBaseMeters() {
        return true;
    }

    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(ENERGY_X, ENERGY_Y, ENERGY_W, ENERGY_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.machine.energy",
                    menu.storedEnergy(), menu.energyCapacity()), mouseX, mouseY);
        } else if (isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_W, PROGRESS_H, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.machine.progress",
                    menu.progressPercent()), mouseX, mouseY);
        }
    }

    protected final void renderTooltipLines(GuiGraphics graphics, List<Component> lines, int mouseX, int mouseY) {
        graphics.renderTooltip(font, lines, Optional.empty(), mouseX, mouseY);
    }

    protected static void drawStandardBar(GuiGraphics graphics, int x, int y, int width, int height, int fill,
                                  int background, int start, int end) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF05080B);
        graphics.fill(x, y, x + width, y + height, background);
        if (fill > 0) {
            graphics.fillGradient(x, y, x + fill, y + height, start, end);
            graphics.fill(x, y, x + fill, y + 1, 0x88FFFFFF);
        }
    }

    protected final void drawGauge(GuiGraphics graphics, int x, int y, int width, int value, int maximum, int color) {
        int fill = maximum <= 0 ? 0 : Math.max(0, Math.min(width, value * width / maximum));
        drawStandardBar(graphics, x, y, width, 6, fill, 0xFF18212B, color, 0xFFFFFFFF);
    }
}
