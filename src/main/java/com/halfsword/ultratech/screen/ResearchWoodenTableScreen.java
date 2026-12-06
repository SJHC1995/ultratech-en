package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.ResearchWoodenTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class ResearchWoodenTableScreen extends AbstractContainerScreen<ResearchWoodenTableMenu> {
    private static final int BTN_ASSEMBLE_X = 150;
    private static final int BTN_ASSEMBLE_Y = 22;
    private static final int BTN_DATA_X = 150;
    private static final int BTN_DATA_Y = 52;
    private static final int BTN_W = 18;
    private static final int BTN_H = 18;

    public ResearchWoodenTableScreen(ResearchWoodenTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 176;
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = 82;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderPanelTooltips(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF2A1D12, 0xFF5A3A1F);
        guiGraphics.fill(x + 6, y + 16, x + 170, y + 82, 0xFFD0A060);
        guiGraphics.fill(x + 10, y + 20, x + 108, y + 72, 0xFF8B5A2B);
        guiGraphics.fill(x + 116, y + 20, x + 144, y + 72, 0xFF7A4B28);
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 4; col++) {
                drawSlotFrame(guiGraphics, x + 17 + col * 22, y + 24 + row * 24, 0xFF3A2414);
            }
        }
        drawSlotFrame(guiGraphics, x + 124, y + 24, 0xFF2D1B10);
        drawSlotFrame(guiGraphics, x + 124, y + 54, 0xFF2D1B10);
        drawButton(guiGraphics, x + BTN_ASSEMBLE_X, y + BTN_ASSEMBLE_Y, 0xFF55C977, "K");
        drawButton(guiGraphics, x + BTN_DATA_X, y + BTN_DATA_Y, 0xFF60A5FA, "R");
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.research_table.fragments"), x + 17, y + 73, 0xFF2A160A, false);
        guiGraphics.drawString(font, Component.literal(stageText()), x + 78, y + 8, 0xFFFFF2C8, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.research_table.known_count", menu.knownCount()), x + 82, y + 73, 0xFF2A160A, false);
        guiGraphics.drawString(font, statusText(), x + 8, y + 84, statusColor(), false);
    }

    private String stageText() {
        return menu.displayStage() > 0 ? "Stage " + menu.displayStage() : "Stage ?";
    }

    private Component statusText() {
        return Component.translatable("gui.ultratech.research_table.status." + menu.status());
    }

    private int statusColor() {
        return switch (menu.status()) {
            case 4, 8 -> 0xFF55FF99;
            case 1, 2, 3, 5, 6, 7 -> 0xFFFFD36A;
            default -> 0xFFEADFC7;
        };
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x - 2, y - 2, x + 18, y + 18, 0xFF1A1008);
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFFE0B071);
        guiGraphics.fill(x, y, x + 16, y + 16, color);
    }

    private void drawButton(GuiGraphics guiGraphics, int x, int y, int color, String label) {
        guiGraphics.fill(x, y, x + BTN_W, y + BTN_H, 0xFF1A1008);
        guiGraphics.fill(x + 1, y + 1, x + BTN_W - 1, y + BTN_H - 1, color);
        guiGraphics.drawCenteredString(font, label, x + BTN_W / 2, y + 5, 0xFF081008);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFF2C8, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            if (inside(localX, localY, BTN_ASSEMBLE_X, BTN_ASSEMBLE_Y, BTN_W, BTN_H)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                return true;
            }
            if (inside(localX, localY, BTN_DATA_X, BTN_DATA_Y, BTN_W, BTN_H)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void renderPanelTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        int localX = mouseX - leftPos;
        int localY = mouseY - topPos;
        if (inside(localX, localY, BTN_ASSEMBLE_X, BTN_ASSEMBLE_Y, BTN_W, BTN_H)) {
            guiGraphics.renderTooltip(font, List.of(Component.translatable("gui.ultratech.research_table.assemble_hint")), Optional.empty(), mouseX, mouseY);
        } else if (inside(localX, localY, BTN_DATA_X, BTN_DATA_Y, BTN_W, BTN_H)) {
            guiGraphics.renderTooltip(font, List.of(Component.translatable("gui.ultratech.research_table.data_hint")), Optional.empty(), mouseX, mouseY);
        }
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }
}
