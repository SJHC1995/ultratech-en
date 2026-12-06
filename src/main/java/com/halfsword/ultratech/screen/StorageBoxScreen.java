package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.StorageBoxMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class StorageBoxScreen extends AbstractContainerScreen<StorageBoxMenu> {
    public StorageBoxScreen(StorageBoxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 222;
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = 128;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(Button.builder(Component.literal("<"), b -> sendButton(0)).bounds(leftPos + 122, topPos + 5, 20, 12).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> sendButton(1)).bounds(leftPos + 146, topPos + 5, 20, 12).build());
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF11151B, 0xFF252018);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xCC080A0C);
        guiGraphics.fill(x + 6, y + 16, x + 170, y + 128, 0xFF151B22);
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 9; col++) {
                int sx = x + 7 + col * 18;
                int sy = y + 17 + row * 18;
                guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF05070A);
                guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF202833);
            }
        }
        guiGraphics.fill(x + 6, y + 138, x + 170, y + 216, 0x66151B22);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFE8EDF2, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.storage_box.page", menu.page() + 1, menu.pages()), 72, 7, 0xFFB8FFFF, false);
    }
}
