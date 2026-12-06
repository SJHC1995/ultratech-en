package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.item.OxygenTankItem;
import com.halfsword.ultratech.menu.OxygenGeneratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class OxygenGeneratorScreen extends AbstractContainerScreen<OxygenGeneratorMenu> {
    public OxygenGeneratorScreen(OxygenGeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 166;
        titleLabelX = 10;
        titleLabelY = 8;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF07101A, 0xFF183048);
        guiGraphics.fill(x + 8, y + 18, x + 168, y + 76, 0xFF0B1726);
        drawSlot(guiGraphics, x + 48, y + 35, 0xFF7FCBFF);
        drawSlot(guiGraphics, x + 108, y + 35, 0xFF58D7FF);
        int energyX = x + 150;
        int energyY = y + 28;
        int energyH = 36;
        int energyFill = menu.energyScaled(energyH);
        guiGraphics.fill(energyX - 1, energyY - 1, energyX + 8, energyY + energyH + 1, 0xFF02050A);
        guiGraphics.fill(energyX, energyY, energyX + 7, energyY + energyH, 0xFF1B2430);
        guiGraphics.fill(energyX, energyY + energyH - energyFill, energyX + 7, energyY + energyH, 0xFFFFD34D);
        int barX = x + 74;
        int barY = y + 39;
        guiGraphics.fill(barX - 1, barY - 1, barX + 24, barY + 8, 0xFF02050A);
        guiGraphics.fill(barX, barY, barX + 23, barY + 7, 0xFF102030);
        guiGraphics.fill(barX, barY, barX + menu.progressScaled(23), barY + 7, 0xFF58D7FF);
        int oxygen = Math.min(100, menu.oxygen() * 100 / OxygenTankItem.CAPACITY);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.oxygen_generator.oxygen", oxygen), x + 12, y + 64, 0xFFB8F4FF, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.oxygen_generator.status." + menu.status()), x + 78, y + 64, 0xFFFFD36A, false);
        if (mouseX >= energyX && mouseX < energyX + 7 && mouseY >= energyY && mouseY < energyY + energyH) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.energy.stored", menu.energy(), menu.maxEnergy()), mouseX, mouseY);
        }
    }

    private void drawSlot(GuiGraphics guiGraphics, int x, int y, int accent) {
        guiGraphics.fill(x - 2, y - 2, x + 18, y + 18, 0xFF02050A);
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, accent);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xFF07101C);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF2FF, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
