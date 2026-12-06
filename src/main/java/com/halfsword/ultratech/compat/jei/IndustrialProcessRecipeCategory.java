package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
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

/**
 * JEI bridge for all industrial-process JSON recipes. These recipes are the
 * primary material chains, so hiding them makes R/U navigation misleading.
 */
public final class IndustrialProcessRecipeCategory implements IRecipeCategory<IndustrialProcessRecipe> {
    private static final int WIDTH = 164;
    private static final int HEIGHT = 104;

    private final IDrawable background;
    private final IDrawable icon;

    public IndustrialProcessRecipeCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableItemStack(new ItemStack(
                ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_ceramic_tank").get()));
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<IndustrialProcessRecipe> getRecipeType() {
        return UltraTechJeiPlugin.INDUSTRIAL_PROCESS;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.ultratech.industrial_process");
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
    public void setRecipe(IRecipeLayoutBuilder builder, IndustrialProcessRecipe recipe, IFocusGroup focuses) {
        int itemIndex = 0;
        for (IndustrialProcessRecipe.CountedIngredient input : recipe.countedIngredients()) {
            int x = 6 + (itemIndex % 3) * 18;
            int y = 20 + (itemIndex / 3) * 18;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .setStandardSlotBackground()
                    .addItemStacks(stacks(input));
            itemIndex++;
        }
        int fluidIndex = 0;
        for (IndustrialProcessRecipe.FluidEntry input : recipe.fluidInputs()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 6 + fluidIndex * 18, 58)
                    .setFluidRenderer(input.amount(), false, 16, 16)
                    .setStandardSlotBackground()
                    .addIngredient(ForgeTypes.FLUID_STACK, new FluidStack(input.fluid(), input.amount()));
            fluidIndex++;
        }
        int outputIndex = 0;
        for (ItemStack result : recipe.itemResults()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 124 + (outputIndex % 2) * 18, 20 + (outputIndex / 2) * 18)
                    .setOutputSlotBackground()
                    .addItemStack(result);
            outputIndex++;
        }
        int fluidOutputIndex = 0;
        for (IndustrialProcessRecipe.FluidEntry result : recipe.fluidResults()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 124 + fluidOutputIndex * 18, 58)
                    .setFluidRenderer(result.amount(), false, 16, 16)
                    .setOutputSlotBackground()
                    .addIngredient(ForgeTypes.FLUID_STACK, new FluidStack(result.fluid(), result.amount()));
            fluidOutputIndex++;
        }
    }

    @Override
    public void draw(IndustrialProcessRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics, 0, 0);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.industrial_process.machine", recipe.machine()),
                6, 4, 0xFFE6F3FF, false);
        graphics.fillGradient(61, 35, 116, 43, 0xFF2B3340, 0xFF51CFF6);
        graphics.fill(114, 33, 116, 45, 0xFF16202A);
        graphics.fill(116, 35, 120, 43, 0xFF51CFF6);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.industrial_process.energy", recipe.energyPerTick()),
                6, 78, 0xFF9CCFE0, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.processing_time", recipe.processingTime() / 20.0F),
                94, 78, 0xFF9CCFE0, false);
        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable("jei.ultratech.industrial_process.stage_compute",
                        recipe.unlockStage(), com.halfsword.ultratech.content.UltraResearchCatalog.computeDisplay(recipe.minimumFloPs())),
                6, 91, 0xFF91E0AE, false);
        if (!recipe.integrationRoute().isBlank()) {
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable("jei.ultratech.industrial_process.route", recipe.integrationRoute()),
                    94, 91, 0xFF91E0AE, false);
        }
    }

    private static List<ItemStack> stacks(IndustrialProcessRecipe.CountedIngredient entry) {
        return Arrays.stream(entry.ingredient().getItems())
                .map(stack -> {
                    ItemStack copy = stack.copy();
                    copy.setCount(entry.count());
                    return copy;
                })
                .toList();
    }
}
