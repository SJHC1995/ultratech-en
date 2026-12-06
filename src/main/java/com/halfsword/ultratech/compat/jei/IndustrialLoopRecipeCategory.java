package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.recipe.IndustrialLoopRecipe;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.registry.ModBlocks;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.Arrays;
import java.util.List;

public final class IndustrialLoopRecipeCategory implements IRecipeCategory<IndustrialLoopRecipe> {
    private static final int WIDTH = 164;
    private static final int HEIGHT = 92;
    private static final int ITEM_INPUT_X = 6;
    private static final int FLUID_INPUT_X = 6;
    private static final int OUTPUT_X = 128;
    private final IDrawable background;
    private final IDrawable icon;

    public IndustrialLoopRecipeCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableItemStack(new ItemStack(
                ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("pyrolysis_reactor").get()));
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<IndustrialLoopRecipe> getRecipeType() {
        return UltraTechJeiPlugin.INDUSTRIAL_LOOP;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.ultratech.industrial_loop");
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
    public void setRecipe(IRecipeLayoutBuilder builder, IndustrialLoopRecipe recipe, IFocusGroup focuses) {
        int itemIndex = 0;
        for (IndustrialLoopRecipe.CountedIngredient input : recipe.itemInputs()) {
            int x = ITEM_INPUT_X + (itemIndex % 3) * 18;
            int y = 18 + (itemIndex / 3) * 18;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks(input));
            itemIndex++;
        }
        int fluidIndex = 0;
        for (IndustrialLoopRecipe.FluidEntry input : recipe.fluidInputs()) {
            builder.addSlot(RecipeIngredientRole.INPUT, FLUID_INPUT_X + fluidIndex * 20, 58)
                    .setFluidRenderer(input.amount(), false, 16, 16)
                    .setStandardSlotBackground()
                    .addIngredient(ForgeTypes.FLUID_STACK, new FluidStack(input.fluid(), input.amount()));
            fluidIndex++;
        }

        if (recipe.catalyst() != null) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 72, 58)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks(new IndustrialLoopRecipe.CountedIngredient(
                            recipe.catalyst().ingredient(), recipe.catalyst().count())));
        }

        addOutput(builder, recipe.output(), OUTPUT_X, 24);
        int byproductIndex = 0;
        for (IndustrialLoopRecipe.OutputEntry byproduct : recipe.byproducts()) {
            addOutput(builder, byproduct, OUTPUT_X + (byproductIndex % 2) * 18, 54 + (byproductIndex / 2) * 18);
            byproductIndex++;
        }
    }

    @Override
    public void draw(IndustrialLoopRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics, 0, 0);
        graphics.drawString(Minecraft.getInstance().font, Component.translatable(recipe.displayNameKey()),
                6, 4, 0xFFE6F3FF, false);
        graphics.fillGradient(62, 31, 116, 39, 0xFF2B3340, 0xFF51CFF6);
        graphics.fill(114, 29, 116, 41, 0xFF16202A);
        graphics.fill(116, 31, 120, 39, 0xFF51CFF6);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.industrial_loop.energy_cost", recipe.energyCost()),
                6, 78, 0xFF9CCFE0, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.processing_time", recipe.processingTime() / 20.0F),
                92, 78, 0xFF9CCFE0, false);
        IndustrialIntegrationLink.byId(recipe.integrationLinkId()).ifPresent(link ->
                graphics.drawString(Minecraft.getInstance().font,
                        Component.translatable("jei.ultratech.integration.stage", link.unlockStage()),
                        6, 66, 0xFFE7C46A, false));
        if (recipe.catalyst() != null) {
            graphics.drawString(Minecraft.getInstance().font, Component.translatable(recipe.catalyst().consumed()
                    ? "jei.ultratech.industrial_loop.catalyst_consumed"
                    : "jei.ultratech.industrial_loop.catalyst_reusable"), 92, 60, 0xFFE7C46A, false);
        }
    }

    private static void addOutput(IRecipeLayoutBuilder builder, IndustrialLoopRecipe.OutputEntry output, int x, int y) {
        if (output.isItem()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                    .setOutputSlotBackground()
                    .addItemStack(output.itemResult());
            return;
        }
        IndustrialLoopRecipe.FluidEntry fluid = output.fluid();
        builder.addSlot(RecipeIngredientRole.OUTPUT, x, y)
                .setFluidRenderer(fluid.amount(), false, 16, 16)
                .setOutputSlotBackground()
                .addIngredient(ForgeTypes.FLUID_STACK, new FluidStack(fluid.fluid(), fluid.amount()));
    }

    private static List<ItemStack> stacks(IndustrialLoopRecipe.CountedIngredient entry) {
        return Arrays.stream(entry.ingredient().getItems())
                .map(stack -> {
                    ItemStack copy = stack.copy();
                    copy.setCount(entry.count());
                    return copy;
                })
                .toList();
    }
}
