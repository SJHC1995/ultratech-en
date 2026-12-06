package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.AnimalMillMenu;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class AnimalMillScreen extends AbstractContainerScreen<AnimalMillMenu> {
    private static final int ENERGY_X = 20;
    private static final int ENERGY_Y = 20;
    private static final int BAR_W = 136;
    private static final int BAR_H = 9;
    private static final int PROGRESS_X = 76;
    private static final int PROGRESS_Y = 39;
    private static final int PROGRESS_W = 28;
    private static final int FEED_X = 20;
    private static final int FEED_Y = 72;
    private static final int MAINTENANCE_X = 20;
    private static final int MAINTENANCE_Y = 82;
    private static final int STATUS_X = 150;
    private static final int STATUS_Y = 56;
    private static final int AUXILIARY_X = 150;
    private static final int AUXILIARY_Y = 68;

    public AnimalMillScreen(AnimalMillMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 81;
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
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF2B2116, 0xFF5C4033);
        guiGraphics.fill(x + 5, y + 5, x + imageWidth - 5, y + imageHeight - 5, 0xDD1D160F);
        guiGraphics.fill(x + 10, y + 18, x + 166, y + 78, 0xFF322616);
        drawBar(guiGraphics, x + ENERGY_X, y + ENERGY_Y, BAR_W, BAR_H, menu.energyScaled(BAR_W), 0xFF1A1A18, 0xFFDAA520, 0xFFFFFFB0);
        drawBar(guiGraphics, x + FEED_X, y + FEED_Y, BAR_W, 6, menu.feedScaled(BAR_W), 0xFF2C2410, 0xFFFFD700, 0xFFFFFFC0);
        drawBar(guiGraphics, x + PROGRESS_X, y + PROGRESS_Y, PROGRESS_W, 12, menu.progressScaled(PROGRESS_W), 0xFF282828, 0xFFC0C0C0, 0xFFFFFFFF);
        drawBar(guiGraphics, x + MAINTENANCE_X, y + MAINTENANCE_Y, BAR_W, 5, menu.maintenancePercent() * BAR_W / 100, 0xFF2A1714, menu.maintenancePercent() < 30 ? 0xFFFF4C35 : 0xFF42E878, 0xFFFFFFAA);
        drawAnimalDots(guiGraphics, x, y);
        drawStatusLight(guiGraphics, x, y);
        drawAuxiliaryLight(guiGraphics, x, y);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF050403);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
        }
    }

    private void drawAnimalDots(GuiGraphics guiGraphics, int x, int y) {
        for (int i = 0; i < 2; i++) {
            int color = i < menu.animalCount() ? 0xFF74FF84 : 0xFF3D3020;
            int dx = x + 72 + i * 16;
            int dy = y + 60;
            guiGraphics.fill(dx, dy, dx + 8, dy + 8, 0xFF120C08);
            guiGraphics.fill(dx + 1, dy + 1, dx + 7, dy + 7, color);
        }
    }

    private void drawStatusLight(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.maintenancePercent() < 30 ? 0xFFFF3535 : menu.connected() ? 0xFF42E878 : 0xFFFFD34A;
        guiGraphics.fill(x + STATUS_X, y + STATUS_Y, x + STATUS_X + 9, y + STATUS_Y + 9, 0xFF050403);
        guiGraphics.fill(x + STATUS_X + 2, y + STATUS_Y + 2, x + STATUS_X + 7, y + STATUS_Y + 7, color);
    }

    private void drawAuxiliaryLight(GuiGraphics guiGraphics, int x, int y) {
        if (menu.auxiliaryKindOrdinal() < 0) {
            return;
        }
        guiGraphics.fill(x + AUXILIARY_X, y + AUXILIARY_Y, x + AUXILIARY_X + 9, y + AUXILIARY_Y + 9, 0xFF164961);
        guiGraphics.fill(x + AUXILIARY_X + 2, y + AUXILIARY_Y + 2, x + AUXILIARY_X + 7, y + AUXILIARY_Y + 7, 0xFFB8F2FF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Text is intentionally kept out of the panel; status/details are exposed through icons and hover tooltips.
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(ENERGY_X, ENERGY_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.animal_mill.realtime", menu.realtimeEnergy()),
                    Component.translatable("gui.ultratech.animal_mill.output", menu.outputSuText(), menu.deliveredSuText()),
                    Component.translatable(targetKey(menu.targetType()))
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(FEED_X, FEED_Y, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.animal_mill.feed", menu.feedTicks()), mouseX, mouseY);
        } else if (isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.animal_mill.progress", menu.progressPercent()),
                    Component.translatable("gui.ultratech.animal_mill.progress_time", menu.progressTicks(), menu.maxProgressTicks())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(MAINTENANCE_X, MAINTENANCE_Y, BAR_W, 5, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.maintenance", menu.maintenancePercent()), mouseX, mouseY);
        } else if (isHovering(STATUS_X, STATUS_Y, 10, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.maintenancePercent() < 30 ? "state.ultratech.maintenance_low" : menu.connected() ? "state.ultratech.connected" : "state.ultratech.unconnected"), mouseX, mouseY);
        } else if (isHovering(AUXILIARY_X, AUXILIARY_Y, 10, 10, mouseX, mouseY) && menu.auxiliaryKindOrdinal() >= 0) {
            guiGraphics.renderTooltip(font, auxiliaryTooltip(), Optional.empty(), mouseX, mouseY);
        }
    }

    private List<Component> auxiliaryTooltip() {
        SpiralAuxiliaryKind[] kinds = SpiralAuxiliaryKind.values();
        SpiralAuxiliaryKind kind = kinds[Math.min(kinds.length - 1, menu.auxiliaryKindOrdinal())];
        return List.of(Component.translatable("gui.ultratech.spiral.auxiliary_mode"),
                Component.translatable(kind.nameKey()),
                Component.translatable("gui.ultratech.spiral.output_multiplier",
                        menu.auxiliaryMultiplierBps() / 10_000.0D));
    }

    private static String targetKey(int targetType) {
        return switch (targetType) {
            case 1 -> "state.ultratech.target.kinetic_buffer";
            case 2 -> "state.ultratech.target.stage_machine";
            case 3 -> "state.ultratech.target.other";
            default -> "state.ultratech.target.none";
        };
    }
}
