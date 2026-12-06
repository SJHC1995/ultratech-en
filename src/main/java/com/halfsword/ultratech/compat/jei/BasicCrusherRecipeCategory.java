package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.recipe.BasicCrusherRecipe;
import com.halfsword.ultratech.registry.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class BasicCrusherRecipeCategory implements IRecipeCategory<BasicCrusherRecipe> {
    private static final int WIDTH = 116;
    private static final int HEIGHT = 48;
    private final IDrawable background;
    private final IDrawable icon;

    public BasicCrusherRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.BASIC_CRUSHER.get()));
    }

    @Override
    public RecipeType<BasicCrusherRecipe> getRecipeType() {
        return UltraTechJeiPlugin.BASIC_CRUSHING;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.ultratech.crushing");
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
    public void setRecipe(IRecipeLayoutBuilder builder, BasicCrusherRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 16)
                .setStandardSlotBackground()
                .addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 86, 16)
                .setOutputSlotBackground()
                .addItemStack(recipe.getResultItem());
    }

    @Override
    public void draw(BasicCrusherRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, 0, 0);
        int arrowX = 43;
        int arrowY = 20;
        guiGraphics.fill(arrowX, arrowY, arrowX + 27, arrowY + 8, 0xFF2A3542);
        guiGraphics.fillGradient(arrowX + 1, arrowY + 1, arrowX + 24, arrowY + 7, 0xFFFFB24B, 0xFFFF6326);
        guiGraphics.fill(arrowX + 24, arrowY - 2, arrowX + 25, arrowY + 10, 0xFF2A3542);
        guiGraphics.fill(arrowX + 25, arrowY - 1, arrowX + 26, arrowY + 9, 0xFF2A3542);
        guiGraphics.fill(arrowX + 26, arrowY, arrowX + 27, arrowY + 8, 0xFF2A3542);

        Component time = Component.translatable("jei.ultratech.processing_time", recipe.getProcessingTime() / 20.0F);
        guiGraphics.drawString(net.minecraft.client.Minecraft.getInstance().font, time, 25, 37, 0xFF8FA6BC, false);
    }
}
