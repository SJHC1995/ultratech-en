package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialProcessModule;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.WaterQualityGrade;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class IndustrialProcessMachineScreen extends BaseMachineScreen<IndustrialProcessMachineMenu> {
    private static final ResourceLocation PRIMITIVE_KILN_TEXTURE = UltraTech.id("textures/gui/primitive_kiln.png");
    private static final int BAR_X = 54;
    private static final int BAR_W = 54;

    public IndustrialProcessMachineScreen(IndustrialProcessMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        titleLabelX = 8;
        titleLabelY = 6;
        inventoryLabelY = 72;
    }

    @Override
    protected boolean showsBaseMeters() {
        return false;
    }

    @Override
    protected void renderCustomElements(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        if (menu.isPrimitiveKiln()) {
            renderPrimitiveKilnBg(guiGraphics);
            return;
        }
        int x = leftPos;
        int y = topPos;
        drawBar(guiGraphics, x + BAR_X, y + 32, BAR_W, 10, menu.progressScaled(BAR_W), 0xFF352B18, 0xFFFFB347, 0xFFFFF0A0);
        drawBar(guiGraphics, x + BAR_X, y + 50, BAR_W, 8, menu.energyScaled(BAR_W), 0xFF142337, 0xFF37D7FF, 0xFFB8FFFF);
        drawBar(guiGraphics, x + BAR_X, y + 64, BAR_W, 6, menu.inputFluidScaled(BAR_W), 0xFF102838, 0xFF348CFF, 0xFFAFE7FF);
        drawBar(guiGraphics, x + BAR_X, y + 75, BAR_W, 6, menu.outputFluidScaled(BAR_W), 0xFF123524, 0xFF42E878, 0xFFCCFFD8);
        guiGraphics.fill(x + 86, y + 44, x + 98, y + 46, 0xFFB8C4D0);
        guiGraphics.fill(x + 96, y + 42, x + 102, y + 48, 0xFFFFD36A);
        renderCryogenicReadout(guiGraphics, x, y);
        renderMicrowaveReadout(guiGraphics, x, y);
        renderRadiologicalReadout(guiGraphics, x, y);
        renderWaterTreatmentReadout(guiGraphics, x, y);
        renderCatalystReadout(guiGraphics, x, y);
        renderPneumaticReadout(guiGraphics, x, y);
        renderIntegrationIndicator(guiGraphics, x, y);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int color = menu.isPrimitiveKiln() ? 0xFF202020 : 0xFFEAF2FF;
        int inventoryColor = menu.isPrimitiveKiln() ? 0xFF202020 : 0xFFB8C4D0;
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, color, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, inventoryColor, false);
    }

    private void renderPrimitiveKilnBg(GuiGraphics guiGraphics) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.blit(PRIMITIVE_KILN_TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        int burn = menu.kilnBurnScaled(13);
        if (burn > 0) {
            guiGraphics.blit(PRIMITIVE_KILN_TEXTURE, x + 57, y + 36 + 13 - burn, 176, 13 - burn, 14, burn);
        }

        int progress = menu.progressScaled(24);
        if (progress > 0) {
            guiGraphics.blit(PRIMITIVE_KILN_TEXTURE, x + 89, y + 34, 176, 13, progress, 17);
        }
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int width, int height, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF050607);
        guiGraphics.fill(x, y, x + width, y + height, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + height, start, end);
            guiGraphics.fill(x, y, x + fill, y + 1, 0x99FFFFFF);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (menu.isPrimitiveKiln()) {
            renderPrimitiveKilnInfo(guiGraphics, mouseX, mouseY);
            return;
        }
        if (isHovering(BAR_X, 32, BAR_W, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.progress", menu.progressPercent()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 50, BAR_W, 8, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.industrial_process.energy", menu.energy(), menu.maxEnergy()),
                    Component.translatable("gui.ultratech.industrial_process.energy_per_tick", menu.energyPerTick())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(BAR_X, 64, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.input_fluid", menu.inputFluid(), menu.inputCapacity()), mouseX, mouseY);
        } else if (isHovering(BAR_X, 75, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.output_fluid", menu.outputFluid(), menu.outputCapacity()), mouseX, mouseY);
        } else if (isCryogenicMachine() && isHovering(BAR_X, 17, BAR_W, 9, mouseX, mouseY)) {
            renderCryogenicTooltip(guiGraphics, mouseX, mouseY);
        } else if (isMicrowaveMachine() && isHovering(BAR_X, 17, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.microwave.shielding_detail"),
                    mouseX, mouseY);
        } else if (isRadiologicalMachine() && isHovering(BAR_X, 17, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.nuclear_fuel.radiation_detail",
                    menu.machineStatusPrimary(), radiationStatus()), mouseX, mouseY);
        } else if (isWaterTreatmentMachine() && isHovering(BAR_X, 17, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.water_treatment.quality_detail",
                    waterQualityName(), menu.machineStatusSecondary()), mouseX, mouseY);
        } else if (isCatalystMachine() && isHovering(BAR_X, 17, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.catalysis.quality_detail",
                    menu.machineStatusPrimary(), menu.machineStatusSecondary()), mouseX, mouseY);
        } else if (isPneumaticMachine() && isHovering(BAR_X, 17, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, pneumaticDetail(), mouseX, mouseY);
        } else if (isHovering(158, 6, 10, 10, mouseX, mouseY)) {
            renderIntegrationTooltip(guiGraphics, mouseX, mouseY);
        }
    }

    private void renderIntegrationIndicator(GuiGraphics guiGraphics, int x, int y) {
        if (IndustrialIntegrationLink.forMachine(menu.machine().id()).isEmpty()) {
            return;
        }
        int color = menu.integrationOutputBlocked() ? 0xFFFF5A5A
                : !menu.integrationInputAvailable() ? 0xFFFFD36A : 0xFF53E5B1;
        guiGraphics.fill(x + 158, y + 6, x + 168, y + 16, 0xFF050607);
        guiGraphics.fill(x + 160, y + 8, x + 166, y + 14, color);
        guiGraphics.fill(x + 161, y + 9, x + 165, y + 10, 0x99FFFFFF);
    }

    private void renderIntegrationTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<Component> lines = new java.util.ArrayList<>();
        for (IndustrialIntegrationLink.Link link : IndustrialIntegrationLink.forMachine(menu.machine().id())) {
            lines.add(Component.translatable("gui.ultratech.integration.route",
                    Component.translatable(link.sourceKey()), Component.translatable(link.destinationKey())));
        }
        if (menu.integrationOutputBlocked()) {
            lines.add(Component.translatable("gui.ultratech.integration.output_blocked"));
        } else if (!menu.integrationInputAvailable()) {
            lines.add(Component.translatable("gui.ultratech.integration.awaiting"));
        } else {
            lines.add(Component.translatable("gui.ultratech.integration.online"));
        }
        renderTooltipLines(guiGraphics, lines, mouseX, mouseY);
    }

    private void renderCryogenicReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isCryogenicMachine()) {
            return;
        }
        Component readout = switch (menu.machine().id()) {
            case "dilution_refrigerator" -> Component.translatable(
                    "gui.ultratech.cryogenic.temperature_readout", menu.machineStatusPrimary());
            case "cryogenic_storage_tank" -> Component.translatable(
                    "gui.ultratech.cryogenic.evaporation_readout", menu.machineStatusPrimary());
            default -> Component.translatable("gui.ultratech.cryogenic.structure_readout",
                    menu.machineStatusSecondary() == 1
                            ? Component.translatable("gui.ultratech.cryogenic.structure_ready")
                            : Component.translatable("gui.ultratech.cryogenic.structure_incomplete"));
        };
        guiGraphics.drawString(font, readout, x + BAR_X, y + 17, 0xFFB8FFFF, false);
    }

    private void renderCryogenicTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        Component line = switch (menu.machine().id()) {
            case "dilution_refrigerator" -> Component.translatable(
                    "gui.ultratech.cryogenic.temperature_detail", menu.machineStatusPrimary(),
                    menu.machineStatusSecondary() == 1
                            ? Component.translatable("gui.ultratech.cryogenic.structure_ready")
                            : Component.translatable("gui.ultratech.cryogenic.structure_incomplete"));
            case "cryogenic_storage_tank" -> Component.translatable(
                    "gui.ultratech.cryogenic.evaporation_detail", menu.machineStatusPrimary(),
                    menu.machineStatusSecondary() == 1
                            ? Component.translatable("gui.ultratech.cryogenic.structure_ready")
                            : Component.translatable("gui.ultratech.cryogenic.structure_incomplete"));
            default -> Component.translatable("gui.ultratech.cryogenic.structure_required");
        };
        guiGraphics.renderTooltip(font, line, mouseX, mouseY);
    }

    private boolean isCryogenicMachine() {
        return switch (menu.machine().id()) {
            case "air_fractionation_column", "cryogenic_storage_tank", "dilution_refrigerator" -> true;
            default -> false;
        };
    }

    private void renderMicrowaveReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isMicrowaveMachine()) {
            return;
        }
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.microwave.shielding_readout",
                menu.machineStatusPrimary()), x + BAR_X, y + 16, 0xFFFFD36A, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.microwave.radiation_readout",
                menu.machineStatusSecondary()), x + BAR_X, y + 24,
                menu.machineStatusSecondary() <= 250 ? 0xFF9CFFB6 : 0xFFFF6A6A, false);
    }

    private boolean isMicrowaveMachine() {
        return switch (menu.machine().id()) {
            case "magnetron", "klystron", "traveling_wave_tube", "waveguide_fabricator",
                    "microwave_coaxial_line_fabricator", "microwave_sintering_furnace",
                    "microwave_dryer", "microwave_plasma_generator", "microwave_assisted_extractor",
                    "microwave_radar_station", "microwave_communication_station" -> true;
            default -> false;
        };
    }

    private void renderRadiologicalReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isRadiologicalMachine()) {
            return;
        }
        int color = menu.machineStatusPrimary() >= 700 ? 0xFFFF6A6A
                : menu.machineStatusPrimary() >= 450 ? 0xFFFFD36A : 0xFF9CFFB6;
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.nuclear_fuel.radiation",
                menu.machineStatusPrimary(), radiationStatus()), x + BAR_X, y + 16, color, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.nuclear_fuel.containment",
                menu.machineStatusSecondary()), x + BAR_X, y + 24, 0xFFB8E8FF, false);
    }

    private Component radiationStatus() {
        String key = menu.machineStatusPrimary() >= 700 ? "danger"
                : menu.machineStatusPrimary() >= 450 ? "warning" : "safe";
        return Component.translatable("gui.ultratech.nuclear_fuel.status." + key);
    }

    private boolean isRadiologicalMachine() {
        return switch (menu.machine().id()) {
            case "uranium_ore_crusher", "uranium_ball_mill", "uranium_acid_leach_tank",
                    "uranium_solvent_extraction_tower", "uranium_precipitation_tank",
                    "uranium_calcination_furnace", "uranium_conversion_furnace", "uranium_gas_centrifuge",
                    "fuel_pellet_press", "fuel_pellet_sintering_furnace", "fuel_rod_assembly_station",
                    "fuel_assembly_machine", "spent_fuel_shear", "spent_fuel_dissolver",
                    "plutonium_extraction_tower", "plutonium_conversion_furnace", "plutonium_pellet_press",
                    "mox_fuel_assembly_machine" -> true;
            default -> false;
        };
    }

    private void renderWaterTreatmentReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isWaterTreatmentMachine()) {
            return;
        }
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.water_treatment.quality",
                waterQualityName()), x + BAR_X, y + 16, 0xFF9DE9FF, false);
        if (menu.machine().id().equals("water_quality_monitoring_station")) {
            guiGraphics.drawString(font, Component.translatable("gui.ultratech.water_treatment.monitoring",
                    menu.machineStatusSecondary() > 0
                            ? Component.translatable("gui.ultratech.water_treatment.status.compliant")
                            : Component.translatable("gui.ultratech.water_treatment.status.waiting")),
                    x + BAR_X, y + 24, menu.machineStatusSecondary() > 0 ? 0xFF9CFFB6 : 0xFFFFD36A, false);
        } else {
            guiGraphics.drawString(font, Component.translatable("gui.ultratech.water_treatment.compliance",
                    menu.machineStatusSecondary()), x + BAR_X, y + 24,
                    menu.machineStatusSecondary() >= 90 ? 0xFF9CFFB6 : 0xFFFFD36A, false);
        }
    }

    private Component waterQualityName() {
        return Component.translatable("gui.ultratech.water_treatment.grade."
                + WaterQualityGrade.fromOrdinal(menu.machineStatusPrimary()).id());
    }

    private boolean isWaterTreatmentMachine() {
        return menu.machine().module() == IndustrialProcessModule.INDUSTRIAL_WATER_TREATMENT;
    }

    private void renderCatalystReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isCatalystMachine()) {
            return;
        }
        int quality = menu.machineStatusPrimary();
        int color = quality >= 90 ? 0xFF9CFFB6 : quality >= 70 ? 0xFFFFD36A : 0xFFFF8A8A;
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.catalysis.quality", quality),
                x + BAR_X, y + 16, color, false);
        guiGraphics.drawString(font, Component.translatable("gui.ultratech.catalysis.cycles",
                menu.machineStatusSecondary()), x + BAR_X, y + 24, 0xFFB8E8FF, false);
    }

    private boolean isCatalystMachine() {
        return menu.machine().module() == IndustrialProcessModule.INDUSTRIAL_CATALYSIS;
    }

    private void renderPneumaticReadout(GuiGraphics guiGraphics, int x, int y) {
        if (!isPneumaticMachine()) {
            return;
        }
        Component primary = switch (menu.machine().id()) {
            case "compressed_air_flow_meter" -> Component.translatable(
                    "gui.ultratech.pneumatic.flow", menu.machineStatusPrimary());
            case "compressed_air_dewpoint_meter" -> Component.translatable(
                    "gui.ultratech.pneumatic.dew_point", menu.machineStatusPrimary());
            default -> Component.translatable("gui.ultratech.pneumatic.pressure", menu.machineStatusPrimary());
        };
        guiGraphics.drawString(font, primary, x + BAR_X, y + 16, 0xFFB8F2FF, false);
        Component secondary = switch (menu.machine().id()) {
            case "compressed_air_dewpoint_meter" -> Component.translatable(
                    menu.machineStatusSecondary() > 0
                            ? "gui.ultratech.pneumatic.alarm"
                            : "gui.ultratech.pneumatic.normal");
            case "compressed_air_flow_meter" -> Component.translatable(
                    "gui.ultratech.pneumatic.redstone", menu.machineStatusSecondary());
            default -> Component.translatable("gui.ultratech.pneumatic.air_quality", menu.machineStatusSecondary());
        };
        int color = menu.machineStatusSecondary() >= 90 || menu.machineStatusSecondary() == 0
                ? 0xFF9CFFB6 : 0xFFFFD36A;
        guiGraphics.drawString(font, secondary, x + BAR_X, y + 24, color, false);
    }

    private Component pneumaticDetail() {
        if (menu.machine().id().equals("compressed_air_dewpoint_meter")) {
            return Component.translatable("gui.ultratech.pneumatic.dew_point_detail",
                    menu.machineStatusPrimary(), menu.machineStatusSecondary() > 0
                            ? Component.translatable("gui.ultratech.pneumatic.alarm")
                            : Component.translatable("gui.ultratech.pneumatic.normal"));
        }
        return Component.translatable("gui.ultratech.pneumatic.flow_detail",
                menu.machineStatusPrimary(), menu.machineStatusSecondary());
    }

    private boolean isPneumaticMachine() {
        return menu.machine().module() == IndustrialProcessModule.COMPRESSED_AIR_SYSTEM;
    }

    private void renderPrimitiveKilnInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(57, 36, 14, 13, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.kiln_fuel"), mouseX, mouseY);
        } else if (isHovering(89, 34, 24, 17, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.progress", menu.progressPercent()), mouseX, mouseY);
        }
    }
}
