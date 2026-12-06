package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.content.WirelessPowerComponent;
import com.halfsword.ultratech.menu.WirelessPowerMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.network.ServerboundWirelessEnergyReceiverPacket;
import com.halfsword.ultratech.network.ServerboundWirelessEnergyRequestPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;
import java.util.Optional;

public class WirelessPowerScreen extends AbstractContainerScreen<WirelessPowerMenu> {
    private static final int BAR_X = 22;
    private static final int BAR_Y = 24;
    private static final int BAR_W = 132;
    private static final int BAR_H = 10;
    private static final int REQUEST_BUTTON_Y = 132;

    public WirelessPowerScreen(WirelessPowerMenu menu, Inventory playerInventory, Component title) {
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
        if (menu.component() == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL) {
            addRequestButton(18, REQUEST_BUTTON_Y, "-10K", -10_000);
            addRequestButton(54, REQUEST_BUTTON_Y, "-1K", -1_000);
            addRequestButton(90, REQUEST_BUTTON_Y, "+1K", 1_000);
            addRequestButton(126, REQUEST_BUTTON_Y, "+10K", 10_000);
        } else if (menu.component().isEnergyReceiver()) {
            addReceiverButton(18, REQUEST_BUTTON_Y, 68, "gui.ultratech.wireless_energy.receiver.priority_button", ServerboundWirelessEnergyReceiverPacket.CYCLE_PRIORITY);
            addReceiverButton(94, REQUEST_BUTTON_Y, 64, "gui.ultratech.wireless_energy.receiver.standby_button", ServerboundWirelessEnergyReceiverPacket.TOGGLE_STANDBY);
        }
    }

    private void addRequestButton(int x, int y, String label, long delta) {
        addRenderableWidget(Button.builder(Component.literal(label), button ->
                        ModNetwork.CHANNEL.sendToServer(new ServerboundWirelessEnergyRequestPacket(menu.blockPos(), delta)))
                .bounds(leftPos + x, topPos + y, 32, 16)
                .build());
    }

