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

public class IndustrialProcessMachineScreen extends BaseMachineScreen<IndustrialProcessMachineMenu> implements ProcessPortPanel.Host {
    private final ProcessPortPanel ports = new ProcessPortPanel(menu);

    @Override public ProcessPortPanel portPanel() { return ports; }

    @Override protected void init() {
        super.init();
        ports.init(leftPos, topPos, this::addRenderableWidget);
    }

    @Override protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
        return !ports.contains(x, y) && super.hasClickedOutside(x, y, left, top, button);
    }

    private static final ResourceLocation PRIMITIVE_KILN_TEXTURE = UltraTech.id("textures/gui/primitive_kiln.png");
    private static final int BAR_X = 36;
    private static final int BAR_W = 104;
    private static final int INVENTORY_TOP = IndustrialProcessMachineMenu.INVENTORY_TOP;
    private static final int WORK_Y = 37;

    private enum Meter {
        ENERGY("energy", IndustrialUi.GOLD), INPUT("input_fluid", IndustrialUi.IN), OUTPUT("output_fluid", IndustrialUi.OUT);

        final String key;
        final int color;

        Meter(String key, int color) {
            this.key = "gui.ultratech.industrial_process." + key;
            this.color = color;
        }
    }

    public IndustrialProcessMachineScreen(IndustrialProcessMachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        titleLabelX = 8;
        titleLabelY = 6;
        if (!menu.isPrimitiveKiln()) {
            imageHeight = INVENTORY_TOP + 82;
            inventoryLabelY = INVENTORY_TOP - 14;
        }
    }

    @Override
    protected boolean showsBaseMeters() {
        return false;
    }

    @Override
    protected void renderPanel(GuiGraphics g) {
        if (menu.isPrimitiveKiln()) return; // The kiln supplies its own atlas.
        int x = leftPos, y = topPos;
        IndustrialUi.frame(g, x, y, imageWidth, imageHeight, 18, 93);
        g.fill(x + 12 + font.width(playerInventoryTitle), y + inventoryLabelY + 4,
                x + 168, y + inventoryLabelY + 5, 0xFF405764);
        g.drawCenteredString(font, Component.translatable("gui.ultratech.electrolyzer.in_tag"), x + 20, y + 22, 0xFF8EC8EE);
        g.drawCenteredString(font, Component.translatable("gui.ultratech.electrolyzer.out_tag"), x + 156, y + 22, 0xFF83DDB6);
        IndustrialUi.slots(g, x, y, menu.slots, imageWidth/2, INVENTORY_TOP);
    }

    @Override
    protected void renderCustomElements(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        if (menu.isPrimitiveKiln()) {
            renderPrimitiveKilnBg(guiGraphics);
            return;
        }
        int x = leftPos;
        int y = topPos;
        drawBar(guiGraphics, x + BAR_X, y + WORK_Y, 5, menu.progressScaled(BAR_W), IndustrialUi.OUT);
        for (Meter meter : Meter.values()) {
            int row = meterRow(meter);
            if (row < 0) continue;
            int amount = amount(meter);
            int capacity = capacity(meter);
            int fill = (int) Math.min(BAR_W, Math.max(0L, (long) amount * BAR_W / capacity));
            String value = Math.round(100.0 * amount / capacity) + "%";
            IndustrialUi.readout(guiGraphics, font, Component.translatable(meter.key), value,
                    x+BAR_X, y+row, BAR_W, meter.color);
            drawBar(guiGraphics, x + BAR_X, y + row + 10, 3, fill, meter.color);
        }
        if (!(isCryogenicMachine() || isMicrowaveMachine() || isRadiologicalMachine()
                || isWaterTreatmentMachine() || isCatalystMachine() || isPneumaticMachine())) {
            String percent = menu.progressPercent() + "%";
            IndustrialUi.readout(guiGraphics, font, Component.translatable("gui.ultratech.industrial_process.progress"),
                    percent, x+BAR_X, y+24, BAR_W, IndustrialUi.OUT);
        }
        guiGraphics.enableScissor(x + BAR_X, y + 19, x + BAR_X + BAR_W, y + 36);
        renderCryogenicReadout(guiGraphics, x, y + 3);
        renderMicrowaveReadout(guiGraphics, x, y + 3);
        renderRadiologicalReadout(guiGraphics, x, y + 3);
        renderWaterTreatmentReadout(guiGraphics, x, y + 3);
        renderCatalystReadout(guiGraphics, x, y + 3);
        renderPneumaticReadout(guiGraphics, x, y + 3);
        guiGraphics.disableScissor();
        renderIntegrationIndicator(guiGraphics, x, y);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int color = menu.isPrimitiveKiln() ? 0xFF202020 : 0xFFEAF2FF;
        int inventoryColor = menu.isPrimitiveKiln() ? 0xFF202020 : 0xFFB8C4D0;
        int right = IndustrialIntegrationLink.forMachine(menu.machine().id()).isEmpty() ? imageWidth-8 : 154;
        if (menu.signalPaused()) {
            var paused = IndustrialUi.label("paused");
            right -= font.width(paused);
            guiGraphics.drawString(font, paused, right, titleLabelY, IndustrialUi.GOLD, false);
            right -= 6;
        }
        guiGraphics.drawString(font, IndustrialUi.fit(font, title.getString(), right-titleLabelX),
                titleLabelX, titleLabelY, color, false);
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

    private int capacity(Meter meter) {
        return switch (meter) {
            case ENERGY -> menu.maxEnergy();
            case INPUT -> menu.inputCapacity();
            case OUTPUT -> menu.outputCapacity();
        };
    }

    private int amount(Meter meter) {
        return switch (meter) {
            case ENERGY -> menu.energy();
            case INPUT -> menu.inputFluid();
            case OUTPUT -> menu.outputFluid();
        };
    }

    // Layout and hover detection must skip the same unsupported tanks.
    private int meterRow(Meter target) {
        if (capacity(target) <= 0) return -1;
        int count = 0, index = 0;
        for (Meter meter : Meter.values()) {
            if (capacity(meter) <= 0) continue;
            if (meter == target) index = count;
            count++;
        }
        return switch (count) {
            case 1 -> 60;
            case 2 -> 49 + index * 23;
            default -> 46 + index * 16;
        };
    }

    private void drawBar(GuiGraphics g, int x, int y, int height, int fill, int color) {
        g.fill(x - 1, y - 1, x + BAR_W + 1, y + height + 1, 0xFF080F15);
        g.fill(x, y, x + BAR_W, y + height, 0xFF293B46);
        if (fill > 0) g.fill(x, y, x + fill, y + height, color);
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
        for (Meter meter : Meter.values()) {
            int row = meterRow(meter);
            if (row < 0 || !isHovering(BAR_X, row, BAR_W, 14, mouseX, mouseY)) continue;
            String unit = meter == Meter.ENERGY ? " FE" : " mB";
            Component quantity = Component.translatable(meter.key).append(": " + amount(meter) + " / " + capacity(meter) + unit);
            if (meter == Meter.ENERGY) {
                renderTooltipLines(guiGraphics, List.of(quantity, Component.translatable(
                        "gui.ultratech.industrial_process.energy_per_tick").append(": " + menu.energyPerTick() + " FE/t")), mouseX, mouseY);
            } else {
                guiGraphics.renderTooltip(font, quantity, mouseX, mouseY);
            }
            return;
        }
        if (isHovering(BAR_X, WORK_Y, BAR_W, 5, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.industrial_process.progress")
                    .append(": " + menu.progressPercent() + "%"), mouseX, mouseY);
        } else if (isCryogenicMachine() && isHovering(BAR_X, 20, BAR_W, 9, mouseX, mouseY)) {
            renderCryogenicTooltip(guiGraphics, mouseX, mouseY);
        } else if (isMicrowaveMachine() && isHovering(BAR_X, 20, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.microwave.shielding_detail"),
                    mouseX, mouseY);
        } else if (isRadiologicalMachine() && isHovering(BAR_X, 20, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.nuclear_fuel.radiation_detail",
                    menu.machineStatusPrimary(), radiationStatus()), mouseX, mouseY);
        } else if (isWaterTreatmentMachine() && isHovering(BAR_X, 20, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.water_treatment.quality_detail",
                    waterQualityName(), menu.machineStatusSecondary()), mouseX, mouseY);
        } else if (isCatalystMachine() && isHovering(BAR_X, 20, BAR_W, 12, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.catalysis.quality_detail",
                    menu.machineStatusPrimary(), menu.machineStatusSecondary()), mouseX, mouseY);
        } else if (isPneumaticMachine() && isHovering(BAR_X, 20, BAR_W, 12, mouseX, mouseY)) {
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
