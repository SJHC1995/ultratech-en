package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.compat.jei.UltraTechJeiPlugin;
import com.halfsword.ultratech.menu.BasicCrusherMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;

import java.util.List;
import java.util.Optional;

public class BasicCrusherScreen extends AbstractContainerScreen<BasicCrusherMenu> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(UltraTech.MODID, "textures/gui/basic_crusher.png");
    private static final int PROGRESS_X = 73;
    private static final int PROGRESS_Y = 49;
    private static final int PROGRESS_WIDTH = 28;
    private static final int PROGRESS_HEIGHT = 12;
    private static final int RECIPE_BOOK_X = 149;
    private static final int RECIPE_BOOK_Y = 35;
    private static final int RECIPE_BOOK_SIZE = 20;

    public BasicCrusherScreen(BasicCrusherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        imageWidth = 176;
        imageHeight = 166;
        titleLabelX = 12;
        titleLabelY = 10;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
        renderInfoTooltips(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        renderProgress(guiGraphics, x, y);
        renderFuel(guiGraphics, x, y);
        renderStatusLight(guiGraphics, x, y);
        renderRecipeBook(guiGraphics, x, y, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Text is intentionally kept out of the panel; status/details are exposed through icons and hover tooltips.
    }

    private void renderProgress(GuiGraphics guiGraphics, int x, int y) {
        int progress = menu.getProgressScaled();
        if (progress <= 0) {
            return;
        }

        int startX = x + PROGRESS_X;
        int startY = y + PROGRESS_Y;

        guiGraphics.fillGradient(startX, startY, startX + progress, startY + 12, 0xFFFFA43A, 0xFFFF5A21);
        guiGraphics.fill(startX, startY, startX + progress, startY + 1, 0xFFFFD08A);
        guiGraphics.fill(startX, startY + 11, startX + progress, startY + 12, 0xFF8E2E19);

        int arrowTip = Math.max(0, progress - 5);
        guiGraphics.fill(startX + arrowTip, startY + 3, startX + progress, startY + 9, 0xFFFFCF62);
    }

    private void renderFuel(GuiGraphics guiGraphics, int x, int y) {
        int burn = menu.getBurnScaled();
        if (burn <= 0) {
            return;
        }

        int flameX = x + 48;
        int flameY = y + 75 - burn;
        guiGraphics.fillGradient(flameX, flameY, flameX + 9, y + 75, 0xFFFFE86A, 0xFFFF5B1A);
        guiGraphics.fill(flameX + 3, flameY + 2, flameX + 7, y + 74, 0xFFFFFFAA);
    }

    private void renderStatusLight(GuiGraphics guiGraphics, int x, int y) {
        int color = menu.isBurning() ? 0xFF48E060 : 0xFF405063;
        int glow = menu.isBurning() ? 0x6648E060 : 0x33405063;
        guiGraphics.fill(x + 104, y + 16, x + 111, y + 23, glow);
        guiGraphics.fill(x + 106, y + 18, x + 110, y + 22, color);
        guiGraphics.fill(x + 107, y + 18, x + 109, y + 20, 0xFFFFFFFF);
    }

    private void renderRecipeBook(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        int bookX = x + RECIPE_BOOK_X;
        int bookY = y + RECIPE_BOOK_Y;
        boolean hovered = isHovering(RECIPE_BOOK_X, RECIPE_BOOK_Y, RECIPE_BOOK_SIZE, RECIPE_BOOK_SIZE, mouseX, mouseY);

        guiGraphics.fill(bookX, bookY, bookX + RECIPE_BOOK_SIZE, bookY + RECIPE_BOOK_SIZE, hovered ? 0xFF4D6A86 : 0xFF26384C);
        guiGraphics.fill(bookX + 1, bookY + 1, bookX + RECIPE_BOOK_SIZE - 1, bookY + RECIPE_BOOK_SIZE - 1, hovered ? 0xFF1B2838 : 0xFF101A26);
        guiGraphics.fill(bookX + 2, bookY + 2, bookX + RECIPE_BOOK_SIZE - 2, bookY + 3, hovered ? 0xFFFFD06A : 0xFF7F93A8);
        guiGraphics.renderItem(Items.KNOWLEDGE_BOOK.getDefaultInstance(), bookX + 2, bookY + 2);
    }

    private void renderInfoTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }
        if (isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_WIDTH, PROGRESS_HEIGHT, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.basic_crusher.progress", menu.getProgressPercent()),
                    Component.translatable("gui.ultratech.basic_crusher.progress_time", menu.getElapsedSeconds(), menu.getTotalSeconds()),
                    Component.translatable("gui.ultratech.basic_crusher.jei_hint")
            ), Optional.empty(), mouseX, mouseY);
        } else if (isHovering(47, 61, 12, 15, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font,
                    Component.translatable("gui.ultratech.basic_crusher.fuel", menu.getBurnScaled()),
                    mouseX, mouseY);
        } else if (isHovering(104, 16, 10, 10, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font,
                    menu.isBurning()
                            ? Component.translatable("gui.ultratech.basic_crusher.tooltip_running")
                            : Component.translatable("gui.ultratech.basic_crusher.tooltip_idle"),
                    mouseX, mouseY);
        } else if (isHovering(RECIPE_BOOK_X, RECIPE_BOOK_Y, RECIPE_BOOK_SIZE, RECIPE_BOOK_SIZE, mouseX, mouseY)) {
            guiGraphics.renderTooltip(font, List.of(
                    Component.translatable("gui.ultratech.basic_crusher.recipe_book"),
                    Component.translatable("gui.ultratech.basic_crusher.jei_hint")
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && (isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_WIDTH, PROGRESS_HEIGHT, mouseX, mouseY)
                || isHovering(RECIPE_BOOK_X, RECIPE_BOOK_Y, RECIPE_BOOK_SIZE, RECIPE_BOOK_SIZE, mouseX, mouseY))) {
            if (openJeiRecipes()) {
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean openJeiRecipes() {
        if (ModList.get().isLoaded("jei") && UltraTechJeiPlugin.showBasicCrushingRecipes()) {
            return true;
        }

        if (minecraft != null && minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.translatable("gui.ultratech.basic_crusher.jei_missing"), true);
        }
        return false;
    }
}