    private void addReceiverButton(int x, int y, int width, String key, int action) {
        addRenderableWidget(Button.builder(Component.translatable(key), button ->
                        ModNetwork.CHANNEL.sendToServer(new ServerboundWirelessEnergyReceiverPacket(menu.blockPos(), action)))
                .bounds(leftPos + x, topPos + y, width, 16)
                .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderInfo(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        guiGraphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF070A12, 0xFF17223A);
        guiGraphics.fill(x + 5, y + 5, x + imageWidth - 5, y + imageHeight - 5, 0xDD0A1020);
        guiGraphics.fill(x + 10, y + 18, x + 166, y + 76, 0xFF10182A);
        if (menu.component().isEnergyNetworkTerminal()) {
            drawEnergyNetwork(guiGraphics, x, y);
        } else {
            drawBar(guiGraphics, x + BAR_X, y + BAR_Y, BAR_W, BAR_H, menu.energyScaled(BAR_W));
            drawTopology(guiGraphics, x, y);
        }
        if (menu.component().id().equals("card_reader")) {
            guiGraphics.fill(x + 79, y + 35, x + 98, y + 54, 0xFF05080D);
            guiGraphics.fill(x + 80, y + 36, x + 97, y + 53, menu.hasCard() ? 0xFF38D7FF : 0xFF263244);
        }
    }

    private void drawEnergyNetwork(GuiGraphics g, int x, int y) {
        drawHeader(g, x + 14, y + 21, "gui.ultratech.wireless_energy.title");
        if (menu.component() == WirelessPowerComponent.ENERGY_REQUEST_TERMINAL) {
            drawRequestTerminal(g, x, y);
        } else if (menu.component() == WirelessPowerComponent.POWER_BROADCAST_TERMINAL) {
            drawBroadcastTerminal(g, x, y);
        } else if (menu.component() == WirelessPowerComponent.POWER_NETWORK_INPUT_TERMINAL) {
            drawInputTerminal(g, x, y);
        } else if (menu.component().isEnergyReceiver()) {
            drawReceiverTerminal(g, x, y);
        }
    }

    private void drawRequestTerminal(GuiGraphics g, int x, int y) {
        drawBar(g, x + 22, y + 42, 132, 8, menu.allocationScaled(132));
        row(g, x + 18, y + 58, "gui.ultratech.wireless_energy.request.target", menu.targetRequestDisplay() + "FE", 0xFF38D7FF);
        row(g, x + 18, y + 70, "gui.ultratech.wireless_energy.request.accepted", menu.acceptedRequestDisplay() + "FE", 0xFF57D36A);
        row(g, x + 18, y + 82, "gui.ultratech.wireless_energy.request.allocated", menu.allocatedDisplay() + "FE", 0xFFFFD36A);
        row(g, x + 18, y + 94, "gui.ultratech.wireless_energy.request.compute_cost", menu.computeCostDisplay(), 0xFFB865FF);
        drawHint(g, x + 18, y + 112, "gui.ultratech.wireless_energy.request.buttons");
    }

    private void drawBroadcastTerminal(GuiGraphics g, int x, int y) {
        drawBar(g, x + 22, y + 42, 132, 8, menu.broadcastScaled(132));
        row(g, x + 18, y + 58, "gui.ultratech.wireless_energy.broadcast.total", menu.totalRequestedDisplay() + "FE", 0xFF38D7FF);
        row(g, x + 18, y + 70, "gui.ultratech.wireless_energy.broadcast.amplified", menu.amplifiedDisplay() + "FE", 0xFF57D36A);
        row(g, x + 18, y + 82, "gui.ultratech.wireless_energy.broadcast.efficiency", String.format(java.util.Locale.ROOT, "%.2f%%", menu.efficiencyBps() / 100.0D), 0xFFFFD36A);
        row(g, x + 18, y + 94, "gui.ultratech.wireless_energy.broadcast.active", Integer.toString(menu.activeRequestCount()), 0xFFB865FF);
        drawHint(g, x + 18, y + 112, "gui.ultratech.wireless_energy.broadcast.flow");
    }

    private void drawInputTerminal(GuiGraphics g, int x, int y) {
        drawBar(g, x + 22, y + 42, 132, 8, menu.broadcastScaled(132));
        row(g, x + 18, y + 58, "gui.ultratech.wireless_energy.input.grid_request", menu.gridRequestDisplay() + "FE", 0xFF38D7FF);
        row(g, x + 18, y + 70, "gui.ultratech.wireless_energy.input.received", menu.inputReceivedDisplay() + "FE", 0xFF57D36A);
        row(g, x + 18, y + 82, "gui.ultratech.wireless_energy.input.broadcast", menu.amplifiedDisplay() + "FE", 0xFFFFD36A);
        row(g, x + 18, y + 94, "gui.ultratech.wireless_energy.input.active", Integer.toString(menu.activeRequestCount()), 0xFFB865FF);
        drawHint(g, x + 18, y + 112, "gui.ultratech.wireless_energy.input.flow");
    }

    private void drawReceiverTerminal(GuiGraphics g, int x, int y) {
        drawBar(g, x + 22, y + 42, 132, 8, menu.receiverCacheScaled(132));
        row(g, x + 18, y + 58, "gui.ultratech.wireless_energy.receiver.cache", menu.energy() + "/" + menu.maxEnergy() + "FE", 0xFF38D7FF);
        row(g, x + 18, y + 70, "gui.ultratech.wireless_energy.receiver.rate", menu.lastOutput() + "/" + menu.transfer() + "FE/t", 0xFF57D36A);
        row(g, x + 18, y + 82, "gui.ultratech.wireless_energy.receiver.priority", Component.translatable(menu.receiverPriorityKey()).getString(), 0xFFFFD36A);
        row(g, x + 18, y + 94, "gui.ultratech.wireless_energy.receiver.link", receiverLinkText().getString(), menu.receiverConnected() ? 0xFF57D36A : 0xFFE01818);
        row(g, x + 18, y + 106, "gui.ultratech.wireless_energy.receiver.total", menu.cumulativeReceivedDisplay() + "FE", 0xFFB865FF);
        drawHint(g, x + 18, y + 120, "gui.ultratech.wireless_energy.receiver.nodes", Integer.toString(menu.receiverCount()));
    }

    private void drawHeader(GuiGraphics g, int x, int y, String key) {
        g.drawString(font, Component.translatable(key), x, y, 0xFFEAF2FF, false);
    }

    private void row(GuiGraphics g, int x, int y, String labelKey, String value, int color) {
        drawFit(g, Component.translatable(labelKey), x, y, 72, 0xFF9BB8C8);
        String text = trimToWidth(value, 70);
        g.drawString(font, text, x + 136 - font.width(text), y, color, false);
    }

    private void drawHint(GuiGraphics g, int x, int y, String key) {
        drawFit(g, Component.translatable(key), x, y, 140, 0xFF6F8798);
    }

    private void drawHint(GuiGraphics g, int x, int y, String key, String value) {
        drawFit(g, Component.translatable(key, value), x, y, 140, 0xFF6F8798);
    }

    private Component receiverLinkText() {
        if (menu.receiverStandby()) {
            return Component.translatable("gui.ultratech.wireless_energy.receiver.status.standby");
        }
        return Component.translatable(menu.receiverConnected()
                ? "gui.ultratech.wireless_energy.receiver.status.online"
                : "gui.ultratech.wireless_energy.receiver.status.offline");
    }

    private void drawFit(GuiGraphics g, Component text, int x, int y, int width, int color) {
        String value = trimToWidth(text.getString(), width);
        g.drawString(font, value, x, y, color, false);
    }

    private String trimToWidth(String value, int width) {
        if (font.width(value) <= width) {
            return value;
        }
        return font.plainSubstrByWidth(value, Math.max(0, width - font.width("..."))) + "...";
    }

    private void drawBar(GuiGraphics guiGraphics, int x, int y, int w, int h, int fill) {
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF02050A);
        guiGraphics.fill(x, y, x + w, y + h, 0xFF1A2436);
        if (fill > 0) guiGraphics.fillGradient(x, y, x + fill, y + h, 0xFF38D7FF, 0xFFB865FF);
    }

