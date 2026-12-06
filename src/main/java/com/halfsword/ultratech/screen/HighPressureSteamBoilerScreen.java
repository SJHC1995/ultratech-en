package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.HighPressureSteamBoilerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class HighPressureSteamBoilerScreen extends AbstractContainerScreen<HighPressureSteamBoilerMenu> {
    private static final int WATER_X = 22;
    private static final int WATER_Y = 25;
    private static final int WATER_W = 12;
    private static final int WATER_H = 54;
    private static final int BAR_X = 48;
    private static final int TEMP_Y = 24;
    private static final int PRESSURE_Y = 38;
    private static final int FUEL_Y = 52;
    private static final int OUTPUT_Y = 68;
    private static final int MAINT_Y = 80;
    private static final int BAR_W = 88;
    private static final int BAR_H = 8;
    private static final int STATUS_X = 152;
    private static final int STATUS_Y = 52;
    private static final int FUEL_SLOT_X = 145;
    private static final int FUEL_SLOT_Y = 68;

    public HighPressureSteamBoilerScreen(HighPressureSteamBoilerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 9;
        inventoryLabelY = 81;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderHoverInfo(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF11151A, 0xFF35251B);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xAA06080A);
        guiGraphics.fill(x + 8, y + 18, x + 168, y + 90, 0xFF171B20);
        guiGraphics.fill(x + 9, y + 19, x + 167, y + 89, 0x443A1C0D);

        drawTank(guiGraphics, x + WATER_X, y + WATER_Y, menu.waterScaled(WATER_H));
        drawBar(guiGraphics, x + BAR_X, y + TEMP_Y, BAR_W, BAR_H, menu.tempScaled(BAR_W), 0xFF2B1A14, 0xFFFF5A20, 0xFFFFFF99);
        drawBar(guiGraphics, x + BAR_X, y + PRESSURE_Y, BAR_W, BAR_H, menu.pressureScaled(BAR_W), 0xFF151B24, pressureColor(), 0xFFFFFFFF);
        drawBar(guiGraphics, x + BAR_X, y + FUEL_Y, BAR_W, BAR_H, menu.fuelScaled(BAR_W), 0xFF2B1F16, 0xFFFFB347, 0xFFFFF0A0);
        drawBar(guiGraphics, x + BAR_X, y + OUTPUT_Y, BAR_W, BAR_H,
                menu.preheating() ? menu.preheatPercent() * BAR_W / 100 : menu.outputScaled(BAR_W),
                0xFF1B2830, menu.preheating() ? 0xFF80D6FF : 0xFFFF9B25, 0xFFFFFFB0);
        drawBar(guiGraphics, x + BAR_X, y + MAINT_Y, BAR_W, BAR_H, menu.maintenancePercent() * BAR_W / 100, 0xFF2A1714,
                menu.maintenancePercent() < 30 ? 0xFFFF3535 : menu.maintenancePercent() < 50 ? 0xFFFFD34A : 0xFF42E878, 0xFFFFFFAA);
        drawSlotFrame(guiGraphics, x + FUEL_SLOT_X, y + FUEL_SLOT_Y);
        renderStatus(guiGraphics, x, y);
    }

    private int pressureColor() {
        int p = menu.pressurePercent();
        if (p >= 40 && p <= 80) return 0xFF42E878;
        if (p < 20 || p > 90) return 0xFFFF3535;
        return 0xFFFFD34A;
    }

    private void drawTank(GuiGraphics guiGraphics, int x, int y, int fill) {
        guiGraphics.fill(x - 1, y - 1, x + WATER_W + 1, y + WATER_H + 1, 0xFF06080C);
        guiGraphics.fill(x, y, x + WATER_W, y + WATER_H, 0xFF18202A);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y + WATER_H - fill, x + WATER_W, y + WATER_H, 0xFF2468FF, 0xFF90D8FF);
            guiGraphics.fill(x, y + WATER_H - fill, x + WATER_W, y + WATER_H - fill + 1, 0xAAFFFFFF);
        }
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF06080C);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
            guiGraphics.fill(x, y, x + fill, y + 1, 0xAAFFFFFF);
        }
    }

    private void drawSlotFrame(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + 17, y + 17, 0xFF06080C);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xFF251A12);
        guiGraphics.fill(x + 1, y + 1, x + 15, y + 15, 0xFF12161A);
        guiGraphics.fill(x + 1, y + 1, x + 15, y + 2, 0x55FFF0A0);
    }

    private void renderStatus(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.maintenancePercent() < 30 ? 0xFFFF3535
                : menu.steamProduced() > 0 ? 0xFF42E878
                : menu.idling() ? 0xFFFFB15C
                : menu.preheating() || menu.missingFuel() || menu.missingWater() ? 0xFFFFD34A : 0xFF6A7480;
        int cx = x + STATUS_X;
        int cy = y + STATUS_Y;
        guiGraphics.fill(cx - 8, cy - 8, cx + 8, cy + 8, 0x66555555);
        guiGraphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, color);
        guiGraphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Text-free industrial panel; all values are hover tooltips.
    }

    private void renderHoverInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) return;
        if (isHovering(WATER_X, WATER_Y, WATER_W, WATER_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.boiler.water", menu.water(), menu.maxWater()), mouseX, mouseY);
        } else if (isHovering(BAR_X, TEMP_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.boiler.temp", formatTemp(menu.temperatureCenti())), mouseX, mouseY);
        } else if (isHovering(BAR_X, PRESSURE_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.boiler.pressure", menu.pressurePercent()), mouseX, mouseY);
        } else if (isHovering(BAR_X, FUEL_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.boiler.fuel", menu.fuelCount(), menu.burnTime()), mouseX, mouseY);
        } else if (isHovering(BAR_X, OUTPUT_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable(menu.preheating() ? "gui.ultratech.boiler.preheat" : "gui.ultratech.boiler.steam_output", menu.preheating() ? menu.preheatPercent() : menu.steamProduced()),
                    Component.translatable("gui.ultratech.boiler.steam_buffer", menu.steam(), menu.maxSteam())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(BAR_X, MAINT_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.maintenance", menu.maintenancePercent()), mouseX, mouseY);
        } else if (isHovering(STATUS_X - 8, STATUS_Y - 8, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(statusKey()), mouseX, mouseY);
        }
    }

    private String statusKey() {
        if (menu.maintenancePercent() < 30) return "state.ultratech.maintenance_low";
        if (menu.missingWater()) return "state.ultratech.boiler.missing_water";
        if (menu.missingFuel()) return "state.ultratech.boiler.missing_fuel";
        if (menu.preheating()) return "gui.ultratech.boiler.preheat";
        if (menu.idling()) return "state.ultratech.boiler.steam_full";
        return menu.steamProduced() > 0 ? "state.ultratech.boiler.producing_steam" : "state.ultratech.idle";
    }

    private static String formatSu(int milliSu) {
        return String.format(Locale.ROOT, "%.2f", milliSu / 1000.0D);
    }

    private static String formatTemp(int centi) {
        return String.format(Locale.ROOT, "%.1f\u00B0C", centi / 100.0D);
    }
}
