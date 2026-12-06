package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.fluid.UltraTechFluidType;
import com.halfsword.ultratech.item.FluidBucketTooltipItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, UltraTech.MODID);
    public static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.FLUIDS, UltraTech.MODID);

    public static final Map<String, FluidSet> FLUID_SETS = registerIndustrialFluids();

    private static Map<String, FluidSet> registerIndustrialFluids() {
        Map<String, FluidSet> fluids = new LinkedHashMap<>();
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            FluidSet set = new FluidSet(fluid);
            set.fluidType = FLUID_TYPES.register(fluid.id(), () -> new UltraTechFluidType(
                    FluidType.Properties.create()
                            .density(Math.max(1, fluid.density()))
                            .viscosity(Math.max(1, fluid.viscosity()))
                            .temperature(boilingPointToKelvin(fluid.boilingPoint()))
                            .lightLevel(lightLevel(fluid)),
                    UltraTech.id("block/fluid/" + fluid.id() + "_still"),
                    UltraTech.id("block/fluid/" + fluid.id() + "_flow"),
                    fluid.argbColor()));
            set.source = FLUIDS.register(fluid.id(), () -> new ForgeFlowingFluid.Source(properties(set, fluid)));
            set.flowing = FLUIDS.register("flowing_" + fluid.id(), () -> new ForgeFlowingFluid.Flowing(properties(set, fluid)));
            set.block = ModBlocks.BLOCKS.register(fluid.id() + "_fluid",
                    () -> new LiquidBlock(set.source, fluidBlockProperties(fluid)));
            set.bucket = ModItems.ITEMS.register(fluid.id() + "_bucket",
                    () -> new FluidBucketTooltipItem(set.source,
                            new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1), fluid));
            fluids.put(fluid.id(), set);
        }
        return Collections.unmodifiableMap(fluids);
    }

    private static ForgeFlowingFluid.Properties properties(FluidSet set, IndustrialFluid fluid) {
        return new ForgeFlowingFluid.Properties(set.fluidType, set.source, set.flowing)
                .bucket(set.bucket)
                .block(set.block)
                .slopeFindDistance(slopeFindDistance(fluid))
                .levelDecreasePerBlock(levelDecreasePerBlock(fluid))
                .tickRate(tickRate(fluid))
                .explosionResistance(100.0F);
    }

    private static BlockBehaviour.Properties fluidBlockProperties(IndustrialFluid fluid) {
        return BlockBehaviour.Properties.of()
                .mapColor(mapColor(fluid))
                .replaceable()
                .noCollission()
                .strength(100.0F)
                .pushReaction(PushReaction.DESTROY)
                .noLootTable()
                .liquid()
                .sound(SoundType.EMPTY);
    }

    private static int boilingPointToKelvin(int celsius) {
        return Math.max(1, celsius + 273);
    }

    private static int lightLevel(IndustrialFluid fluid) {
        if (fluid.family().equals("endgame")) {
            return 8;
        }
        return switch (fluid.id()) {
            case "hot_molten_salt", "hot_reactor_coolant", "liquid_sodium" -> 5;
            default -> 0;
        };
    }

    private static int tickRate(IndustrialFluid fluid) {
        if (fluid.viscosity() >= 500) {
            return 18;
        }
        if (fluid.family().equals("cryogenic")) {
            return 4;
        }
        if (fluid.family().equals("endgame")) {
            return 2;
        }
        return 6;
    }

    private static int slopeFindDistance(IndustrialFluid fluid) {
        if (fluid.viscosity() >= 500) {
            return 2;
        }
        return fluid.family().equals("cryogenic") || fluid.family().equals("endgame") ? 5 : 4;
    }

    private static int levelDecreasePerBlock(IndustrialFluid fluid) {
        if (fluid.viscosity() >= 500) {
            return 2;
        }
        return 1;
    }

    private static MapColor mapColor(IndustrialFluid fluid) {
        return switch (fluid.family()) {
            case "iron_metallurgy", "copper_metallurgy", "aluminum_metallurgy", "precious_metal" -> MapColor.METAL;
            case "chlor_alkali", "electrochemistry", "nanomaterials", "optics", "silicon_industry",
                    "standard_industry" -> MapColor.COLOR_LIGHT_BLUE;
            case "microwave" -> MapColor.COLOR_ORANGE;
            case "quantum_industry" -> MapColor.COLOR_PURPLE;
            case "petroleum" -> MapColor.COLOR_BLACK;
            case "bio_chemical", "botanical_industry" -> MapColor.PLANT;
            case "chemical" -> MapColor.COLOR_YELLOW;
            case "nuclear", "nuclear_fuel" -> MapColor.COLOR_LIGHT_GREEN;
            case "ceramics" -> MapColor.TERRACOTTA_WHITE;
            case "textile_composites", "paper_packaging", "biochemistry" -> MapColor.PLANT;
            case "surface_engineering", "superalloys" -> MapColor.METAL;
            case "powder_metallurgy" -> MapColor.COLOR_GRAY;
            case "industrial_water_treatment" -> MapColor.WATER;
            case "industrial_catalysis" -> MapColor.COLOR_LIGHT_BLUE;
            case "compressed_air" -> MapColor.ICE;
            case "refrigeration", "industrial_gases", "fusion_fuel", "helium3_extraction" -> MapColor.ICE;
            case "cryogenic" -> MapColor.ICE;
            case "endgame" -> MapColor.COLOR_PURPLE;
            default -> MapColor.WATER;
        };
    }

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
        FLUIDS.register(eventBus);
    }

    public static class FluidSet {
        public final IndustrialFluid fluid;
        public RegistryObject<FluidType> fluidType;
        public RegistryObject<FlowingFluid> source;
        public RegistryObject<FlowingFluid> flowing;
        public RegistryObject<LiquidBlock> block;
        public RegistryObject<Item> bucket;

        private FluidSet(IndustrialFluid fluid) {
            this.fluid = fluid;
        }
    }
}
