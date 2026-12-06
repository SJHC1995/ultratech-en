package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.StarChartMarkerStore;
import com.halfsword.ultratech.menu.StarChartMarkerTerminalMenu;
import com.halfsword.ultratech.network.ModNetwork;
import com.halfsword.ultratech.network.ServerboundStarChartMarkerPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class StarChartMarkerTerminalScreen extends AbstractContainerScreen<StarChartMarkerTerminalMenu> {
    private static final int LIST_X = 14;
    private static final int LIST_Y = 28;
    private static final int LIST_W = 102;
    private static final int ROW_H = 14;
    private static final int DETAILS_X = 132;
    private static final int DETAILS_Y = 28;
    private static final int DETAILS_W = 174;
    private String selectedBody = "earth";
    private int selectedSlot;
    private String selectedColor = "white";
    private EditBox markerText;
    private final List<String> visibleBodies = new ArrayList<>();

    public StarChartMarkerTerminalScreen(StarChartMarkerTerminalMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 320;
        imageHeight = 210;
        titleLabelX = 10;
        titleLabelY = 8;
        inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        refreshVisibleBodies();
        if (!visibleBodies.contains(selectedBody)) {
            selectedBody = visibleBodies.isEmpty() ? "earth" : visibleBodies.get(0);
        }
        markerText = new EditBox(font, leftPos + DETAILS_X + 10, topPos + DETAILS_Y + 62, DETAILS_W - 20, 18,
                Component.translatable("gui.ultratech.star_chart_marker.input"));
        markerText.setMaxLength(StarChartMarkerStore.MAX_TEXT_LENGTH);
        addRenderableWidget(markerText);
        addSlotButtons();
        addColorButtons();
        addRenderableWidget(Button.builder(Component.translatable("gui.ultratech.star_chart_marker.save"), button -> saveMarker())
                .bounds(leftPos + DETAILS_X + 10, topPos + DETAILS_Y + 134, 74, 18)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("gui.ultratech.star_chart_marker.clear"), button -> clearMarker())
                .bounds(leftPos + DETAILS_X + 92, topPos + DETAILS_Y + 134, 74, 18)
                .build());
        loadSelectedMarker();
    }

    private void addSlotButtons() {
        for (int slot = 0; slot < StarChartMarkerStore.MAX_MARKERS_PER_BODY; slot++) {
            int markerSlot = slot;
            addRenderableWidget(Button.builder(Component.translatable("gui.ultratech.star_chart_marker.slot", slot + 1), button -> {
                        selectedSlot = markerSlot;
                        loadSelectedMarker();
                    })
                    .bounds(leftPos + DETAILS_X + 10 + slot * 54, topPos + DETAILS_Y + 36, 48, 16)
                    .build());
        }
    }

    private void addColorButtons() {
        for (int i = 0; i < StarChartMarkerStore.COLORS.length; i++) {
            String color = StarChartMarkerStore.COLORS[i];
            addRenderableWidget(Button.builder(Component.translatable("gui.ultratech.star_chart_marker.color." + color), button -> selectedColor = color)
                    .bounds(leftPos + DETAILS_X + 10 + (i % 3) * 54, topPos + DETAILS_Y + 92 + (i / 3) * 20, 48, 16)
                    .build());
        }
    }

    private void refreshVisibleBodies() {
        visibleBodies.clear();
        visibleBodies.add("earth");
        for (SpaceBody body : SpaceBody.IMPLEMENTED) {
            if (menu.explored(body.chartBody())) {
                visibleBodies.add(body.chartBody());
            }
        }
    }

    private void loadSelectedMarker() {
        CompoundTag marker = StarChartMarkerStore.markerAt(menu.markers(), selectedBody, selectedSlot);
        markerText.setValue(marker.getString("text"));
        selectedColor = marker.contains("color") ? marker.getString("color") : "white";
        if (!StarChartMarkerStore.validColor(selectedColor)) {
            selectedColor = "white";
        }
    }

    private void saveMarker() {
        String text = markerText.getValue();
        menu.updateLocalMarker(selectedBody, selectedSlot, text, selectedColor);
        ModNetwork.CHANNEL.sendToServer(new ServerboundStarChartMarkerPacket(menu.pos(), selectedBody, selectedSlot, text, selectedColor));
    }

    private void clearMarker() {
        markerText.setValue("");
        menu.updateLocalMarker(selectedBody, selectedSlot, "", selectedColor);
        ModNetwork.CHANNEL.sendToServer(new ServerboundStarChartMarkerPacket(menu.pos(), selectedBody, selectedSlot, "", selectedColor));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF070A0F);
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xFF1B222B);
        g.fill(x + 8, y + 20, x + 122, y + imageHeight - 10, 0xFF0B1118);
        g.fill(x + 126, y + 20, x + imageWidth - 8, y + imageHeight - 10, 0xFF101821);
        g.drawString(font, Component.translatable("gui.ultratech.star_chart_marker.targets"), x + LIST_X, y + 18, 0xFF8FDFFF, false);
        g.drawString(font, Component.translatable("gui.ultratech.star_chart_marker.details"), x + DETAILS_X, y + 18, 0xFF8FDFFF, false);
        drawBodyList(g, x, y);
        drawDetails(g, x, y);
    }

    private void drawBodyList(GuiGraphics g, int x, int y) {
        for (int i = 0; i < visibleBodies.size(); i++) {
            String body = visibleBodies.get(i);
            int rowY = y + LIST_Y + i * ROW_H;
            boolean selected = body.equals(selectedBody);
            g.fill(x + LIST_X, rowY, x + LIST_X + LIST_W, rowY + ROW_H - 2, selected ? 0xFF11324A : 0xFF17212C);
            int dot = markerDot(body);
            g.fill(x + LIST_X + 4, rowY + 4, x + LIST_X + 8, rowY + 8, dot);
            drawFit(g, bodyName(body), x + LIST_X + 12, rowY + 3, LIST_W - 16, selected ? 0xFFEAF2FF : 0xFFB9C7D5);
        }
    }

    private void drawDetails(GuiGraphics g, int x, int y) {
        drawFit(g, bodyName(selectedBody), x + DETAILS_X + 10, y + DETAILS_Y + 8, DETAILS_W - 20, 0xFFFFD36A);
        for (int slot = 0; slot < StarChartMarkerStore.MAX_MARKERS_PER_BODY; slot++) {
            CompoundTag marker = StarChartMarkerStore.markerAt(menu.markers(), selectedBody, slot);
            int color = marker.contains("color") ? StarChartMarkerStore.colorArgb(marker.getString("color")) : 0xFF44515F;
            int px = x + DETAILS_X + 10 + slot * 54;
            int py = y + DETAILS_Y + 26;
            g.fill(px, py, px + 48, py + 5, slot == selectedSlot ? 0xFFEAF2FF : 0xFF05070C);
            g.fill(px + 1, py + 1, px + 47, py + 4, color);
        }
        g.drawString(font, Component.translatable("gui.ultratech.star_chart_marker.text"), x + DETAILS_X + 10, y + DETAILS_Y + 53, 0xFF9BB8C8, false);
        g.drawString(font, Component.translatable("gui.ultratech.star_chart_marker.color"), x + DETAILS_X + 10, y + DETAILS_Y + 83, 0xFF9BB8C8, false);
        g.fill(x + DETAILS_X + 128, y + DETAILS_Y + 82, x + DETAILS_X + 160, y + DETAILS_Y + 88, StarChartMarkerStore.colorArgb(selectedColor));
        drawMarkerPreview(g, x + DETAILS_X + 10, y + DETAILS_Y + 160, DETAILS_W - 20);
    }

    private void drawMarkerPreview(GuiGraphics g, int x, int y, int width) {
        g.fill(x, y, x + width, y + 30, 0xFF060A10);
        for (int slot = 0; slot < StarChartMarkerStore.MAX_MARKERS_PER_BODY; slot++) {
            CompoundTag marker = StarChartMarkerStore.markerAt(menu.markers(), selectedBody, slot);
            String text = marker.getString("text");
            int color = marker.contains("color") ? StarChartMarkerStore.colorArgb(marker.getString("color")) : 0xFF6F7A86;
            int rowY = y + 4 + slot * 8;
            g.fill(x + 4, rowY + 2, x + 8, rowY + 5, color);
            drawFit(g, text.isBlank() ? Component.translatable("gui.ultratech.star_chart_marker.empty") : Component.literal(text),
                    x + 12, rowY, width - 16, 0xFFDDEBFF);
        }
    }

    private int markerDot(String body) {
        for (int slot = 0; slot < StarChartMarkerStore.MAX_MARKERS_PER_BODY; slot++) {
            CompoundTag marker = StarChartMarkerStore.markerAt(menu.markers(), body, slot);
            if (marker.contains("text")) {
                return StarChartMarkerStore.colorArgb(marker.getString("color"));
            }
        }
        return 0xFF44515F;
    }

    private Component bodyName(String body) {
        if ("earth".equals(body)) {
            return Component.translatable("gui.ultratech.advanced_star_chart.earth");
        }
        return Component.translatable(SpaceBody.byChartBody(body).nameKey());
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFEAF2FF, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int localX = (int) mouseX - leftPos;
        int localY = (int) mouseY - topPos;
        for (int i = 0; i < visibleBodies.size(); i++) {
            if (inside(localX, localY, LIST_X, LIST_Y + i * ROW_H, LIST_W, ROW_H - 2)) {
                selectedBody = visibleBodies.get(i);
                selectedSlot = 0;
                loadSelectedMarker();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drawFit(GuiGraphics g, Component component, int x, int y, int width, int color) {
        String text = component.getString();
        if (font.width(text) > width) {
            text = font.plainSubstrByWidth(text, Math.max(0, width - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), x, y, color, false);
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }
}
