package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.recipe.BasicCrusherRecipe;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe;
import com.halfsword.ultratech.recipe.IndustrialLoopRecipe;
import com.halfsword.ultratech.recipe.FusionAssemblyRecipe;
import com.halfsword.ultratech.recipe.ResearchShapedRecipe;
import com.halfsword.ultratech.recipe.ResearchUnlockRecipe;
import com.halfsword.ultratech.recipe.SpaceComputeStationAssemblyRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, UltraTech.MODID);

    public static final RecipeType<BasicCrusherRecipe> BASIC_CRUSHING_TYPE =
            RecipeType.simple(UltraTech.id("crushing"));
    public static final RecipeType<ResearchUnlockRecipe> RESEARCH_UNLOCK_TYPE =
            RecipeType.simple(UltraTech.id("research_unlock"));
    public static final RecipeType<ResearchShapedRecipe> RESEARCH_SHAPED_TYPE =
            RecipeType.simple(UltraTech.id("research_shaped"));
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> SPACE_COMPUTE_STATION_ASSEMBLY_TYPE =
            RecipeType.simple(UltraTech.id("space_compute_station_assembly"));
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> PLANETARY_PROBE_ASSEMBLY_TYPE =
            RecipeType.simple(UltraTech.id("planetary_probe_assembly"));
    public static final RecipeType<SpaceComputeStationAssemblyRecipe> RELAY_SIGNAL_STATION_ASSEMBLY_TYPE =
            RecipeType.simple(UltraTech.id("relay_signal_station_assembly"));
    public static final RecipeType<IndustrialProcessRecipe> INDUSTRIAL_PROCESS_TYPE =
            RecipeType.simple(UltraTech.id("industrial_process"));
    public static final RecipeType<IndustrialLoopRecipe> INDUSTRIAL_LOOP_TYPE =
            RecipeType.simple(UltraTech.id("industrial_loop"));
    public static final RecipeType<FusionAssemblyRecipe> FUSION_ASSEMBLY_TYPE =
            RecipeType.simple(UltraTech.id("fusion_assembly"));

    public static final RegistryObject<RecipeSerializer<BasicCrusherRecipe>> BASIC_CRUSHING_SERIALIZER =
            SERIALIZERS.register("crushing", BasicCrusherRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<ResearchUnlockRecipe>> RESEARCH_UNLOCK_SERIALIZER =
            SERIALIZERS.register("research_unlock", ResearchUnlockRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<ResearchShapedRecipe>> RESEARCH_SHAPED_SERIALIZER =
            SERIALIZERS.register("research_shaped", ResearchShapedRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<SpaceComputeStationAssemblyRecipe>> SPACE_COMPUTE_STATION_ASSEMBLY_SERIALIZER =
            SERIALIZERS.register("space_compute_station_assembly",
                    () -> new SpaceComputeStationAssemblyRecipe.Serializer(SpaceComputeStationAssemblyRecipe.AssemblyKind.SPACE_COMPUTE_STATION));
    public static final RegistryObject<RecipeSerializer<SpaceComputeStationAssemblyRecipe>> PLANETARY_PROBE_ASSEMBLY_SERIALIZER =
            SERIALIZERS.register("planetary_probe_assembly",
                    () -> new SpaceComputeStationAssemblyRecipe.Serializer(SpaceComputeStationAssemblyRecipe.AssemblyKind.PLANETARY_PROBE));
    public static final RegistryObject<RecipeSerializer<SpaceComputeStationAssemblyRecipe>> RELAY_SIGNAL_STATION_ASSEMBLY_SERIALIZER =
            SERIALIZERS.register("relay_signal_station_assembly",
                    () -> new SpaceComputeStationAssemblyRecipe.Serializer(SpaceComputeStationAssemblyRecipe.AssemblyKind.RELAY_SIGNAL_STATION));
    public static final RegistryObject<RecipeSerializer<IndustrialProcessRecipe>> INDUSTRIAL_PROCESS_SERIALIZER =
            SERIALIZERS.register("industrial_process", IndustrialProcessRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<IndustrialLoopRecipe>> INDUSTRIAL_LOOP_SERIALIZER =
            SERIALIZERS.register("industrial_loop", IndustrialLoopRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<FusionAssemblyRecipe>> FUSION_ASSEMBLY_SERIALIZER =
            SERIALIZERS.register("fusion_assembly", FusionAssemblyRecipe.Serializer::new);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
