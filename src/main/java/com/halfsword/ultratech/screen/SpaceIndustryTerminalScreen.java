package com.halfsword.ultratech.screen;

import com.halfsword.ultratech.client.gecko.AssemblyClusterSceneRenderer;
import com.halfsword.ultratech.client.gecko.AssemblyTargetBodyRenderer;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.MiningRobotKind;
import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.content.SpaceIndustryTerminalKind;
import com.halfsword.ultratech.deployment.PlanStatus;
import com.halfsword.ultratech.menu.SpaceIndustryTerminalMenu;
import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.entity.player.Inventory;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class SpaceIndustryTerminalScreen extends AbstractContainerScreen<SpaceIndustryTerminalMenu> {
    private static final ResourceLocation STATUS_ACTIVE = UltraTech.id("textures/gui/deployment_status_active.png");
    private static final ResourceLocation STATUS_PAUSED = UltraTech.id("textures/gui/deployment_status_paused.png");
    private static final ResourceLocation STATUS_IDLE = UltraTech.id("textures/gui/deployment_status_idle.png");
    private static final int BODY_X = 18;
    private static final int BODY_Y = 30;
    private static final int BODY_W = 84;
    private static final int BODY_H = 18;
    private static final int BODY_VISIBLE = 6;
    private static final int BODY_SCROLL_X = BODY_X - 9;
    private static final int BODY_SCROLL_Y = BODY_Y - 5;
    private static final int BODY_SCROLL_H = BODY_VISIBLE * (BODY_H + 3) + 4;
    private static final int PANEL_X = 112;
    private static final int PANEL_Y = 26;
    private static final int PANEL_W = 150;
    private static final int PANEL_H = 212;
    private static final int PANEL_ROW_Y = 30;
    private static final int PANEL_ROW_H = 14;
    private static final int PANEL_VISIBLE_ROWS = 13;
    private static final int PANEL_SCROLL_X = PANEL_X + PANEL_W - 10;
    private static final int PANEL_SCROLL_Y = PANEL_Y + 9;
    private static final int PANEL_SCROLL_H = PANEL_H - 20;
    private static final int ACTION_X = 272;
    private static final int ACTION_Y = 26;
    private static final int ACTION_W = 90;
    private static final int ACTION_H = 212;
    private static final int DEFAULT_GUI_W = 380;
    private static final int DEFAULT_GUI_H = 252;
    private static final int CRAFT_GUI_W = 430;
    private static final int CRAFT_GUI_H = 252;
    private static final int CRAFT_TIER_X = 18;
    private static final int CRAFT_TIER_Y = 32;
    private static final int CRAFT_TIER_W = 52;
    private static final int CRAFT_TIER_H = 18;
    private static final int CRAFT_GRID_X = 86;
    private static final int CRAFT_GRID_Y = 42;
    private static final int CRAFT_SLOT = 18;
    private static final int CRAFT_COLUMNS = 8;
    private static final int CRAFT_ROWS = 5;
    private static final int CRAFT_COST_X = CRAFT_GRID_X;
    private static final int CRAFT_COST_Y = CRAFT_GRID_Y + CRAFT_ROWS * CRAFT_SLOT + 14;
    private static final int CRAFT_RESULT_X = 256;
    private static final int CRAFT_RESULT_Y = 42;
    private static final int CRAFT_INFO_W = 140;
    private static final int ASSEMBLY_GUI_W = 560;
    private static final int ASSEMBLY_GUI_H = 292;
    private static final int ASSEMBLY_MAP_X = 18;
    private static final int ASSEMBLY_MAP_Y = 32;
    private static final int ASSEMBLY_MAP_W = 360;
    private static final int ASSEMBLY_MAP_H = 236;
    private static final int ASSEMBLY_TOP_SLIDER_X = 120;
    private static final int ASSEMBLY_TOP_SLIDER_Y = 38;
    private static final int ASSEMBLY_TOP_SLIDER_W = 236;
    private static final int ASSEMBLY_TOP_SLIDER_H = 10;
    private static final int ASSEMBLY_RIGHT_X = 388;
    private static final int ASSEMBLY_RIGHT_Y = 48;
    private static final int ASSEMBLY_RIGHT_W = 150;
    private static final int ASSEMBLY_RIGHT_H = 220;
    private static final int ASSEMBLY_SCROLL_X = ASSEMBLY_RIGHT_X + ASSEMBLY_RIGHT_W - 10;
    private static final int ASSEMBLY_SCROLL_Y = ASSEMBLY_RIGHT_Y + 88;
    private static final int ASSEMBLY_SCROLL_H = ASSEMBLY_RIGHT_H - 98;
    private static final int ASSEMBLY_VISIBLE_ROWS = 10;

    private int bodyScroll;
    private int panelScroll;
    private int craftTier = 1;
    private boolean draggingBodySlider;
    private boolean draggingPanelSlider;
    private boolean draggingAssemblyBodySlider;

    public SpaceIndustryTerminalScreen(SpaceIndustryTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        if (isDeploymentSystemTerminal()) {
            imageWidth = ASSEMBLY_GUI_W;
            imageHeight = ASSEMBLY_GUI_H;
        } else if (isCraftTerminal()) {
            imageWidth = CRAFT_GUI_W;
            imageHeight = CRAFT_GUI_H;
        } else {
            imageWidth = DEFAULT_GUI_W;
            imageHeight = DEFAULT_GUI_H;
        }
        titleLabelX = 0;
        titleLabelY = 0;
        inventoryLabelX = 0;
        inventoryLabelY = 0;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        syncLayoutToTerminalKind();
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (isCraftTerminal()) {
            renderCraftTooltip(graphics, mouseX, mouseY);
        }
    }

    private void syncLayoutToTerminalKind() {
        int targetW = switch (menu.kind()) {
            case ASSEMBLY_CLUSTER_DEPLOYMENT, ASSEMBLY_CLUSTER_MONITOR -> ASSEMBLY_GUI_W;
            case SPACE_COMPUTE_ASSEMBLY, PROBE_ASSEMBLY, RELAY_ASSEMBLY -> CRAFT_GUI_W;
            default -> DEFAULT_GUI_W;
        };
        int targetH = switch (menu.kind()) {
            case ASSEMBLY_CLUSTER_DEPLOYMENT, ASSEMBLY_CLUSTER_MONITOR -> ASSEMBLY_GUI_H;
            case SPACE_COMPUTE_ASSEMBLY, PROBE_ASSEMBLY, RELAY_ASSEMBLY -> CRAFT_GUI_H;
            default -> DEFAULT_GUI_H;
        };
        if (imageWidth != targetW || imageHeight != targetH) {
            imageWidth = targetW;
            imageHeight = targetH;
            leftPos = (width - imageWidth) / 2;
            topPos = (height - imageHeight) / 2;
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        if (menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT) {
            drawDeploymentTerminal(g, x, y);
            return;
        }
        if (menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR) {
            drawAssemblyClusterMonitor(g, x, y, partialTick);
            return;
        }
        if (isCraftTerminal()) {
            drawSpaceComputeCraftTerminal(g, x, y);
            return;
        }
        drawShell(g, x, y);
        drawBodyRail(g, x, y);
        drawStatusPanel(g, x + PANEL_X, y + PANEL_Y);
        drawActionPanel(g, x + ACTION_X, y + ACTION_Y);
    }

    private void drawAssemblyClusterMonitor(GuiGraphics g, int x, int y, float partialTick) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        g.fill(x + 7, y + 7, x + imageWidth - 7, y + imageHeight - 7, 0xFFD7D7D7);
        g.fill(x + 12, y + 12, x + imageWidth - 12, y + imageHeight - 12, 0xFFBEBEBE);
        g.fill(x + 18, y + 16, x + imageWidth - 18, y + 32, 0xFF223344);
        drawFit(g, title, x + 26, y + 21, 360, 0xFFEAF2FF);
        drawAssemblyAnimation(g, x + ASSEMBLY_MAP_X, y + ASSEMBLY_MAP_Y, partialTick);
        drawAssemblyBodySlider(g, x, y);
        drawAssemblyRightPanel(g, x + ASSEMBLY_RIGHT_X, y + ASSEMBLY_RIGHT_Y);
    }

    private void drawDeploymentTerminal(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        g.fill(x + 7, y + 7, x + imageWidth - 7, y + imageHeight - 7, 0xFFD7D7D7);
        g.fill(x + 12, y + 12, x + imageWidth - 12, y + imageHeight - 12, 0xFFBEBEBE);
        g.fill(x + 18, y + 16, x + imageWidth - 18, y + 32, 0xFF223344);
        drawFit(g, title, x + 26, y + 21, 360, 0xFFEAF2FF);

        panel(g, x + 20, y + 42, 130, 210);
        drawFit(g, Component.translatable("gui.ultratech.deployment.target_planet"), x + 30, y + 52, 100, 0xFF062A2E);
        line(g, x + 28, y + 65, 106);
        for (int i = 0; i < SpaceBody.IMPLEMENTED.size(); i++) {
            SpaceBody body = SpaceBody.IMPLEMENTED.get(i);
            int bx = x + 30 + (i % 2) * 54;
            int by = y + 74 + (i / 2) * 19;
            boolean selected = body.index() == menu.selectedBody();
            g.fill(bx, by, bx + 50, by + 15, selected ? 0xFF00D8FF : 0xFF252525);
            g.fill(bx + 2, by + 2, bx + 48, by + 13, selected ? 0xFF102E3A : 0xFFE2E2E2);
            drawFit(g, Component.translatable(body.nameKey()), bx + 5, by + 4, 40, selected ? 0xFFEAF2FF : 0xFF222222);
        }
        drawFit(g, Component.translatable("gui.ultratech.deployment.plan_level"), x + 30, y + 198, 100, 0xFF062A2E);
        for (int tier = 1; tier <= 7; tier++) {
            int bx = x + 30 + (tier - 1) * 15;
            boolean selected = tier == Math.max(1, menu.deploymentLevel());
            g.fill(bx, y + 216, bx + 13, y + 232, 0xFF111111);
            g.fill(bx + 1, y + 217, bx + 12, y + 231, selected ? 0xFF00D8FF : 0xFFE2E2E2);
            g.drawString(font, String.valueOf(tier), bx + 4, y + 221, selected ? 0xFFEAF2FF : 0xFF111111, false);
        }

        panel(g, x + 160, y + 42, 218, 210);
        drawFit(g, Component.translatable("gui.ultratech.deployment.plan_overview"), x + 172, y + 52, 190, 0xFF062A2E);
        line(g, x + 170, y + 66, 196);
        drawFit(g, Component.translatable("gui.ultratech.deployment.plan_id", menu.deploymentPlanId()), x + 174, y + 76, 176, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.target", Component.translatable(SpaceBody.byIndex(menu.selectedBody()).nameKey())), x + 174, y + 90, 176, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.type", Component.translatable("gui.ultratech.deployment.type.assembly_cluster")), x + 174, y + 104, 176, 0xFF333333);
        drawStatusLamp(g, x + 350, y + 78, 18);
        drawFit(g, Component.translatable("gui.ultratech.deployment.status", Component.translatable(deploymentStatus().translationKey())), x + 174, y + 120, 176, statusColor());
        drawFit(g, Component.translatable("gui.ultratech.deployment.condition", validationText()), x + 174, y + 134, 176, menu.deploymentValidationCode() == 0 ? 0xFF0A6B3D : 0xFF8A2020);
        drawFit(g, currentStepText(), x + 174, y + 148, 176, 0xFF333333);
        drawProgressBar(g, x + 174, y + 163, 176, 8, menu.deploymentProgress(), 0xFF00D8FF);
        drawFit(g, Component.translatable("gui.ultratech.deployment.progress", menu.deploymentProgress()), x + 174, y + 174, 82, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.stage", Math.max(0, menu.deploymentStage()), 5), x + 260, y + 174, 82, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.package", menu.deploymentPackageSubmitted() ? Component.translatable("gui.ultratech.deployment.submitted") : Component.translatable("gui.ultratech.deployment.not_submitted")), x + 174, y + 190, 176, menu.deploymentPackageSubmitted() ? 0xFF0A6B3D : 0xFF8A2020);
        drawFit(g, Component.translatable("gui.ultratech.deployment.time_used", formatMcTime(menu.deploymentElapsedSeconds())), x + 174, y + 205, 84, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.time_remaining", formatMcTime(menu.deploymentRemainingSeconds())), x + 264, y + 205, 84, 0xFF333333);

        panel(g, x + 388, y + 42, 150, 210);
        drawFit(g, Component.translatable("gui.ultratech.deployment.resource_cache"), x + 400, y + 52, 126, 0xFF062A2E);
        drawAssemblyMeterText(g, x + 400, y + 70, 124, Component.translatable("gui.ultratech.deployment.compute_cache"),
                menu.computeStored(), deploymentMeterFill(), 0xFF00D8FF);
        drawAssemblyMeterText(g, x + 400, y + 104, 124, Component.translatable("gui.ultratech.deployment.fe_cache"),
                menu.deploymentFeCache(), deploymentMeterFill(), 0xFFFFB347);
        line(g, x + 398, y + 139, 126);
        drawFit(g, Component.translatable("gui.ultratech.deployment.request_compute", menu.deploymentComputeRequest()), x + 400, y + 150, 126, 0xFF065E70);
        drawFit(g, Component.translatable("gui.ultratech.deployment.actual_compute", menu.deploymentComputeAllocated()), x + 400, y + 164, 126, 0xFF065E70);
        drawFit(g, Component.translatable("gui.ultratech.deployment.request_energy", menu.deploymentEnergyRequest()), x + 400, y + 181, 126, 0xFF8A5A00);
        drawFit(g, Component.translatable("gui.ultratech.deployment.actual_energy", menu.deploymentEnergyAllocated()), x + 400, y + 195, 126, 0xFF8A5A00);
        drawFit(g, Component.translatable("gui.ultratech.deployment.thread_level", Math.max(1, menu.deploymentLevel())), x + 400, y + 214, 126, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.deployment.hint_create"), x + 400, y + 231, 126, 0xFF333333);
        drawDeploymentControls(g, x + 26, y + 260);
    }

    private void drawSpaceComputeCraftTerminal(GuiGraphics g, int x, int y) {
        drawShell(g, x, y);
        drawFit(g, Component.translatable(craftTitleKey()), x + CRAFT_GRID_X, y + 22, 168, 0xFF062A2E);
        panel(g, x + CRAFT_TIER_X - 6, y + CRAFT_TIER_Y - 8, CRAFT_TIER_W + 12, 7 * (CRAFT_TIER_H + 4) + 12);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_tier"), x + CRAFT_TIER_X, y + CRAFT_TIER_Y - 2, CRAFT_TIER_W, 0xFF333333);
        for (int tier = 1; tier <= 7; tier++) {
            int by = y + CRAFT_TIER_Y + 14 + (tier - 1) * (CRAFT_TIER_H + 4);
            boolean selected = craftTier == tier;
            g.fill(x + CRAFT_TIER_X, by, x + CRAFT_TIER_X + CRAFT_TIER_W, by + CRAFT_TIER_H, selected ? 0xFF00D8FF : 0xFF252525);
            g.fill(x + CRAFT_TIER_X + 1, by + 1, x + CRAFT_TIER_X + CRAFT_TIER_W - 1, by + CRAFT_TIER_H - 1, selected ? 0xFF102E3A : 0xFFE2E2E2);
            drawFit(g, Component.literal("L" + tier), x + CRAFT_TIER_X + 16, by + 5, CRAFT_TIER_W - 20, selected ? 0xFFEAF2FF : 0xFF222222);
        }

        Optional<SpaceComputeStationAssemblyRecipe> recipe = craftRecipe();
        panel(g, x + CRAFT_GRID_X - 6, y + CRAFT_GRID_Y - 20, CRAFT_COLUMNS * CRAFT_SLOT + 12, CRAFT_ROWS * CRAFT_SLOT + 98);
        g.fill(x + CRAFT_GRID_X - 2, y + CRAFT_GRID_Y - 16, x + CRAFT_GRID_X + CRAFT_COLUMNS * CRAFT_SLOT + 2, y + CRAFT_GRID_Y - 3, 0xFF223344);
        drawFit(g, Component.translatable(craftJeiKey("tier"), craftTier), x + CRAFT_GRID_X + 4, y + CRAFT_GRID_Y - 14, 128, 0xFFEAF2FF);
        for (int row = 0; row < CRAFT_ROWS; row++) {
            for (int col = 0; col < CRAFT_COLUMNS; col++) {
                int sx = x + CRAFT_GRID_X + col * CRAFT_SLOT;
                int sy = y + CRAFT_GRID_Y + row * CRAFT_SLOT;
                slot(g, sx, sy);
            }
        }
        if (recipe.isPresent()) {
            List<SpaceComputeStationAssemblyRecipe.Entry> entries = recipe.get().entries();
            int visible = Math.min(entries.size(), CRAFT_COLUMNS * CRAFT_ROWS);
            for (int i = 0; i < visible; i++) {
                ItemStack[] stacks = entries.get(i).ingredient().getItems();
                if (stacks.length > 0 && !stacks[0].isEmpty()) {
                    int sx = x + CRAFT_GRID_X + (i % CRAFT_COLUMNS) * CRAFT_SLOT + 1;
                    int sy = y + CRAFT_GRID_Y + (i / CRAFT_COLUMNS) * CRAFT_SLOT + 1;
                    g.renderFakeItem(stacks[0], sx, sy);
                }
            }
            drawCraftCostPanel(g, x + CRAFT_COST_X, y + CRAFT_COST_Y, recipe.get());
            drawCraftResultPanel(g, x + CRAFT_RESULT_X, y + CRAFT_RESULT_Y, recipe.get());
        } else {
            drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_recipe_missing"), x + CRAFT_GRID_X + 8, y + CRAFT_GRID_Y + 34, 128, 0xFF8A2020);
        }
    }

    private void drawCraftCostPanel(GuiGraphics g, int x, int y, SpaceComputeStationAssemblyRecipe recipe) {
        g.fill(x, y, x + CRAFT_COLUMNS * CRAFT_SLOT, y + 56, 0xFFCFD3D6);
        g.fill(x + 3, y + 3, x + CRAFT_COLUMNS * CRAFT_SLOT - 3, y + 53, 0xFFE2E2E2);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_cost"), x + 8, y + 7, 128, 0xFF333333);
        drawFit(g, Component.translatable(craftJeiKey("compute"), compact(recipe.computeCost())), x + 8, y + 20, 128, 0xFF065E70);
        drawFit(g, Component.translatable(craftJeiKey("energy"), compactEnergy(recipe.energyCost())), x + 8, y + 32, 128, 0xFF8A5A00);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_energy_stored", menu.assemblyEnergyStored(), compactEnergy(recipe.energyCost())), x + 8, y + 44, 128, 0xFF8A5A00);
    }

    private void drawCraftResultPanel(GuiGraphics g, int x, int y, SpaceComputeStationAssemblyRecipe recipe) {
        panel(g, x, y, CRAFT_INFO_W, 158);
        drawFit(g, Component.translatable(craftJeiKey("output")), x + 12, y + 12, CRAFT_INFO_W - 24, 0xFF062A2E);
        line(g, x + 10, y + 27, CRAFT_INFO_W - 20);
        slot(g, x + 16, y + 42);
        g.renderFakeItem(recipe.getResultItem(), x + 17, y + 43);
        drawFit(g, recipe.getResultItem().getHoverName(), x + 44, y + 47, CRAFT_INFO_W - 54, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_terminal_hint"), x + 12, y + 76, CRAFT_INFO_W - 24, 0xFF333333);
        button(g, x + 12, y + 122, CRAFT_INFO_W - 24, 18, Component.translatable("gui.ultratech.space_industry.assembly_start", craftTier));
    }

    private void renderCraftTooltip(GuiGraphics g, int mouseX, int mouseY) {
        int localX = mouseX - leftPos;
        int localY = mouseY - topPos;
        Optional<SpaceComputeStationAssemblyRecipe> recipe = craftRecipe();
        if (recipe.isEmpty()) {
            return;
        }
        for (int i = 0; i < Math.min(recipe.get().entries().size(), CRAFT_COLUMNS * CRAFT_ROWS); i++) {
            int sx = CRAFT_GRID_X + (i % CRAFT_COLUMNS) * CRAFT_SLOT;
            int sy = CRAFT_GRID_Y + (i / CRAFT_COLUMNS) * CRAFT_SLOT;
            if (!inside(localX, localY, sx, sy, CRAFT_SLOT, CRAFT_SLOT)) {
                continue;
            }
            SpaceComputeStationAssemblyRecipe.Entry entry = recipe.get().entries().get(i);
            ItemStack[] stacks = entry.ingredient().getItems();
            if (stacks.length == 0 || stacks[0].isEmpty()) {
                return;
            }
            g.renderTooltip(font, List.of(
                    stacks[0].getHoverName(),
                    Component.translatable("jei.ultratech.space_compute_station_assembly.count", entry.count()).withStyle(ChatFormatting.GOLD),
                    Component.translatable("jei.ultratech.space_compute_station_assembly.group." + entry.group()).withStyle(ChatFormatting.GRAY)
            ), Optional.empty(), mouseX, mouseY);
            return;
        }
    }

    private Optional<SpaceComputeStationAssemblyRecipe> craftRecipe() {
        if (minecraft == null || minecraft.level == null) {
            return Optional.empty();
        }
        return minecraft.level.getRecipeManager().getAllRecipesFor(craftRecipeType()).stream()
                .filter(recipe -> recipe.tier() == craftTier)
                .min(Comparator.comparing(recipe -> recipe.getId().toString()));
    }

    private boolean isCraftTerminal() {
        return menu.kind() == SpaceIndustryTerminalKind.SPACE_COMPUTE_ASSEMBLY
                || menu.kind() == SpaceIndustryTerminalKind.PROBE_ASSEMBLY
                || menu.kind() == SpaceIndustryTerminalKind.RELAY_ASSEMBLY;
    }

    private boolean isDeploymentSystemTerminal() {
        return menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT
                || menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR;
    }

    private RecipeType<SpaceComputeStationAssemblyRecipe> craftRecipeType() {
        return switch (menu.kind()) {
            case PROBE_ASSEMBLY -> ModRecipes.PLANETARY_PROBE_ASSEMBLY_TYPE;
            case RELAY_ASSEMBLY -> ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_TYPE;
            default -> ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_TYPE;
        };
    }

    private String craftJeiBase() {
        return switch (menu.kind()) {
            case PROBE_ASSEMBLY -> "jei.ultratech.planetary_probe_assembly";
            case RELAY_ASSEMBLY -> "jei.ultratech.relay_signal_station_assembly";
            default -> "jei.ultratech.space_compute_station_assembly";
        };
    }

    private String craftJeiKey(String suffix) {
        return craftJeiBase() + "." + suffix;
    }

    private String craftTitleKey() {
        return switch (menu.kind()) {
            case PROBE_ASSEMBLY -> "gui.ultratech.space_industry.probe_assembly_recipe_title";
            case RELAY_ASSEMBLY -> "gui.ultratech.space_industry.relay_assembly_recipe_title";
            default -> "gui.ultratech.space_industry.assembly_recipe_title";
        };
    }

    private void drawAssemblyBodySlider(GuiGraphics g, int x, int y) {
        int sx = x + ASSEMBLY_TOP_SLIDER_X;
        int sy = y + ASSEMBLY_TOP_SLIDER_Y;
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_overview",
                Component.translatable(SpaceBody.byIndex(menu.selectedBody()).nameKey())), x + 28, sy - 1, 86, 0xFF111111);
        g.fill(sx, sy, sx + ASSEMBLY_TOP_SLIDER_W, sy + ASSEMBLY_TOP_SLIDER_H, 0xFF1C1C1C);
        g.fill(sx + 2, sy + 3, sx + ASSEMBLY_TOP_SLIDER_W - 2, sy + ASSEMBLY_TOP_SLIDER_H - 3, 0xFFE2E2E2);
        int max = Math.max(1, SpaceBody.IMPLEMENTED.size() - 1);
        int thumbX = sx + menu.selectedBody() * (ASSEMBLY_TOP_SLIDER_W - 18) / max;
        g.fill(thumbX - 2, sy - 4, thumbX + 20, sy + ASSEMBLY_TOP_SLIDER_H + 4, 0xFF00D8FF);
        g.fill(thumbX + 1, sy - 1, thumbX + 17, sy + ASSEMBLY_TOP_SLIDER_H + 1, 0xFFEAF2FF);
    }

    private void drawAssemblyAnimation(GuiGraphics g, int x, int y, float partialTick) {
        panel(g, x, y, ASSEMBLY_MAP_W, ASSEMBLY_MAP_H);
        int sceneX = x + 4;
        int sceneY = y + 4;
        int sceneW = ASSEMBLY_MAP_W - 8;
        int sceneH = ASSEMBLY_MAP_H - 8;
        g.fill(sceneX, sceneY, sceneX + sceneW, sceneY + sceneH, 0xFF07111B);
        long time = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : System.currentTimeMillis() / 50L;
        double t = time + partialTick;
        int body = menu.selectedBody();
        int difficulty = bodyDifficulty(body);
        for (int i = 0; i < 54; i++) {
            int drift = (int) Math.round(time * (0.25D + difficulty * 0.03D));
            int sx = sceneX + 8 + Math.floorMod(i * 41 + drift * (1 + i % 3), Math.max(1, sceneW - 16));
            int sy = sceneY + 8 + Math.floorMod(i * 29 + body * 17, Math.max(1, sceneH - 20));
            int c = i % 11 == 0 ? 0xFFEAF2FF : i % 4 == 0 ? 0xFF5380AA : 0xFF24435F;
            g.fill(sx, sy, sx + (i % 11 == 0 ? 2 : 1), sy + 1, c);
        }

        if (!hasAssemblyWork()) {
            drawIdleAssemblyCanvas(g, sceneX, sceneY, sceneW, sceneH, t);
            return;
        }

        int cx = sceneX + 92;
        int cy = sceneY + 72;
        int planet = switch (body) {
            case 1 -> 24;
            case 2 -> 26;
            case 3 -> 28;
            case 4, 5 -> 20;
            default -> 26;
        };
        drawOrbitArc(g, cx, cy, planet + 42, Math.max(12, planet / 3), 0x335A7CAA, t * 0.4D);
        drawOrbitArc(g, cx, cy, planet + 56, Math.max(14, planet / 2), 0x5538D7FF, -t * 0.8D);
        AssemblyTargetBodyRenderer.render(g, cx - 88, cy - 78, 176, 158, partialTick, body, assemblyProgress());

        int hubX = sceneX + 250 + body * 5;
        int hubY = sceneY + 96 + (body % 3 - 1) * 6;
        int segments = 6 + Math.min(3, body);
        int cycle = 34 + difficulty * 5;
        int buildStep = Math.floorMod((int) (time / cycle) + body, segments);
        int stepTick = Math.floorMod((int) time + body * 7, cycle);
        int unfold = Math.min(100, stepTick * 100 / cycle);

        drawOrbitArc(g, hubX, hubY, 76 + body * 6, 28 + body * 2, 0x6638D7FF, t);
        drawOrbitArc(g, hubX, hubY, 96 + body * 4, 38 + body * 2, 0x4457D36A, -t * 0.7D);
        drawPulseLine(g, cx + planet + 46, cy, hubX - 86, hubY, t, 0xFF00D8FF);
        AssemblyClusterSceneRenderer.render(g, sceneX + 92, sceneY + 8, sceneW - 128, sceneH - 72, partialTick,
                body, assemblyProgress(), assemblyRobotCount(), assemblyProgress() > 65);
        drawPulseLine(g, sceneX + sceneW - 46, sceneY + 58 + body * 2, hubX + 88, hubY, t + 9.0D, 0xFF57D36A);

        int infoY = sceneY + sceneH - 58;
        g.fill(sceneX + 8, infoY, sceneX + sceneW - 8, sceneY + sceneH - 8, 0xCC07111B);
        g.fill(sceneX + 8, infoY, sceneX + sceneW - 8, infoY + 1, 0xFF00D8FF);
        int progressW = (sceneW - 28) * assemblyProgress() / 100;
        g.fill(sceneX + 14, infoY - 10, sceneX + sceneW - 14, infoY - 5, 0xFF111111);
        g.fill(sceneX + 15, infoY - 9, sceneX + 15 + progressW, infoY - 6, 0xFF00D8FF);
        drawAssemblyProjectInfo(g, sceneX + 14, infoY + 8);
    }

    private void drawIdleAssemblyCanvas(GuiGraphics g, int sceneX, int sceneY, int sceneW, int sceneH, double time) {
        int cx = sceneX + sceneW / 2;
        int cy = sceneY + sceneH / 2;
        g.fill(cx - 82, cy - 18, cx + 82, cy + 20, 0x8807111B);
        g.fill(cx - 82, cy - 18, cx + 82, cy - 17, 0x664A6C8A);
        g.fill(cx - 82, cy + 19, cx + 82, cy + 20, 0x664A6C8A);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_idle_title"), cx - 72, cy - 9, 144, 0xFFEAF2FF);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_idle_hint"), cx - 72, cy + 3, 144, 0xFF8AA0B8);
    }

    private void drawAssemblyProjectInfo(GuiGraphics g, int x, int y) {
        Component body = Component.translatable(SpaceBody.byIndex(menu.selectedBody()).nameKey());
        int c0 = 0xFFEAF2FF;
        int c1 = 0xFFB8C9D9;
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_project", body), x, y, 112, c0);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_stage", currentStage()), x + 118, y, 96, c0);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_used_time", usedMcTime()), x + 232, y, 104, c0);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_plan_id", menu.deploymentPlanId()), x, y + 12, 112, c1);
        drawFit(g, currentStepText(), x + 118, y + 12, 108, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_remaining_time", remainingMcTime()), x + 232, y + 12, 104, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_type", Component.translatable("gui.ultratech.deployment.type.assembly_cluster")), x, y + 24, 118, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_total_progress", assemblyProgress()), x + 118, y + 24, 96, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_total_time", totalMcTime()), x + 232, y + 24, 104, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_target", body), x, y + 36, 118, c1);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_altitude", orbitAltitudeKm(menu.selectedBody())), x + 118, y + 36, 96, c1);
    }

    private void drawAssemblyTruss(GuiGraphics g, int hubX, int hubY, int body, int buildStep, int unfold) {
        int length = 54 + body * 4;
        int glow = Math.min(255, 70 + unfold);
        int color = 0xFF5A7288;
        for (int x = -length; x <= length; x += 8) {
            g.fill(hubX + x, hubY - 2, hubX + x + 5, hubY + 2, color);
            if ((x / 8 + buildStep) % 2 == 0) {
                g.fill(hubX + x, hubY - 8, hubX + x + 1, hubY + 8, 0xFF2D4050);
            }
        }
        g.fill(hubX - length, hubY - 1, hubX + length, hubY + 1, 0xFFBEEFFF);
        g.fill(hubX - 1, hubY - 42, hubX + 1, hubY + 44, 0xFFBEEFFF);
        int pulseColor = (glow << 24) | 0x00D8FF;
        g.fill(hubX - length + buildStep * 7, hubY - 3, hubX - length + buildStep * 7 + 6, hubY + 3, pulseColor);
    }

    private void drawRingedPlanet(GuiGraphics g, int cx, int cy, int r, int planetColor, double time) {
        int ringRx = r + 44;
        int ringRy = Math.max(8, r / 4);
        drawTiltedRing(g, cx, cy + 1, ringRx, ringRy, 180, 360, 0xFF6F7A88, 2);
        drawTiltedRing(g, cx, cy, ringRx - 6, Math.max(5, ringRy - 3), 180, 360, 0xFFB7C1CC, 1);
        drawCircle(g, cx, cy, r + 2, 0xFF111111);
        drawCircle(g, cx, cy, r - 1, planetColor);
        int shade = 0x33000000 | (planetColor & 0x00FFFFFF);
        g.fill(cx - r + 6, cy - r / 2, cx + r - 8, cy - r / 2 + 1, 0x66FFFFFF);
        g.fill(cx - r + 12, cy + r / 3, cx + r - 12, cy + r / 3 + 2, shade);
        drawTiltedRing(g, cx, cy + 1, ringRx, ringRy, 0, 180, 0xFF00D8FF, 2);
        drawTiltedRing(g, cx, cy + 2, ringRx - 8, Math.max(5, ringRy - 4), 0, 180, 0xFFEAF2FF, 1);
        int glint = (int) (Math.sin(time / 10.0D) * 10.0D);
        g.fill(cx + ringRx / 2 + glint, cy + ringRy / 2 - 1, cx + ringRx / 2 + glint + 5, cy + ringRy / 2 + 1, 0xAAEAF2FF);
    }

    private void drawTiltedRing(GuiGraphics g, int cx, int cy, int rx, int ry, int startDeg, int endDeg, int color, int thickness) {
        for (int deg = startDeg; deg <= endDeg; deg += 2) {
            double radians = Math.toRadians(deg);
            int px = cx + (int) Math.round(Math.cos(radians) * rx);
            int py = cy + (int) Math.round(Math.sin(radians) * ry);
            g.fill(px - thickness / 2, py - thickness / 2, px + thickness, py + thickness, color);
        }
    }

    private void drawTargetBody(GuiGraphics g, int cx, int cy, int r, int body, double time) {
        int color = planetColor(body);
        if (body == 5) {
            drawAnimatedIrregularBody(g, cx, cy, r, color, time);
            drawOrbitalBeacons(g, cx, cy, r + 28, Math.max(7, r / 4), time, body);
            return;
        }
        int halo = body == 3 ? 0x44FFD36A : body >= 4 ? 0x3345B9FF : 0x3300D8FF;
        drawCircle(g, cx, cy, r + 6, halo);
        drawCircle(g, cx, cy, r + 2, 0xFF05070C);
        drawCircle(g, cx, cy, r, color);
        drawRotatingLatitudeBands(g, cx, cy, r, body, time);
        drawRotatingLandmarks(g, cx, cy, r, body, time);
        drawTerminator(g, cx, cy, r, time + body * 21.0D);
        int glint = (int) (Math.sin(time / 13.0D + body) * (r / 3.0D));
        g.fill(cx - r / 2 + glint, cy - r / 2, cx + r / 3 + glint, cy - r / 2 + 1, 0x77FFFFFF);
        drawTiltedRing(g, cx, cy, r + 30, Math.max(7, r / 5), 180, 360, 0x885A6A78, 1);
        drawOrbitalBeacons(g, cx, cy, r + 30, Math.max(7, r / 5), time, body);
        drawTiltedRing(g, cx, cy, r + 30, Math.max(7, r / 5), 0, 180, body == 3 ? 0xCCFFD36A : 0xCC00D8FF, 1);
    }

    private void drawIrregularBody(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int span = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            int notch = Math.floorMod(dy * 7, 9) - 4;
            g.fill(cx - span + Math.max(0, notch), cy + dy, cx + span + 1 + Math.min(0, notch), cy + dy + 1, color);
        }
        drawCraterPatch(g, cx - 8, cy - 7, 5);
        drawCraterPatch(g, cx + 9, cy + 10, 4);
    }

    private void drawAnimatedIrregularBody(GuiGraphics g, int cx, int cy, int r, int color, double time) {
        drawCircle(g, cx, cy, r + 5, 0x3345B9FF);
        for (int dy = -r; dy <= r; dy++) {
            int span = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            int notch = Math.floorMod(dy * 7 + (int) Math.round(time * 0.6D), 9) - 4;
            g.fill(cx - span + Math.max(0, notch), cy + dy, cx + span + 1 + Math.min(0, notch), cy + dy + 1, color);
            if (Math.floorMod(dy + (int) time, 8) == 0) {
                g.fill(cx - span / 2, cy + dy, cx + span / 2, cy + dy + 1, 0x55855C42);
            }
        }
        int drift = Math.floorMod((int) Math.round(time * 0.8D), Math.max(1, r * 2));
        drawCraterPatch(g, cx - r + 6 + drift / 3, cy - 7, 5);
        drawCraterPatch(g, cx + 9 - drift / 4, cy + 10, 4);
        drawTerminator(g, cx, cy, r, time);
        drawTiltedRing(g, cx, cy, r + 28, Math.max(7, r / 4), 180, 360, 0x885A6A78, 1);
        drawTiltedRing(g, cx, cy, r + 28, Math.max(7, r / 4), 0, 180, 0xCC57D36A, 1);
    }

    private void drawRotatingLatitudeBands(GuiGraphics g, int cx, int cy, int r, int body, double time) {
        int phase = Math.floorMod((int) Math.round(time * (0.7D + body * 0.08D)), Math.max(1, r * 3));
        int[] ys = switch (body) {
            case 1 -> new int[]{-8, 7, 15};
            case 2 -> new int[]{-14, -3, 11};
            case 3 -> new int[]{-16, -8, 1, 12};
            case 4 -> new int[]{-7, 8};
            default -> new int[]{-9, 6, 16};
        };
        int bandColor = switch (body) {
            case 1 -> 0xAA8C3A24;
            case 2 -> 0x99F2D493;
            case 3 -> 0xAAFFF0A0;
            case 4 -> 0xAAEAF2FF;
            default -> 0x55444444;
        };
        int altColor = switch (body) {
            case 1 -> 0xAAEAB07A;
            case 2 -> 0xAA8B6A4A;
            case 3 -> 0x88B98537;
            case 4 -> 0x8878B8FF;
            default -> 0x66444444;
        };
        for (int i = 0; i < ys.length; i++) {
            int y = cy + ys[i];
            int dy = y - cy;
            int span = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            int width = Math.max(8, span / 2 + (phase + i * 11) % Math.max(8, span));
            int start = cx - span + Math.floorMod(phase + i * 13, Math.max(1, span));
            int end = Math.min(cx + span, start + width);
            g.fill(Math.max(cx - span, start), y, end, y + 2 + i % 2, i % 2 == 0 ? bandColor : altColor);
            if (end >= cx + span - 1) {
                int wrapEnd = cx - span + (end - (cx + span));
                g.fill(cx - span, y, Math.min(cx + span, wrapEnd), y + 2 + i % 2, i % 2 == 0 ? bandColor : altColor);
            }
        }
    }

    private void drawRotatingLandmarks(GuiGraphics g, int cx, int cy, int r, int body, double time) {
        double speed = time / (18.0D + body * 3.0D);
        if (body == 0) {
            drawOrbitingSurfacePatch(g, cx, cy, r, speed, -0.35D, 6, 0x66444444);
            drawOrbitingSurfacePatch(g, cx, cy, r, speed + 2.3D, 0.25D, 5, 0x66444444);
            drawOrbitingSurfacePatch(g, cx, cy, r, speed + 4.4D, 0.55D, 4, 0x66444444);
        } else if (body == 4) {
            drawOrbitingSurfacePatch(g, cx, cy, r, speed, -0.12D, 5, 0xCCEAF2FF);
            drawOrbitingSurfacePatch(g, cx, cy, r, speed + 2.8D, 0.35D, 3, 0xAA78B8FF);
        }
    }

    private void drawOrbitingSurfacePatch(GuiGraphics g, int cx, int cy, int r, double phase, double latitude, int radius, int color) {
        int px = cx + (int) Math.round(Math.sin(phase) * r * 0.58D);
        int py = cy + (int) Math.round(latitude * r);
        int localSpan = (int) Math.sqrt(Math.max(0, r * r - (py - cy) * (py - cy)));
        if (Math.abs(px - cx) < localSpan - radius) {
            drawSmallDisc(g, px, py, radius, color);
        }
    }

    private void drawSmallDisc(GuiGraphics g, int cx, int cy, int radius, int color) {
        for (int dy = -radius; dy <= radius; dy++) {
            int span = (int) Math.sqrt(Math.max(0, radius * radius - dy * dy));
            g.fill(cx - span, cy + dy, cx + span + 1, cy + dy + 1, color);
        }
    }

    private void drawTerminator(GuiGraphics g, int cx, int cy, int r, double time) {
        int offset = (int) Math.round(Math.sin(time / 42.0D) * r * 0.28D);
        for (int dy = -r; dy <= r; dy++) {
            int span = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            int shadeStart = Math.max(cx - span, cx + offset);
            g.fill(shadeStart, cy + dy, cx + span + 1, cy + dy + 1, 0x55000000);
        }
    }

    private void drawOrbitalBeacons(GuiGraphics g, int cx, int cy, int rx, int ry, double time, int body) {
        int accent = body == 3 ? 0xFFFFD36A : body >= 4 ? 0xFF57D36A : 0xFF00D8FF;
        for (int i = 0; i < 3; i++) {
            double radians = Math.toRadians((time * (1.8D + body * 0.2D) + i * 120.0D) % 360.0D);
            int px = cx + (int) Math.round(Math.cos(radians) * rx);
            int py = cy + (int) Math.round(Math.sin(radians) * ry);
            g.fill(px - 2, py - 2, px + 3, py + 3, 0xFF07111B);
            g.fill(px - 1, py - 1, px + 2, py + 2, accent);
        }
    }

    private void drawCraterPatch(GuiGraphics g, int cx, int cy, int radius) {
        for (int dy = -radius; dy <= radius; dy++) {
            int span = (int) Math.sqrt(Math.max(0, radius * radius - dy * dy));
            g.fill(cx - span, cy + dy, cx + span + 1, cy + dy + 1, 0x66444444);
        }
    }

    private void drawOrbitArc(GuiGraphics g, int cx, int cy, int rx, int ry, int color, double time) {
        int offset = Math.floorMod((int) Math.round(time), 18);
        for (int deg = 0; deg < 360; deg += 6) {
            if (Math.floorMod(deg / 6 + offset, 5) == 0) {
                continue;
            }
            double radians = Math.toRadians(deg);
            int px = cx + (int) Math.round(Math.cos(radians) * rx);
            int py = cy + (int) Math.round(Math.sin(radians) * ry);
            g.fill(px, py, px + 2, py + 1, color);
        }
    }

    private void drawStationCore(GuiGraphics g, int hubX, int hubY, int body, double time) {
        int glow = body == 3 ? 0xFFFFD36A : body >= 4 ? 0xFF57D36A : 0xFF00D8FF;
        g.fill(hubX - 13, hubY - 14, hubX + 14, hubY + 15, 0xFF05070C);
        g.fill(hubX - 9, hubY - 10, hubX + 10, hubY + 11, 0xFF8AA0B8);
        g.fill(hubX - 5, hubY - 6, hubX + 6, hubY + 7, glow);
        g.fill(hubX - 20, hubY - 1, hubX + 21, hubY + 2, 0xFFEAF2FF);
        g.fill(hubX - 1, hubY - 22, hubX + 2, hubY + 23, 0xFFEAF2FF);
        int pulse = Math.floorMod((int) time, 16);
        g.fill(hubX - 16 - pulse / 3, hubY - 16, hubX - 10, hubY - 15, glow);
        g.fill(hubX + 11, hubY + 15, hubX + 17 + pulse / 3, hubY + 16, glow);
    }

    private void drawSolarWing(GuiGraphics g, int rootX, int rootY, int sx, int sy, int buildStep, int unfold, int index) {
        int stage = Math.min(100, index < buildStep ? 100 : index == buildStep ? unfold : 0);
        int mast = 18 + stage * 34 / 100;
        int endX = rootX + sx * mast;
        int endY = rootY + sy * (mast / 2);
        drawPulseLine(g, rootX, rootY, endX, endY, index * 3.0D, stage >= 100 ? 0xFF00D8FF : 0xFF8AA0B8);
        int panels = Math.max(1, stage * 5 / 100);
        for (int i = 0; i < panels; i++) {
            int px = rootX + sx * (12 + i * 10);
            int py = rootY + sy * (6 + i * 5);
            int w = 9 + Math.min(5, stage / 25);
            int h = 13;
            g.fill(px - w / 2, py - h / 2, px + w / 2 + 1, py + h / 2 + 1, 0xFF07111B);
            g.fill(px - w / 2 + 1, py - h / 2 + 1, px + w / 2, py + h / 2, stage >= 100 ? 0xFFBEEFFF : 0xFFFFD36A);
            g.fill(px - w / 2 + 2, py - h / 2 + 2, px + w / 2 - 1, py - h / 2 + 3, 0xFF00D8FF);
        }
    }

    private void drawHabModule(GuiGraphics g, int x, int y, int buildStep, int unfold, int index, int color) {
        int stage = Math.min(100, index < buildStep ? 100 : index == buildStep ? unfold : 0);
        int w = 8 + stage * 18 / 100;
        g.fill(x - 2, y - 9, x + w + 2, y + 10, 0xFF05070C);
        g.fill(x, y - 7, x + w, y + 8, 0xFF8AA0B8);
        g.fill(x + 2, y - 4, x + Math.max(4, w - 2), y + 5, color);
        for (int i = 4; i < w - 2; i += 7) {
            g.fill(x + i, y - 5, x + i + 2, y - 2, 0xFFEAF2FF);
        }
    }

    private void drawHeatShieldPetals(GuiGraphics g, int x, int y, int buildStep, int unfold, int index) {
        int stage = Math.min(100, index < buildStep ? 100 : index == buildStep ? unfold : 0);
        int spread = 8 + stage * 22 / 100;
        for (int i = -2; i <= 2; i++) {
            int px = x + i * 7;
            int py = y + Math.abs(i) * 3;
            g.fill(px - 4, py - spread / 2, px + 5, py + spread / 2, 0xFF3A2A21);
            g.fill(px - 3, py - spread / 2 + 1, px + 4, py + spread / 2 - 1, 0xFFFFB347);
        }
    }

    private void drawMiningBoom(GuiGraphics g, int x, int y, int buildStep, int unfold, int index) {
        int stage = Math.min(100, index < buildStep ? 100 : index == buildStep ? unfold : 0);
        int length = 12 + stage * 38 / 100;
        g.fill(x - 2, y - 2, x + 3, y + 3, 0xFFBEEFFF);
        drawPulseLine(g, x, y, x + length, y + 12, stage, 0xFFFFD36A);
        int headX = x + length;
        int headY = y + 12;
        g.fill(headX - 4, headY - 3, headX + 5, headY + 4, 0xFF111820);
        g.fill(headX - 2, headY - 1, headX + 3, headY + 2, 0xFF57D36A);
    }

    private void drawCargoDock(GuiGraphics g, int x, int y, int body) {
        int accent = body == 3 ? 0xFFFFD36A : body >= 4 ? 0xFF57D36A : 0xFF00D8FF;
        g.fill(x - 12, y - 10, x + 20, y + 46, 0xFF05070C);
        g.fill(x - 8, y - 6, x + 16, y + 42, 0xFF2C3844);
        g.fill(x - 5, y - 3, x + 13, y + 11, 0xFF8AA0B8);
        g.fill(x - 3, y + 18, x + 11, y + 32, accent);
        g.fill(x - 12, y + 43, x + 20, y + 45, accent);
    }

    private void drawAssemblyArray(GuiGraphics g, int hubX, int hubY, int sx, int sy, int buildStep, int unfold, int index) {
        int stage = Math.min(100, index < buildStep ? 100 : index == buildStep ? unfold : 0);
        int mast = 18 + stage * 28 / 100;
        int baseX = hubX + sx * 12;
        int baseY = hubY + sy * 8;
        int endX = baseX + sx * mast;
        int endY = baseY + sy * (mast / 2);
        drawPulseLine(g, baseX, baseY, endX, endY, index * 5.0D, stage >= 100 ? 0xFF00D8FF : 0xFF8AA0B8);
        int panels = Math.max(1, stage * 4 / 100);
        for (int i = 0; i < panels; i++) {
            int px = baseX + sx * (14 + i * 10);
            int py = baseY + sy * (7 + i * 5);
            int w = 7 + Math.min(5, stage / 20);
            int h = 12;
            g.fill(px - w / 2, py - h / 2, px + w / 2 + 1, py + h / 2 + 1, 0xFF111820);
            g.fill(px - w / 2 + 1, py - h / 2 + 1, px + w / 2, py + h / 2, stage >= 100 ? 0xFFBEEFFF : 0xFFFFD36A);
            if (stage >= 100) {
                g.fill(px - w / 2 + 2, py - h / 2 + 2, px + w / 2 - 1, py - h / 2 + 3, 0xFF00D8FF);
            }
        }
    }

    private void drawPulseLine(GuiGraphics g, int sx, int sy, int ex, int ey, double time, int color) {
        for (int i = 0; i <= 16; i++) {
            double p = i / 16.0D;
            int px = (int) Math.round(sx + (ex - sx) * p);
            int py = (int) Math.round(sy + (ey - sy) * p);
            boolean bright = Math.floorMod((int) (time / 2.0D) + i, 5) == 0;
            g.fill(px, py, px + (bright ? 3 : 2), py + 1, bright ? 0xFFEAF2FF : color);
        }
    }

    private void drawMovingRobot(GuiGraphics g, int sx, int sy, int ex, int ey, double p, int color) {
        int px = (int) Math.round(sx + (ex - sx) * p);
        int py = (int) Math.round(sy + (ey - sy) * p - Math.sin(p * Math.PI) * 8.0D);
        g.fill(px - 3, py - 3, px + 4, py + 4, 0xFF05070C);
        g.fill(px - 2, py - 2, px + 3, py + 3, color);
        g.fill(px, py, px + 1, py + 1, 0xFFEAF2FF);
    }

    private void drawWeldingSpark(GuiGraphics g, int x, int y, double time) {
        int pulse = Math.floorMod((int) time, 12);
        g.fill(x - 2, y - 2, x + 3, y + 3, pulse < 6 ? 0xFFFFD36A : 0xFF00D8FF);
        g.fill(x - 8 - pulse / 3, y, x - 3, y + 1, 0x99FFD36A);
        g.fill(x + 4, y, x + 9 + pulse / 3, y + 1, 0x99FFD36A);
        g.fill(x, y - 8 - pulse / 3, x + 1, y - 3, 0x99EAF2FF);
        g.fill(x, y + 4, x + 1, y + 9 + pulse / 3, 0x99EAF2FF);
    }

    private void drawAssemblyRightPanel(GuiGraphics g, int x, int y) {
        panel(g, x, y, ASSEMBLY_RIGHT_W, ASSEMBLY_RIGHT_H);
        drawStatusLamp(g, x + ASSEMBLY_RIGHT_W - 26, y + 6, 14);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_power_compute"), x + 8, y + 8, ASSEMBLY_RIGHT_W - 24, 0xFF111111);
        drawAssemblyMeterText(g, x + 8, y + 22, ASSEMBLY_RIGHT_W - 26,
                Component.translatable("gui.ultratech.space_industry.assembly_compute_short"),
                menu.deploymentComputeAllocated() + " / " + menu.deploymentComputeRequest(),
                deploymentMeterFill(), 0xFF00D8FF);
        drawAssemblyMeterText(g, x + 8, y + 54, ASSEMBLY_RIGHT_W - 26,
                Component.translatable("gui.ultratech.space_industry.assembly_energy_short"),
                menu.deploymentEnergyAllocated() + " / " + menu.deploymentEnergyRequest(),
                deploymentMeterFill(), 0xFFFFB347);
        java.util.List<Row> rows = assemblyRows();
        int maxScroll = Math.max(0, rows.size() - ASSEMBLY_VISIBLE_ROWS);
        panelScroll = Math.max(0, Math.min(panelScroll, maxScroll));
        for (int i = 0; i < ASSEMBLY_VISIBLE_ROWS && i + panelScroll < rows.size(); i++) {
            Row row = rows.get(i + panelScroll);
            int rowY = y + 94 + i * 11;
            if (row.separator()) {
                g.fill(x + 8, rowY + 4, x + ASSEMBLY_RIGHT_W - 16, rowY + 5, 0xFF00D8FF);
            } else {
                drawFit(g, row.text(), x + 8, rowY, ASSEMBLY_RIGHT_W - 24, row.color());
            }
        }
        drawSlider(g, x + ASSEMBLY_RIGHT_W - 10, y + 88, 5, ASSEMBLY_RIGHT_H - 98, panelScroll, maxScroll, 0xFFE2E2E2);
    }

    private void drawDeploymentControls(GuiGraphics g, int x, int y) {
        int w = 94;
        button(g, x, y, w, 16, Component.translatable("gui.ultratech.deployment.submit_package"));
        button(g, x + 100, y, w, 16, Component.translatable("gui.ultratech.deployment.start"));
        button(g, x + 200, y, w, 16, Component.translatable("gui.ultratech.deployment.pause"));
        button(g, x + 300, y, w, 16, Component.translatable("gui.ultratech.deployment.accelerate"));
        button(g, x + 400, y, w, 16, Component.translatable("gui.ultratech.deployment.emergency_stop"));
    }

    private void drawAssemblyMeter(GuiGraphics g, int x, int y, int w, Component label, String value, int actual, int request, int color) {
        drawFit(g, label, x, y, 32, 0xFF333333);
        drawFit(g, Component.literal(value), x, y + 10, w, 0xFF333333);
        int barY = y + 21;
        g.fill(x, barY, x + w, barY + 5, 0xFF111111);
        g.fill(x + 1, barY + 1, x + w - 1, barY + 4, 0xFFCFCFCF);
        int fill = request <= 0 ? 0 : Math.max(0, Math.min(w - 2, (w - 2) * actual / Math.max(1, request)));
        g.fill(x + 1, barY + 1, x + 1 + fill, barY + 4, color);
    }

    private void drawAssemblyMeterText(GuiGraphics g, int x, int y, int w, Component label, String value, int fillPercent, int color) {
        drawFit(g, label, x, y, 44, 0xFF333333);
        drawFit(g, Component.literal(value), x, y + 10, w, 0xFF333333);
        int barY = y + 21;
        g.fill(x, barY, x + w, barY + 5, 0xFF111111);
        g.fill(x + 1, barY + 1, x + w - 1, barY + 4, 0xFFCFCFCF);
        int fill = Math.max(0, Math.min(w - 2, (w - 2) * Math.max(0, Math.min(100, fillPercent)) / 100));
        g.fill(x + 1, barY + 1, x + 1 + fill, barY + 4, color);
    }

    private void drawAssemblyCard(GuiGraphics g, int x, int y, int w, String title, String lineA, String lineB) {
        g.fill(x, y, x + w, y + 40, 0xFF111111);
        g.fill(x + 2, y + 2, x + w - 2, y + 38, 0xFFE2E2E2);
        drawFit(g, Component.literal(title), x + 6, y + 5, w - 12, 0xFF111111);
        drawFit(g, Component.literal(lineA), x + 6, y + 17, w - 12, 0xFF065E70);
        drawFit(g, Component.literal(lineB), x + 6, y + 28, w - 12, 0xFF333333);
    }

    private java.util.List<Row> assemblyRows() {
        int robots = assemblyRobotCount();
        int completedParts = completedAssemblyPanels();
        Component body = Component.translatable(SpaceBody.byIndex(menu.selectedBody()).nameKey());
        if (!hasAssemblyWork()) {
            return java.util.List.of(
                    row(Component.translatable("gui.ultratech.space_industry.assembly_current_detail"), 0xFF111111),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_selected_body", body), 0xFF333333),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_no_thread"), menu.deploymentValidationCode() == 0 ? 0xFF333333 : 0xFF8A2020),
                    row(validationText(), menu.deploymentValidationCode() == 0 ? 0xFF333333 : 0xFF8A2020),
                    separator(),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_devices"), 0xFF111111),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_robot_total", 0), 0xFF333333),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_distribution_empty"), 0xFF333333),
                    separator(),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_environment"), 0xFF111111),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_environment_target", environmentLine(menu.selectedBody())), 0xFF333333),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_signal", signalPercent()), 0xFF065E70),
                    row(Component.translatable("gui.ultratech.space_industry.assembly_monitor_locked"), 0xFF8A2020)
            );
        }
        return java.util.List.of(
                row(Component.translatable("gui.ultratech.space_industry.assembly_current_detail"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_project", body), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_stage", currentStage()), 0xFF333333),
                row(currentStepText(), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_structure", completedParts), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_status", Component.translatable(deploymentStatus().translationKey())), statusColor()),
                row(Component.translatable("gui.ultratech.space_industry.assembly_accelerate_cost", menu.deploymentComputeRequest()), 0xFF8A2020),
                separator(),
                row(Component.translatable("gui.ultratech.space_industry.assembly_devices"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_robot_total", robots), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_level_distribution_full",
                        menu.deploymentRobotsL3(), menu.deploymentRobotsL4(), menu.deploymentRobotsL5(),
                        menu.deploymentRobotsL6(), menu.deploymentRobotsL7()), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_health", deploymentHealthText()), 0xFF0A6B3D),
                separator(),
                row(Component.translatable("gui.ultratech.space_industry.assembly_parts"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_solar_panels", completedParts), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_frames", Math.min(16, completedParts * 2)), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_energy_nodes", Math.min(4, Math.max(1, currentStage()))), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_control_modules", Math.min(4, Math.max(1, menu.deploymentLevel()))), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_package_state", menu.deploymentPackageSubmitted() ? Component.translatable("gui.ultratech.deployment.submitted") : Component.translatable("gui.ultratech.deployment.not_submitted")), 0xFF333333),
                separator(),
                row(Component.translatable("gui.ultratech.space_industry.assembly_environment"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_environment_target", environmentLine(menu.selectedBody())), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_environment_ok"), 0xFF0A6B3D),
                row(Component.translatable("gui.ultratech.space_industry.assembly_radiation", radiationLine(menu.selectedBody())), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_signal", signalPercent()), 0xFF065E70),
                row(Component.translatable("gui.ultratech.space_industry.assembly_delay", delayLine(menu.selectedBody())), 0xFF333333),
                separator(),
                row(Component.translatable("gui.ultratech.space_industry.assembly_tips"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_efficiency", efficiencyBonus()), 0xFF0A6B3D),
                row(Component.translatable("gui.ultratech.space_industry.assembly_save_time", remainingMcTime()), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_no_warning"), 0xFF333333),
                separator(),
                row(Component.translatable("gui.ultratech.space_industry.assembly_history"), 0xFF111111),
                row(Component.translatable("gui.ultratech.space_industry.assembly_plan_id", menu.deploymentPlanId()), 0xFF333333),
                row(Component.translatable("gui.ultratech.space_industry.assembly_success_rate"), 0xFF333333)
        );
    }

    private Row row(String text, int color) {
        return new Row(Component.literal(text), color, false);
    }

    private Row row(Component text, int color) {
        return new Row(text, color, false);
    }

    private Row separator() {
        return new Row(Component.empty(), 0xFF333333, true);
    }

    private int assemblyRobotCount() {
        if (!hasAssemblyWork()) {
            return 0;
        }
        return menu.deploymentRobots();
    }

    private int completedAssemblyPanels() {
        int progress = assemblyProgress();
        if (progress <= 0) {
            return 0;
        }
        return Math.max(1, Math.min(8, (progress + 11) / 12));
    }

    private int assemblyProgress() {
        if (!hasAssemblyWork()) {
            return 0;
        }
        return Math.max(1, Math.min(100, menu.deploymentProgress()));
    }

    private int currentStage() {
        int progress = assemblyProgress();
        if (progress <= 0) {
            return 0;
        }
        return Math.max(1, Math.min(5, menu.deploymentStage()));
    }

    private Component currentStepText() {
        if (menu.deploymentPlanId() <= 0) {
            return Component.translatable("gui.ultratech.deployment.current_step",
                    Component.translatable("gui.ultratech.deployment.step.none"));
        }
        String key = switch (Math.max(1, Math.min(5, menu.deploymentStep()))) {
            case 1 -> "gui.ultratech.deployment.step.material_sync";
            case 2 -> "gui.ultratech.deployment.step.frame_deploy";
            case 3 -> "gui.ultratech.deployment.step.energy_nodes";
            case 4 -> "gui.ultratech.deployment.step.control_bus";
            default -> "gui.ultratech.deployment.step.calibration";
        };
        return Component.translatable("gui.ultratech.deployment.current_step", Component.translatable(key));
    }

    private String deploymentHealthText() {
        int progress = assemblyProgress();
        int level = Math.max(1, menu.deploymentLevel());
        int base = 92 + Math.min(6, level);
        int stress = SpaceBody.byIndex(menu.selectedBody()).signalInterferencePercent() / 10;
        int completionStress = progress >= 90 ? 1 : 0;
        return String.format(java.util.Locale.ROOT, "%.1f", Math.max(80.0D, base - stress - completionStress + 0.2D));
    }

    private int assemblyComputeRequest() {
        int difficulty = bodyDifficulty(menu.selectedBody());
        if (!hasAssemblyWork()) {
            return 0;
        }
        return Math.max(0, menu.computeCost() + assemblyRobotCount() * (220 + difficulty * 70)
                + menu.throughput() * (10 + difficulty)
                + menu.orbitLevel() * 18_000
                + menu.groundLevel() * 14_000);
    }

    private int assemblyPowerRequest() {
        int difficulty = bodyDifficulty(menu.selectedBody());
        if (!hasAssemblyWork()) {
            return 0;
        }
        int environmentalLoad = switch (menu.selectedBody()) {
            case 2 -> 180_000;
            case 3 -> 280_000;
            case 4, 5 -> 220_000;
            case 1 -> 95_000;
            default -> 70_000;
        };
        return Math.max(0, environmentalLoad
                + assemblyRobotCount() * (1_100 + difficulty * 260)
                + menu.throughput() * (85 + difficulty * 12)
                + menu.orbitLevel() * 72_000
                + menu.groundLevel() * 48_000);
    }

    private int accelerateComputeCost() {
        int difficulty = switch (menu.selectedBody()) {
            case 2 -> 2;
            case 3, 4, 5 -> 3;
            default -> 1;
        };
        return assemblyComputeRequest() * difficulty;
    }

    private int bodyDifficulty(int body) {
        return switch (body) {
            case 1 -> 2;
            case 2 -> 4;
            case 3 -> 5;
            case 4 -> 4;
            case 5 -> 5;
            default -> 1;
        };
    }

    private int bodyTargetWork(int body) {
        return switch (body) {
            case 1 -> 118;
            case 2 -> 156;
            case 3 -> 190;
            case 4 -> 172;
            case 5 -> 184;
            default -> 92;
        };
    }

    private boolean hasAssemblyWork() {
        return menu.deploymentPlanId() > 0
                && deploymentStatus() == PlanStatus.ACTIVE
                && menu.deploymentValidationCode() == 0;
    }

    private int selectedBodyVirtualTotal() {
        return Math.max(0, menu.solidBodyVirtual())
                + Math.max(0, menu.liquidBodyVirtual())
                + Math.max(0, menu.gasBodyVirtual());
    }

    private int signalPercent() {
        int base = hasAssemblyWork() ? 84 + Math.max(0, menu.deploymentLevel()) * 2 : 0;
        int penalty = SpaceBody.byIndex(menu.selectedBody()).signalInterferencePercent();
        return Math.max(0, Math.min(100, base - penalty));
    }

    private Component environmentLine(int body) {
        return switch (body) {
            case 1 -> Component.translatable("gui.ultratech.deployment.environment.mars");
            case 2 -> Component.translatable("gui.ultratech.deployment.environment.mercury");
            case 3 -> Component.translatable("gui.ultratech.deployment.environment.venus");
            case 4 -> Component.translatable("gui.ultratech.deployment.environment.ceres");
            case 5 -> Component.translatable("gui.ultratech.deployment.environment.vesta");
            default -> Component.translatable("gui.ultratech.deployment.environment.moon");
        };
    }

    private Component radiationLine(int body) {
        return switch (body) {
            case 2, 3 -> Component.translatable("gui.ultratech.deployment.radiation.high");
            case 4, 5 -> Component.translatable("gui.ultratech.deployment.radiation.asteroid_belt");
            default -> Component.translatable("gui.ultratech.deployment.radiation.medium");
        };
    }

    private Component delayLine(int body) {
        return switch (body) {
            case 1 -> Component.translatable("gui.ultratech.deployment.delay.mars");
            case 2 -> Component.translatable("gui.ultratech.deployment.delay.mercury");
            case 3 -> Component.translatable("gui.ultratech.deployment.delay.venus");
            case 4 -> Component.translatable("gui.ultratech.deployment.delay.ceres");
            case 5 -> Component.translatable("gui.ultratech.deployment.delay.vesta");
            default -> Component.translatable("gui.ultratech.deployment.delay.moon");
        };
    }

    private Component efficiencyBonus() {
        return switch (menu.selectedBody()) {
            case 2 -> Component.translatable("gui.ultratech.deployment.efficiency.mercury");
            case 3 -> Component.translatable("gui.ultratech.deployment.efficiency.venus");
            case 4, 5 -> Component.translatable("gui.ultratech.deployment.efficiency.asteroid_belt");
            default -> Component.translatable("gui.ultratech.deployment.efficiency.stable");
        };
    }

    private Component estimatedSaveTime() {
        int hours = Math.max(1, 10 - menu.spaceComputeLevel());
        return Component.translatable("gui.ultratech.deployment.saved_hours", hours);
    }
    private String remainingMcTime() {
        return formatMcTime(menu.deploymentRemainingSeconds());
    }

    private String usedMcTime() {
        return formatMcTime(menu.deploymentElapsedSeconds());
    }

    private String totalMcTime() {
        return formatMcTime(menu.deploymentTotalSeconds());
    }

    private int assemblyTotalHours() {
        int base = switch (menu.selectedBody()) {
            case 1 -> 96;
            case 2 -> 144;
            case 3 -> 180;
            case 4 -> 168;
            case 5 -> 192;
            default -> 72;
        };
        int support = menu.spaceComputeLevel() * 8 + menu.orbitLevel() * 6 + menu.groundLevel() * 4;
        return Math.max(36, base - support);
    }

    private int orbitAltitudeKm(int body) {
        return switch (body) {
            case 1 -> 380;
            case 2 -> 520;
            case 3 -> 610;
            case 4 -> 260;
            case 5 -> 240;
            default -> 120;
        };
    }

    private int planetColor(int body) {
        return switch (body) {
            case 1 -> 0xFFD66A42;
            case 2 -> 0xFFC7B48A;
            case 3 -> 0xFFE8C866;
            case 4 -> 0xFFBFD4E8;
            case 5 -> 0xFFA36B42;
            default -> 0xFFD7D7D7;
        };
    }

    private void drawCircle(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int span = (int) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(cx - span, cy + dy, cx + span + 1, cy + dy + 1, color);
        }
    }

    private String bodyName(int body) {
        return Component.translatable(SpaceBody.byIndex(body).nameKey()).getString();
    }

    private static String compactEnergy(int value) {
        int abs = Math.abs(value);
        if (abs >= 1_000_000_000) return String.format("%.1fGFE", value / 1_000_000_000.0D);
        if (abs >= 1_000_000) return String.format("%.1fMFE", value / 1_000_000.0D);
        if (abs >= 1_000) return String.format("%.1fKFE", value / 1_000.0D);
        return value + "FE";
    }

    private static String compactEnergy(long value) {
        long abs = Math.abs(value);
        if (abs >= 1_000_000_000_000L) return String.format("%.1fTFE", value / 1_000_000_000_000.0D);
        if (abs >= 1_000_000_000L) return String.format("%.1fGFE", value / 1_000_000_000.0D);
        if (abs >= 1_000_000L) return String.format("%.1fMFE", value / 1_000_000.0D);
        if (abs >= 1_000L) return String.format("%.1fKFE", value / 1_000.0D);
        return value + "FE";
    }

    private void drawShell(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1C1C1C);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFFBDBDBD);
        g.fill(x + 8, y + 8, x + imageWidth - 8, y + imageHeight - 8, 0xFFD7D7D7);
        g.fill(x + 12, y + 12, x + imageWidth - 12, y + imageHeight - 12, 0xFFBEBEBE);
        drawFit(g, title, x + 18, y + 6, 260, 0xFF111111);
    }

    private void drawBodyRail(GuiGraphics g, int x, int y) {
        panel(g, x + BODY_X - 6, y + BODY_Y - 8, BODY_W + 12, BODY_VISIBLE * (BODY_H + 3) + 13);
        bodyScroll = Math.max(0, Math.min(bodyScroll, maxBodyScroll()));
        for (int i = 0; i < BODY_VISIBLE && i + bodyScroll < SpaceBody.IMPLEMENTED.size(); i++) {
            SpaceBody body = SpaceBody.IMPLEMENTED.get(i + bodyScroll);
            int by = y + BODY_Y + i * (BODY_H + 3);
            boolean selected = menu.selectedBody() == body.index();
            g.fill(x + BODY_X, by, x + BODY_X + BODY_W, by + BODY_H, selected ? 0xFF00D8FF : 0xFF252525);
            g.fill(x + BODY_X + 1, by + 1, x + BODY_X + BODY_W - 1, by + BODY_H - 1, selected ? 0xFF102E3A : 0xFFE2E2E2);
            drawFit(g, Component.translatable(body.nameKey()), x + BODY_X + 6, by + 5, BODY_W - 12, selected ? 0xFFEAF2FF : 0xFF222222);
        }
        drawSlider(g, x + BODY_SCROLL_X, y + BODY_SCROLL_Y, 5, BODY_SCROLL_H, bodyScroll, maxBodyScroll(), 0xFFE2E2E2);
    }

    private void drawStatusPanel(GuiGraphics g, int x, int y) {
        panel(g, x, y, PANEL_W, PANEL_H);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.station_state"), x + 10, y + 8, PANEL_W - 20, 0xFF062A2E);
        line(g, x + 8, y + 22, PANEL_W - 16);
        java.util.List<Row> rows = statusRows();
        int maxScroll = maxPanelScroll(rows);
        panelScroll = Math.max(0, Math.min(panelScroll, maxScroll));
        for (int i = 0; i < PANEL_VISIBLE_ROWS && i + panelScroll < rows.size(); i++) {
            Row row = rows.get(i + panelScroll);
            int rowY = y + PANEL_ROW_Y + i * PANEL_ROW_H;
            if (row.separator()) {
                line(g, x + 8, rowY + 5, PANEL_W - 20);
            } else {
                drawFit(g, row.text(), x + 10, rowY, PANEL_W - 24, row.color());
            }
        }
        drawSlider(g, x + PANEL_W - 10, y + 9, 5, PANEL_H - 20, panelScroll, maxScroll, 0xFFE2E2E2);
    }

    private void drawActionPanel(GuiGraphics g, int x, int y) {
        panel(g, x, y, ACTION_W, ACTION_H);
        SpaceIndustryTerminalKind kind = menu.kind();
        drawFit(g, Component.translatable(kind.deployTerminal() ? "gui.ultratech.space_industry.deploy" : "gui.ultratech.space_industry.monitor"), x + 8, y + 8, ACTION_W - 16, 0xFF062A2E);
        line(g, x + 8, y + 22, ACTION_W - 16);
        if (kind == SpaceIndustryTerminalKind.VIRTUAL_RESOURCE_CONVERTER) {
            drawConvertButtons(g, x, y);
        } else if (kind.deployTerminal()) {
            drawTierButtons(g, x, y);
            if (kind.stationType() == SpaceIndustryTerminalKind.StationType.GROUND_TRANSFER
                    || kind.stationType() == SpaceIndustryTerminalKind.StationType.ORBIT_TRANSFER) {
                drawRobotButtons(g, x, y);
            } else if (kind.stationType() == SpaceIndustryTerminalKind.StationType.SPACE_COMPUTE_ASSEMBLY) {
                drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_package_required"), x + 8, y + 76, ACTION_W - 16, 0xFF065E70);
                drawFit(g, Component.translatable("gui.ultratech.space_industry.assembly_package_hint"), x + 8, y + 94, ACTION_W - 16, 0xFF333333);
            }
        } else {
            drawMonitorStats(g, x, y);
        }
    }

    private void drawTierButtons(GuiGraphics g, int x, int y) {
        drawFit(g, Component.translatable("gui.ultratech.space_industry.station_tier"), x + 8, y + 30, ACTION_W - 16, 0xFF333333);
        for (int tier = 1; tier <= 7; tier++) {
            int bx = x + 8 + ((tier - 1) % 4) * 19;
            int by = y + 43 + ((tier - 1) / 4) * 18;
            button(g, bx, by, 16, 14, Component.literal(String.valueOf(tier)));
        }
    }

    private void drawRobotButtons(GuiGraphics g, int x, int y) {
        drawFit(g, Component.translatable("gui.ultratech.space_industry.robot_deploy"), x + 8, y + 76, ACTION_W - 16, 0xFF333333);
        for (MiningRobotKind kind : MiningRobotKind.values()) {
            int by = y + 89 + kind.index() * 11;
            int color = switch (kind) {
                case SOLID -> 0xFF8C8C8C;
                case LIQUID -> 0xFF2F7DD1;
                case GAS -> 0xFF7FD9FF;
            };
            drawFit(g, Component.translatable(kind.nameKey()), x + 8, by, 18, color);
            for (int tier = 1; tier <= 7; tier++) {
                int bx = x + 28 + (tier - 1) * 8;
                g.fill(bx, by - 1, bx + 7, by + 8, 0xFF1C1C1C);
                g.fill(bx + 1, by, bx + 6, by + 7, color);
                g.drawString(font, String.valueOf(tier), bx + 1, by + 1, 0xFF101010, false);
            }
        }
    }

    private void drawMonitorStats(GuiGraphics g, int x, int y) {
        drawFit(g, Component.translatable("gui.ultratech.space_industry.robot_count", menu.totalRobots()), x + 8, y + 32, ACTION_W - 16, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.solid", compact(menu.solidBodyVirtual()), compact(menu.solidVirtual())), x + 8, y + 50, ACTION_W - 16, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.liquid", compact(menu.liquidBodyVirtual()), compact(menu.liquidVirtual())), x + 8, y + 68, ACTION_W - 16, 0xFF065E70);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.gas", compact(menu.gasBodyVirtual()), compact(menu.gasVirtual())), x + 8, y + 86, ACTION_W - 16, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.throughput", compact(menu.throughput())), x + 8, y + 104, ACTION_W - 16, 0xFF333333);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.network_compute_cache", menu.computeStored()), x + 8, y + 122, ACTION_W - 16, 0xFF065E70);
        drawFit(g, Component.translatable("gui.ultratech.space_industry.compute_request", compact(menu.computeCost())), x + 8, y + 136, ACTION_W - 16, 0xFF065E70);
    }

    private void drawConvertButtons(GuiGraphics g, int x, int y) {
        drawFit(g, Component.translatable("gui.ultratech.space_industry.convert_hint"), x + 8, y + 30, ACTION_W - 16, 0xFF333333);
        button(g, x + 8, y + 52, 74, 15, Component.translatable("gui.ultratech.space_industry.convert_solid"));
        button(g, x + 8, y + 72, 74, 15, Component.translatable("gui.ultratech.space_industry.convert_liquid"));
        button(g, x + 8, y + 92, 74, 15, Component.translatable("gui.ultratech.space_industry.convert_gas"));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int localX = (int) mouseX - leftPos;
        int localY = (int) mouseY - topPos;
        if (menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_DEPLOYMENT && button == 0 && minecraft != null && minecraft.gameMode != null) {
            for (int i = 0; i < SpaceBody.IMPLEMENTED.size(); i++) {
                int bx = 30 + (i % 2) * 54;
                int by = 74 + (i / 2) * 19;
                if (inside(localX, localY, bx, by, 50, 15)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, SpaceBody.IMPLEMENTED.get(i).index() + 1);
                    return true;
                }
            }
            for (int tier = 1; tier <= 7; tier++) {
                int bx = 30 + (tier - 1) * 15;
                if (inside(localX, localY, bx, 216, 13, 16)) {
                    return click(19 + tier);
                }
            }
            int controlX = 26;
            int controlY = 260;
            if (inside(localX, localY, controlX, controlY, 94, 16)) return click(80);
            if (inside(localX, localY, controlX + 100, controlY, 94, 16)) return click(81);
            if (inside(localX, localY, controlX + 200, controlY, 94, 16)) return click(82);
            if (inside(localX, localY, controlX + 300, controlY, 94, 16)) return click(83);
            if (inside(localX, localY, controlX + 400, controlY, 94, 16)) return click(84);
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR && button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (inside(localX, localY, ASSEMBLY_TOP_SLIDER_X - 4, ASSEMBLY_TOP_SLIDER_Y - 6, ASSEMBLY_TOP_SLIDER_W + 8, ASSEMBLY_TOP_SLIDER_H + 12)) {
                draggingAssemblyBodySlider = true;
                setAssemblyBodyFromMouse(localX);
                return true;
            }
            if (inside(localX, localY, ASSEMBLY_SCROLL_X - 3, ASSEMBLY_SCROLL_Y, 11, ASSEMBLY_SCROLL_H)) {
                draggingPanelSlider = true;
                setAssemblyScrollFromMouse(localY);
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (isCraftTerminal() && button == 0 && minecraft != null && minecraft.gameMode != null) {
            for (int tier = 1; tier <= 7; tier++) {
                int by = CRAFT_TIER_Y + 14 + (tier - 1) * (CRAFT_TIER_H + 4);
                if (inside(localX, localY, CRAFT_TIER_X, by, CRAFT_TIER_W, CRAFT_TIER_H)) {
                    craftTier = tier;
                    return true;
                }
            }
            if (inside(localX, localY, CRAFT_RESULT_X + 12, CRAFT_RESULT_Y + 122, CRAFT_INFO_W - 24, 18)) {
                return click(19 + craftTier);
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        if (button == 0 && minecraft != null && minecraft.gameMode != null) {
            if (inside(localX, localY, BODY_SCROLL_X - 3, BODY_SCROLL_Y, 11, BODY_SCROLL_H)) {
                draggingBodySlider = true;
                setBodyScrollFromMouse(localY);
                return true;
            }
            if (inside(localX, localY, PANEL_SCROLL_X - 3, PANEL_SCROLL_Y, 11, PANEL_SCROLL_H)) {
                draggingPanelSlider = true;
                setPanelScrollFromMouse(localY);
                return true;
            }
            for (int i = 0; i < BODY_VISIBLE && i + bodyScroll < SpaceBody.IMPLEMENTED.size(); i++) {
                SpaceBody body = SpaceBody.IMPLEMENTED.get(i + bodyScroll);
                int by = BODY_Y + i * (BODY_H + 3);
                if (inside(localX, localY, BODY_X, by, BODY_W, BODY_H)) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, body.index() + 1);
                    return true;
                }
            }
            if (menu.kind() == SpaceIndustryTerminalKind.VIRTUAL_RESOURCE_CONVERTER) {
                if (inside(localX, localY, ACTION_X + 8, ACTION_Y + 52, 74, 15)) return click(70);
                if (inside(localX, localY, ACTION_X + 8, ACTION_Y + 72, 74, 15)) return click(71);
                if (inside(localX, localY, ACTION_X + 8, ACTION_Y + 92, 74, 15)) return click(72);
            } else if (menu.kind().deployTerminal()) {
                for (int tier = 1; tier <= 7; tier++) {
                    int bx = ACTION_X + 8 + ((tier - 1) % 4) * 19;
                    int by = ACTION_Y + 43 + ((tier - 1) / 4) * 18;
                    if (inside(localX, localY, bx, by, 16, 14)) return click(19 + tier);
                }
                if (menu.kind().stationType() == SpaceIndustryTerminalKind.StationType.GROUND_TRANSFER
                        || menu.kind().stationType() == SpaceIndustryTerminalKind.StationType.ORBIT_TRANSFER) {
                    for (MiningRobotKind kind : MiningRobotKind.values()) {
                        int by = ACTION_Y + 89 + kind.index() * 11;
                        for (int tier = 1; tier <= 7; tier++) {
                            int bx = ACTION_X + 28 + (tier - 1) * 8;
                            if (inside(localX, localY, bx, by - 1, 7, 9)) {
                                return click(40 + kind.index() * 7 + tier - 1);
                            }
                        }
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            int localX = (int) mouseX - leftPos;
            int localY = (int) mouseY - topPos;
            if (draggingAssemblyBodySlider) {
                setAssemblyBodyFromMouse(localX);
                return true;
            }
            if (draggingBodySlider) {
                setBodyScrollFromMouse(localY);
                return true;
            }
            if (draggingPanelSlider) {
                setPanelScrollFromMouse(localY);
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingBodySlider || draggingPanelSlider || draggingAssemblyBodySlider)) {
            draggingBodySlider = false;
            draggingPanelSlider = false;
            draggingAssemblyBodySlider = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int localX = (int) mouseX - leftPos;
        int localY = (int) mouseY - topPos;
        if (menu.kind() == SpaceIndustryTerminalKind.ASSEMBLY_CLUSTER_MONITOR) {
            if (inside(localX, localY, ASSEMBLY_RIGHT_X, ASSEMBLY_RIGHT_Y, ASSEMBLY_RIGHT_W, ASSEMBLY_RIGHT_H)) {
                panelScroll = Math.max(0, Math.min(maxAssemblyScroll(), panelScroll - (int) Math.signum(delta)));
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        if (inside(localX, localY, BODY_X - 8, BODY_Y - 8, BODY_W + 16, BODY_VISIBLE * (BODY_H + 3) + 13)) {
            bodyScroll = Math.max(0, Math.min(maxBodyScroll(), bodyScroll - (int) Math.signum(delta)));
            return true;
        }
        if (inside(localX, localY, PANEL_X, PANEL_Y, PANEL_W, PANEL_H)) {
            panelScroll = Math.max(0, Math.min(maxPanelScroll(statusRows()), panelScroll - (int) Math.signum(delta)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private boolean click(int id) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        return true;
    }

    private void drawRow(GuiGraphics g, int x, int y, String key, int value) {
        drawFit(g, Component.translatable(key, value), x + 10, y, PANEL_W - 20, 0xFF333333);
    }

    private java.util.List<Row> statusRows() {
        return java.util.List.of(
                new Row(Component.translatable("gui.ultratech.space_industry.compute_station", menu.spaceComputeLevel()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.earth_transfer", menu.earthTransferScale()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.ground_station", menu.groundLevel()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.orbit_station", menu.orbitLevel()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.throughput", menu.throughput()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.network_compute_cache", menu.computeStored()), 0xFF065E70, false),
                new Row(Component.translatable("gui.ultratech.space_industry.compute_request", compact(menu.computeCost())), 0xFF065E70, false),
                new Row(Component.empty(), 0xFF333333, true),
                new Row(Component.translatable("gui.ultratech.space_industry.robot_count", menu.totalRobots()), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.solid", compact(menu.solidBodyVirtual()), compact(menu.solidVirtual())), 0xFF333333, false),
                new Row(Component.translatable("gui.ultratech.space_industry.liquid", compact(menu.liquidBodyVirtual()), compact(menu.liquidVirtual())), 0xFF065E70, false),
                new Row(Component.translatable("gui.ultratech.space_industry.gas", compact(menu.gasBodyVirtual()), compact(menu.gasVirtual())), 0xFF333333, false),
                new Row(Component.translatable(menu.surveyed()
                        ? "gui.ultratech.space_industry.survey_ready"
                        : "gui.ultratech.space_industry.survey_missing"), menu.surveyed() ? 0xFF0A6B3D : 0xFF8A2020, false)
        );
    }

    private int maxBodyScroll() {
        return Math.max(0, SpaceBody.IMPLEMENTED.size() - BODY_VISIBLE);
    }

    private int maxPanelScroll(java.util.List<Row> rows) {
        return Math.max(0, rows.size() - PANEL_VISIBLE_ROWS);
    }

    private void setBodyScrollFromMouse(int localY) {
        bodyScroll = scrollFromMouse(localY, BODY_SCROLL_Y, BODY_SCROLL_H, maxBodyScroll());
    }

    private void setPanelScrollFromMouse(int localY) {
        panelScroll = scrollFromMouse(localY, PANEL_SCROLL_Y, PANEL_SCROLL_H, maxPanelScroll(statusRows()));
    }

    private void setAssemblyScrollFromMouse(int localY) {
        panelScroll = scrollFromMouse(localY, ASSEMBLY_SCROLL_Y, ASSEMBLY_SCROLL_H, maxAssemblyScroll());
    }

    private int maxAssemblyScroll() {
        return Math.max(0, assemblyRows().size() - ASSEMBLY_VISIBLE_ROWS);
    }

    private void setAssemblyBodyFromMouse(int localX) {
        int max = Math.max(1, SpaceBody.IMPLEMENTED.size() - 1);
        int relative = Math.max(0, Math.min(ASSEMBLY_TOP_SLIDER_W, localX - ASSEMBLY_TOP_SLIDER_X));
        int body = Math.max(0, Math.min(max, Math.round(relative * max / (float) Math.max(1, ASSEMBLY_TOP_SLIDER_W))));
        if (body != menu.selectedBody() && minecraft != null && minecraft.gameMode != null) {
            panelScroll = 0;
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, body + 1);
        }
    }

    private int scrollFromMouse(int localY, int trackY, int trackH, int maxScroll) {
        if (maxScroll <= 0) {
            return 0;
        }
        int clamped = Math.max(trackY, Math.min(trackY + trackH, localY));
        return Math.max(0, Math.min(maxScroll, (clamped - trackY) * maxScroll / Math.max(1, trackH)));
    }

    private void drawSlider(GuiGraphics g, int x, int y, int w, int h, int scroll, int maxScroll, int back) {
        g.fill(x, y, x + w, y + h, 0xFF1C1C1C);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, back);
        int thumbH = maxScroll <= 0 ? Math.max(16, h / 4) : Math.max(18, h / (maxScroll + 2));
        int thumbY = y + (maxScroll <= 0 ? 0 : (h - thumbH) * scroll / maxScroll);
        g.fill(x - 1, thumbY, x + w + 1, thumbY + thumbH, 0xFF00D8FF);
        g.fill(x, thumbY + 1, x + w, thumbY + thumbH - 1, 0xFFEAF2FF);
    }

    private void drawProgressBar(GuiGraphics g, int x, int y, int w, int h, int percent, int color) {
        g.fill(x, y, x + w, y + h, 0xFF111111);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFCFCFCF);
        int fill = Math.max(0, Math.min(w - 2, (w - 2) * Math.max(0, Math.min(100, percent)) / 100));
        g.fill(x + 1, y + 1, x + 1 + fill, y + h - 1, color);
    }

    private void drawStatusLamp(GuiGraphics g, int x, int y, int size) {
        ResourceLocation texture = switch (deploymentStatus()) {
            case ACTIVE -> STATUS_ACTIVE;
            case PAUSED -> STATUS_PAUSED;
            default -> STATUS_IDLE;
        };
        g.blit(texture, x, y, 0, 0, size, size, 64, 64);
    }

    private PlanStatus deploymentStatus() {
        return PlanStatus.byOrdinal(menu.deploymentStatus());
    }

    private int statusColor() {
        return switch (deploymentStatus()) {
            case ACTIVE -> 0xFF0A6B3D;
            case PAUSED -> 0xFF8A5A00;
            case CANCELLED -> 0xFF8A2020;
            case COMPLETED -> 0xFF065E70;
            default -> 0xFF333333;
        };
    }

    private Component validationText() {
        return switch (menu.deploymentValidationCode()) {
            case 1 -> Component.translatable("message.ultratech.deployment.need_compute");
            case 2 -> Component.translatable("message.ultratech.deployment.need_energy");
            case 3 -> Component.translatable("message.ultratech.deployment.need_package");
            case 4 -> Component.translatable("message.ultratech.deployment.need_survey");
            case 5 -> Component.translatable("message.ultratech.deployment.need_relay");
            case 6 -> Component.translatable("message.ultratech.deployment.body_active_exists");
            case 7 -> Component.translatable("message.ultratech.deployment.wait_start");
            case 8 -> Component.translatable("message.ultratech.deployment.no_plan");
            default -> Component.translatable("message.ultratech.deployment.ok");
        };
    }

    private int deploymentMeterFill() {
        return Math.max(0, Math.min(100, menu.deploymentProgress()));
    }

    private static String formatMcTime(int seconds) {
        long mcSeconds = Math.max(0L, seconds) * 72L;
        long days = mcSeconds / 86_400L;
        long hours = (mcSeconds % 86_400L) / 3_600L;
        long minutes = (mcSeconds % 3_600L) / 60L;
        long sec = mcSeconds % 60L;
        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        }
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m " + sec + "s";
    }

    private void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF252525);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFFE2E2E2);
    }

    private void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF252525);
        g.fill(x, y, x + 16, y + 16, 0xFF8F8F8F);
        g.fill(x + 1, y + 1, x + 15, y + 15, 0xFFCFCFCF);
    }

    private void button(GuiGraphics g, int x, int y, int w, int h, Component label) {
        g.fill(x, y, x + w, y + h, 0xFF1C1C1C);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFBDBDBD);
        drawFit(g, label, x + 4, y + 4, w - 8, 0xFF111111);
    }

    private void line(GuiGraphics g, int x, int y, int w) {
        g.fill(x, y, x + w, y + 1, 0xFF00D8FF);
    }

    private void drawFit(GuiGraphics g, Component component, int x, int y, int maxWidth, int color) {
        String text = component.getString();
        if (font.width(text) > maxWidth) {
            text = font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("..."))) + "...";
        }
        g.drawString(font, Component.literal(text), x, y, color, false);
    }

    private static String compact(int value) {
        int abs = Math.abs(value);
        if (abs >= 1_000_000_000) return String.format("%.1fG", value / 1_000_000_000.0D);
        if (abs >= 1_000_000) return String.format("%.1fM", value / 1_000_000.0D);
        if (abs >= 1_000) return String.format("%.1fK", value / 1_000.0D);
        return String.valueOf(value);
    }

    private static String compact(long value) {
        long abs = Math.abs(value);
        if (abs >= 1_000_000_000_000L) return String.format("%.1fT", value / 1_000_000_000_000.0D);
        if (abs >= 1_000_000_000L) return String.format("%.1fG", value / 1_000_000_000.0D);
        if (abs >= 1_000_000L) return String.format("%.1fM", value / 1_000_000.0D);
        if (abs >= 1_000L) return String.format("%.1fK", value / 1_000.0D);
        return String.valueOf(value);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
    }

    private static boolean inside(int x, int y, int bx, int by, int bw, int bh) {
        return x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    private record Row(Component text, int color, boolean separator) {
    }
}

