package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.WaterWheelMenu;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class WaterWheelScreen extends AbstractContainerScreen<WaterWheelMenu> {
    private static final int ENERGY_X = 20;
    private static final int ENERGY_Y = 22;
    private static final int BAR_W = 136;
    private static final int BAR_H = 9;
    private static final int STAR_X = 24;
    private static final int STAR_Y = 46;
    private static final int DEPTH_X = 24;
    private static final int DEPTH_Y = 65;
    private static final int MAINTENANCE_X = 78;
    private static final int MAINTENANCE_Y = 65;
    private static final int STATUS_X = 150;
    private static final int STATUS_Y = 46;
    private static final int AUXILIARY_X = 150;
    private static final int AUXILIARY_Y = 58;

    public WaterWheelScreen(WaterWheelMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 168;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 76;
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
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF102638, 0xFF5C4033);
        guiGraphics.fill(x + 5, y + 5, x + imageWidth - 5, y + imageHeight - 5, 0xDD0D1720);
        guiGraphics.fill(x + 10, y + 18, x + 166, y + 73, 0xFF17324A);
        drawBar(guiGraphics, x + ENERGY_X, y + ENERGY_Y, BAR_W, BAR_H, menu.energyScaled(BAR_W), 0xFF08131D, 0xFF2B73A5, 0xFF87CEEB);
        drawStars(guiGraphics, x + STAR_X, y + STAR_Y);
        drawDepth(guiGraphics, x + DEPTH_X, y + DEPTH_Y);
        drawBar(guiGraphics, x + MAINTENANCE_X, y + MAINTENANCE_Y, 48, 6, menu.maintenancePercent() * 48 / 100, 0xFF18202A, menu.maintenancePercent() < 30 ? 0xFFFF4C35 : 0xFF42E878, 0xFFFFFFAA);
        drawWheelIcon(guiGraphics, x + 125, y + 42);
        drawStatusLight(guiGraphics, x, y);
        drawAuxiliaryLight(guiGraphics, x, y);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF02070A);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
        }
    }

    private void drawStars(GuiGraphics guiGraphics, int x, int y) {
        for (int i = 0; i < 5; i++) {
            int color = i < menu.speedLevel() ? 0xFF55BFFF : 0xFF244057;
            guiGraphics.fill(x + i * 12 + 3, y, x + i * 12 + 6, y + 9, color);
            guiGraphics.fill(x + i * 12, y + 3, x + i * 12 + 9, y + 6, color);
        }
    }

    private void drawDepth(GuiGraphics guiGraphics, int x, int y) {
        for (int i = 0; i < 5; i++) {
            int color = i < menu.immersionDepth() ? 0xFF2370FF : 0xFF263648;
            guiGraphics.fill(x + i * 12, y, x + i * 12 + 9, y + 7, color);
        }
    }

    private void drawWheelIcon(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 10, y - 10, x + 10, y + 10, 0xFF5C4033);
        guiGraphics.fill(x - 7, y - 7, x + 7, y + 7, 0xFF8B6914);
        guiGraphics.fill(x - 2, y - 10, x + 2, y + 10, 0xFFC0C0C0);
        guiGraphics.fill(x - 10, y - 2, x + 10, y + 2, 0xFFC0C0C0);
    }

    private void drawStatusLight(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.maintenancePercent() < 30 ? 0xFFFF3535 : menu.connected() ? 0xFF42E878 : 0xFFFFD34A;
        guiGraphics.fill(x + STATUS_X, y + STATUS_Y, x + STATUS_X + 9, y + STATUS_Y + 9, 0xFF02070A);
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
                    Component.translatable("gui.ultratech.water_wheel.realtime", menu.realtimeEnergy()),
                    Component.translatable("gui.ultratech.water_wheel.output", String.format(java.util.Locale.ROOT, "%.2f", menu.outputMilliSu() / 1000.0D)),
                    Component.translatable("gui.ultratech.low_stage.delivered", String.format(java.util.Locale.ROOT, "%.2f", menu.deliveredMilliSu() / 1000.0D)),
                    Component.translatable(targetKey(menu.targetType()))
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(STAR_X, STAR_Y, 60, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.water_wheel.speed_tooltip", Component.translatable(menu.flowDirectionKey())),
                    Component.translatable("gui.ultratech.water_wheel.flow_score", menu.flowScore())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(DEPTH_X, DEPTH_Y, 60, 8, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.water_wheel.depth_tooltip", menu.immersionDepth()), mouseX, mouseY);
        } else if (isHovering(MAINTENANCE_X, MAINTENANCE_Y, 48, 6, mouseX, mouseY)) {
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
