package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.FusionAssemblyWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class FusionAssemblyWorkbenchScreen extends AbstractContainerScreen<FusionAssemblyWorkbenchMenu> {
    public FusionAssemblyWorkbenchScreen(FusionAssemblyWorkbenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 202;
        inventoryLabelY = 102;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF10151A, 0xFF2D2639);
        graphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xDE090C11);
        graphics.fill(x + 12, y + 24, x + 164, y + 88, 0xFF19212B);
        graphics.fill(x + 20, y + 32, x + 108, y + 62, 0x663E6B88);
        graphics.fill(x + 114, y + 32, x + 128, y + 62, 0xFF385061);
        int progress = menu.progressScaled(52);
        graphics.fill(x + 115, y + 68, x + 167, y + 76, 0xFF18222B);
        graphics.fillGradient(x + 115, y + 68, x + 115 + progress, y + 76, 0xFF4E94D3, 0xFFC3ECFF);
        int lamp = menu.formed() ? 0xFF54E78D : 0xFFE05D65;
        graphics.fill(x + 151, y + 12, x + 163, y + 24, 0xFF050607);
        graphics.fill(x + 153, y + 14, x + 161, y + 22, lamp);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 8, 8, 0xFFEAF4FF, false);
        graphics.drawString(font, Component.translatable(menu.diagnostic()), 12, 82,
                menu.formed() ? 0xFF7BEFA0 : 0xFFFF8585, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.fusion_workbench.grid",
                menu.gridSize(), menu.gridSize(), menu.requiredStage()), 12, 94, 0xFFB8C9D7, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFFBBC7D4, false);
    }
}
