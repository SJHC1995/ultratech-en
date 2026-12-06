package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.SteamTurbineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class SteamTurbineScreen extends BaseMachineScreen<SteamTurbineMenu> {
    private static final int STEAM_X = 25;
    private static final int STEAM_Y = 27;
    private static final int STEAM_W = 12;
    private static final int STEAM_H = 44;
    private static final int METER_X = 48;
    private static final int METER_W = 96;

    public SteamTurbineScreen(SteamTurbineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected boolean showsBaseMeters() {
        return false;
    }

    @Override
    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        int accent = menu.tier() >= 2 ? 0xFFFFB15C : 0xFF7CCBFF;
        drawTank(graphics, x + STEAM_X, y + STEAM_Y, menu.steamScaled(STEAM_H), accent);
        drawStandardBar(graphics, x + METER_X, y + 25, METER_W, 8, menu.outputScaled(METER_W),
                0xFF17242C, accent, 0xFFFFFFFF);
        drawGauge(graphics, x + METER_X, y + 39, METER_W, menu.rpm(), 3_600, 0xFF67D8F5);
        drawGauge(graphics, x + METER_X, y + 51, METER_W, menu.pressureKpa(), menu.tier() >= 2 ? 1_600 : 800, 0xFFB0E6FF);
        drawGauge(graphics, x + METER_X, y + 73, METER_W, menu.bladeTemperature(), 1_200, 0xFFFF8648);
        int status = menu.missingSteam() ? 0xFFFFCE57 : menu.connected() ? 0xFF5BEA9B : 0xFF60707D;
        graphics.fill(x + 151, y + 44, x + 160, y + 53, 0xFF05090D);
        graphics.fill(x + 153, y + 46, x + 158, y + 51, status);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("gui.ultratech.turbine.rpm", menu.rpm()),
                48, 32, 0xFFC9F4FF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.turbine.pressure", menu.pressureKpa()),
                48, 44, 0xFFBDEBFF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.turbine.blade_temperature", menu.bladeTemperature()),
                48, 63, 0xFFFFC59F, false);
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(STEAM_X, STEAM_Y, STEAM_W, STEAM_H, mouseX, mouseY)) {
            renderTooltipLines(graphics, List.of(
                    Component.translatable("gui.ultratech.turbine.steam", menu.steam(), menu.maxSteam()),
                    Component.translatable("gui.ultratech.turbine.steam_usage", menu.steamPerTick())
            ), mouseX, mouseY);
        } else if (isHovering(METER_X, 25, METER_W, 8, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.low_stage.realtime_output",
                    String.format(java.util.Locale.ROOT, "%.2f", menu.outputMilliSu() / 1000.0D)), mouseX, mouseY);
        } else if (isHovering(METER_X, 39, METER_W, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.turbine.rpm", menu.rpm()), mouseX, mouseY);
        } else if (isHovering(METER_X, 51, METER_W, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.turbine.pressure", menu.pressureKpa()), mouseX, mouseY);
        } else if (isHovering(METER_X, 73, METER_W, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.turbine.blade_temperature", menu.bladeTemperature()), mouseX, mouseY);
        }
    }

    private static void drawTank(GuiGraphics graphics, int x, int y, int fill, int accent) {
        graphics.fill(x - 1, y - 1, x + STEAM_W + 1, y + STEAM_H + 1, 0xFF05090D);
        graphics.fill(x, y, x + STEAM_W, y + STEAM_H, 0xFF12202C);
        if (fill > 0) {
            graphics.fillGradient(x, y + STEAM_H - fill, x + STEAM_W, y + STEAM_H, 0xFFEBFAFF, accent);
        }
    }
}
