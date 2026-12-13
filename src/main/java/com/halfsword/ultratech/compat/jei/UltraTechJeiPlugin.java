package com.halfsword.ultratech.compat.jei;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.recipe.BasicCrusherRecipe;
import com.halfsword.ultratech.recipe.IndustrialLoopRecipe;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModRecipes;
import com.halfsword.ultratech.screen.InstrumentedFluidTankScreen;
import com.halfsword.ultratech.screen.ProcessPortPanel;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

@JeiPlugin
public class UltraTechJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = UltraTech.id("jei_plugin");
    public static final RecipeType<BasicCrusherRecipe> BASIC_CRUSHING =
            new RecipeType<>(UltraTech.id("crushing"), BasicCrusherRecipe.class);
    public static final RecipeType<IndustrialLoopRecipe> INDUSTRIAL_LOOP =
            new RecipeType<>(UltraTech.id("industrial_loop"), IndustrialLoopRecipe.class);
    public static final RecipeType<IndustrialProcessRecipe> INDUSTRIAL_PROCESS =
            new RecipeType<>(UltraTech.id("industrial_process"), IndustrialProcessRecipe.class);
    public static final RecipeType<IndustrialIntegrationLink.Link> INDUSTRIAL_LINK =
            new RecipeType<>(UltraTech.id("industrial_link"), IndustrialIntegrationLink.Link.class);
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> SPACE_COMPUTE_STATION_ASSEMBLY =
            new RecipeType<>(UltraTech.id("space_compute_station_assembly"), SpaceComputeStationAssemblyRecipe.class);
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> PLANETARY_PROBE_ASSEMBLY =
            new RecipeType<>(UltraTech.id("planetary_probe_assembly"), SpaceComputeStationAssemblyRecipe.class);
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> RELAY_SIGNAL_STATION_ASSEMBLY =
            new RecipeType<>(UltraTech.id("relay_signal_station_assembly"), SpaceComputeStationAssemblyRecipe.class);

    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    private static <T extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<com.halfsword.ultratech.menu.IndustrialProcessMachineMenu> & ProcessPortPanel.Host>
    void registerPorts(IGuiHandlerRegistration registration, Class<T> type) {
        registration.addGuiContainerHandler(type, new IGuiContainerHandler<T>() {
            @Override public List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(T screen) {
                return screen.portPanel().areas();
            }
        });
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registerPorts(registration, com.halfsword.ultratech.screen.IndustrialProcessMachineScreen.class);
        registerPorts(registration, com.halfsword.ultratech.screen.CentrifugeScreen.class);
        registerPorts(registration, com.halfsword.ultratech.screen.ElectroplatingScreen.class);
        registerPorts(registration, com.halfsword.ultratech.screen.WaterElectrolyzerScreen.class);
        registration.addGuiContainerHandler(InstrumentedFluidTankScreen.class,
                new IGuiContainerHandler<InstrumentedFluidTankScreen>() {
                    @Override public List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(InstrumentedFluidTankScreen screen) {
                        return screen.sideConfigAreas();
                    }
                });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new BasicCrusherRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new IndustrialProcessRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new IndustrialLoopRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new IndustrialIntegrationLinkCategory(registration.getJeiHelpers().getGuiHelper()),
                new SpaceComputeStationAssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new SpaceComputeStationAssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper(),
                        PLANETARY_PROBE_ASSEMBLY, "jei.ultratech.planetary_probe_assembly", ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get()),
                new SpaceComputeStationAssemblyRecipeCategory(registration.getJeiHelpers().getGuiHelper(),
                        RELAY_SIGNAL_STATION_ASSEMBLY, "jei.ultratech.relay_signal_station_assembly", ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) {
            return;
        }

        List<BasicCrusherRecipe> recipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.BASIC_CRUSHING_TYPE);
        registration.addRecipes(BASIC_CRUSHING, recipes);
        List<IndustrialLoopRecipe> industrialLoops = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.INDUSTRIAL_LOOP_TYPE);
        registration.addRecipes(INDUSTRIAL_LOOP, industrialLoops);
        List<IndustrialProcessRecipe> industrialProcesses = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.INDUSTRIAL_PROCESS_TYPE);
        registration.addRecipes(INDUSTRIAL_PROCESS, industrialProcesses);
        registration.addRecipes(INDUSTRIAL_LINK, IndustrialIntegrationLink.LINKS);
        List<SpaceComputeStationAssemblyRecipe> assemblyRecipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_TYPE);
        registration.addRecipes(SPACE_COMPUTE_STATION_ASSEMBLY, assemblyRecipes);
        List<SpaceComputeStationAssemblyRecipe> probeAssemblyRecipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.PLANETARY_PROBE_ASSEMBLY_TYPE);
        registration.addRecipes(PLANETARY_PROBE_ASSEMBLY, probeAssemblyRecipes);
        List<SpaceComputeStationAssemblyRecipe> relayAssemblyRecipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_TYPE);
        registration.addRecipes(RELAY_SIGNAL_STATION_ASSEMBLY, relayAssemblyRecipes);
        JeiCoverageVerifier.logRegistration(recipes.size(), industrialProcesses.size(), industrialLoops.size(),
                IndustrialIntegrationLink.LINKS.size(), assemblyRecipes.size(), probeAssemblyRecipes.size(),
                relayAssemblyRecipes.size());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.BASIC_CRUSHER.get()), BASIC_CRUSHING);
        ModBlocks.INDUSTRIAL_PROCESS_MACHINES.values().forEach(block ->
                registration.addRecipeCatalyst(new ItemStack(block.get()), INDUSTRIAL_PROCESS));
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("pyrolysis_reactor").get()), INDUSTRIAL_LOOP);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.RESEARCH_TERMINAL.get()), INDUSTRIAL_LINK);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get()), SPACE_COMPUTE_STATION_ASSEMBLY);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get()), PLANETARY_PROBE_ASSEMBLY);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get()), RELAY_SIGNAL_STATION_ASSEMBLY);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    public static boolean showBasicCrushingRecipes() {
        if (runtime == null) {
            return false;
        }

        runtime.getRecipesGui().showTypes(List.of(BASIC_CRUSHING));
        return true;
    }
}
