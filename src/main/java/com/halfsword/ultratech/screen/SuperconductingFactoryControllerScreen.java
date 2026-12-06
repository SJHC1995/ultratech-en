package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.SuperconductingFactoryControllerMenu;
import com.halfsword.ultratech.superconducting.SuperconductingFactoryKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class SuperconductingFactoryControllerScreen extends BaseMachineScreen<SuperconductingFactoryControllerMenu> {
    public SuperconductingFactoryControllerScreen(SuperconductingFactoryControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        SuperconductingFactoryKind kind = kind();
        int accent = switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> 0xFF48CBE5;
            case PRECISION_SOLAR_ARRAY -> 0xFFFFD56B;
            case SOLAR_THERMAL_POWER_FIELD -> 0xFFFF8B4A;
            case NUCLEAR_SALT_POWER_COMPLEX -> 0xFF92E45A;
            case CRYOGENIC_CORE -> 0xFF74E7FF;
            case SUPERCONDUCTOR_FABRICATION -> 0xFFB78BFF;
            case MAGNETIC_FIELD_RING -> 0xFF71A6FF;
            case MAGNETIC_CONFINEMENT -> 0xFFE06FFF;
            case MHD_GENERATOR -> 0xFF6FF0B3;
        };
        drawGauge(graphics, x + 48, y + 37, 100, menu.fieldLevel(), 200_000, accent);
        drawGauge(graphics, x + 48, y + 49, 100, menu.temperatureDeciKelvin(), temperatureMaximum(kind), 0xFF75DFFC);
        drawGauge(graphics, x + 48, y + 75, 100, menu.outputPowerPerTick(),
                Math.max(8_000, kind.outputFePerTick()), 0xFF67F0A8);
        int lamp = menu.formed() ? (menu.status() == 2 ? 0xFF70F8C0 : 0xFFFFCE61) : 0xFFFF6672;
        graphics.fill(x + 153, y + 45, x + 161, y + 53, 0xFF04080B);
        graphics.fill(x + 155, y + 47, x + 159, y + 51, lamp);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        SuperconductingFactoryKind kind = kind();
        String temperatureKey = kind == SuperconductingFactoryKind.SUPERCONDUCTOR_FABRICATION
                ? "gui.ultratech.superconducting_factory.coil_temperature"
                : kind == SuperconductingFactoryKind.MHD_GENERATOR
                        ? "gui.ultratech.superconducting_factory.fluid_temperature"
                        : "gui.ultratech.superconducting_factory.temperature";
        graphics.drawString(font, Component.translatable("gui.ultratech.superconducting_factory.field",
                menu.fieldLevel()), 48, 36, 0xFFCAE8FF, false);
        graphics.drawString(font, Component.translatable(temperatureKey,
                menu.temperatureDeciKelvin() / 10.0D), 48, 48, 0xFFBEEFFF, false);
        if (kind.isEnergyGenerator()) {
            graphics.drawString(font, Component.translatable("gui.ultratech.superconducting_factory.output_power",
                    menu.outputPowerPerTick()), 48, 68, 0xFFBFFFD9, false);
        } else {
            graphics.drawString(font, Component.translatable(menu.formed()
                    ? "gui.ultratech.multiblock.formed" : "gui.ultratech.multiblock.not_formed"),
                    48, 68, menu.formed() ? 0xFF8FF7C5 : 0xFFFF8A91, false);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(48, 37, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.superconducting_factory.field",
                    menu.fieldLevel()), mouseX, mouseY);
        } else if (isHovering(48, 49, 100, 6, mouseX, mouseY)) {
            renderTooltipLines(graphics, List.of(
                    Component.translatable("gui.ultratech.superconducting_factory.temperature",
                            menu.temperatureDeciKelvin() / 10.0D),
                        Component.translatable("gui.ultratech.superconducting_factory.cooling_reference",
                            kind() == SuperconductingFactoryKind.CRYOGENIC_CORE ? "4.2 K / 77 K" : "77 K / 4.2 K")
            ), mouseX, mouseY);
        } else if (isHovering(48, 75, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.superconducting_factory.output_power",
                    menu.outputPowerPerTick()), mouseX, mouseY);
        } else {
            super.renderMachineTooltips(graphics, mouseX, mouseY);
        }
    }

    private SuperconductingFactoryKind kind() {
        SuperconductingFactoryKind[] kinds = SuperconductingFactoryKind.values();
        return kinds[Math.max(0, Math.min(kinds.length - 1, menu.kindOrdinal()))];
    }

    private static int temperatureMaximum(SuperconductingFactoryKind kind) {
        return switch (kind) {
            case ELECTROCHEMICAL_GRID_ARRAY -> 10_000;
            case PRECISION_SOLAR_ARRAY -> 8_000;
            case SOLAR_THERMAL_POWER_FIELD -> 12_000;
            case NUCLEAR_SALT_POWER_COMPLEX -> 13_000;
            case CRYOGENIC_CORE, SUPERCONDUCTOR_FABRICATION, MAGNETIC_FIELD_RING -> 800;
            case MAGNETIC_CONFINEMENT -> 120_000;
            case MHD_GENERATOR -> 30_000;
        };
    }
}
