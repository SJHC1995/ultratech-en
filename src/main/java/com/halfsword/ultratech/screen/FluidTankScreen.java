package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blockentity.SideModeBlockEntity;
import com.halfsword.ultratech.menu.FluidTankMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FluidTankScreen extends AbstractContainerScreen<FluidTankMenu> {
    private static final int TANK_X = 72;
    private static final int TANK_Y = 22;
    private static final int TANK_W = 32;
    private static final int TANK_H = 58;
    private static final int INPUT_X = 16;
    private static final int INPUT_Y = 32;
    private static final int OUTPUT_X = 128;
    private static final int OUTPUT_Y = 32;
    private static final int RATE_W = 34;
    private static final int RATE_H = 7;
    private static final int STATUS_X = 154;
    private static final int STATUS_Y = 18;
    private final List<Button> sideButtons = new ArrayList<>();

    public FluidTankScreen(FluidTankMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 174;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 81;
    }

    @Override
    protected void init() {
        super.init();
        sideButtons.clear();
        int[][] positions = {
                {leftPos + 18, topPos + 55},
                {leftPos + 38, topPos + 55},
                {leftPos + 18, topPos + 72},
                {leftPos + 38, topPos + 72},
                {leftPos + 120, topPos + 55},
                {leftPos + 140, topPos + 55}
        };
        for (Direction direction : Direction.values()) {
            int index = direction.ordinal();
            Button button = Button.builder(modeComponent(menu.sideMode(index)), ignored -> sendButton(index))
                    .bounds(positions[index][0], positions[index][1], 17, 14)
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
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF111821, 0xFF202B35);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xCC070A0E);
        guiGraphics.fill(x + 8, y + 18, x + 168, y + 88, 0xFF151B22);
        guiGraphics.fill(x + 10, y + 20, x + 166, y + 86, 0x66242F3A);
        drawGlassTank(guiGraphics, x + TANK_X, y + TANK_Y);
        drawRateBar(guiGraphics, x + INPUT_X, y + INPUT_Y, menu.rateScaled(RATE_W, menu.inputRate()), 0xFF122A22, 0xFF42E878);
        drawRateBar(guiGraphics, x + OUTPUT_X, y + OUTPUT_Y, menu.rateScaled(RATE_W, menu.outputRate()), 0xFF132331, 0xFF46C1FF);
        renderStatus(guiGraphics, x, y);
    }

    private void drawGlassTank(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 3, y - 3, x + TANK_W + 3, y + TANK_H + 3, 0xFF05080C);
        guiGraphics.fill(x - 2, y - 2, x + TANK_W + 2, y + TANK_H + 2, 0xFF52616D);
        guiGraphics.fill(x, y, x + TANK_W, y + TANK_H, 0xFF0B1218);
        int fill = menu.tankScaled(TANK_H);
        if (fill > 0) {
            int color = fluidColor(menu.fluidStack());
            int light = 0xFFB8FFFF;
            guiGraphics.fillGradient(x + 2, y + TANK_H - fill, x + TANK_W - 2, y + TANK_H - 2, color, light);
            guiGraphics.fill(x + 2, y + TANK_H - fill, x + TANK_W - 2, y + TANK_H - fill + 1, 0xCCFFFFFF);
        }
        guiGraphics.fill(x + 2, y + 2, x + 5, y + TANK_H - 2, 0x55FFFFFF);
        guiGraphics.fill(x + TANK_W - 5, y + 2, x + TANK_W - 3, y + TANK_H - 2, 0x33000000);
        for (int mark = 10; mark < TANK_H; mark += 10) {
            guiGraphics.fill(x + TANK_W - 8, y + mark, x + TANK_W - 3, y + mark + 1, 0x88D6E8FF);
        }
    }

    private void drawRateBar(GuiGraphics guiGraphics, int x, int y, int fill, int back, int color) {
        guiGraphics.fill(x - 1, y - 1, x + RATE_W + 1, y + RATE_H + 1, 0xFF05080C);
        guiGraphics.fill(x, y, x + RATE_W, y + RATE_H, back);
        if (fill > 0) {
            guiGraphics.fillGradient(x, y, x + fill, y + RATE_H, color, 0xFFFFFFFF);
        }
    }

    private void renderStatus(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.amount() <= 0 ? 0xFF6A7480 : menu.outputRate() > 0 ? 0xFF46C1FF : menu.inputRate() > 0 ? 0xFF42E878 : 0xFFFFD34A;
        int cx = x + STATUS_X;
        int cy = y + STATUS_Y;
        guiGraphics.fill(cx - 7, cy - 7, cx + 7, cy + 7, 0x66555555);
        guiGraphics.fill(cx - 4, cy - 4, cx + 4, cy + 4, color);
        guiGraphics.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Thermal-style clean panel: values are exposed by hover tooltips and side buttons.
    }

    private void renderHoverInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isHovering(TANK_X, TANK_Y, TANK_W, TANK_H, mouseX, mouseY)) {
            FluidStack stack = menu.fluidStack();
            guiGraphics.renderTooltip(font, List.of(
                    stack.isEmpty() ? Component.translatable("gui.ultratech.fluid_tank.empty") : stack.getDisplayName(),
                    Component.translatable("gui.ultratech.fluid_tank.amount", menu.amount(), menu.capacity()),
                    Component.translatable("gui.ultratech.fluid_tank.transfer", menu.transferRate())
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(INPUT_X, INPUT_Y, RATE_W, RATE_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.fluid_tank.input", menu.inputRate()), mouseX, mouseY);
        } else if (isHovering(OUTPUT_X, OUTPUT_Y, RATE_W, RATE_H, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.fluid_tank.output", menu.outputRate()), mouseX, mouseY);
        } else if (isHovering(STATUS_X - 7, STATUS_Y - 7, 14, 14, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, Component.translatable(menu.amount() <= 0 ? "gui.ultratech.fluid_tank.empty" : "gui.ultratech.fluid_tank.online"), mouseX, mouseY);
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
            case SideModeBlockEntity.MODE_INPUT -> "I";
            case SideModeBlockEntity.MODE_OUTPUT -> "O";
            case SideModeBlockEntity.MODE_DISABLED -> "X";
            default -> "B";
        });
    }

    private static String modeKey(int mode) {
        return switch (mode) {
            case SideModeBlockEntity.MODE_INPUT -> "side_mode.ultratech.input";
            case SideModeBlockEntity.MODE_OUTPUT -> "side_mode.ultratech.output";
            case SideModeBlockEntity.MODE_DISABLED -> "side_mode.ultratech.disabled";
            default -> "side_mode.ultratech.both";
        };
    }

    private static int fluidColor(FluidStack stack) {
        if (stack.isEmpty()) {
            return 0xFF2468FF;
        }
        String path = net.minecraftforge.registries.ForgeRegistries.FLUIDS.getKey(stack.getFluid()).getPath();
        int hash = path.hashCode();
        int r = 70 + Math.abs(hash & 0x7F);
        int g = 80 + Math.abs((hash >> 8) & 0x7F);
        int b = 110 + Math.abs((hash >> 16) & 0x7F);
        return 0xFF000000 | (Math.min(235, r) << 16) | (Math.min(235, g) << 8) | Math.min(255, b);
    }
}
