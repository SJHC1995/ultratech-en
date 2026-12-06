package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.ArtifactAnalysisTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ArtifactAnalysisTerminalScreen extends AbstractContainerScreen<ArtifactAnalysisTerminalMenu> {
    public ArtifactAnalysisTerminalScreen(ArtifactAnalysisTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 170;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF1C252B);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xFF30414A);
        graphics.fill(leftPos + 12, topPos + 18, leftPos + 164, topPos + 75, 0xFF071116);
        graphics.fill(leftPos + 15, topPos + 21, leftPos + 161, topPos + 72, 0xFF10262F);
        graphics.fill(leftPos + 74, topPos + 43, leftPos + 105, topPos + 46, 0xFF314A52);
        int progress = menu.maxProgress() == 0 ? 0 : 30 * menu.progress() / menu.maxProgress();
        graphics.fill(leftPos + 74, topPos + 43, leftPos + 74 + progress, topPos + 46, 0xFF57DDEB);
        int energy = menu.maxEnergy() == 0 ? 0 : 146 * menu.energy() / menu.maxEnergy();
        graphics.fill(leftPos + 15, topPos + 65, leftPos + 161, topPos + 69, 0xFF152027);
        graphics.fill(leftPos + 15, topPos + 65, leftPos + 15 + energy, topPos + 69, 0xFFFFBE4A);
        graphics.drawString(font, title, leftPos + 10, topPos + 8, 0xFFE8F8FF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.artifact_analysis.input"), leftPos + 28, topPos + 21, 0xFF8DE7F2, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.artifact_analysis.output"), leftPos + 108, topPos + 12, 0xFF8DE7F2, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.artifact_analysis.energy", menu.energy(), menu.maxEnergy()),
                leftPos + 16, topPos + 55, 0xFFFFD36A, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.artifact_analysis.status." + menu.status()),
                leftPos + 16, topPos + 75, 0xFFBFE7FF, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }
}
