package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.SciFiMegastructureControllerMenu;
import com.halfsword.ultratech.scifi.SciFiMegastructureKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class SciFiMegastructureControllerScreen extends BaseMachineScreen<SciFiMegastructureControllerMenu> {
    public SciFiMegastructureControllerScreen(SciFiMegastructureControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int accent = switch (kind()) {
            case QUANTUM_COMPRESSION_WORKSHOP -> 0xFF63C6FF;
            case SPACETIME_RIFT_STABILIZER -> 0xFFB57CFF;
            case MATTER_DECONSTRUCTION_RECONSTRUCTION_TOWER -> 0xFF88A1FF;
            case HYPERDIMENSIONAL_ENERGY_WELL -> 0xFFC080FF;
            case STARGATE_ARRAY -> 0xFFFFD079;
            case GRAVITY_WELL_ANCHOR -> 0xFF6BBEFF;
            case CASIMIR_INDUSTRIAL_ARRAY -> 0xFFA4F6FF;
            case TIME_CRYSTAL_STABILIZER -> 0xFF73B8FF;
            case STRANGE_MATTER_CULTIVATION_RING -> 0xFF73FFBC;
            case ARTIFICIAL_SINGULARITY_FABRICATOR -> 0xFF7D5CFF;
            case VACUUM_DECAY_TRIGGER_ARRAY -> 0xFFB55CFF;
            case TOPOLOGICAL_DEFECT_MINE -> 0xFFFF8E64;
            case CAUSALITY_RESETTER -> 0xFFFFD888;
            case DIMENSIONAL_FOLDING_ENGINE -> 0xFFF0F6FF;
            case INFORMATION_MATERIALIZATION_REACTOR -> 0xFFFFFFFF;
            case PARALLEL_UNIVERSE_BRIDGEHEAD -> 0xFF8BC8FF;
            case SPACETIME_WEAVING_LOOM -> 0xFFFF80C8;
            case NEGATIVE_ENERGY_FACTORY -> 0xFF5A0A20;
        };
        drawGauge(graphics, leftPos + 48, topPos + 37, 100, menu.coolantScaled(100), 100, 0xFF75DFFC);
        drawGauge(graphics, leftPos + 48, topPos + 49, 100, menu.stability(), 100, accent);
        drawGauge(graphics, leftPos + 48, topPos + 75, 100, menu.outputPowerPerTick(), 8_000_000, 0xFF66F1B2);
        int lamp = menu.formed() && menu.status() == 2 ? 0xFF70F8C0 : menu.formed() ? 0xFFFFCE61 : 0xFFFF6672;
        graphics.fill(leftPos + 153, topPos + 45, leftPos + 161, topPos + 53, 0xFF04080B);
        graphics.fill(leftPos + 155, topPos + 47, leftPos + 159, topPos + 51, lamp);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.coolant",
                menu.coolantScaled(100)), 48, 36, 0xFFBEEFFF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.stability",
                menu.stability()), 48, 48, 0xFFE6D2FF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.output_power",
                menu.outputPowerPerTick()), 48, 68, 0xFFBFFFD9, false);
        if (kind() == SciFiMegastructureKind.NEGATIVE_ENERGY_FACTORY) {
            graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.negative_energy",
                    menu.outputFluidAmount()), 48, 78, 0xFFEA8AAC, false);
        } else if (kind().hasProcessFluidInput()) {
            graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.vacuum_input",
                    menu.processFluidAmount()), 48, 78, 0xFFC8F8FF, false);
        } else if (kind() == SciFiMegastructureKind.CASIMIR_INDUSTRIAL_ARRAY) {
            graphics.drawString(font, Component.translatable("gui.ultratech.scifi_megastructure.vacuum_energy",
                    menu.outputFluidAmount()), 48, 78, 0xFFC8F8FF, false);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) return;
        if (isHovering(48, 37, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.scifi_megastructure.coolant",
                    menu.coolantScaled(100)), mouseX, mouseY);
        } else if (isHovering(48, 49, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.scifi_megastructure.stability",
                    menu.stability()), mouseX, mouseY);
        } else if (isHovering(48, 75, 100, 6, mouseX, mouseY)) {
            if (kind() == SciFiMegastructureKind.NEGATIVE_ENERGY_FACTORY) {
                renderTooltipLines(graphics, List.of(
                        Component.translatable("gui.ultratech.scifi_megastructure.negative_energy", menu.outputFluidAmount()),
                        Component.translatable("gui.ultratech.scifi_megastructure.vacuum_input", menu.processFluidAmount()),
                        Component.translatable("gui.ultratech.scifi_megastructure.dimensions",
                                kind().width(), kind().depth(), kind().height())
                ), mouseX, mouseY);
            } else if (kind().hasProcessFluidInput()) {
                renderTooltipLines(graphics, List.of(
                        Component.translatable("gui.ultratech.scifi_megastructure.output_power", menu.outputPowerPerTick()),
                        Component.translatable("gui.ultratech.scifi_megastructure.vacuum_input", menu.processFluidAmount()),
                        Component.translatable("gui.ultratech.scifi_megastructure.dimensions",
                                kind().width(), kind().depth(), kind().height())
                ), mouseX, mouseY);
            } else if (kind() == SciFiMegastructureKind.CASIMIR_INDUSTRIAL_ARRAY) {
                renderTooltipLines(graphics, List.of(
                        Component.translatable("gui.ultratech.scifi_megastructure.output_power", menu.outputPowerPerTick()),
                        Component.translatable("gui.ultratech.scifi_megastructure.vacuum_energy", menu.outputFluidAmount()),
                        Component.translatable("gui.ultratech.scifi_megastructure.dimensions",
                                kind().width(), kind().depth(), kind().height())
                ), mouseX, mouseY);
            } else if (kind() == SciFiMegastructureKind.NEGATIVE_ENERGY_FACTORY) {
                renderTooltipLines(graphics, List.of(
                        Component.translatable("gui.ultratech.scifi_megastructure.negative_energy", menu.outputFluidAmount()),
                        Component.translatable("gui.ultratech.scifi_megastructure.dimensions",
                                kind().width(), kind().depth(), kind().height())
                ), mouseX, mouseY);
            } else {
                renderTooltipLines(graphics, List.of(
                        Component.translatable("gui.ultratech.scifi_megastructure.output_power", menu.outputPowerPerTick()),
                        Component.translatable("gui.ultratech.scifi_megastructure.dimensions",
                                kind().width(), kind().depth(), kind().height())
                ), mouseX, mouseY);
            }
        } else {
            super.renderMachineTooltips(graphics, mouseX, mouseY);
        }
    }

    private SciFiMegastructureKind kind() {
        SciFiMegastructureKind[] kinds = SciFiMegastructureKind.values();
        return kinds[Math.max(0, Math.min(kinds.length - 1, menu.kindOrdinal()))];
    }
}
