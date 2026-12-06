package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.menu.StageMachineMenu;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class StageMachineScreen extends BaseMachineScreen<StageMachineMenu> {
    private static final int ENERGY_X = 48;
    private static final int ENERGY_Y = 24;
    private static final int BAR_W = 100;
    private static final int BAR_H = 8;
    private static final int PROGRESS_X = 48;
    private static final int PROGRESS_Y = 62;
    private static final int COMPUTE_X = 48;
    private static final int COMPUTE_Y = 36;
    private static final int FLUID_X = 48;
    private static final int FLUID_Y = 49;
    private static final int STATUS_X = 154;
    private static final int STATUS_Y = 52;
    private static final int AUXILIARY_X = 154;
    private static final int AUXILIARY_Y = 72;

    private final StageMachineGuiProfile profile;

    public StageMachineScreen(StageMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        profile = StageMachineGuiProfile.forMachine(menu.getMachine());
    }

    @Override
    protected void renderCustomElements(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        if (menu.stage() <= 3) {
            renderLowStageBg(guiGraphics, x, y);
            return;
        }
        if (menu.isUniqueGenerator()) {
            renderUniqueGeneratorBg(guiGraphics, x, y);
            return;
        }
        int computeFill = Math.min(BAR_W, Math.max(2, menu.computeRequirement() * BAR_W / Math.max(1, 16000)));
        drawBar(guiGraphics, x + COMPUTE_X, y + COMPUTE_Y, BAR_W, BAR_H, computeFill, 0xFF2D2240, 0xFFC264FF, 0xFFFFC8FF);
        if (menu.maxFluid() > 0) {
            drawBar(guiGraphics, x + FLUID_X, y + FLUID_Y, BAR_W, 6, menu.fluidScaled(BAR_W), 0xFF1B2D3B, 0xFF45B7FF, 0xFFBDEBFF);
        }
        renderStatusCore(guiGraphics, x, y);
    }

    private void renderUniqueGeneratorBg(GuiGraphics guiGraphics, int x, int y) {
        int outputScale = uniqueOutputScale();
        int outputFill = Math.min(BAR_W, menu.realtimeOutputMilliSu() * BAR_W / outputScale);
        int deliveredFill = Math.min(BAR_W, menu.deliveredMilliSu() * BAR_W / outputScale);
        drawBar(guiGraphics, x + ENERGY_X, y + ENERGY_Y, BAR_W, BAR_H, outputFill,
                0xFF1B2830, profile.accent(), 0xFFFFFFFF);
        drawBar(guiGraphics, x + PROGRESS_X, y + PROGRESS_Y, BAR_W, BAR_H, deliveredFill,
                0xFF17251E, 0xFF42E878, 0xFFDFFFF0);
        drawBar(guiGraphics, x + COMPUTE_X, y + COMPUTE_Y, BAR_W, BAR_H, primaryMetricFill(),
                0xFF2A2433, profile.accent(), 0xFFFFFFFF);
        drawBar(guiGraphics, x + FLUID_X, y + FLUID_Y, BAR_W, 6, secondaryMetricFill(),
                0xFF1A2B36, profile.accent(), 0xFFFFFFFF);
        guiGraphics.drawString(font, Component.translatable(uniqueSummaryKey(), uniqueSummaryValue()),
                x + 20, y + 76, 0xFFEAF3FF, false);
        renderStatusCore(guiGraphics, x, y);
    }

    private int uniqueOutputScale() {
        return switch (menu.getMachine().id()) {
            case "stirling_engine" -> 3_000_000;
            case "piston_combustion_engine" -> 700_000;
            case "turbo_combustion_engine" -> 520_000;
            case "gas_turbine" -> 760_000;
            case "thermoelectric_generator" -> 820_000;
            case "dc_converter_station" -> 1_100;
            case "ac_substation_tower" -> 1_500;
            case "photovoltaic_matrix" -> 1_750;
            case "solar_thermal_collector" -> 1_900;
            case "fission_reactor" -> 2_800;
            case "breeder_reactor" -> 3_600;
            case "molten_salt_reactor" -> 4_300;
            case "deuterium_fusion_reactor" -> 6_200;
            case "helium_fusion_reactor" -> 16_800;
            case "proton_accelerator", "tokamak_ring", "laser_fusion_chamber" ->
                    Math.max(1, menu.powerRate());
            case "muon_generator", "strange_matter_compressor", "degenerate_matter_generator",
                    "antimatter_collector", "casimir_extractor", "singularity_generator",
                    "void_energy_siphon", "cosmic_gate", "nihility_engine", "genesis_core" ->
                    Math.max(1, menu.powerRate());
            default -> 1_000_000;
        };
    }

    private int primaryMetricFill() {
        return switch (menu.getMachine().id()) {
            case "piston_combustion_engine", "turbo_combustion_engine" -> menu.primaryMetric() * BAR_W / 100;
            case "stirling_engine", "gas_turbine", "thermoelectric_generator" ->
                    Math.min(BAR_W, Math.max(0, menu.primaryMetric()) * BAR_W / 1_200);
            case "dc_converter_station" -> menu.primaryMetric() * BAR_W / 100;
            case "ac_substation_tower" -> Math.min(BAR_W, menu.primaryMetric() * BAR_W / 220);
            case "photovoltaic_matrix" -> menu.primaryMetric() * BAR_W / 15;
            case "solar_thermal_collector" -> Math.min(BAR_W, menu.primaryMetric() * BAR_W / 2_500);
            case "fission_reactor", "breeder_reactor" ->
                    Math.min(BAR_W, menu.primaryMetric() * BAR_W / 1_000);
            case "molten_salt_reactor" -> Math.min(BAR_W, menu.primaryMetric() * BAR_W / 900);
            case "deuterium_fusion_reactor" -> menu.primaryMetric() * BAR_W / 120;
            case "helium_fusion_reactor" -> menu.primaryMetric() * BAR_W / 100;
            case "proton_accelerator" -> menu.primaryMetric() * BAR_W / 450;
            case "tokamak_ring" -> menu.primaryMetric() * BAR_W / 24;
            case "laser_fusion_chamber" -> menu.primaryMetric() * BAR_W / 1_200;
            case "muon_generator" -> Math.min(BAR_W, menu.primaryMetric() * BAR_W / 1_500);
            case "strange_matter_compressor" -> menu.primaryMetric() * BAR_W / 160;
            case "degenerate_matter_generator", "antimatter_collector", "casimir_extractor",
                    "void_energy_siphon", "cosmic_gate", "nihility_engine" -> menu.primaryMetric() * BAR_W / 100;
            case "singularity_generator" -> Math.min(BAR_W, menu.primaryMetric() * BAR_W / 950);
            case "genesis_core" -> menu.primaryMetric() * BAR_W / 1_000;
            default -> 0;
        };
    }

    private int secondaryMetricFill() {
        return switch (menu.getMachine().id()) {
            case "stirling_engine", "thermoelectric_generator" ->
                    Math.min(BAR_W, Math.max(0, menu.tertiaryMetric()) * BAR_W / 1_200);
            case "piston_combustion_engine" -> menu.secondaryMetric() * BAR_W / 20;
            case "turbo_combustion_engine" -> menu.validInput() ? BAR_W : 0;
            case "gas_turbine" -> menu.tertiaryMetric() != 0 ? BAR_W : 0;
            case "dc_converter_station" -> menu.validInput() ? BAR_W : 0;
            case "ac_substation_tower" -> menu.tertiaryMetric() != 0 ? BAR_W : 0;
            case "photovoltaic_matrix" -> menu.secondaryMetric() * BAR_W / 100;
            case "solar_thermal_collector" -> menu.secondaryMetric() * BAR_W / 15;
            case "fission_reactor", "breeder_reactor" -> menu.secondaryMetric() * BAR_W / 100;
            case "molten_salt_reactor", "deuterium_fusion_reactor",
                    "helium_fusion_reactor", "proton_accelerator" ->
                    menu.secondaryMetric() * BAR_W / 100;
            case "tokamak_ring" -> Math.min(BAR_W, menu.secondaryMetric() * BAR_W / 3_600);
            case "laser_fusion_chamber" -> Math.min(BAR_W, menu.secondaryMetric() * BAR_W / 64);
            case "muon_generator", "strange_matter_compressor", "antimatter_collector",
                    "casimir_extractor", "singularity_generator", "void_energy_siphon",
                    "cosmic_gate", "nihility_engine", "genesis_core" -> menu.secondaryMetric() * BAR_W / 100;
            case "degenerate_matter_generator" -> Math.min(BAR_W, menu.secondaryMetric() * BAR_W / 9_000);
            default -> 0;
        };
    }

    private void renderLowStageBg(GuiGraphics guiGraphics, int x, int y) {
        drawBar(guiGraphics, x + ENERGY_X, y + ENERGY_Y, BAR_W, BAR_H, menu.realtimeOutputScaled(BAR_W), 0xFF1B2830, 0xFFDAA520, 0xFFFFFFB0);
        drawBar(guiGraphics, x + PROGRESS_X, y + PROGRESS_Y, BAR_W, BAR_H, menu.progressScaled(BAR_W), 0xFF1D2630, 0xFF7BD7FF, 0xFFFFFFFF);
        drawBar(guiGraphics, x + COMPUTE_X, y + COMPUTE_Y, BAR_W, BAR_H, menu.maintenancePercent() * BAR_W / 100, 0xFF2A1714, menu.maintenancePercent() < 30 ? 0xFFFF4C35 : 0xFF42E878, 0xFFFFFFAA);
        int envA = Math.min(BAR_W, menu.environmentPrimary() * BAR_W / 100);
        int envB = Math.min(BAR_W, menu.environmentSecondary() * BAR_W / 100);
        int envC = Math.min(BAR_W, menu.environmentTertiary() * BAR_W / 150);
        drawBar(guiGraphics, x + FLUID_X, y + FLUID_Y, BAR_W / 3 - 2, 6, envA / 3, 0xFF18202A, 0xFF8AEFFF, 0xFFFFFFFF);
        drawBar(guiGraphics, x + FLUID_X + 47, y + FLUID_Y, BAR_W / 3 - 2, 6, envB / 3, 0xFF18202A, 0xFF57D36A, 0xFFFFFFFF);
        drawBar(guiGraphics, x + FLUID_X + 94, y + FLUID_Y, BAR_W / 3 - 2, 6, envC / 3, 0xFF18202A, 0xFFFFD36A, 0xFFFFFFFF);
        renderStatusCore(guiGraphics, x, y);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF06080C);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
            guiGraphics.fill(x, y, x + fill, y + 1, 0xAAFFFFFF);
        }
    }

    private void renderStatusCore(GuiGraphics guiGraphics, int x, int y) {
        int cx = x + 149;
        int cy = y + 52;
        int color = menu.stage() <= 3
                ? (menu.maintenancePercent() < 30 ? 0xFFFF3535 : menu.connected() ? 0xFF42E878 : 0xFFFFD34A)
                : menu.isUniqueGenerator()
                        ? (menu.validInput() ? profile.accent() : 0xFF425064)
                        : (menu.energy() > 0 ? 0xFF53F7FF : 0xFF425064);
        guiGraphics.fill(cx - 8, cy - 8, cx + 8, cy + 8, 0x6636D7FF);
        guiGraphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, color);
        guiGraphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
        if (menu.auxiliaryKindOrdinal() >= 0) {
            int ax = x + AUXILIARY_X;
            int ay = y + AUXILIARY_Y;
            guiGraphics.fill(ax - 6, ay - 6, ax + 6, ay + 6, 0xFF246C8C);
            guiGraphics.fill(ax - 3, ay - 3, ax + 3, ay + 3, 0xFFB8F2FF);
        }
    }

    @Override
    protected void renderMachineTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (menu.stage() <= 3) {
            renderLowStageInfo(guiGraphics, mouseX, mouseY);
            return;
        }
        if (isHovering(AUXILIARY_X - 8, AUXILIARY_Y - 8, 16, 16, mouseX, mouseY)
                && menu.auxiliaryKindOrdinal() >= 0) {
            guiGraphics.renderTooltip(font, auxiliaryTooltip(), Optional.empty(), mouseX, mouseY);
            return;
        }
        if (menu.isUniqueGenerator()) {
            renderUniqueGeneratorInfo(guiGraphics, mouseX, mouseY);
            return;
        }
        if (isHovering(ENERGY_X, ENERGY_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.stage_machine.energy", menu.energy(), menu.maxEnergy()),
                    Component.translatable("gui.ultratech.stage_machine.capacity", menu.getMachine().managedEnergyCapacityText()),
                    Component.translatable("gui.ultratech.stage_machine.power", menu.getMachine().managedPowerRateText(), menu.getMachine().powerRateUnit()),
                    Component.translatable("gui.ultratech.stage_machine.drive", Component.translatable(menu.getMachine().primaryMetricKey()), menu.getMachine().primaryMetricText(), menu.getMachine().primaryMetricUnit()),
                    Component.translatable("gui.ultratech.stage_machine.drive", Component.translatable(menu.getMachine().secondaryMetricKey()), menu.getMachine().secondaryMetricText(), menu.getMachine().secondaryMetricUnit())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(PROGRESS_X, PROGRESS_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.stage_machine.progress", menu.progressPercent()),
                    Component.translatable("gui.ultratech.stage_machine.compute", menu.computeRequirement())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(COMPUTE_X, COMPUTE_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.stage_machine.compute", menu.computeRequirement()),
                    Component.translatable("gui.ultratech.stage_machine.power_system", Component.translatable(menu.getMachine().powerSystemKey()))
            ), Optional.empty(), mouseX, mouseY);
        } else if (menu.maxFluid() > 0 && isHovering(FLUID_X, FLUID_Y, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.stage_machine.fluid", menu.fluid(), menu.maxFluid()), mouseX, mouseY);
        }
    }

    private void renderUniqueGeneratorInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(AUXILIARY_X - 8, AUXILIARY_Y - 8, 16, 16, mouseX, mouseY)
                && menu.auxiliaryKindOrdinal() >= 0) {
            guiGraphics.renderTooltip(font, auxiliaryTooltip(), Optional.empty(), mouseX, mouseY);
            return;
        }
        if (isHovering(ENERGY_X, ENERGY_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.unique_machine.output",
                    formatOutput(menu.realtimeOutputMilliSu())), mouseX, mouseY);
        } else if (isHovering(PROGRESS_X, PROGRESS_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.unique_machine.delivered",
                    formatOutput(menu.deliveredMilliSu())), mouseX, mouseY);
        } else if (isHovering(COMPUTE_X, COMPUTE_Y, BAR_W, BAR_H, mouseX, mouseY)
                || isHovering(FLUID_X, FLUID_Y, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, uniqueMetrics(), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(STATUS_X - 8, STATUS_Y - 8, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.validInput()
                    ? "gui.ultratech.unique_machine.running"
                    : "gui.ultratech.unique_machine.input_missing"), mouseX, mouseY);
        }
    }

    private List<Component> auxiliaryTooltip() {
        SpiralAuxiliaryKind[] kinds = SpiralAuxiliaryKind.values();
        SpiralAuxiliaryKind kind = kinds[Math.min(kinds.length - 1, menu.auxiliaryKindOrdinal())];
        return List.of(
                Component.translatable("gui.ultratech.spiral.auxiliary_mode"),
                Component.translatable(kind.nameKey()),
                Component.translatable("gui.ultratech.spiral.output_multiplier",
                        menu.auxiliaryMultiplierBps() / 10_000.0D));
    }

    private List<Component> uniqueMetrics() {
        return switch (menu.getMachine().id()) {
            case "stirling_engine" -> List.of(
                    Component.translatable("gui.ultratech.stirling.hot_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.stirling.cold_temperature", menu.secondaryMetric()),
                    Component.translatable("gui.ultratech.stirling.temperature_difference", menu.tertiaryMetric()));
            case "piston_combustion_engine" -> List.of(
                    Component.translatable("gui.ultratech.piston.flywheel_charge", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.piston.cycle_phase", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.piston.power_stroke"
                            : "gui.ultratech.piston.coast_stroke"));
            case "turbo_combustion_engine" -> List.of(
                    Component.translatable("gui.ultratech.turbo.air_pressure", menu.primaryMetric()),
                    Component.translatable(menu.validInput()
                            ? "gui.ultratech.turbo.air_system_online"
                            : "gui.ultratech.turbo.air_system_offline"));
            case "gas_turbine" -> List.of(
                    Component.translatable("gui.ultratech.gas_turbine.blade_temperature", menu.primaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.gas_turbine.maintenance_required"
                            : "gui.ultratech.gas_turbine.alloy_verified"));
            case "thermoelectric_generator" -> List.of(
                    Component.translatable("gui.ultratech.thermoelectric.hot_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.thermoelectric.cold_temperature", menu.secondaryMetric()),
                    Component.translatable("gui.ultratech.thermoelectric.temperature_difference", menu.tertiaryMetric()));
            case "dc_converter_station" -> List.of(
                    Component.translatable("gui.ultratech.dc_converter.efficiency", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.dc_converter.input_su", menu.secondaryMetric()));
            case "ac_substation_tower" -> List.of(
                    Component.translatable("gui.ultratech.ac_substation.voltage", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.ac_substation.transfer", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.ac_substation.transformer_online"
                            : "gui.ultratech.ac_substation.transformer_missing"));
            case "photovoltaic_matrix" -> List.of(
                    Component.translatable("gui.ultratech.photovoltaic.light_level", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.photovoltaic.output_percent", menu.secondaryMetric()));
            case "solar_thermal_collector" -> List.of(
                    Component.translatable("gui.ultratech.solar_thermal.molten_salt_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.photovoltaic.light_level", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.solar_thermal.collecting"
                            : "gui.ultratech.solar_thermal.storage_only"));
            case "fission_reactor" -> List.of(
                    Component.translatable("gui.ultratech.fission.core_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.fission.fuel_life", menu.secondaryMetric()),
                    Component.translatable(fissionStatusKey(menu.tertiaryMetric())));
            case "breeder_reactor" -> List.of(
                    Component.translatable("gui.ultratech.breeder.neutron_flux", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.fission.fuel_life", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.breeder.radiation_shielding_online"
                            : "gui.ultratech.breeder.radiation_shielding_missing"));
            case "molten_salt_reactor" -> List.of(
                    Component.translatable("gui.ultratech.molten_salt.temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.fission.fuel_life", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.molten_salt.salt_loop_online"
                            : "gui.ultratech.molten_salt.salt_loop_offline"));
            case "deuterium_fusion_reactor" -> List.of(
                    Component.translatable("gui.ultratech.deuterium_fusion.plasma_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.deuterium_fusion.preheat", menu.secondaryMetric()),
                    Component.translatable(deuteriumIgnitionKey(menu.tertiaryMetric())));
            case "helium_fusion_reactor" -> List.of(
                    Component.translatable("gui.ultratech.helium_fusion.self_sustain", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.helium_fusion.storage", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.helium_fusion.self_sustaining"
                            : "gui.ultratech.helium_fusion.ramp_up"));
            case "proton_accelerator" -> List.of(
                    Component.translatable("gui.ultratech.proton_accelerator.voltage", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.proton_accelerator.target_lifetime", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.proton_accelerator.target_online"
                            : "gui.ultratech.proton_accelerator.target_missing"));
            case "tokamak_ring" -> List.of(
                    Component.translatable("gui.ultratech.tokamak.field_strength", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.tokamak.confinement_time", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.tokamak.superconducting_support_online"
                            : "gui.ultratech.tokamak.superconducting_support_missing"));
            case "laser_fusion_chamber" -> List.of(
                    Component.translatable("gui.ultratech.laser_fusion.laser_power", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.laser_fusion.target_count", menu.secondaryMetric()),
                    Component.translatable(laserPulseKey(menu.tertiaryMetric())));
            case "muon_generator" -> List.of(
                    Component.translatable("gui.ultratech.muon.flux", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.muon.catalytic_efficiency", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() > 0
                            ? "gui.ultratech.muon.target_online"
                            : "gui.ultratech.muon.target_missing"));
            case "strange_matter_compressor" -> List.of(
                    Component.translatable("gui.ultratech.strange_matter.pressure", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.strange_matter.degeneracy", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.strange_matter.endgame_mode"
                            : "gui.ultratech.strange_matter.compression_mode"));
            case "degenerate_matter_generator" -> List.of(
                    Component.translatable("gui.ultratech.degenerate.degeneracy", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.degenerate.neutron_flux", menu.secondaryMetric()));
            case "antimatter_collector" -> List.of(
                    Component.translatable("gui.ultratech.antimatter.confinement", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.antimatter.storage", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() == 2
                            ? "gui.ultratech.antimatter.containment_failed"
                            : "gui.ultratech.antimatter.containment_online"));
            case "casimir_extractor" -> List.of(
                    Component.translatable("gui.ultratech.casimir.vacuum_level", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.casimir.plate_lifetime", menu.secondaryMetric()));
            case "singularity_generator" -> List.of(
                    Component.translatable("gui.ultratech.singularity.horizon_temperature", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.singularity.spin_speed", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() != 0
                            ? "gui.ultratech.singularity.bedrock_depth_valid"
                            : "gui.ultratech.singularity.bedrock_depth_required"));
            case "void_energy_siphon" -> List.of(
                    Component.translatable("gui.ultratech.void_siphon.stability", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.void_siphon.crystal_lifetime", menu.secondaryMetric()));
            case "cosmic_gate" -> List.of(
                    Component.translatable("gui.ultratech.cosmic_gate.warp", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.cosmic_gate.stability", menu.secondaryMetric()),
                    Component.translatable("gui.ultratech.cosmic_gate.project." + menu.tertiaryMetric()));
            case "nihility_engine" -> List.of(
                    Component.translatable("gui.ultratech.nihility.level", menu.primaryMetric()),
                    Component.translatable("gui.ultratech.nihility.stability", menu.secondaryMetric()));
            case "genesis_core" -> List.of(
                    Component.translatable("gui.ultratech.genesis.constant_offset", menu.primaryMetric() / 100.0D),
                    Component.translatable("gui.ultratech.genesis.stability", menu.secondaryMetric()),
                    Component.translatable(menu.tertiaryMetric() == 2
                            ? "gui.ultratech.genesis.collapsed"
                            : "gui.ultratech.genesis.stable"));
            default -> List.of();
        };
    }

    private String uniqueSummaryKey() {
        return switch (menu.getMachine().id()) {
            case "stirling_engine" -> "gui.ultratech.stirling.summary";
            case "piston_combustion_engine" -> "gui.ultratech.piston.summary";
            case "turbo_combustion_engine" -> "gui.ultratech.turbo.summary";
            case "gas_turbine" -> "gui.ultratech.gas_turbine.summary";
            case "thermoelectric_generator" -> "gui.ultratech.thermoelectric.summary";
            case "dc_converter_station" -> "gui.ultratech.dc_converter.summary";
            case "ac_substation_tower" -> "gui.ultratech.ac_substation.summary";
            case "photovoltaic_matrix" -> "gui.ultratech.photovoltaic.summary";
            case "solar_thermal_collector" -> "gui.ultratech.solar_thermal.summary";
            case "fission_reactor" -> "gui.ultratech.fission.summary";
            case "breeder_reactor" -> "gui.ultratech.breeder.summary";
            case "molten_salt_reactor" -> "gui.ultratech.molten_salt.summary";
            case "deuterium_fusion_reactor" -> "gui.ultratech.deuterium_fusion.summary";
            case "helium_fusion_reactor" -> "gui.ultratech.helium_fusion.summary";
            case "proton_accelerator" -> "gui.ultratech.proton_accelerator.summary";
            case "tokamak_ring" -> "gui.ultratech.tokamak.summary";
            case "laser_fusion_chamber" -> "gui.ultratech.laser_fusion.summary";
            case "muon_generator" -> "gui.ultratech.muon.summary";
            case "strange_matter_compressor" -> "gui.ultratech.strange_matter.summary";
            case "degenerate_matter_generator" -> "gui.ultratech.degenerate.summary";
            case "antimatter_collector" -> "gui.ultratech.antimatter.summary";
            case "casimir_extractor" -> "gui.ultratech.casimir.summary";
            case "singularity_generator" -> "gui.ultratech.singularity.summary";
            case "void_energy_siphon" -> "gui.ultratech.void_siphon.summary";
            case "cosmic_gate" -> "gui.ultratech.cosmic_gate.summary";
            case "nihility_engine" -> "gui.ultratech.nihility.summary";
            case "genesis_core" -> "gui.ultratech.genesis.summary";
            default -> "gui.ultratech.unique_machine.output";
        };
    }

    private int uniqueSummaryValue() {
        return switch (menu.getMachine().id()) {
            case "stirling_engine", "thermoelectric_generator" -> menu.tertiaryMetric();
            default -> menu.primaryMetric();
        };
    }

    private void renderLowStageInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(AUXILIARY_X - 8, AUXILIARY_Y - 8, 16, 16, mouseX, mouseY)
                && menu.auxiliaryKindOrdinal() >= 0) {
            guiGraphics.renderTooltip(font, auxiliaryTooltip(), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(ENERGY_X, ENERGY_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.low_stage.realtime_output", formatSu(menu.realtimeOutputMilliSu())),
                    Component.translatable("gui.ultratech.low_stage.delivered", formatSu(menu.deliveredMilliSu())),
                    Component.translatable(targetKey(menu.targetType()))
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(PROGRESS_X, PROGRESS_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.stage_machine.progress", menu.progressPercent()), mouseX, mouseY);
        } else if (isHovering(COMPUTE_X, COMPUTE_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.maintenance", menu.maintenancePercent()), mouseX, mouseY);
        } else if (isHovering(FLUID_X, FLUID_Y, BAR_W, 6, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.windmill.height", menu.environmentPrimary()),
                    Component.translatable("gui.ultratech.windmill.openness", menu.environmentSecondary()),
                    Component.translatable("gui.ultratech.windmill.weather", menu.environmentTertiary())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(STATUS_X - 8, STATUS_Y - 8, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.maintenancePercent() < 30 ? "state.ultratech.maintenance_low" : menu.connected() ? "state.ultratech.connected" : "state.ultratech.unconnected"), mouseX, mouseY);
        }
    }

    private static String formatSu(int milliSu) {
        return String.format(java.util.Locale.ROOT, "%.2f", milliSu / 1000.0D);
    }

    private String formatOutput(int value) {
        return menu.stage() >= 13 ? value + " FE/t" : formatSu(value) + " SU/t";
    }

    private static String fissionStatusKey(int status) {
        return switch (status) {
            case 2 -> "gui.ultratech.fission.status_danger";
            case 1 -> "gui.ultratech.fission.status_high";
            default -> "gui.ultratech.fission.status_normal";
        };
    }

    private static String deuteriumIgnitionKey(int state) {
        return switch (state) {
            case 2 -> "gui.ultratech.deuterium_fusion.ignition_running";
            case 1 -> "gui.ultratech.deuterium_fusion.ignition_preheating";
            default -> "gui.ultratech.deuterium_fusion.ignition_off";
        };
    }

    private static String laserPulseKey(int phase) {
        return switch (phase) {
            case 2 -> "gui.ultratech.laser_fusion.pulse_active";
            case 1 -> "gui.ultratech.laser_fusion.cooldown";
            default -> "gui.ultratech.laser_fusion.charging";
        };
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
