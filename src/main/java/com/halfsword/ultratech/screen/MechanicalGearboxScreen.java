package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blockentity.MechanicalGearboxBlockEntity;
import com.halfsword.ultratech.menu.MechanicalGearboxMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MechanicalGearboxScreen extends AbstractContainerScreen<MechanicalGearboxMenu> {
    private static final int BAR_X = 20;
    private static final int INPUT_Y = 24;
    private static final int OUTPUT_Y = 40;
    private static final int EFFICIENCY_Y = 56;
    private static final int MAINTENANCE_Y = 72;
    private static final int BAR_W = 112;
    private static final int BAR_H = 8;
    private static final int RATIO_X = 140;
    private static final int RATIO_Y = 24;
    private static final int RATIO_H = 56;
    private static final int STATUS_X = 170;
    private static final int STATUS_Y = 75;
    private static final int GEAR_SLOT_X = 162;
    private static final int GEAR_SLOT_Y = 49;
    private static final int GEAR_DURABILITY_X = 156;
    private static final int GEAR_DURABILITY_Y = 41;
    private static final int GEAR_DURABILITY_W = 28;
    private static final int BUTTON_Y = 86;

    private final List<Button> sideButtons = new ArrayList<>();

    public MechanicalGearboxScreen(MechanicalGearboxMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 194;
        imageHeight = 198;
        titleLabelX = 10;
        titleLabelY = 9;
        inventoryLabelY = 105;
    }

    @Override
    protected void init() {
        super.init();
        addButton(0, leftPos + 136, topPos + BUTTON_Y, 16, 14, Component.literal("-"));
        addButton(1, leftPos + 172, topPos + BUTTON_Y, 16, 14, Component.literal("+"));
        addButton(2, leftPos + 118, topPos + BUTTON_Y, 16, 14, Component.literal("1"));
        sideButtons.clear();
        int startX = leftPos + 20;
        int startY = topPos + BUTTON_Y;
        for (Direction direction : Direction.values()) {
            int index = direction.ordinal();
            Button button = Button.builder(modeComponent(menu.sideMode(index)), ignored -> sendButton(10 + index))
                    .bounds(startX + index * 16, startY, 14, 14)
                    .build();
            sideButtons.add(button);
            addRenderableWidget(button);
        }
    }

    private void addButton(int id, int x, int y, int width, int height, Component message) {
        addRenderableWidget(Button.builder(message, ignored -> sendButton(id)).bounds(x, y, width, height).build());
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        updateSideButtonLabels();
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderHoverInfo(guiGraphics, mouseX, mouseY);
    }

    private void updateSideButtonLabels() {
        for (int i = 0; i < sideButtons.size(); i++) {
            sideButtons.get(i).setMessage(modeComponent(menu.sideMode(i)));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF11151B, 0xFF2A2419);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xAA0A0D10);
        guiGraphics.fill(x + 8, y + 18, x + imageWidth - 8, y + 104, 0xFF181D24);
        guiGraphics.fill(x + 9, y + 19, x + imageWidth - 9, y + 103, 0x332E7A55);
        guiGraphics.fill(x + 6, y + 108, x + imageWidth - 6, y + 192, 0x44181D24);

        drawBar(guiGraphics, x + BAR_X, y + INPUT_Y, BAR_W, BAR_H, menu.inputScaled(BAR_W), 0xFF1B2830, 0xFF46C1FF, 0xFFB8FFFF);
        drawBar(guiGraphics, x + BAR_X, y + OUTPUT_Y, BAR_W, BAR_H, menu.outputScaled(BAR_W), 0xFF2B2218, 0xFFFFB347, 0xFFFFF0A0);
        drawBar(guiGraphics, x + BAR_X, y + EFFICIENCY_Y, BAR_W, BAR_H, menu.efficiencyScaled(BAR_W), 0xFF1D2218, 0xFF75E878, 0xFFFFFFAA);
        drawBar(guiGraphics, x + BAR_X, y + MAINTENANCE_Y, BAR_W, BAR_H, menu.maintenancePercent() * BAR_W / 100, 0xFF2A1714,
                menu.maintenancePercent() < 50 ? 0xFFFF4C35 : 0xFF42E878, 0xFFFFFFAA);
        drawVerticalRatio(guiGraphics, x + RATIO_X, y + RATIO_Y);
        renderGearSlotFrame(guiGraphics, x, y);
        renderGearDurability(guiGraphics, x, y);
        renderStatusLight(guiGraphics, x, y);
    }

    private void renderGearSlotFrame(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x + GEAR_SLOT_X - 2, y + GEAR_SLOT_Y - 2, x + GEAR_SLOT_X + 18, y + GEAR_SLOT_Y + 18, 0xFF050608);
        guiGraphics.fill(x + GEAR_SLOT_X - 1, y + GEAR_SLOT_Y - 1, x + GEAR_SLOT_X + 17, y + GEAR_SLOT_Y + 17, 0xFF6F5A2A);
        guiGraphics.fill(x + GEAR_SLOT_X, y + GEAR_SLOT_Y, x + GEAR_SLOT_X + 16, y + GEAR_SLOT_Y + 16, 0xFF171A1E);
    }

    private void renderGearDurability(GuiGraphics guiGraphics, int x, int y) {
        int max = menu.gearMaxDurability();
        int fill = max <= 0 ? 0 : Math.max(0, Math.min(GEAR_DURABILITY_W, menu.gearDurability() * GEAR_DURABILITY_W / max));
        int color = max > 0 && menu.gearDurability() * 4 < max ? 0xFFFF4C35 : 0xFFFFB347;
        drawBar(guiGraphics, x + GEAR_DURABILITY_X, y + GEAR_DURABILITY_Y, GEAR_DURABILITY_W, 4, fill, 0xFF2A1714, color, 0xFFFFFFAA);
    }

    private void drawVerticalRatio(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 2, y - 2, x + 12, y + RATIO_H + 2, 0xFF06080C);
        guiGraphics.fill(x, y, x + 10, y + RATIO_H, 0xFF2B2B2B);
        int fill = menu.ratioScaled(RATIO_H);
        guiGraphics.fillGradient(x, y + RATIO_H - fill, x + 10, y + RATIO_H, 0xFFDAA520, 0xFFFFF0A0);
        guiGraphics.fill(x - 3, y + RATIO_H - fill - 1, x + 13, y + RATIO_H - fill + 1, 0xFFFFFFFF);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF06080C);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
            guiGraphics.fill(x, y, x + fill, y + 1, 0xAAFFFFFF);
        }
    }

    private void renderStatusLight(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.maintenancePercent() < 50 ? 0xFFFF3535 : menu.connected() ? 0xFF42E878 : 0xFFFFD34A;
        int cx = x + STATUS_X;
        int cy = y + STATUS_Y;
        guiGraphics.fill(cx - 8, cy - 8, cx + 8, cy + 8, 0x66555555);
        guiGraphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, color);
        guiGraphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Keep the industrial panel text-free; readable values are hover tooltips.
    }

    private void renderHoverInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) return;
        if (isHovering(BAR_X, INPUT_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.gearbox.input_rate", formatSu(menu.inputMilliSu()), menu.inputSources()), mouseX, mouseY);
        } else if (isHovering(BAR_X, OUTPUT_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.gearbox.output_rate", formatSu(menu.outputMilliSu())),
                    Component.translatable("gui.ultratech.low_stage.delivered", formatSu(menu.pushedMilliSu())),
                    Component.translatable(menu.connected() ? "gui.ultratech.gearbox.connected" : "gui.ultratech.gearbox.idle")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(BAR_X, EFFICIENCY_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.gearbox.efficiency", formatPercent(menu.efficiencyPermille())), mouseX, mouseY);
        } else if (isHovering(BAR_X, MAINTENANCE_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.maintenance", menu.maintenancePercent()), mouseX, mouseY);
        } else if (isHovering(RATIO_X, RATIO_Y, 14, RATIO_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.gearbox.gear_ratio", formatRatio(menu.gearRatioHundredths())), mouseX, mouseY);
        } else if (isHovering(STATUS_X - 8, STATUS_Y - 8, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.missingGearGroup() ? "state.ultratech.gearbox.missing_gear_group" : menu.maintenancePercent() < 50 ? "state.ultratech.maintenance_low" : menu.connected() ? "state.ultratech.connected" : "state.ultratech.unconnected"), mouseX, mouseY);
        } else if (isHovering(GEAR_DURABILITY_X, GEAR_DURABILITY_Y, GEAR_DURABILITY_W, 6, mouseX, mouseY)
                || isHovering(GEAR_SLOT_X, GEAR_SLOT_Y, 16, 16, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.gearbox.gear_group_slot"),
                    Component.translatable("gui.ultratech.gearbox.gear_group_durability", menu.gearDurability(), menu.gearMaxDurability())
            ), Optional.empty(), mouseX, mouseY);
        } else {
            for (int i = 0; i < sideButtons.size(); i++) {
                Button button = sideButtons.get(i);
                if (button.isHoveredOrFocused()) {
                    guiGraphics.renderTooltip(font, List.of(
                            Component.translatable("gui.ultratech.gearbox.side", directionName(Direction.values()[i])),
                            Component.translatable(modeKey(menu.sideMode(i)))
                    ), Optional.empty(), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    private static Component modeComponent(int mode) {
        return Component.literal(switch (mode) {
            case MechanicalGearboxBlockEntity.MODE_INPUT -> "I";
            case MechanicalGearboxBlockEntity.MODE_OUTPUT -> "O";
            case MechanicalGearboxBlockEntity.MODE_DISABLED -> "X";
            default -> "B";
        });
    }

    private static String modeKey(int mode) {
        return switch (mode) {
            case MechanicalGearboxBlockEntity.MODE_INPUT -> "gui.ultratech.gearbox.mode.input";
            case MechanicalGearboxBlockEntity.MODE_OUTPUT -> "gui.ultratech.gearbox.mode.output";
            case MechanicalGearboxBlockEntity.MODE_DISABLED -> "gui.ultratech.gearbox.mode.disabled";
            default -> "gui.ultratech.gearbox.mode.both";
        };
    }

    private static Component directionName(Direction direction) {
        return Component.translatable("direction.ultratech." + direction.getName());
    }

    private static String formatSu(int milliSu) {
        return String.format(Locale.ROOT, "%.2f", milliSu / 1000.0D);
    }

    private static String formatPercent(int permille) {
        return String.format(Locale.ROOT, "%.1f%%", permille / 10.0D);
    }

    private static String formatRatio(int hundredths) {
        return String.format(Locale.ROOT, "%.2f", hundredths / 100.0D);
    }
}
