package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.IndustrialRoute;
import com.halfsword.ultratech.content.RouteVariant;
import com.halfsword.ultratech.content.CoreFacilityProfile;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A compact route card for every cross-system handoff. Its ingredient slots
 * keep JEI's normal R/U navigation available even when the backing operation
 * belongs to a different machine family.
 */
public final class IndustrialIntegrationLinkCategory implements IRecipeCategory<IndustrialIntegrationLink.Link> {
    private static final int WIDTH = 164;
    private static final int HEIGHT = 164;
    private final IDrawable background;
    private final IDrawable icon;

    public IndustrialIntegrationLinkCategory(IGuiHelper guiHelper) {
        background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        icon = guiHelper.createDrawableItemStack(new ItemStack(
                ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("pulp_digester").get()));
    }

    @Override
    public mezz.jei.api.recipe.RecipeType<IndustrialIntegrationLink.Link> getRecipeType() {
        return UltraTechJeiPlugin.INDUSTRIAL_LINK;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.ultratech.industrial_link");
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
    public void setRecipe(IRecipeLayoutBuilder builder, IndustrialIntegrationLink.Link link, IFocusGroup focuses) {
        addEndpoints(builder, RecipeIngredientRole.INPUT, link.inputs(), 6, 28);
        addEndpoints(builder, RecipeIngredientRole.OUTPUT, link.outputs(), 118, 28);
    }

    @Override
    public void draw(IndustrialIntegrationLink.Link link,
                     mezz.jei.api.gui.ingredient.IRecipeSlotsView recipeSlotsView,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics, 0, 0);
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable(link.titleKey()), 6, 4, 0xFFE6F3FF, false);
        graphics.drawString(font, Component.translatable("jei.ultratech.integration.route",
                Component.translatable(link.sourceKey()), Component.translatable(link.destinationKey())),
                6, 14, 0xFF9CCFE0, false);
        graphics.fillGradient(58, 44, 108, 51, 0xFF2B3340, 0xFF51CFF6);
        graphics.fill(106, 42, 108, 53, 0xFF16202A);
        graphics.fill(108, 44, 112, 51, 0xFF51CFF6);
        graphics.drawString(font, Component.translatable("jei.ultratech.integration.stage", link.unlockStage()),
                6, 68, 0xFFE7C46A, false);
        graphics.drawString(font, Component.translatable("jei.ultratech.integration.metrics",
                link.processingTime() / 20.0F, link.energyPerTick()),
                72, 68, 0xFF9CCFE0, false);
        graphics.drawString(font, Component.translatable(link.spiral().auxiliaryKind().nameKey()),
                6, 80, 0xFFB8F2FF, false);
        IndustrialRoute.forIntegrationLink(link.id()).ifPresent(route -> {
            java.util.List<RouteVariant> variants = RouteVariant.forRoute(route.id());
            if (variants.size() == 2) {
                graphics.drawString(font, Component.translatable("jei.ultratech.integration.dual_route",
                        Component.translatable("route_variant.ultratech." + variants.get(0).id()),
                        Component.translatable("route_variant.ultratech." + variants.get(1).id())),
                        6, 92, 0xFF93E7AA, false);
            }
        });
        CoreFacilityProfile facility = CoreFacilityProfile.forStage(link.unlockStage());
        graphics.drawString(font, Component.translatable("jei.ultratech.integration.facility",
                        Component.translatable(facility.translationKey())),
                6, 104, 0xFFE7C46A, false);
        IndustrialRoute.forIntegrationLink(link.id()).ifPresent(route -> {
            graphics.drawString(font, Component.translatable("jei.ultratech.integration.fallback",
                            Component.translatable(route.fallbackKey())),
                    6, 116, 0xFF93E7AA, false);
            graphics.drawString(font, Component.translatable("jei.ultratech.integration.route_recovery",
                            Component.translatable(route.recoveryKey())),
                    6, 128, 0xFF9CCFE0, false);
        });
        drawTrimmed(graphics, font, Component.translatable("jei.ultratech.integration.facility_role",
                Component.translatable(facility.primaryRoleKey())), 6, 140, 0xFFB8F2FF);
        drawTrimmed(graphics, font, Component.translatable("jei.ultratech.integration.facility_bottleneck",
                Component.translatable(facility.bottleneckKey())), 6, 152, 0xFF9CCFE0);
    }

    private static void drawTrimmed(GuiGraphics graphics, net.minecraft.client.gui.Font font,
                                    Component text, int x, int y, int color) {
        graphics.drawString(font, Component.literal(font.plainSubstrByWidth(text.getString(), WIDTH - x - 4)),
                x, y, color, false);
    }

    private static void addEndpoints(IRecipeLayoutBuilder builder, RecipeIngredientRole role,
                                     java.util.List<IndustrialIntegrationLink.Endpoint> endpoints,
                                     int baseX, int baseY) {
        for (int index = 0; index < endpoints.size() && index < 3; index++) {
            IndustrialIntegrationLink.Endpoint endpoint = endpoints.get(index);
            int x = baseX + (index % 2) * 18;
            int y = baseY + (index / 2) * 18;
            if (endpoint.fluid()) {
                net.minecraft.world.level.material.Fluid fluid = ForgeRegistries.FLUIDS.getValue(endpoint.id());
                if (fluid != null) {
                    builder.addSlot(role, x, y)
                            .setFluidRenderer(endpoint.amount(), false, 16, 16)
                            .setStandardSlotBackground()
                            .addIngredient(ForgeTypes.FLUID_STACK, new FluidStack(fluid, endpoint.amount()));
                }
                continue;
            }
            net.minecraft.world.item.Item item = ForgeRegistries.ITEMS.getValue(endpoint.id());
            if (item != null) {
                builder.addSlot(role, x, y)
                        .setStandardSlotBackground()
                        .addItemStack(new ItemStack(item, endpoint.amount()));
            }
        }
    }
}
