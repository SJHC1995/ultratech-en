package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.blueprint.BlueprintCategory;
import com.halfsword.ultratech.blueprint.BlueprintRecipe;
import com.halfsword.ultratech.blueprint.ModBlueprintRecipes;
import com.halfsword.ultratech.menu.BlueprintResearchTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.Map;

/**
 * A compact, terminal-style UI for the separate automation-blueprint research
 * system. All authoritative start and completion checks remain server-side.
 */
public class BlueprintResearchTerminalScreen extends AbstractContainerScreen<BlueprintResearchTerminalMenu> {
    private static final int LIST_X = 8;
    private static final int LIST_Y = 30;
    private static final int LIST_W = 138;
    private static final int ROW_H = 20;
    private static final int DETAIL_X = 158;
    private static final int DETAIL_W = 88;
    private BlueprintCategory category = BlueprintCategory.RAW_MATERIAL;
    private int selected;

    public BlueprintResearchTerminalScreen(BlueprintResearchTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 256;
        imageHeight = 248;
        inventoryLabelY = 152;
        titleLabelX = 9;
        titleLabelY = 8;
        selected = menu.selectedIndex();
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fillGradient(x, y, x + imageWidth, y + imageHeight, 0xFF07131D, 0xFF12242C);
        graphics.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF0A0F14);
        graphics.fill(x + 6, y + 25, x + 150, y + 146, 0xFF101D24);
        graphics.fill(x + 154, y + 25, x + 250, y + 146, 0xFF071015);
        graphics.fill(x + 6, y + 149, x + 250, y + 160, 0xFF162B34);
        drawCategories(graphics, x, y);
        drawList(graphics, x, y);
        drawDetail(graphics, x, y);
        drawStatus(graphics, x, y);
        drawFluidTank(graphics, x + 134, y + 92);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, Component.translatable("container.ultratech.blueprint_research_terminal"),
                titleLabelX, titleLabelY, 0xFFB8F4FF, false);
        graphics.drawString(font, Component.translatable("gui.ultratech.blueprint.available"),
                LIST_X, 19, 0xFF7CCCE1, false);
    }

    private void drawCategories(GuiGraphics graphics, int x, int y) {
        BlueprintCategory[] values = BlueprintCategory.values();
        for (int index = 0; index < values.length; index++) {
            int bx = x + 7 + index * 35;
            boolean active = category == values[index];
            graphics.fill(bx, y + 12, bx + 32, y + 22, active ? 0xFF2B7C95 : 0xFF26333A);
            drawCenteredFitted(graphics, Component.translatable(categoryKey(values[index])), bx + 16, y + 13, 29,
                    active ? 0xFFE6FFFF : 0xFF8DA4AD);
        }
    }

    private void drawList(GuiGraphics graphics, int x, int y) {
        List<BlueprintRecipe> entries = visibleEntries();
        for (int row = 0; row < entries.size() && row < 5; row++) {
            BlueprintRecipe recipe = entries.get(row);
            int rowY = y + LIST_Y + row * ROW_H;
            int index = ModBlueprintRecipes.indexOf(recipe.blueprintId());
            boolean selectedRow = selected == index;
            boolean active = menu.activeRecipeIndex() == index;
            int color = active ? 0xFF204D6A : selectedRow ? 0xFF2B6176 : 0xFF1A2B32;
            graphics.fill(x + LIST_X, rowY, x + LIST_X + LIST_W, rowY + ROW_H - 2, color);
            graphics.renderItem(new ItemStack(recipe.outputBlueprint()), x + LIST_X + 3, rowY + 1);
            drawFitted(graphics, Component.translatable(recipe.displayNameKey()), x + LIST_X + 22, rowY + 3, 110,
                    active ? 0xFF82E8FF : 0xFFE6F5F8);
            drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.stage", recipe.unlockStage()),
                    x + LIST_X + 22, rowY + 12, 110, 0xFF8EAAB3);
        }
        if (entries.isEmpty()) {
            drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.empty_category"),
                    x + LIST_X + 6, y + LIST_Y + 8, LIST_W - 12, 0xFF748A93);
        }
    }

    private void drawDetail(GuiGraphics graphics, int x, int y) {
        BlueprintRecipe recipe = selectedRecipe();
        if (recipe == null) {
            drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.empty_category"),
                    x + DETAIL_X, y + 42, DETAIL_W, 0xFF748A93);
            return;
        }
        int index = ModBlueprintRecipes.indexOf(recipe.blueprintId());
        boolean active = menu.activeRecipeIndex() == index;
        boolean complete = menu.complete(index);

        graphics.renderItem(new ItemStack(recipe.outputBlueprint()), x + DETAIL_X, y + 29);
        drawFitted(graphics, Component.translatable(recipe.displayNameKey()), x + DETAIL_X + 20, y + 30, DETAIL_W - 20, 0xFFEAFBFF);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.stage", recipe.unlockStage()), x + DETAIL_X, y + 43, DETAIL_W, 0xFF8ACFE2);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.prerequisites", prerequisiteText(recipe)), x + DETAIL_X, y + 53, DETAIL_W, 0xFFB7C8D0);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.items", describeItems(recipe)), x + DETAIL_X, y + 63, DETAIL_W, 0xFFE2F0F0);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.fluids", describeFluids(recipe)), x + DETAIL_X, y + 73, DETAIL_W, 0xFF83C9FF);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.fe", grouped(recipe.requiredFE())), x + DETAIL_X, y + 83, DETAIL_W, 0xFFFFD27A);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.compute", grouped((long) recipe.requiredCompute())), x + DETAIL_X, y + 93, DETAIL_W, 0xFF80E8FF);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.time", recipe.researchTime() / 20), x + DETAIL_X, y + 103, DETAIL_W, 0xFFB8D6E0);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.facility_output",
                Component.translatable(recipe.facilityOutputKey())), x + DETAIL_X, y + 113, DETAIL_W, 0xFFE2F0F0);

        int buttonColor = complete ? 0xFF28593B : active ? 0xFF244A62 : 0xFF49623A;
        graphics.fill(x + DETAIL_X, y + 122, x + DETAIL_X + DETAIL_W, y + 129, buttonColor);
        drawCenteredFitted(graphics, Component.translatable(complete ? "gui.ultratech.blueprint.status.complete"
                        : active ? "gui.ultratech.blueprint.status.researching" : "gui.ultratech.blueprint.start"),
                x + DETAIL_X + DETAIL_W / 2, y + 123, DETAIL_W - 4,
                complete ? 0xFF8CFFAA : active ? 0xFF82E8FF : 0xFFE8FFD0);
        graphics.fill(x + DETAIL_X, y + 133, x + DETAIL_X + DETAIL_W, y + 138, 0xFF263A43);
        if (active) {
            graphics.fill(x + DETAIL_X, y + 133, x + DETAIL_X + menu.progress() * DETAIL_W / 10_000, y + 138, 0xFF42E5A0);
        }
    }

    private void drawStatus(GuiGraphics graphics, int x, int y) {
        int statusColor = menu.active() && menu.stalledTicks() > 0 ? 0xFFFF6262 : menu.active() ? 0xFF70F4A2 : 0xFF8DC1D0;
        drawFitted(graphics, Component.translatable(menu.active() && menu.stalledTicks() > 0
                        ? "gui.ultratech.blueprint.status.waiting_power"
                        : "gui.ultratech.blueprint.status.online"),
                x + 9, y + 151, 60, statusColor);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.energy", menu.energy(), menu.maxEnergy()),
                x + 72, y + 151, 72, 0xFFFFDA8A);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.compute_cache", grouped(menu.cachedCompute())),
                x + 148, y + 151, 48, 0xFF82E9FF);
        drawFitted(graphics, Component.translatable("gui.ultratech.blueprint.active_count", menu.activeResearchCount()),
                x + 199, y + 151, 45, 0xFF9BE5C1);
    }

    private void drawFluidTank(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 12, y + 51, 0xFF2B3C43);
        int fill = menu.fluidCapacity() <= 0 ? 0 : menu.fluidAmount() * 47 / menu.fluidCapacity();
        graphics.fill(x + 2, y + 48 - fill, x + 10, y + 48, 0xFF5F9CFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int x = (int) mouseX - leftPos;
            int y = (int) mouseY - topPos;
            if (y >= 12 && y < 22 && x >= 7 && x < 147) {
                category = BlueprintCategory.values()[(x - 7) / 35];
                ensureSelectionInCategory();
                return true;
            }
            if (x >= LIST_X && x < LIST_X + LIST_W && y >= LIST_Y && y < LIST_Y + 100) {
                int row = (y - LIST_Y) / ROW_H;
                List<BlueprintRecipe> entries = visibleEntries();
                if (row < entries.size()) {
                    selected = ModBlueprintRecipes.indexOf(entries.get(row).blueprintId());
                    return true;
                }
            }
            if (x >= DETAIL_X && x < DETAIL_X + DETAIL_W && y >= 122 && y < 130) {
                BlueprintRecipe recipe = selectedRecipe();
                int index = recipe == null ? -1 : ModBlueprintRecipes.indexOf(recipe.blueprintId());
                if (index >= 0 && minecraft != null && minecraft.gameMode != null && !menu.complete(index) && !menu.active()) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private List<BlueprintRecipe> visibleEntries() {
        return ModBlueprintRecipes.all().stream()
                .filter(recipe -> recipe.category() == category)
                .filter(recipe -> recipe.unlockStage() <= menu.unlockedStage())
                .filter(recipe -> !menu.complete(ModBlueprintRecipes.indexOf(recipe.blueprintId())))
                .toList();
    }

    private BlueprintRecipe selectedRecipe() {
        BlueprintRecipe current = ModBlueprintRecipes.byIndex(selected).orElse(null);
        if (current != null && current.category() == category && !menu.complete(selected)) {
            return current;
        }
        return visibleEntries().stream().findFirst().orElse(null);
    }

    private void ensureSelectionInCategory() {
        BlueprintRecipe current = selectedRecipe();
        if (current != null) selected = ModBlueprintRecipes.indexOf(current.blueprintId());
    }

    private static String categoryKey(BlueprintCategory value) {
        return "gui.ultratech.blueprint.category." + value.name().toLowerCase();
    }

    private String prerequisiteText(BlueprintRecipe recipe) {
        return recipe.prerequisites().stream()
                .filter(id -> !id.startsWith("stage:"))
                .map(id -> Component.translatable("gui.ultratech.blueprint.prerequisite." + id).getString())
                .reduce((left, right) -> left + " + " + right)
                .orElse(Component.translatable("gui.ultratech.blueprint.none").getString());
    }

    private String describeItems(BlueprintRecipe recipe) {
        return recipe.requiredItems().entrySet().stream()
                .map(entry -> entry.getKey().getDescription().getString() + "x" + entry.getValue())
                .reduce((left, right) -> left + ", " + right)
                .orElse(Component.translatable("gui.ultratech.blueprint.none").getString());
    }

    private String describeFluids(BlueprintRecipe recipe) {
        return recipe.requiredFluids().entrySet().stream()
                .map(entry -> entry.getKey().getFluidType().getDescription().getString() + " " + entry.getValue() + "mB")
                .reduce((left, right) -> left + ", " + right)
                .orElse(Component.translatable("gui.ultratech.blueprint.none").getString());
    }

    private static String grouped(long value) {
        return String.format("%,d", value);
    }

    private void drawCenteredFitted(GuiGraphics graphics, Component text, int centerX, int y, int width, int color) {
        String value = text.getString();
        if (font.width(value) > width) value = font.plainSubstrByWidth(value, Math.max(0, width - font.width("..."))) + "...";
        graphics.drawString(font, value, centerX - font.width(value) / 2, y, color, false);
    }

    private void drawFitted(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        String value = text.getString();
        if (font.width(value) > width) value = font.plainSubstrByWidth(value, Math.max(0, width - font.width("..."))) + "...";
        graphics.drawString(font, value, x, y, color, false);
    }
}
