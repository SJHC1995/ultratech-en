package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.world.level.ItemLike;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class SpaceComputeStationAssemblyRecipeCategory implements IRecipeCategory<SpaceComputeStationAssemblyRecipe> {
    private static final int WIDTH = 190;
    private static final int HEIGHT = 154;
    private static final int SLOT_COLUMNS = 7;
    private static final int SLOT_ROWS = 6;
    private static final int SLOT_SIZE = 18;
    private final IDrawable background;
    private final IDrawable icon;
    private final RecipeType<SpaceComputeStationAssemblyRecipe> recipeType;
    private final String keyBase;

    public SpaceComputeStationAssemblyRecipeCategory(IGuiHelper guiHelper) {
        this(guiHelper, UltraTechJeiPlugin.SPACE_COMPUTE_STATION_ASSEMBLY, "jei.ultratech.space_compute_station_assembly",
                ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get());
    }

    public SpaceComputeStationAssemblyRecipeCategory(IGuiHelper guiHelper, RecipeType<SpaceComputeStationAssemblyRecipe> recipeType,
                                                     String keyBase, ItemLike iconItem) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(iconItem));
        this.recipeType = recipeType;
        this.keyBase = keyBase;
    }

    @Override
    public RecipeType<SpaceComputeStationAssemblyRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(keyBase);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SpaceComputeStationAssemblyRecipe recipe, IFocusGroup focuses) {
        int maxVisible = Math.min(recipe.entries().size(), SLOT_COLUMNS * SLOT_ROWS);
        for (int i = 0; i < maxVisible; i++) {
            SpaceComputeStationAssemblyRecipe.Entry entry = recipe.entries().get(i);
            int x = 4 + (i % SLOT_COLUMNS) * SLOT_SIZE;
            int y = 18 + (i / SLOT_COLUMNS) * SLOT_SIZE;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .setStandardSlotBackground()
                    .addIngredients(entry.ingredient())
                    .addRichTooltipCallback((slot, tooltip) -> {
                        tooltip.add(Component.translatable(key("count"), entry.count()).withStyle(ChatFormatting.GOLD));
                        tooltip.add(Component.translatable("jei.ultratech.space_compute_station_assembly.group." + entry.group()).withStyle(ChatFormatting.GRAY));
                    });
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 154, 53)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem());
    }

    @Override
    public void draw(SpaceComputeStationAssemblyRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        Minecraft minecraft = Minecraft.getInstance();
        guiGraphics.fill(0, 0, WIDTH, HEIGHT, 0xFF071018);
        guiGraphics.fill(2, 2, WIDTH - 2, HEIGHT - 2, 0xFF15202A);
        guiGraphics.fill(4, 14, 132, 126, 0xFF0B1118);
        guiGraphics.fill(145, 14, 186, 126, 0xFF0B1118);
        guiGraphics.fill(4, 4, 186, 12, 0xFF223344);
        guiGraphics.drawString(minecraft.font,
                Component.translatable(key("tier"), recipe.tier()),
                7, 5, 0xFFBFE7FF, false);

        int maxVisible = Math.min(recipe.entries().size(), SLOT_COLUMNS * SLOT_ROWS);
        if (recipe.entries().size() > maxVisible) {
            guiGraphics.drawString(minecraft.font,
                    Component.translatable(key("more"), recipe.entries().size() - maxVisible),
                    8, 116, 0xFF8FA6BC, false);
        }

        drawRightLine(guiGraphics, minecraft, 150, 22,
                Component.translatable(key("output")), 0xFF8FA6BC);
        drawRightLine(guiGraphics, minecraft, 150, 107,
                Component.translatable(key("terminal")), 0xFF57D36A);
        guiGraphics.fill(4, 132, 186, 150, 0xFF0B1118);
        guiGraphics.drawString(minecraft.font,
                Component.translatable(key("compute"), compact(recipe.computeCost())),
                8, 136, 0xFF00D8FF, false);
        guiGraphics.drawString(minecraft.font,
                Component.translatable(key("energy"), compactEnergy(recipe.energyCost())),
                92, 136, 0xFFFFD36A, false);
    }

    private String key(String suffix) {
        return keyBase + "." + suffix;
    }

    private static void drawRightLine(GuiGraphics graphics, Minecraft minecraft, int x, int y, Component component, int color) {
        String text = component.getString();
        if (minecraft.font.width(text) > 30) {
            text = minecraft.font.plainSubstrByWidth(text, 30);
        }
        graphics.drawString(minecraft.font, text, x, y, color, false);
    }

    private static String compact(long value) {
        if (value >= 1_000_000_000_000L) {
            return (value / 100_000_000_000L) / 10.0D + "T";
        }
        if (value >= 1_000_000_000L) {
            return (value / 100_000_000L) / 10.0D + "G";
        }
        if (value >= 1_000_000L) {
            return (value / 100_000L) / 10.0D + "M";
        }
        if (value >= 1_000L) {
            return (value / 100L) / 10.0D + "K";
        }
        return Long.toString(value);
    }

    private static String compactEnergy(long value) {
        return compact(value) + "FE";
    }
}