    private void drawTopology(GuiGraphics guiGraphics, int x, int y) {
        int cx = x + 88;
        int cy = y + 55;
        guiGraphics.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFFB8FFFF);
        guiGraphics.fill(cx - 48, cy, cx + 48, cy + 1, 0x6638D7FF);
        guiGraphics.fill(cx, cy - 14, cx + 1, cy + 14, 0x66B865FF);
        guiGraphics.fill(cx - 52, cy - 4, cx - 44, cy + 4, 0xFF38D7FF);
        guiGraphics.fill(cx + 44, cy - 4, cx + 52, cy + 4, 0xFFB865FF);
        guiGraphics.fill(cx - 4, cy - 18, cx + 4, cy - 10, 0xFF57D36A);
        guiGraphics.fill(cx - 4, cy + 10, cx + 4, cy + 18, 0xFFFFD36A);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Keep the network panel visual-only; detailed values are available from hover tooltips.
    }

    private void renderInfo(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            if (menu.component().isEnergyNetworkTerminal()) {
                guiGraphics.renderTooltip(font, List.of(
                        Component.translatable("gui.ultratech.wireless_energy.tooltip.total", menu.totalRequestedDisplay()),
                        Component.translatable("gui.ultratech.wireless_energy.tooltip.amplified", menu.amplifiedDisplay()),
                        Component.translatable("gui.ultratech.wireless_energy.tooltip.input", menu.gridRequestDisplay()),
                        Component.translatable("gui.ultratech.wireless_energy.tooltip.received", menu.inputReceivedDisplay()),
                        Component.translatable("gui.ultratech.wireless_energy.tooltip.receiver_cache", menu.energy(), menu.maxEnergy())
                ), Optional.empty(), mouseX, mouseY);
            } else {
                guiGraphics.renderTooltip(font, Component.translatable("gui.ultratech.wireless_power.energy", menu.energy(), menu.maxEnergy()), mouseX, mouseY);
            }
        } else if (isHovering(10, 18, 156, 58, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.wireless_power.topology", Component.translatable("block.ultratech." + menu.component().id())),
                    Component.translatable("gui.ultratech.wireless_power.card_total", menu.cardTotalConsumed()),
                    Component.translatable("gui.ultratech.wireless_power.card_peak", menu.cardPeakPower()),
                    Component.translatable("gui.ultratech.wireless_power.card_devices", menu.cardConnectedDevices())
            ), Optional.empty(), mouseX, mouseY);
        }
    }
}
