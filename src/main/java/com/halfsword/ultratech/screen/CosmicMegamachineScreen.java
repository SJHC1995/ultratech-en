package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.CosmicMegamachineMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.network.ServerboundCosmicMegamachineSelectionPacket;
import com.halfsword.ultratech.scifi.CosmicMegamachineKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class CosmicMegamachineScreen extends BaseMachineScreen<CosmicMegamachineMenu> {
    private Button intervalButton;

    public CosmicMegamachineScreen(CosmicMegamachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        if (kind().hasIntervalSelection()) {
            intervalButton = addRenderableWidget(Button.builder(intervalLabel(), button ->
                            ModNetwork.CHANNEL.sendToServer(new ServerboundCosmicMegamachineSelectionPacket(
                                    menu.machinePos(), menu.selectedInterval() + 1)))
                    .bounds(leftPos + 48, topPos + 75, 100, 16).build());
        }
    }

    @Override
    protected void renderCustomElements(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawGauge(graphics, leftPos + 48, topPos + 36, 100, menu.shellProgress(),
                Math.max(1, menu.requiredShellBlocks()), 0xFFB8E7FF);
        drawGauge(graphics, leftPos + 48, topPos + 46, 100, menu.metric(), metricScale(), accent());
        drawGauge(graphics, leftPos + 48, topPos + 75, 100, menu.outputRate(), 2_000_000, 0xFF7CFFD1);
        if (intervalButton != null) intervalButton.setMessage(intervalLabel());
        int lamp = menu.formed() && menu.status() == 0 ? 0xFF6AF7BE : menu.formed() ? 0xFFFFD06B : 0xFFFF6F7D;
        graphics.fill(leftPos + 154, topPos + 45, leftPos + 162, topPos + 53, 0xFF05070B);
        graphics.fill(leftPos + 156, topPos + 47, leftPos + 160, topPos + 51, lamp);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, Component.translatable("gui.ultratech.cosmic_megamachine.shell",
                menu.shellProgress(), menu.requiredShellBlocks()), 48, 35, 0xFFCAEFFF, false);
        graphics.drawString(font, Component.translatable(metricKey(), menu.metric()), 48, 45, 0xFFFFE2A5, false);
        if (!kind().hasIntervalSelection()) {
            graphics.drawString(font, Component.translatable("gui.ultratech.cosmic_megamachine.output",
                    menu.outputRate()), 48, 75, 0xFFBFFFD9, false);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) return;
        if (isHovering(48, 36, 100, 6, mouseX, mouseY)) {
            renderTooltipLines(graphics, List.of(
                    Component.translatable("gui.ultratech.cosmic_megamachine.shell",
                            menu.shellProgress(), menu.requiredShellBlocks()),
                    Component.translatable("gui.ultratech.cosmic_megamachine.vents", menu.requiredVents())
            ), mouseX, mouseY);
        } else if (isHovering(48, 75, 100, 6, mouseX, mouseY) && !kind().hasIntervalSelection()) {
            renderTooltipLines(graphics, List.of(
                    Component.translatable("gui.ultratech.cosmic_megamachine.output", menu.outputRate()),
                    Component.translatable("gui.ultratech.cosmic_megamachine.status." + menu.status())
            ), mouseX, mouseY);
        } else {
            super.renderMachineTooltips(graphics, mouseX, mouseY);
        }
    }

    private Component intervalLabel() {
        return Component.translatable("gui.ultratech.cosmic_megamachine.interval." + menu.selectedInterval());
    }

    private String metricKey() {
        return switch (kind()) {
            case QUANTUM_ENTANGLEMENT_NETWORK_CORE -> "gui.ultratech.cosmic_megamachine.coherence";
            case FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR -> "gui.ultratech.cosmic_megamachine.beam";
            case COSMIC_STRING_FORGE -> "gui.ultratech.cosmic_megamachine.tension";
            case BLACK_HOLE_FARM -> "gui.ultratech.cosmic_megamachine.mass";
            case DIMENSIONAL_ERODER -> "gui.ultratech.cosmic_megamachine.rift";
            case TEMPORAL_TRANSLOCATOR -> "gui.ultratech.cosmic_megamachine.interval_metric";
        };
    }

    private int metricScale() {
        return kind() == CosmicMegamachineKind.BLACK_HOLE_FARM ? 20_000 : 100;
    }

    private int accent() {
        return switch (kind()) {
            case QUANTUM_ENTANGLEMENT_NETWORK_CORE -> 0xFF77D4FF;
            case FASTER_THAN_LIGHT_PARTICLE_ACCELERATOR -> 0xFFF5FBFF;
            case COSMIC_STRING_FORGE -> 0xFFFFAD6B;
            case BLACK_HOLE_FARM -> 0xFF8B67FF;
            case DIMENSIONAL_ERODER -> 0xFFA66CFF;
            case TEMPORAL_TRANSLOCATOR -> 0xFFFFD575;
        };
    }

    private CosmicMegamachineKind kind() {
        CosmicMegamachineKind[] kinds = CosmicMegamachineKind.values();
        return kinds[Math.max(0, Math.min(kinds.length - 1, menu.kindOrdinal()))];
    }
}
