package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blockentity.AdvancedKineticBufferBlockEntity;
import com.halfsword.ultratech.menu.AdvancedKineticBufferMenu;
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

public class AdvancedKineticBufferScreen extends AbstractContainerScreen<AdvancedKineticBufferMenu> {
    private static final int STORE_X = 20;
    private static final int STORE_Y = 26;
    private static final int BAR_W = 118;
    private static final int BAR_H = 10;
    private static final int INPUT_Y = 48;
    private static final int OUTPUT_Y = 64;
    private static final int STATUS_X = 154;
    private static final int STATUS_Y = 42;
    private final List<Button> sideButtons = new ArrayList<>();

    public AdvancedKineticBufferScreen(AdvancedKineticBufferMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 9;
        inventoryLabelY = 81;
    }

    @Override
    protected void init() {
        super.init();
        sideButtons.clear();
        int startX = leftPos + 26;
        int startY = topPos + 82;
        for (Direction direction : Direction.values()) {
            int index = direction.ordinal();
            Button button = Button.builder(modeComponent(menu.sideMode(index)), ignored -> sendButton(index))
                    .bounds(startX + index * 18, startY, 16, 14)
                    .build();
            sideButtons.add(button);
            addRenderableWidget(button);
        }
    }

    private void sendButton(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        updateSideButtons();
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderHoverInfo(guiGraphics, mouseX, mouseY);
    }

    private void updateSideButtons() {
        for (int i = 0; i < sideButtons.size(); i++) {
            sideButtons.get(i).setMessage(modeComponent(menu.sideMode(i)));
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF11151B, 0xFF252018);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xAA080A0C);
        guiGraphics.fill(x + 8, y + 18, x + 168, y + 100, 0xFF181D24);
        drawBar(guiGraphics, x + STORE_X, y + STORE_Y, BAR_W, BAR_H, menu.storedScaled(BAR_W), 0xFF1B1F26, 0xFFFF9B25, 0xFFFFFFAA);
        drawBar(guiGraphics, x + STORE_X, y + INPUT_Y, BAR_W, 8, menu.rateScaled(BAR_W, menu.inputMilliSu()), 0xFF13251D, 0xFF42E878, 0xFFFFFFAA);
        drawBar(guiGraphics, x + STORE_X, y + OUTPUT_Y, BAR_W, 8, menu.rateScaled(BAR_W, menu.outputMilliSu()), 0xFF172231, 0xFF46C1FF, 0xFFB8FFFF);
        renderStatus(guiGraphics, x, y);
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill, int back, int start, int end) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF06080C);
        guiGraphics.fill(x, y, x + w, y + h, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + h, start, end);
            guiGraphics.fill(x, y, x + fill, y + 1, 0xAAFFFFFF);
        }
    }

    private void renderStatus(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.full() ? 0xFFFFD34A : menu.outputMilliSu() > 0 ? 0xFF46C1FF : menu.inputMilliSu() > 0 ? 0xFF42E878 : 0xFF6A7480;
        int cx = x + STATUS_X;
        int cy = y + STATUS_Y;
        guiGraphics.fill(cx - 8, cy - 8, cx + 8, cy + 8, 0x66555555);
        guiGraphics.fill(cx - 5, cy - 5, cx + 5, cy + 5, color);
        guiGraphics.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // No static labels on panel; hover tooltips provide all values.
    }

    private void renderHoverInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(STORE_X, STORE_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.buffer.stored", menu.storedSu(), menu.capacitySu()), mouseX, mouseY);
        } else if (isHovering(STORE_X, INPUT_Y, BAR_W, 8, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.buffer.input", formatSu(menu.inputMilliSu())), mouseX, mouseY);
        } else if (isHovering(STORE_X, OUTPUT_Y, BAR_W, 8, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.buffer.output", formatSu(menu.outputMilliSu())), mouseX, mouseY);
        } else {
            for (int i = 0; i < sideButtons.size(); i++) {
                if (sideButtons.get(i).isHoveredOrFocused()) {
                    guiGraphics.renderTooltip(font, List.of(
                            Component.translatable("gui.ultratech.gearbox.side", Component.translatable("direction.ultratech." + Direction.values()[i].getName())),
                            Component.translatable(modeKey(menu.sideMode(i)))
                    ), Optional.empty(), mouseX, mouseY);
                    return;
                }
            }
        }
    }

    private static Component modeComponent(int mode) {
        return Component.literal(switch (mode) {
            case AdvancedKineticBufferBlockEntity.MODE_INPUT -> "I";
            case AdvancedKineticBufferBlockEntity.MODE_OUTPUT -> "O";
            case AdvancedKineticBufferBlockEntity.MODE_DISABLED -> "X";
            default -> "B";
        });
    }

    private static String modeKey(int mode) {
        return switch (mode) {
            case AdvancedKineticBufferBlockEntity.MODE_INPUT -> "gui.ultratech.gearbox.mode.input";
            case AdvancedKineticBufferBlockEntity.MODE_OUTPUT -> "gui.ultratech.gearbox.mode.output";
            case AdvancedKineticBufferBlockEntity.MODE_DISABLED -> "gui.ultratech.gearbox.mode.disabled";
            default -> "gui.ultratech.gearbox.mode.both";
        };
    }

    private static String formatSu(int milliSu) {
        return String.format(Locale.ROOT, "%.2f", milliSu / 1000.0D);
    }
}
