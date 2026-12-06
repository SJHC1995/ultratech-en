package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.ConceptMachineMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.network.ServerboundConceptMachineSelectionPacket;
import com.halfsword.ultratech.scifi.ConceptMachineKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class ConceptMachineScreen extends BaseMachineScreen<ConceptMachineMenu> {
    private Button selectionButton;

    public ConceptMachineScreen(ConceptMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        if (kind().hasSelection()) {
            selectionButton = addRenderableWidget(Button.builder(selectionLabel(), button ->
                            ModNetwork.CHANNEL.sendToServer(new ServerboundConceptMachineSelectionPacket(
                                    menu.machinePos(), menu.selectedVariant() + 1)))
                    .bounds(leftPos + 48, topPos + 76, 100, 16).build());
        }
    }

    @Override
    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawGauge(graphics, leftPos + 48, topPos + 36, 100, menu.inputFluidAmount(), menu.inputFluidCapacity(), 0xFF77DDF7);
        drawGauge(graphics, leftPos + 48, topPos + 46, 100, menu.outputFluidAmount(), menu.outputFluidCapacity(), 0xFF9B77FF);
        drawGauge(graphics, leftPos + 48, topPos + 75, 100, menu.outputRate(), outputRateScale(), accent());
        if (selectionButton != null) {
            selectionButton.setMessage(selectionLabel());
        }
        int lamp = menu.status() == 0 ? 0xFF6FF8BC : menu.status() == 7 ? 0xFFFFD269 : 0xFFFF6E78;
        graphics.fill(leftPos + 154, topPos + 45, leftPos + 162, topPos + 53, 0xFF05080B);
        graphics.fill(leftPos + 156, topPos + 47, leftPos + 160, topPos + 51, lamp);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("gui.ultratech.concept_machine.fluid",
                menu.inputFluidAmount()), 48, 35, 0xFFBEF2FF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.concept_machine.output_fluid",
                menu.outputFluidAmount()), 48, 45, 0xFFDCC8FF, false);
        graphics.drawString(font, Component.translatable(metricKey(), menu.metric()), 48, 55, 0xFFFFE0A2, false);
        if (!kind().hasSelection()) {
            graphics.drawString(font, Component.translatable("gui.ultratech.concept_machine.output_rate",
                    menu.outputRate()), 48, 75, 0xFFBFFFD6, false);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) return;
        if (isHovering(48, 36, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.concept_machine.fluid",
                    menu.inputFluidAmount()), mouseX, mouseY);
        } else if (isHovering(48, 46, 100, 6, mouseX, mouseY)) {
            graphics.renderTooltip(font, Component.translatable("gui.ultratech.concept_machine.output_fluid",
                    menu.outputFluidAmount()), mouseX, mouseY);
        } else if (isHovering(48, 75, 100, 6, mouseX, mouseY) && !kind().hasSelection()) {
            renderTooltipLines(graphics, List.of(
                    Component.translatable("gui.ultratech.concept_machine.output_rate", menu.outputRate()),
                    Component.translatable("gui.ultratech.concept_machine.status." + menu.status()),
                    Component.translatable(menu.structureReady()
                            ? "gui.ultratech.concept_machine.structure_ready"
                            : "gui.ultratech.concept_machine.structure_missing",
                            kind().size(), kind().size(), kind().size())
            ), mouseX, mouseY);
        } else {
            super.renderMachineTooltips(graphics, mouseX, mouseY);
        }
    }

    private Component selectionLabel() {
        return Component.translatable("gui.ultratech.concept_machine.selection." + kind().id() + "." + menu.selectedVariant());
    }

    private String metricKey() {
        return switch (kind()) {
            case BOSON_CONDENSER -> "gui.ultratech.concept_machine.temperature";
            case AXION_CONVERTER -> "gui.ultratech.concept_machine.efficiency";
            case LAMINAR_SPACETIME_COMPRESSOR -> "gui.ultratech.concept_machine.phase";
            case DELAYED_CHOICE_SELECTOR -> "gui.ultratech.concept_machine.daily_uses";
            case FOUR_DIMENSIONAL_CUTTER -> "gui.ultratech.concept_machine.offset";
            case SHADOW_MATTER_SYNTHESIZER -> "gui.ultratech.concept_machine.stability";
            case FERMION_RECOMBINER -> "gui.ultratech.concept_machine.analysis";
            case OBSERVER_CORE -> "gui.ultratech.concept_machine.observation";
            case COSMIC_BENCHMARK_RESETTER -> "gui.ultratech.concept_machine.cooldown";
            default -> "gui.ultratech.concept_machine.metric";
        };
    }

    private int outputRateScale() {
        return switch (kind()) {
            case PASCAL_ENGINE -> 10_000_000;
            case LAMINAR_SPACETIME_COMPRESSOR -> 8_000_000;
            case COSMIC_BENCHMARK_RESETTER -> 20_000_000;
            default -> 300_000;
        };
    }

    private int accent() {
        return switch (kind()) {
            case PASCAL_ENGINE -> 0xFF78D8FF;
            case BOSON_CONDENSER -> 0xFFB9F6FF;
            case ENTROPY_REDUCER -> 0xFFFFE476;
            case AXION_CONVERTER -> 0xFF8D9CFF;
            case LAMINAR_SPACETIME_COMPRESSOR -> 0xFFE7A4FF;
            case DELAYED_CHOICE_SELECTOR -> 0xFFFFD488;
            case FOUR_DIMENSIONAL_CUTTER -> 0xFFEF7CFF;
            case SHADOW_MATTER_SYNTHESIZER -> 0xFF6440A8;
            case FERMION_RECOMBINER -> 0xFF79FFC7;
            case OBSERVER_CORE -> 0xFFF3F8FF;
            case COSMIC_BENCHMARK_RESETTER -> 0xFFFF8A68;
        };
    }

    private ConceptMachineKind kind() {
        ConceptMachineKind[] kinds = ConceptMachineKind.values();
        return kinds[Math.max(0, Math.min(kinds.length - 1, menu.kindOrdinal()))];
    }
}
