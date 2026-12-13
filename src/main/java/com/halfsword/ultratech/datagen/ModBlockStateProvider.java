package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.AdvancedKineticBufferBlock;
import com.halfsword.ultratech.block.AnimalMillBlock;
import com.halfsword.ultratech.block.AtmosphericExtractorBlock;
import com.halfsword.ultratech.block.ArtifactAnalysisTerminalBlock;
import com.halfsword.ultratech.block.HandCrankBlock;
import com.halfsword.ultratech.block.HighPressureSteamBoilerBlock;
import com.halfsword.ultratech.block.HydraulicDeviceBlock;
import com.halfsword.ultratech.block.IndustrialProcessMachineBlock;
import com.halfsword.ultratech.block.InstrumentedProcessMachineBlock;
import com.halfsword.ultratech.block.CentrifugeBlock;
import com.halfsword.ultratech.block.CentrifugeHeadBlock;
import com.halfsword.ultratech.block.KineticOutputShaftBlock;
import com.halfsword.ultratech.block.ConnectedPipeBlock;
import com.halfsword.ultratech.block.LowPressureSteamBoilerBlock;
import com.halfsword.ultratech.block.WoodenItemPipeBlock;
import com.halfsword.ultratech.block.WaterPoweredConveyorBlock;
import com.halfsword.ultratech.block.WoodenAqueductBlock;
import com.halfsword.ultratech.block.WaterFlowSensorBlock;
import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.block.MechanicalGearboxBlock;
import com.halfsword.ultratech.block.MultiblockControllerBlock;
import com.halfsword.ultratech.block.MultiblockPortBlock;
import com.halfsword.ultratech.multiblock.MultiblockPortType;
import com.halfsword.ultratech.multiblock.MultiblockComponentType;
import com.halfsword.ultratech.multiblock.MultiblockTier;
import com.halfsword.ultratech.block.OxygenGeneratorBlock;
import com.halfsword.ultratech.block.ResearchTerminalBlock;
import com.halfsword.ultratech.block.RubberLogBlock;
import com.halfsword.ultratech.block.RuinsDetectorBlock;
import com.halfsword.ultratech.block.SuperconductingFactoryControllerBlock;
import com.halfsword.ultratech.block.SciFiMegastructureControllerBlock;
import com.halfsword.ultratech.block.ConceptMachineBlock;
import com.halfsword.ultratech.block.CosmicMegamachineBlock;
import com.halfsword.ultratech.block.TallIndustrialCropBlock;
import com.halfsword.ultratech.block.StageMachineBlock;
import com.halfsword.ultratech.block.SteamTurbineBlock;
import com.halfsword.ultratech.block.StrainEnergyPipeBlock;
import com.halfsword.ultratech.content.IndustrialFluid;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.content.NativeMetal;
import com.halfsword.ultratech.content.OreHost;
import com.halfsword.ultratech.content.PlanetaryResource;
import com.halfsword.ultratech.content.StorageBoxTier;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.FluidTankGeometry;
import com.halfsword.ultratech.util.SteelPipeGeometry;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.data.PackOutput;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends net.minecraftforge.client.model.generators.BlockStateProvider {
    private final ExistingFileHelper existingFileHelper;

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, UltraTech.MODID, existingFileHelper);
        this.existingFileHelper = existingFileHelper;
    }

    private void trackGeneratedTexture(String path) {
        existingFileHelper.trackGenerated(modLoc(path), PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    @Override
    protected void registerStatesAndModels() {
        ResourceLocation industrialSteelTexture = modLoc("block/industrial_steel_block");

        simpleBlockWithItem(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get(), cubeAll(ModBlocks.INDUSTRIAL_STEEL_BLOCK.get()));
        easterEggBlocks();
        researchTerminalBlocks();

        stairsBlock((StairBlock) ModBlocks.INDUSTRIAL_STEEL_STAIRS.get(), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_stairs", mcLoc("block/stairs"))
                .texture("bottom", industrialSteelTexture)
                .texture("top", industrialSteelTexture)
                .texture("side", industrialSteelTexture);

        slabBlock((SlabBlock) ModBlocks.INDUSTRIAL_STEEL_SLAB.get(), modLoc("block/industrial_steel_block"), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_slab", mcLoc("block/slab"))
                .texture("bottom", industrialSteelTexture)
                .texture("top", industrialSteelTexture)
                .texture("side", industrialSteelTexture);

        fenceBlock((FenceBlock) ModBlocks.INDUSTRIAL_STEEL_FENCE.get(), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_fence", mcLoc("block/fence_inventory"))
                .texture("texture", industrialSteelTexture);

        fenceGateBlock((FenceGateBlock) ModBlocks.INDUSTRIAL_STEEL_FENCE_GATE.get(), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_fence_gate", mcLoc("block/template_fence_gate"))
                .texture("texture", industrialSteelTexture);

        buttonBlock((ButtonBlock) ModBlocks.INDUSTRIAL_STEEL_BUTTON.get(), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_button", mcLoc("block/button_inventory"))
                .texture("texture", industrialSteelTexture);

        pressurePlateBlock((PressurePlateBlock) ModBlocks.INDUSTRIAL_STEEL_PRESSURE_PLATE.get(), industrialSteelTexture);
        itemModels().withExistingParent("industrial_steel_pressure_plate", mcLoc("block/pressure_plate_up"))
                .texture("texture", industrialSteelTexture);

        trapdoorBlockWithRenderType((TrapDoorBlock) ModBlocks.INDUSTRIAL_STEEL_TRAPDOOR.get(),
                modLoc("block/industrial_steel_trapdoor"), true, "cutout");
        itemModels().withExistingParent("industrial_steel_trapdoor", mcLoc("block/template_orientable_trapdoor_bottom"))
                .texture("texture", modLoc("block/industrial_steel_trapdoor"));

        doorBlockWithRenderType((DoorBlock) ModBlocks.INDUSTRIAL_STEEL_DOOR.get(),
                modLoc("block/industrial_steel_door_bottom"), modLoc("block/industrial_steel_door_top"), "cutout");
        itemModels().basicItem(ModBlocks.INDUSTRIAL_STEEL_DOOR.get().asItem());

        nativeOreBlocks();
        lunarBlocks();
        martianBlocks();
        mercurianBlocks();
        venusianBlocks();
        ceresBlocks();
        vestaBlocks();
        outerPlanetBlocks();
        ionianBlocks();
        petroleumBlocks();
        planetaryResourceBlocks();
        materialBlocks();
        stageOneBlocks();
        stageTwoBlocks();
        stageFourBlocks();
        fluidBlocks();
        fluidTankBlocks();
        conduitStorageBlocks();
        stageMachineBlocks();
        steamTurbineBlocks();
        industrialProcessMachineBlocks();
        hydraulicBlocks();
        multiblockBlocks();
        fusionAssemblyWorkbenchBlocks();
        rubberTreeBlocks();
        ruinBlocks();
        superconductingFactoryBlocks();
        spiralAuxiliaryBlocks();
        scifiMegastructureBlocks();
        conceptMachineBlocks();
        cosmicMegamachineBlocks();

        tallCropBlock((TallIndustrialCropBlock) ModBlocks.INDUSTRIAL_HEMP_CROP.get(), "industrial_hemp_crop");
        tallCropBlock((TallIndustrialCropBlock) ModBlocks.SORGHUM_CROP.get(), "sorghum_crop");
        cropBlock((CropBlock) ModBlocks.BLUEBERRY_CROP.get(), "blueberry_crop");
        cropBlock((CropBlock) ModBlocks.CALENDULA_CROP.get(), "calendula_crop");
        tallCropBlock((TallIndustrialCropBlock) ModBlocks.RUBBER_TREE_CROP.get(), "rubber_tree_crop");
        tallCropBlock((TallIndustrialCropBlock) ModBlocks.OIL_PALM_CROP.get(), "oil_palm_crop");
        cropBlock((CropBlock) ModBlocks.CASTOR_CROP.get(), "castor_crop");
        tallCropBlock((TallIndustrialCropBlock) ModBlocks.SISAL_CROP.get(), "sisal_crop");
        cropBlock((CropBlock) ModBlocks.JOJOBA_CROP.get(), "jojoba_crop");
    }

    private void easterEggBlocks() {
        Block[] blocks = {
                ModBlocks.STEAM_CACTUS.get(), ModBlocks.CHARRED_CACTUS.get(), ModBlocks.BUGGED_MACHINE.get(),
                ModBlocks.LEGACY_TECH_WRECK.get(), ModBlocks.WILD_CALCULATOR.get(), ModBlocks.CAT_ORE_BLOCK.get(),
                ModBlocks.CAT_PAW_PRINT.get(), ModBlocks.MANTLE_CARGO_CRATE.get(), ModBlocks.INDUSTRIAL_RUIN_CONSOLE.get(),
                ModBlocks.RUSTY_SAFE.get(), ModBlocks.ABANDONED_MINING_ROBOT.get()
        };
        for (Block block : blocks) {
            simpleBlockWithItem(block, cubeAll(block));
        }
    }

    private void rubberTreeBlocks() {
        trackGeneratedTexture("block/rubber_log");
        trackGeneratedTexture("block/rubber_log_top");
        trackGeneratedTexture("block/rubber_log_wet");
        trackGeneratedTexture("block/rubber_log_dry");
        trackGeneratedTexture("block/rubber_leaves");
        trackGeneratedTexture("block/rubber_tree_sapling");

        ResourceLocation logSide = modLoc("block/rubber_log");
        ResourceLocation logEnd = modLoc("block/rubber_log_top");
        ModelFile plainLog = models().cubeColumn("rubber_log", logSide, logEnd);
        ModelFile wetNorth = rubberLogFaceModel("rubber_log_wet_north", logSide, logEnd,
                modLoc("block/rubber_log_wet"), Direction.NORTH);
        ModelFile wetEast = rubberLogFaceModel("rubber_log_wet_east", logSide, logEnd,
                modLoc("block/rubber_log_wet"), Direction.EAST);
        ModelFile wetSouth = rubberLogFaceModel("rubber_log_wet_south", logSide, logEnd,
                modLoc("block/rubber_log_wet"), Direction.SOUTH);
        ModelFile wetWest = rubberLogFaceModel("rubber_log_wet_west", logSide, logEnd,
                modLoc("block/rubber_log_wet"), Direction.WEST);
        ModelFile dryNorth = rubberLogFaceModel("rubber_log_dry_north", logSide, logEnd,
                modLoc("block/rubber_log_dry"), Direction.NORTH);
        ModelFile dryEast = rubberLogFaceModel("rubber_log_dry_east", logSide, logEnd,
                modLoc("block/rubber_log_dry"), Direction.EAST);
        ModelFile drySouth = rubberLogFaceModel("rubber_log_dry_south", logSide, logEnd,
                modLoc("block/rubber_log_dry"), Direction.SOUTH);
        ModelFile dryWest = rubberLogFaceModel("rubber_log_dry_west", logSide, logEnd,
                modLoc("block/rubber_log_dry"), Direction.WEST);

        getVariantBuilder(ModBlocks.RUBBER_LOG.get()).forAllStates(state -> {
            RubberLogBlock.ResinState resin = state.getValue(RubberLogBlock.RESIN_STATE);
            Direction.Axis axis = state.getValue(RubberLogBlock.AXIS);
            if (resin == RubberLogBlock.ResinState.NONE || axis != Direction.Axis.Y) {
                return new ConfiguredModel[]{columnModel(plainLog, axis)};
            }

            Direction face = state.getValue(RubberLogBlock.RESIN_FACE);
            ModelFile model = switch (resin) {
                case WET -> switch (face) {
                    case NORTH -> wetNorth;
                    case EAST -> wetEast;
                    case SOUTH -> wetSouth;
                    case WEST -> wetWest;
                    default -> wetNorth;
                };
                case DRY -> switch (face) {
                    case NORTH -> dryNorth;
                    case EAST -> dryEast;
                    case SOUTH -> drySouth;
                    case WEST -> dryWest;
                    default -> dryNorth;
                };
                case NONE -> plainLog;
            };
            return new ConfiguredModel[]{new ConfiguredModel(model)};
        });
        itemModels().withExistingParent("rubber_log", modLoc("block/rubber_log"));

        ModelFile leaves = models().cubeAll("rubber_leaves", modLoc("block/rubber_leaves")).renderType("cutout_mipped");
        simpleBlockWithItem(ModBlocks.RUBBER_LEAVES.get(), leaves);

        ModelFile sapling = models().cross("rubber_tree_sapling", modLoc("block/rubber_tree_sapling")).renderType("cutout");
        simpleBlock(ModBlocks.RUBBER_TREE_SAPLING.get(), sapling);
        itemModels().withExistingParent("rubber_tree_seeds", modLoc("block/rubber_tree_sapling"));
    }

    private void fusionAssemblyWorkbenchBlocks() {
        ModelFile controller = models().cubeAll("fusion_assembly_controller",
                modLoc("block/industrial_steel_block"));
        ModBlocks.FUSION_ASSEMBLY_WORKBENCHES.values()
                .forEach(block -> simpleBlockWithItem(block.get(), controller));
    }

    private void ruinBlocks() {
        simpleLunarBlock("weathered_metal_block", ModBlocks.WEATHERED_METAL_BLOCK.get());
        trackGeneratedTexture("block/weathered_glass");
        simpleBlockWithItem(ModBlocks.WEATHERED_GLASS.get(),
                models().cubeAll("weathered_glass", modLoc("block/weathered_glass")).renderType("translucent"));
        simpleLunarBlock("ancient_steel", ModBlocks.ANCIENT_STEEL.get());
        simpleLunarBlock("ancient_circuitry", ModBlocks.ANCIENT_CIRCUITRY.get());
        simpleLunarBlock("ancient_core", ModBlocks.ANCIENT_CORE.get());
        simpleLunarBlock("ancient_locked_door", ModBlocks.ANCIENT_LOCKED_DOOR.get());
        orientedMachineBlock("artifact_analysis_terminal", ModBlocks.ARTIFACT_ANALYSIS_TERMINAL.get(),
                ArtifactAnalysisTerminalBlock.FACING);
        orientedMachineBlock("ruins_detector", ModBlocks.RUINS_DETECTOR.get(), RuinsDetectorBlock.FACING);
    }

    private void superconductingFactoryBlocks() {
        ModBlocks.SUPERCONDUCTING_FACTORY_CONTROLLERS.forEach((id, block) ->
                orientedMachineBlock(id, block.get(), SuperconductingFactoryControllerBlock.FACING));
        ModBlocks.SUPERCONDUCTING_LINKS.forEach((kind, block) -> {
            String id = kind.id();
            trackGeneratedTexture("block/" + id);
            simpleBlockWithItem(block.get(), models().cubeAll(id, modLoc("block/" + id)));
        });
    }

    private void spiralAuxiliaryBlocks() {
        for (SpiralAuxiliaryKind kind : SpiralAuxiliaryKind.values()) {
            trackGeneratedTexture("block/" + kind.id());
            Block block = ModBlocks.SPIRAL_AUXILIARIES.get(kind).get();
            simpleBlockWithItem(block, models().cubeAll(kind.id(), modLoc("block/" + kind.id())));
        }
    }

    private void scifiMegastructureBlocks() {
        ModBlocks.SCIFI_MEGASTRUCTURE_CONTROLLERS.forEach((id, block) ->
                orientedMachineBlock(id, block.get(), SciFiMegastructureControllerBlock.FACING));
    }

    private void conceptMachineBlocks() {
        ModBlocks.SCIFI_CONCEPT_MACHINES.forEach((id, block) ->
                orientedMachineBlock(id, block.get(), ConceptMachineBlock.FACING));
    }

    private void cosmicMegamachineBlocks() {
        ModBlocks.COSMIC_MEGAMACHINES.forEach((id, block) ->
                orientedMachineBlock(id, block.get(), CosmicMegamachineBlock.FACING));
    }

    private ConfiguredModel columnModel(ModelFile model, Direction.Axis axis) {
        return switch (axis) {
            case X -> new ConfiguredModel(model, 90, 90, false);
            case Z -> new ConfiguredModel(model, 90, 0, false);
            case Y -> new ConfiguredModel(model);
        };
    }

    private BlockModelBuilder rubberLogFaceModel(String name, ResourceLocation side, ResourceLocation end,
                                                 ResourceLocation resin, Direction resinFace) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block"))
                .texture("particle", side)
                .texture("side", side)
                .texture("end", end)
                .texture("resin", resin);
        BlockModelBuilder.ElementBuilder element = model.element().from(0, 0, 0).to(16, 16, 16);
        element.face(Direction.DOWN).texture("#end");
        element.face(Direction.UP).texture("#end");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            element.face(direction).texture(direction == resinFace ? "#resin" : "#side");
        }
        return element.end();
    }

    private void researchTerminalBlocks() {
        ModBlocks.RESEARCH_TERMINAL_BLOCKS.forEach((tierId, block) -> {
            String id = tierId.equals("basic") ? "research_terminal" : tierId + "_research_terminal";
            trackGeneratedTexture("block/" + id);
            trackGeneratedTexture("block/" + id + "_top");
            trackGeneratedTexture("block/" + id + "_bottom");
            ModelFile model = models().cubeBottomTop(id, modLoc("block/" + id), modLoc("block/" + id + "_bottom"), modLoc("block/" + id + "_top"));
            simpleBlockWithItem(block.get(), model);
        });
    }


    private void stageMachineBlocks() {
        ModBlocks.STAGE_MACHINES.forEach((id, block) -> {
            if (id.equals("animal_power_millstone")) {
                animalMillBlock((AnimalMillBlock) block.get());
                return;
            }
            if (id.equals("water_wheel")) {
                waterWheelBlock((WaterWheelBlock) block.get());
                return;
            }
            if (id.equals("mechanical_gearbox")) {
                mechanicalGearboxBlock((MechanicalGearboxBlock) block.get());
                return;
            }
            if (id.equals("low_pressure_boiler")) {
                lowPressureBoilerBlock((LowPressureSteamBoilerBlock) block.get());
                return;
            }
            if (id.equals("high_pressure_boiler")) {
                highPressureBoilerBlock((HighPressureSteamBoilerBlock) block.get());
                return;
            }
            orientedMachineBlock(id, (StageMachineBlock) block.get(), StageMachineBlock.FACING);
        });
    }

    private void stageFourBlocks() {
        trackGeneratedTexture("block/power_monitor");
        simpleBlockWithItem(ModBlocks.POWER_MONITOR.get(), models().cubeAll("power_monitor", modLoc("block/power_monitor")));
        connectedStrainPipeBlock(ModBlocks.STRAIN_ENERGY_PIPE.get(), "strain_energy_pipe");
        connectedStrainPipeBlock(ModBlocks.REINFORCED_STRAIN_ENERGY_PIPE.get(), "reinforced_strain_energy_pipe");
        connectedStrainPipeBlock(ModBlocks.RESONANT_STRAIN_ENERGY_PIPE.get(), "resonant_strain_energy_pipe");
        trackGeneratedTexture("block/advanced_kinetic_buffer");
        trackGeneratedTexture("block/advanced_kinetic_buffer_active");
        ModelFile bufferIdle = models().cubeAll("advanced_kinetic_buffer", modLoc("block/advanced_kinetic_buffer"));
        ModelFile bufferActive = models().cubeAll("advanced_kinetic_buffer_active", modLoc("block/advanced_kinetic_buffer_active"));
        getVariantBuilder(ModBlocks.ADVANCED_KINETIC_BUFFER.get()).forAllStates(state -> {
            ModelFile model = state.getValue(AdvancedKineticBufferBlock.CHARGING) || state.getValue(AdvancedKineticBufferBlock.DISCHARGING) ? bufferActive : bufferIdle;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model)};
        });
        itemModels().withExistingParent("advanced_kinetic_buffer", modLoc("block/advanced_kinetic_buffer"));
    }

    private void fluidTankBlocks() {
        for (FluidTankTier tier : FluidTankTier.TIERS) {
            String id = tier.blockName();
            var geometry = FluidTankGeometry.forTier(tier.id());
            if (geometry.instrumented()) {
                BlockModelBuilder sample=models().withExistingParent(id,mcLoc("block/block"));
                for(String material:ModTankTextureProvider.materials(geometry)) {
                    String path="block/tank_r1/"+material;
                    trackGeneratedTexture(path);sample.texture(material,modLoc(path));
                }
                sample.texture("particle",modLoc("block/tank_r1/" + (geometry == FluidTankGeometry.ADVANCED ? "titanium" : "vessel")));
                for(var cube:geometry.cubes()) {
                    var element=sample.element().from((float)cube.x0(),(float)cube.y0(),(float)cube.z0())
                            .to((float)cube.x1(),(float)cube.y1(),(float)cube.z1());
                    for (Direction face : Direction.values()) {
                        if (cube.overhang() && face == cube.rimSide().getOpposite()) continue;
                        element.face(face).texture("#"+cube.material()).uvs(0,0,16,16)
                                .cullface(cube.rimSide()).end();
                    }
                    element.end();
                }
                simpleBlockWithItem(ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get(),sample);
                continue;
            }
            trackGeneratedTexture("block/" + id);
            trackGeneratedTexture("block/" + id + "_top");
            trackGeneratedTexture("block/" + id + "_bottom");
            BlockModelBuilder model = models()
                    .withExistingParent(id, mcLoc("block/block"))
                    .texture("particle", modLoc("block/" + id))
                    .texture("tank", modLoc("block/" + id))
                    .texture("top", modLoc("block/" + id + "_top"))
                    .texture("bottom", modLoc("block/" + id + "_bottom"));
            boxWithTopBottom(model, 2, 0, 2, 14, 16, 14, "#tank", "#top", "#bottom");
            boxWithTopBottom(model, 1, 0, 1, 3, 16, 3, "#tank", "#top", "#bottom");
            boxWithTopBottom(model, 13, 0, 1, 15, 16, 3, "#tank", "#top", "#bottom");
            boxWithTopBottom(model, 1, 0, 13, 3, 16, 15, "#tank", "#top", "#bottom");
            boxWithTopBottom(model, 13, 0, 13, 15, 16, 15, "#tank", "#top", "#bottom");
            simpleBlockWithItem(ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get(), model);
        }
    }

    private void fluidBlocks() {
        for (IndustrialFluid fluid : IndustrialFluid.FLUIDS) {
            String id = fluid.id() + "_fluid";
            ResourceLocation stillTexture = modLoc("block/fluid/" + fluid.id() + "_still");
            existingFileHelper.trackGenerated(stillTexture, PackType.CLIENT_RESOURCES, ".png", "textures");
            ModelFile model = models().cubeAll(id, stillTexture).renderType("translucent");
            getVariantBuilder(ModFluids.FLUID_SETS.get(fluid.id()).block.get()).forAllStates(state ->
                    new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                            new net.minecraftforge.client.model.generators.ConfiguredModel(model)
                    });
        }
    }

    private void conduitStorageBlocks() {
        trackGeneratedTexture("block/conduit_bundle_side");
        trackGeneratedTexture("block/conduit_bundle_end");
        for (String surface : new String[]{"particle","jacket","metal","contact","marker","copper_art"}) trackGeneratedTexture("block/conduit/"+surface);
        ModelFile bundleModel = models().withExistingParent("conduit_bundle", mcLoc("block/block"))
                .texture("particle", modLoc("block/conduit/particle"))
                .texture("jacket", modLoc("block/conduit/jacket"))
                .texture("metal", modLoc("block/conduit/metal"))
                .texture("contact", modLoc("block/conduit/contact"))
                .texture("marker", modLoc("block/conduit/marker"))
                .texture("copper_art", modLoc("block/conduit/copper_art"))
                .customLoader((builder, helper) -> new net.minecraftforge.client.model.generators.CustomLoaderBuilder<net.minecraftforge.client.model.generators.BlockModelBuilder>(
                        modLoc("conduit_bundle"), builder, helper) {}).end();
        getVariantBuilder(ModBlocks.CONDUIT_BUNDLE.get()).forAllStates(state ->
                new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(bundleModel)});
        // A block-entity ModelData fallback is not a readable inventory/TOP icon.
        // Keep the empty mounting clip in the world, but give the item its own art.
        trackGeneratedTexture("item/conduit_bundle");
        itemModels().withExistingParent("conduit_bundle", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/conduit_bundle"));
        BlockModelBuilder creativePower = models().getBuilder("creative_energy_core")
                .parent(models().getExistingFile(mcLoc("block/block")));
        for (String surface : ModCreativePowerVisualProvider.SURFACES) {
            String texture = ModCreativePowerVisualProvider.PREFIX + surface;
            trackGeneratedTexture(texture);
            creativePower.texture(surface, modLoc(texture));
        }
        creativePower.texture("particle", modLoc(ModCreativePowerVisualProvider.PREFIX + "panel"));
        ModCreativePowerVisualProvider.buildModel(creativePower, false, existingFileHelper);
        simpleBlock(ModBlocks.CREATIVE_ENERGY_CORE.get(), creativePower);
        BlockModelBuilder creativePowerInventory = models().getBuilder("creative_energy_core_inventory")
                .parent(models().getExistingFile(mcLoc("block/block")));
        for (String surface : ModCreativePowerVisualProvider.SURFACES)
            creativePowerInventory.texture(surface, modLoc(ModCreativePowerVisualProvider.PREFIX + surface));
        creativePowerInventory.texture("particle", modLoc(ModCreativePowerVisualProvider.PREFIX + "panel"));
        ModCreativePowerVisualProvider.buildModel(creativePowerInventory, true, existingFileHelper);
        simpleBlockItem(ModBlocks.CREATIVE_ENERGY_CORE.get(), creativePowerInventory);
        for (StorageBoxTier tier : StorageBoxTier.TIERS) {
            String id = tier.blockName();
            trackGeneratedTexture("block/" + id);
            trackGeneratedTexture("block/" + id + "_top");
            trackGeneratedTexture("block/" + id + "_bottom");
            simpleBlockWithItem(ModBlocks.STORAGE_BOX_BLOCKS.get(tier.id()).get(),
                    models().cubeBottomTop(id, modLoc("block/" + id), modLoc("block/" + id + "_bottom"), modLoc("block/" + id + "_top")));
        }
        for (String fluidId : ModBlocks.CREATIVE_INFINITE_FLUID_TANK_BLOCKS.keySet()) {
            String id = "creative_infinite_" + fluidId + "_tank";
            trackGeneratedTexture("block/" + id);
            trackGeneratedTexture("block/" + id + "_top");
            trackGeneratedTexture("block/" + id + "_bottom");
            simpleBlockWithItem(ModBlocks.CREATIVE_INFINITE_FLUID_TANK_BLOCKS.get(fluidId).get(),
                    models().cubeBottomTop(id, modLoc("block/" + id), modLoc("block/" + id + "_bottom"), modLoc("block/" + id + "_top")));
        }
    }

    private void connectedStrainPipeBlock(net.minecraft.world.level.block.Block block, String id) {
        trackGeneratedTexture("block/" + id + "_pipe");
        trackGeneratedTexture("block/" + id + "_shaft");
        trackGeneratedTexture("block/" + id + "_collar");
        trackGeneratedTexture("block/" + id + "_end");
        ModelFile center = strainPipeCenterModel(id);
        multipartPipeBlock(block, id, center,
                strainPipeArmModel(id, "north", 6, 6, 0, 10, 10, 6),
                strainPipeArmModel(id, "south", 6, 6, 10, 10, 10, 16),
                strainPipeArmModel(id, "east", 10, 6, 6, 16, 10, 10),
                strainPipeArmModel(id, "west", 0, 6, 6, 6, 10, 10),
                strainPipeArmModel(id, "up", 6, 10, 6, 10, 16, 10),
                strainPipeArmModel(id, "down", 6, 0, 6, 10, 6, 10));
    }

    private ModelFile strainPipeCenterModel(String id) {
        net.minecraftforge.client.model.generators.BlockModelBuilder model = models()
                .withExistingParent(id + "_center", mcLoc("block/block"))
                .texture("particle", modLoc("block/" + id + "_pipe"))
                .texture("pipe", modLoc("block/" + id + "_pipe"))
                .texture("shaft", modLoc("block/" + id + "_shaft"))
                .texture("collar", modLoc("block/" + id + "_collar"))
                .texture("end", modLoc("block/" + id + "_end"));
        box(model, 5, 5, 5, 11, 11, 11, "#collar", "#shaft");
        box(model, 6, 6, 6, 10, 10, 10, "#shaft", "#shaft");
        return model;
    }

    private ModelFile strainPipeArmModel(String id, String direction, float x1, float y1, float z1, float x2, float y2, float z2) {
        net.minecraftforge.client.model.generators.BlockModelBuilder model = models()
                .withExistingParent(id + "_arm_" + direction, mcLoc("block/block"))
                .texture("particle", modLoc("block/" + id + "_pipe"))
                .texture("pipe", modLoc("block/" + id + "_pipe"))
                .texture("shaft", modLoc("block/" + id + "_shaft"))
                .texture("collar", modLoc("block/" + id + "_collar"))
                .texture("end", modLoc("block/" + id + "_end"));
        box(model, x1, y1, z1, x2, y2, z2, "#pipe", "#end");
        box(model, inset(x1, x2, 1), inset(y1, y2, 1), inset(z1, z2, 1), inset(x2, x1, 1), inset(y2, y1, 1), inset(z2, z1, 1), "#shaft", "#shaft");
        return model;
    }

    private float inset(float value, float opposite, float amount) {
        return value == 0 || value == 16 || opposite == 0 || opposite == 16 ? value : value + (value < opposite ? amount : -amount);
    }

    private void connectedSimplePipeBlock(net.minecraft.world.level.block.Block block, String id, String sideTexture, String endTexture) {
        trackGeneratedTexture("block/" + sideTexture);
        trackGeneratedTexture("block/" + endTexture);
        ModelFile center = simplePipePart(id + "_center", 5, 5, 5, 11, 11, 11, sideTexture, endTexture);
        multipartPipeBlock(block, id, center,
                simplePipePart(id + "_arm_north", 6, 6, 0, 10, 10, 6, sideTexture, endTexture),
                simplePipePart(id + "_arm_south", 6, 6, 10, 10, 10, 16, sideTexture, endTexture),
                simplePipePart(id + "_arm_east", 10, 6, 6, 16, 10, 10, sideTexture, endTexture),
                simplePipePart(id + "_arm_west", 0, 6, 6, 6, 10, 10, sideTexture, endTexture),
                simplePipePart(id + "_arm_up", 6, 10, 6, 10, 16, 10, sideTexture, endTexture),
                simplePipePart(id + "_arm_down", 6, 0, 6, 10, 6, 10, sideTexture, endTexture));
    }

    private ModelFile simplePipePart(String modelName, float x1, float y1, float z1, float x2, float y2, float z2, String sideTexture, String endTexture) {
        net.minecraftforge.client.model.generators.BlockModelBuilder model = models()
                .withExistingParent(modelName, mcLoc("block/block"))
                .texture("particle", modLoc("block/" + sideTexture))
                .texture("side", modLoc("block/" + sideTexture))
                .texture("end", modLoc("block/" + endTexture));
        box(model, x1, y1, z1, x2, y2, z2, "#side", "#end");
        return model;
    }

    private void multipartPipeBlock(net.minecraft.world.level.block.Block block, String id, ModelFile center,
                                    ModelFile north, ModelFile south, ModelFile east, ModelFile west, ModelFile up, ModelFile down) {
        getMultipartBuilder(block)
                .part().modelFile(center).addModel().end()
                .part().modelFile(north).addModel().condition(ConnectedPipeBlock.NORTH, true).end()
                .part().modelFile(south).addModel().condition(ConnectedPipeBlock.SOUTH, true).end()
                .part().modelFile(east).addModel().condition(ConnectedPipeBlock.EAST, true).end()
                .part().modelFile(west).addModel().condition(ConnectedPipeBlock.WEST, true).end()
                .part().modelFile(up).addModel().condition(ConnectedPipeBlock.UP, true).end()
                .part().modelFile(down).addModel().condition(ConnectedPipeBlock.DOWN, true).end();
        itemModels().withExistingParent(id, modLoc("block/" + id + "_center"));
    }

    private void box(net.minecraftforge.client.model.generators.BlockModelBuilder model,
                     float x1, float y1, float z1, float x2, float y2, float z2,
                     String sideTexture, String endTexture) {
        model.element().from(x1, y1, z1).to(x2, y2, z2)
                .face(Direction.NORTH).texture(endTexture).end()
                .face(Direction.SOUTH).texture(endTexture).end()
                .face(Direction.EAST).texture(sideTexture).end()
                .face(Direction.WEST).texture(sideTexture).end()
                .face(Direction.UP).texture(sideTexture).end()
                .face(Direction.DOWN).texture(sideTexture).end()
                .end();
    }

    private void boxWithTopBottom(net.minecraftforge.client.model.generators.BlockModelBuilder model,
                                  float x1, float y1, float z1, float x2, float y2, float z2,
                                  String sideTexture, String topTexture, String bottomTexture) {
        model.element().from(x1, y1, z1).to(x2, y2, z2)
                .face(Direction.NORTH).texture(sideTexture).end()
                .face(Direction.SOUTH).texture(sideTexture).end()
                .face(Direction.EAST).texture(sideTexture).end()
                .face(Direction.WEST).texture(sideTexture).end()
                .face(Direction.UP).texture(topTexture).end()
                .face(Direction.DOWN).texture(bottomTexture).end()
                .end();
    }

    private void stageOneBlocks() {
        trackGeneratedTexture("block/wooden_item_pipe_side");
        trackGeneratedTexture("block/wooden_item_pipe_end");
        trackGeneratedTexture("block/hand_crank");
        trackGeneratedTexture("block/hand_crank_active");

        connectedSimplePipeBlock(ModBlocks.WOODEN_ITEM_PIPE.get(), "wooden_item_pipe", "wooden_item_pipe_side", "wooden_item_pipe_end");

        ModelFile crankIdle = models().cubeAll("hand_crank", modLoc("block/hand_crank"));
        ModelFile crankActive = models().cubeAll("hand_crank_active", modLoc("block/hand_crank_active"));
        getVariantBuilder(ModBlocks.HAND_CRANK.get()).forAllStates(state -> {
            ModelFile model = state.getValue(HandCrankBlock.ACTIVE) ? crankActive : crankIdle;
            int rotation = ((int) state.getValue(HandCrankBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("hand_crank", modLoc("block/hand_crank"));
    }


    private void stageTwoBlocks() {
        trackGeneratedTexture("block/water_flow_sensor");
        trackGeneratedTexture("block/wooden_aqueduct");
        trackGeneratedTexture("block/basic_kinetic_buffer");
        trackGeneratedTexture("block/kinetic_output_shaft_side");
        trackGeneratedTexture("block/kinetic_output_shaft_end");
        trackGeneratedTexture("block/kinetic_output_shaft_mount");
        trackGeneratedTexture("block/wooden_fluid_pipe_side");
        trackGeneratedTexture("block/wooden_fluid_pipe_end");
        trackGeneratedTexture("block/water_powered_conveyor");

        simpleBlockWithItem(ModBlocks.WATER_FLOW_SENSOR.get(), models().cubeAll("water_flow_sensor", modLoc("block/water_flow_sensor")));

        ModelFile aqueduct = models().cubeAll("wooden_aqueduct", modLoc("block/wooden_aqueduct"));
        getVariantBuilder(ModBlocks.WOODEN_AQUEDUCT.get()).forAllStates(state -> {
            int xRot = state.getValue(WoodenAqueductBlock.FACING) == net.minecraft.core.Direction.UP ? 270 : state.getValue(WoodenAqueductBlock.FACING) == net.minecraft.core.Direction.DOWN ? 90 : 0;
            int yRot = state.getValue(WoodenAqueductBlock.FACING).getAxis().isHorizontal() ? ((int) state.getValue(WoodenAqueductBlock.FACING).toYRot() + 180) % 360 : 0;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(aqueduct, xRot, yRot, false)};
        });
        itemModels().withExistingParent("wooden_aqueduct", modLoc("block/wooden_aqueduct"));

        simpleBlockWithItem(ModBlocks.BASIC_KINETIC_BUFFER.get(), models().cubeAll("basic_kinetic_buffer", modLoc("block/basic_kinetic_buffer")));
        kineticOutputShaftBlock();
        connectedSimplePipeBlock(ModBlocks.WOODEN_FLUID_PIPE.get(), "wooden_fluid_pipe", "wooden_fluid_pipe_side", "wooden_fluid_pipe_end");

        ModelFile conveyor = models().cubeAll("water_powered_conveyor", modLoc("block/water_powered_conveyor"));
        getVariantBuilder(ModBlocks.WATER_POWERED_CONVEYOR.get()).forAllStates(state -> {
            int rotation = ((int) state.getValue(WaterPoweredConveyorBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(conveyor, 0, rotation, false)};
        });
        itemModels().withExistingParent("water_powered_conveyor", modLoc("block/water_powered_conveyor"));
    }

    private void kineticOutputShaftBlock() {
        BlockModelBuilder model = models()
                .withExistingParent("kinetic_output_shaft", mcLoc("block/block"))
                .texture("particle", modLoc("block/kinetic_output_shaft_side"))
                .texture("side", modLoc("block/kinetic_output_shaft_side"))
                .texture("end", modLoc("block/kinetic_output_shaft_end"))
                .texture("mount", modLoc("block/kinetic_output_shaft_mount"));
        box(model, 1, 5, 5, 15, 11, 11, "#side", "#end");
        box(model, 0, 3, 3, 4, 13, 13, "#mount", "#mount");
        box(model, 12, 3, 3, 16, 13, 13, "#mount", "#mount");
        getVariantBuilder(ModBlocks.KINETIC_OUTPUT_SHAFT.get()).forAllStates(state -> {
            Direction facing = state.getValue(KineticOutputShaftBlock.FACING);
            int xRot = facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0;
            int yRot = facing.getAxis().isHorizontal() ? ((int) facing.toYRot() + 90) % 360 : 0;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, xRot, yRot, false)};
        });
        itemModels().withExistingParent("kinetic_output_shaft", modLoc("block/kinetic_output_shaft"));
    }

    private void waterWheelBlock(WaterWheelBlock block) {
        trackGeneratedTexture("block/water_wheel_planks");
        trackGeneratedTexture("block/water_wheel_dark_planks");
        trackGeneratedTexture("block/water_wheel_wet_planks");
        trackGeneratedTexture("block/water_wheel_metal");
        trackGeneratedTexture("block/water_wheel_stone");

        ModelFile idle = models().withExistingParent("water_wheel_idle", modLoc("block/water_wheel"));
        ModelFile active = models().withExistingParent("water_wheel_active", modLoc("block/water_wheel"));
        getVariantBuilder(block).forAllStates(state -> {
            ModelFile model = state.getValue(WaterWheelBlock.ACTIVE) ? active : idle;
            int rotation = ((int) state.getValue(WaterWheelBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("water_wheel", modLoc("block/water_wheel_idle"));
    }

    private void animalMillBlock(AnimalMillBlock block) {
        trackGeneratedTexture("block/animal_power_millstone");
        trackGeneratedTexture("block/animal_power_millstone_active");

        ModelFile idle = models().getExistingFile(modLoc("block/animal_power_millstone"));
        ModelFile active = models().withExistingParent("animal_power_millstone_active", modLoc("block/animal_power_millstone"));
        getVariantBuilder(block).forAllStates(state -> {
            ModelFile model = state.getValue(AnimalMillBlock.ACTIVE) ? active : idle;
            int rotation = ((int) state.getValue(AnimalMillBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("animal_power_millstone", modLoc("block/animal_power_millstone"));
    }

    private void mechanicalGearboxBlock(MechanicalGearboxBlock block) {
        trackGeneratedTexture("block/mechanical_gearbox");
        trackGeneratedTexture("block/mechanical_gearbox_active");
        trackGeneratedTexture("block/mechanical_gearbox_axis");

        ModelFile idle = models().cubeBottomTop("mechanical_gearbox",
                modLoc("block/mechanical_gearbox"),
                modLoc("block/mechanical_gearbox_axis"),
                modLoc("block/mechanical_gearbox_axis"));
        ModelFile active = models().cubeBottomTop("mechanical_gearbox_active",
                modLoc("block/mechanical_gearbox_active"),
                modLoc("block/mechanical_gearbox_axis"),
                modLoc("block/mechanical_gearbox_axis"));
        getVariantBuilder(block).forAllStates(state -> {
            ModelFile model = state.getValue(MechanicalGearboxBlock.ACTIVE) ? active : idle;
            int rotation = ((int) state.getValue(MechanicalGearboxBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("mechanical_gearbox", modLoc("block/mechanical_gearbox"));
    }

    private void lowPressureBoilerBlock(LowPressureSteamBoilerBlock block) {
        ModelFile model = orientedMachineModel("low_pressure_boiler");
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(LowPressureSteamBoilerBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("low_pressure_boiler", modLoc("block/low_pressure_boiler"));
    }

    private void highPressureBoilerBlock(HighPressureSteamBoilerBlock block) {
        ModelFile model = orientedMachineModel("high_pressure_boiler");
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(HighPressureSteamBoilerBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent("high_pressure_boiler", modLoc("block/high_pressure_boiler"));
    }

    private void orientedMachineBlock(String id, net.minecraft.world.level.block.Block block,
                                      net.minecraft.world.level.block.state.properties.DirectionProperty facing) {
        ModelFile model = orientedMachineModel(id);
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(facing).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                    new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)
            };
        });
        itemModels().withExistingParent(id, modLoc("block/" + id));
    }

    private ModelFile orientedMachineModel(String id) {
        trackGeneratedTexture("block/" + id);
        trackGeneratedTexture("block/" + id + "_left");
        trackGeneratedTexture("block/" + id + "_right");
        trackGeneratedTexture("block/" + id + "_back");
        trackGeneratedTexture("block/" + id + "_top");
        trackGeneratedTexture("block/" + id + "_bottom");
        return sixFaceMachineModel(id,
                modLoc("block/" + id),
                modLoc("block/" + id + "_left"),
                modLoc("block/" + id + "_right"),
                modLoc("block/" + id + "_back"),
                modLoc("block/" + id + "_top"),
                modLoc("block/" + id + "_bottom"));
    }

    private BlockModelBuilder sixFaceMachineModel(String id, ResourceLocation front, ResourceLocation left,
                                                  ResourceLocation right, ResourceLocation back,
                                                  ResourceLocation top, ResourceLocation bottom) {
        BlockModelBuilder model = models()
                .withExistingParent(id, mcLoc("block/block"))
                .texture("particle", front)
                .texture("front", front)
                .texture("left", left)
                .texture("right", right)
                .texture("back", back)
                .texture("top", top)
                .texture("bottom", bottom);
        model.element().from(0, 0, 0).to(16, 16, 16)
                .face(Direction.NORTH).texture("#front").end()
                .face(Direction.SOUTH).texture("#back").end()
                .face(Direction.WEST).texture("#left").end()
                .face(Direction.EAST).texture("#right").end()
                .face(Direction.UP).texture("#top").end()
                .face(Direction.DOWN).texture("#bottom").end();
        return model;
    }

    private void steamTurbineBlocks() {
        steamTurbineBlock((SteamTurbineBlock) ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get(), "low_pressure_steam_turbine");
        steamTurbineBlock((SteamTurbineBlock) ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get(), "high_pressure_steam_turbine");
    }

    private void industrialProcessMachineBlocks() {
        trackGeneratedTexture(ModProcessIndicatorProvider.IDLE);
        trackGeneratedTexture(ModProcessIndicatorProvider.RUNNING);
        ModBlocks.INDUSTRIAL_PROCESS_MACHINES.forEach((id, block) -> {
            if (block.get() instanceof IndustrialProcessMachineBlock instrumented
                    && instrumented.defaultBlockState().hasProperty(InstrumentedProcessMachineBlock.RUNNING)) {
                instrumentedMachine(instrumented, id);
                return;
            }
            trackGeneratedTexture("block/" + id);
            trackGeneratedTexture("block/" + id + "_top");
            trackGeneratedTexture("block/" + id + "_bottom");
            ModelFile model = models().cubeBottomTop(id, modLoc("block/" + id),
                            modLoc("block/" + id + "_bottom"), modLoc("block/" + id + "_top"));
            getVariantBuilder(block.get()).forAllStates(state -> {
                int rotation = ((int) state.getValue(IndustrialProcessMachineBlock.FACING).toYRot() + 180) % 360;
                return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                        new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)
                };
            });
            itemModels().withExistingParent(id, modLoc("block/" + id));
        });
    }

    private void instrumentedMachine(IndustrialProcessMachineBlock machine, String id) {
        var body = switch (id) {
            case CentrifugeBlock.ID -> MachineKitModels.centrifuge(
                    models().withExistingParent(id, mcLoc("block/block")), this::trackGeneratedTexture, "base");
            case "electrodialyzer" -> MachineKitModels.membranePress(
                    models().withExistingParent(id, mcLoc("block/block")), this::trackGeneratedTexture);
            case InstrumentedProcessMachineBlock.PLATING_TANK -> MachineKitModels.platingTank(
                    models().withExistingParent(id, mcLoc("block/block")), this::trackGeneratedTexture);
            default -> models().withExistingParent(id, modLoc("block/machines/" + id));
        };
        var indicator = models().withExistingParent(id + "_indicator", mcLoc("block/block"))
                .texture("particle", modLoc(ModProcessIndicatorProvider.IDLE))
                .texture("window", modLoc(ModProcessIndicatorProvider.RUNNING));
        // A single inset face, 1/16 model unit ahead of the unlit bezel. No per-frame renderer.
        indicator.element().from(5, 10.75F, .5625F).to(11, 11.75F, .625F).shade(false)
                .face(Direction.NORTH).texture("#window").uvs(.5F, .5F, 6.5F, 1.5F)
                .emissivity(12, 0).end().end();
        var variants = getMultipartBuilder(machine);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int rotation = ((int) facing.toYRot() + 180) % 360;
            variants.part().modelFile(body).rotationY(rotation).addModel()
                    .condition(IndustrialProcessMachineBlock.FACING, facing).end();
            variants.part().modelFile(indicator).rotationY(rotation).addModel()
                    .condition(IndustrialProcessMachineBlock.FACING, facing)
                    .condition(InstrumentedProcessMachineBlock.RUNNING, true).end();
        }
        if (machine instanceof CentrifugeBlock) {
            // Reuse the running overlay's face and UVs. No power leaves the unlit bezel visible.
            for (var pause : java.util.List.of(CentrifugeBlock.Pause.WAITING, CentrifugeBlock.Pause.BLOCKED)) {
                String tile = pause.getSerializedName();
                var pilot = models().getBuilder(id + "_indicator_" + tile).parent(indicator)
                        .texture("window", modLoc("block/" + CentrifugeFinish.FOLDER + tile));
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    variants.part().modelFile(pilot).rotationY(((int) facing.toYRot() + 180) % 360).addModel()
                            .condition(IndustrialProcessMachineBlock.FACING, facing)
                            .condition(InstrumentedProcessMachineBlock.RUNNING, false)
                            .condition(CentrifugeBlock.PAUSE, pause).end();
                }
            }
            simpleBlock(ModBlocks.CENTRIFUGE_HEAD.get(), MachineKitModels.centrifuge(
                    models().withExistingParent(CentrifugeHeadBlock.ID, mcLoc("block/block")),
                    this::trackGeneratedTexture, "head"));
            MachineKitModels.centrifuge(models().withExistingParent(CentrifugeBlock.ROTOR, mcLoc("block/block")),
                    this::trackGeneratedTexture, "rotor");
            var inventory = MachineKitModels.centrifuge(models().withExistingParent(id + "_inventory", mcLoc("block/block")),
                    this::trackGeneratedTexture, "inventory");
            inventory.transforms().transform(net.minecraft.world.item.ItemDisplayContext.GUI)
                    .rotation(25, 225, 0).scale(.37F);
            itemModels().withExistingParent(id, modLoc("block/" + id + "_inventory"));
        } else {
            itemModels().withExistingParent(id, modLoc("block/" + id));
        }
    }

    private void hydraulicBlocks() {
        ModBlocks.HYDRAULIC_PIPE_BLOCKS.forEach((id, block) -> {
            if (SteelPipeGeometry.ID.equals(id)) {
                trackGeneratedTexture("block/conduit/steel_finish");
                ModelFile pipe = models().withExistingParent(id, mcLoc("block/block"))
                        .texture("particle", modLoc("block/conduit/metal"))
                        .texture("metal", modLoc("block/conduit/steel_finish"))
                        .customLoader((builder, helper) -> new net.minecraftforge.client.model.generators.CustomLoaderBuilder<BlockModelBuilder>(
                                modLoc(SteelPipeGeometry.ID), builder, helper) {}).end();
                simpleBlockWithItem(block.get(), pipe);
            } else {
                connectedSimplePipeBlock(block.get(), id, id + "_side", id + "_end");
            }
        });
        ModBlocks.PNEUMATIC_PIPE_BLOCKS.forEach((id, block) ->
                connectedSimplePipeBlock(block.get(), id, id + "_side", id + "_end"));
        ModBlocks.HYDRAULIC_DEVICE_BLOCKS.forEach((id, block) ->
                orientedMachineBlock(id, block.get(), HydraulicDeviceBlock.FACING));
    }

    private void multiblockBlocks() {
        trackGeneratedTexture("block/iron_blast_furnace");
        trackGeneratedTexture("block/iron_blast_furnace_top");
        trackGeneratedTexture("block/iron_blast_furnace_bottom");
        ModelFile controller = models().cubeBottomTop("multiblock_blast_furnace_controller",
                modLoc("block/iron_blast_furnace"),
                modLoc("block/iron_blast_furnace_bottom"),
                modLoc("block/iron_blast_furnace_top"));
        getVariantBuilder(ModBlocks.MULTIBLOCK_BLAST_FURNACE_CONTROLLER.get()).forAllStates(state -> {
            int rotation = ((int) state.getValue(MultiblockControllerBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                    new net.minecraftforge.client.model.generators.ConfiguredModel(controller, 0, rotation, false)
            };
        });
        itemModels().withExistingParent("multiblock_blast_furnace_controller",
                modLoc("block/multiblock_blast_furnace_controller"));

        for (MultiblockTier tier : MultiblockTier.values()) {
            for (MultiblockComponentType componentType : MultiblockComponentType.values()) {
                String componentName = tier.componentBlockName(componentType);
                trackGeneratedTexture("block/" + componentName);
                simpleBlockWithItem(ModBlocks.multiblockComponent(tier, componentType).get(),
                        models().cubeAll(componentName, modLoc("block/" + componentName)));
            }

            ResourceLocation casingTexture = modLoc("block/" + tier.casingBlockName());
            for (MultiblockPortType portType : MultiblockPortType.values()) {
                String hatchName = tier.hatchBlockName(portType);
                trackGeneratedTexture("block/" + hatchName);
                ModelFile hatch = models().cubeBottomTop(hatchName,
                        modLoc("block/" + hatchName), casingTexture, casingTexture);
                getVariantBuilder(ModBlocks.multiblockPort(tier, portType).get()).forAllStates(state -> {
                    int rotation = ((int) state.getValue(MultiblockPortBlock.FACING).toYRot() + 180) % 360;
                    return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                            new net.minecraftforge.client.model.generators.ConfiguredModel(hatch, 0, rotation, false)
                    };
                });
                itemModels().withExistingParent(hatchName, modLoc("block/" + hatchName));
            }
        }

        legacyMultiblockPort("multiblock_item_input_port", ModBlocks.MULTIBLOCK_ITEM_INPUT_PORT.get());
        legacyMultiblockPort("multiblock_item_output_port", ModBlocks.MULTIBLOCK_ITEM_OUTPUT_PORT.get());
        legacyMultiblockPort("multiblock_energy_port", ModBlocks.MULTIBLOCK_ENERGY_PORT.get());
        legacyMultiblockPort("multiblock_fluid_port", ModBlocks.MULTIBLOCK_FLUID_PORT.get());
        legacyMultiblockPort("multiblock_fluid_output_port", ModBlocks.MULTIBLOCK_FLUID_OUTPUT_PORT.get());
    }

    private void legacyMultiblockPort(String id, net.minecraft.world.level.block.Block block) {
        trackGeneratedTexture("block/" + id);
        ModelFile hatch = models().cubeBottomTop(id,
                modLoc("block/" + id),
                modLoc("block/industrial_steel_block"),
                modLoc("block/industrial_steel_block"));
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(MultiblockPortBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                    new net.minecraftforge.client.model.generators.ConfiguredModel(hatch, 0, rotation, false)
            };
        });
        itemModels().withExistingParent(id, modLoc("block/" + id));
    }

    private void steamTurbineBlock(SteamTurbineBlock block, String id) {
        trackGeneratedTexture("block/" + id);
        trackGeneratedTexture("block/" + id + "_top");
        trackGeneratedTexture("block/" + id + "_bottom");
        ModelFile model = models().cubeBottomTop(id, modLoc("block/" + id), modLoc("block/" + id + "_bottom"), modLoc("block/" + id + "_top"));
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(SteamTurbineBlock.FACING).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)};
        });
        itemModels().withExistingParent(id, modLoc("block/" + id));
    }

    private void materialBlocks() {
        ModBlocks.MATERIAL_BLOCKS.values().forEach(block -> simpleBlockWithItem(block.get(), cubeAll(block.get())));
    }

    private void nativeOreBlocks() {
        for (NativeMetal metal : NativeMetal.METALS) {
            simpleBlockWithItem(ModBlocks.RAW_BLOCKS.get(metal.id()).get(), cubeAll(ModBlocks.RAW_BLOCKS.get(metal.id()).get()));
            for (OreHost host : OreHost.values()) {
                simpleBlockWithItem(ModBlocks.ORE_BLOCKS.get(metal.id()).get(host).get(),
                        cubeAll(ModBlocks.ORE_BLOCKS.get(metal.id()).get(host).get()));
            }
        }
    }

    private void lunarBlocks() {
        simpleLunarBlock("light_regolith", ModBlocks.LIGHT_REGOLITH.get());
        simpleLunarBlock("fractured_lunar_regolith", ModBlocks.FRACTURED_LUNAR_REGOLITH.get());
        simpleLunarBlock("lunar_basalt", ModBlocks.LUNAR_BASALT.get());
        simpleLunarBlock("anorthosite", ModBlocks.ANORTHOSITE.get());
        simpleLunarBlock("gabbro", ModBlocks.GABBRO.get());
        simpleLunarBlock("peridotite", ModBlocks.PERIDOTITE.get());
        simpleLunarBlock("pyroxenite", ModBlocks.PYROXENITE.get());
        simpleLunarBlock("molten_iron_nickel", ModBlocks.MOLTEN_IRON_NICKEL.get());
        simpleLunarBlock("solid_iron_nickel_core", ModBlocks.SOLID_IRON_NICKEL_CORE.get());
        simpleLunarBlock("kreep_rock", ModBlocks.KREEP_ROCK.get());
        simpleLunarBlock("lunar_cobalt_ore", ModBlocks.LUNAR_COBALT_ORE.get());
        simpleLunarBlock("lunar_nickel_ore", ModBlocks.LUNAR_NICKEL_ORE.get());
        simpleLunarBlock("olivine_ore", ModBlocks.OLIVINE_ORE.get());
        simpleLunarBlock("pyroxene_ore", ModBlocks.PYROXENE_ORE.get());
        simpleLunarBlock("water_ice", ModBlocks.WATER_ICE.get());
        simpleLunarBlock("iron_nickel_alloy_ore", ModBlocks.IRON_NICKEL_ALLOY_ORE.get());

        trackGeneratedTexture("block/oxygen_generator");
        horizontalBlock((OxygenGeneratorBlock) ModBlocks.OXYGEN_GENERATOR.get(), models().cubeAll("oxygen_generator", modLoc("block/oxygen_generator")));
        itemModels().withExistingParent("oxygen_generator", modLoc("block/oxygen_generator"));
        trackGeneratedTexture("block/atmospheric_extractor");
        trackGeneratedTexture("block/atmospheric_extractor_top");
        trackGeneratedTexture("block/atmospheric_extractor_bottom");
        horizontalBlock((AtmosphericExtractorBlock) ModBlocks.ATMOSPHERIC_EXTRACTOR.get(),
                models().cubeBottomTop("atmospheric_extractor",
                        modLoc("block/atmospheric_extractor"),
                        modLoc("block/atmospheric_extractor_bottom"),
                        modLoc("block/atmospheric_extractor_top")));
        itemModels().withExistingParent("atmospheric_extractor", modLoc("block/atmospheric_extractor"));
        simpleLunarBlock("lunar_heater", ModBlocks.LUNAR_HEATER.get());
        simpleLunarBlock("lunar_cooler", ModBlocks.LUNAR_COOLER.get());
        simpleLunarBlock("sealed_lunar_base_block", ModBlocks.SEALED_LUNAR_BASE_BLOCK.get());
    }

    private void simpleLunarBlock(String id, net.minecraft.world.level.block.Block block) {
        trackGeneratedTexture("block/" + id);
        simpleBlockWithItem(block, models().cubeAll(id, modLoc("block/" + id)));
    }

    private void terminalBlockWithTopBottom(String id, net.minecraft.world.level.block.Block block,
                                            net.minecraft.world.level.block.state.properties.DirectionProperty facing) {
        trackGeneratedTexture("block/" + id);
        trackGeneratedTexture("block/" + id + "_left");
        trackGeneratedTexture("block/" + id + "_right");
        trackGeneratedTexture("block/" + id + "_back");
        trackGeneratedTexture("block/" + id + "_top");
        trackGeneratedTexture("block/" + id + "_bottom");
        ModelFile model = sixFaceMachineModel(id,
                modLoc("block/" + id),
                modLoc("block/" + id + "_left"),
                modLoc("block/" + id + "_right"),
                modLoc("block/" + id + "_back"),
                modLoc("block/" + id + "_top"),
                modLoc("block/" + id + "_bottom"));
        getVariantBuilder(block).forAllStates(state -> {
            int rotation = ((int) state.getValue(facing).toYRot() + 180) % 360;
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{
                    new net.minecraftforge.client.model.generators.ConfiguredModel(model, 0, rotation, false)
            };
        });
        itemModels().withExistingParent(id, modLoc("block/" + id));
    }

    private void martianBlocks() {
        simpleLunarBlock("martian_regolith", ModBlocks.MARTIAN_REGOLITH.get());
        simpleLunarBlock("martian_soil", ModBlocks.MARTIAN_SOIL.get());
        simpleLunarBlock("martian_sedimentary_rock", ModBlocks.MARTIAN_SEDIMENTARY_ROCK.get());
        simpleLunarBlock("martian_basalt", ModBlocks.MARTIAN_BASALT.get());
        simpleLunarBlock("martian_volcanic_glass", ModBlocks.MARTIAN_VOLCANIC_GLASS.get());
        simpleLunarBlock("martian_pumice", ModBlocks.MARTIAN_PUMICE.get());
        simpleLunarBlock("martian_hematite_ore", ModBlocks.MARTIAN_HEMATITE_ORE.get());
        simpleLunarBlock("martian_gypsum", ModBlocks.MARTIAN_GYPSUM.get());
        simpleLunarBlock("martian_hydrated_minerals", ModBlocks.MARTIAN_HYDRATED_MINERALS.get());
        simpleLunarBlock("martian_dry_ice", ModBlocks.MARTIAN_DRY_ICE.get());
        simpleLunarBlock("martian_sulfide_ore", ModBlocks.MARTIAN_SULFIDE_ORE.get());
        simpleLunarBlock("martian_iron_nickel_core_ore", ModBlocks.MARTIAN_IRON_NICKEL_CORE_ORE.get());
        simpleLunarBlock("compute_broadcast_terminal", ModBlocks.COMPUTE_BROADCAST_TERMINAL.get());
        simpleLunarBlock("inference_compute_terminal", ModBlocks.INFERENCE_COMPUTE_TERMINAL.get());
        terminalBlockWithTopBottom("probe_launch_terminal", ModBlocks.PROBE_LAUNCH_TERMINAL.get(), com.halfsword.ultratech.block.ProbeTerminalBlock.FACING);
        terminalBlockWithTopBottom("star_chart_marker_terminal", ModBlocks.STAR_CHART_MARKER_TERMINAL.get(), com.halfsword.ultratech.block.StarChartMarkerTerminalBlock.FACING);
        terminalBlockWithTopBottom("probe_monitor_terminal", ModBlocks.PROBE_MONITOR_TERMINAL.get(), com.halfsword.ultratech.block.ProbeTerminalBlock.FACING);
        terminalBlockWithTopBottom("probe_transceiver_terminal", ModBlocks.PROBE_TRANSCEIVER_TERMINAL.get(), com.halfsword.ultratech.block.ProbeTerminalBlock.FACING);
        terminalBlockWithTopBottom("relay_signal_station_launch_terminal", ModBlocks.RELAY_SIGNAL_STATION_LAUNCH_TERMINAL.get(), com.halfsword.ultratech.block.ProbeTerminalBlock.FACING);
        terminalBlockWithTopBottom("mining_robot_collection_terminal", ModBlocks.MINING_ROBOT_COLLECTION_TERMINAL.get(), com.halfsword.ultratech.block.MiningRobotCollectionTerminalBlock.FACING);
        terminalBlockWithTopBottom("space_compute_station_launch_terminal", ModBlocks.SPACE_COMPUTE_STATION_LAUNCH_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("space_compute_station_monitor_terminal", ModBlocks.SPACE_COMPUTE_STATION_MONITOR_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("space_compute_station_assembly_terminal", ModBlocks.SPACE_COMPUTE_STATION_ASSEMBLY_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("planetary_probe_assembly_terminal", ModBlocks.PLANETARY_PROBE_ASSEMBLY_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("relay_signal_station_assembly_terminal", ModBlocks.RELAY_SIGNAL_STATION_ASSEMBLY_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("planet_ground_transfer_station_deploy_terminal", ModBlocks.PLANET_GROUND_TRANSFER_STATION_DEPLOY_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("planet_ground_transfer_station_monitor_terminal", ModBlocks.PLANET_GROUND_TRANSFER_STATION_MONITOR_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("planet_orbit_transfer_station_deploy_terminal", ModBlocks.PLANET_ORBIT_TRANSFER_STATION_DEPLOY_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("planet_orbit_transfer_station_monitor_terminal", ModBlocks.PLANET_ORBIT_TRANSFER_STATION_MONITOR_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("multi_environment_assembly_robot_cluster_deployment_terminal", ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_DEPLOYMENT_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("multi_environment_assembly_robot_cluster_monitor_terminal", ModBlocks.MULTI_ENVIRONMENT_ASSEMBLY_ROBOT_CLUSTER_MONITOR_TERMINAL.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("virtual_resource_converter", ModBlocks.VIRTUAL_RESOURCE_CONVERTER.get(), com.halfsword.ultratech.block.SpaceIndustryTerminalBlock.FACING);
        terminalBlockWithTopBottom("spacecraft_navigation_console", ModBlocks.SPACECRAFT_NAVIGATION_CONSOLE.get(), com.halfsword.ultratech.block.SpacecraftNavigationConsoleBlock.FACING);
        terminalBlockWithTopBottom("helium3_collector", ModBlocks.HELIUM3_COLLECTOR.get(), com.halfsword.ultratech.block.Helium3CollectorBlock.FACING);
    }

    private void mercurianBlocks() {
        simpleLunarBlock("mercurian_regolith", ModBlocks.MERCURIAN_REGOLITH.get());
        simpleLunarBlock("mercurian_basalt", ModBlocks.MERCURIAN_BASALT.get());
        simpleLunarBlock("mercurian_anorthosite", ModBlocks.MERCURIAN_ANORTHOSITE.get());
        simpleLunarBlock("mercurian_impact_breccia", ModBlocks.MERCURIAN_IMPACT_BRECCIA.get());
        simpleLunarBlock("mercurian_impact_melt", ModBlocks.MERCURIAN_IMPACT_MELT.get());
        simpleLunarBlock("mercurian_glassy_minerals", ModBlocks.MERCURIAN_GLASSY_MINERALS.get());
        simpleLunarBlock("mercurian_sulfide_ore", ModBlocks.MERCURIAN_SULFIDE_ORE.get());
        simpleLunarBlock("mercurian_chromite_ore", ModBlocks.MERCURIAN_CHROMITE_ORE.get());
        simpleLunarBlock("mercurian_hydrothermal_minerals", ModBlocks.MERCURIAN_HYDROTHERMAL_MINERALS.get());
        simpleLunarBlock("mercurian_iron_nickel_core_ore", ModBlocks.MERCURIAN_IRON_NICKEL_CORE_ORE.get());
    }

    private void venusianBlocks() {
        simpleLunarBlock("venusian_weathered_crust", ModBlocks.VENUSIAN_WEATHERED_CRUST.get());
        simpleLunarBlock("venusian_sedimentary_rock", ModBlocks.VENUSIAN_SEDIMENTARY_ROCK.get());
        simpleLunarBlock("venusian_volcanic_rock", ModBlocks.VENUSIAN_VOLCANIC_ROCK.get());
        simpleLunarBlock("venusian_basalt", ModBlocks.VENUSIAN_BASALT.get());
        simpleLunarBlock("venusian_solidified_lava", ModBlocks.VENUSIAN_SOLIDIFIED_LAVA.get());
        simpleLunarBlock("venusian_sulfur_deposit", ModBlocks.VENUSIAN_SULFUR_DEPOSIT.get());
        simpleLunarBlock("venusian_iron_oxide_ore", ModBlocks.VENUSIAN_IRON_OXIDE_ORE.get());
        simpleLunarBlock("venusian_heat_resistant_alloy_ore", ModBlocks.VENUSIAN_HEAT_RESISTANT_ALLOY_ORE.get());
        simpleLunarBlock("venusian_sulfide_ore", ModBlocks.VENUSIAN_SULFIDE_ORE.get());
        simpleLunarBlock("venusian_copper_tin_ore", ModBlocks.VENUSIAN_COPPER_TIN_ORE.get());
        simpleLunarBlock("venusian_nickel_ore", ModBlocks.VENUSIAN_NICKEL_ORE.get());
        simpleLunarBlock("venusian_platinum_group_ore", ModBlocks.VENUSIAN_PLATINUM_GROUP_ORE.get());
        simpleLunarBlock("venusian_iron_nickel_core_ore", ModBlocks.VENUSIAN_IRON_NICKEL_CORE_ORE.get());
    }

    private void ceresBlocks() {
        simpleLunarBlock("ceres_surface_ice", ModBlocks.CERES_SURFACE_ICE.get());
        simpleLunarBlock("ceres_ice_rock_mix", ModBlocks.CERES_ICE_ROCK_MIX.get());
        simpleLunarBlock("ceres_hydrated_silicate", ModBlocks.CERES_HYDRATED_SILICATE.get());
        simpleLunarBlock("ceres_carbonate_rock", ModBlocks.CERES_CARBONATE_ROCK.get());
        simpleLunarBlock("ceres_silicate_rock", ModBlocks.CERES_SILICATE_ROCK.get());
        simpleLunarBlock("ceres_dense_silicate", ModBlocks.CERES_DENSE_SILICATE.get());
        simpleLunarBlock("ceres_iron_nickel_sulfide_ore", ModBlocks.CERES_IRON_NICKEL_SULFIDE_ORE.get());
        simpleLunarBlock("ceres_carbonaceous_chondrite_ore", ModBlocks.CERES_CARBONACEOUS_CHONDRITE_ORE.get());
        simpleLunarBlock("ceres_ammonia_ice", ModBlocks.CERES_AMMONIA_ICE.get());
        simpleLunarBlock("ceres_carbonate_mineral", ModBlocks.CERES_CARBONATE_MINERAL.get());
        simpleLunarBlock("ceres_organic_deposit", ModBlocks.CERES_ORGANIC_DEPOSIT.get());
        simpleLunarBlock("ceres_bright_salt_deposit", ModBlocks.CERES_BRIGHT_SALT_DEPOSIT.get());
        simpleLunarBlock("ceres_mining_outpost", ModBlocks.CERES_MINING_OUTPOST.get());
        simpleLunarBlock("ceres_ice_drill", ModBlocks.CERES_ICE_DRILL.get());
    }

    private void vestaBlocks() {
        simpleLunarBlock("vesta_regolith", ModBlocks.VESTA_REGOLITH.get());
        simpleLunarBlock("vesta_breccia", ModBlocks.VESTA_BRECCIA.get());
        simpleLunarBlock("vesta_basalt", ModBlocks.VESTA_BASALT.get());
        simpleLunarBlock("vesta_pyroxenite", ModBlocks.VESTA_PYROXENITE.get());
        simpleLunarBlock("vesta_peridotite", ModBlocks.VESTA_PERIDOTITE.get());
        simpleLunarBlock("vesta_dense_rock", ModBlocks.VESTA_DENSE_ROCK.get());
        simpleLunarBlock("vesta_iron_nickel_alloy_ore", ModBlocks.VESTA_IRON_NICKEL_ALLOY_ORE.get());
        simpleLunarBlock("vesta_chromium_cobalt_ore", ModBlocks.VESTA_CHROMIUM_COBALT_ORE.get());
        simpleLunarBlock("vesta_tungsten_rhenium_ore", ModBlocks.VESTA_TUNGSTEN_RHENIUM_ORE.get());
        simpleLunarBlock("vesta_iron_nickel_core_ore", ModBlocks.VESTA_IRON_NICKEL_CORE_ORE.get());
    }

    private void outerPlanetBlocks() {
        simpleLunarBlock("saturnian_ice_crust", ModBlocks.SATURNIAN_ICE_CRUST.get());
        simpleLunarBlock("saturnian_ammonia_ice", ModBlocks.SATURNIAN_AMMONIA_ICE.get());
        simpleLunarBlock("saturnian_ammonia_ice_ore", ModBlocks.SATURNIAN_AMMONIA_ICE_ORE.get());
        simpleLunarBlock("saturnian_methane_ice_ore", ModBlocks.SATURNIAN_METHANE_ICE_ORE.get());
        simpleLunarBlock("saturnian_ilmenite_ore", ModBlocks.SATURNIAN_ILMENITE_ORE.get());
        simpleLunarBlock("saturnian_nickel_cobalt_ore", ModBlocks.SATURNIAN_NICKEL_COBALT_ORE.get());
        simpleLunarBlock("uranian_water_ice_crust", ModBlocks.URANIAN_WATER_ICE_CRUST.get());
        simpleLunarBlock("uranian_methane_ice", ModBlocks.URANIAN_METHANE_ICE.get());
        simpleLunarBlock("uranian_methane_ice_ore", ModBlocks.URANIAN_METHANE_ICE_ORE.get());
        simpleLunarBlock("uranian_helium3_ore", ModBlocks.URANIAN_HELIUM3_ORE.get());
        simpleLunarBlock("uranian_rare_earth_ore", ModBlocks.URANIAN_RARE_EARTH_ORE.get());
        simpleLunarBlock("uranian_iron_nickel_core_ore", ModBlocks.URANIAN_IRON_NICKEL_CORE_ORE.get());
        simpleLunarBlock("neptunian_nitrogen_ice", ModBlocks.NEPTUNIAN_NITROGEN_ICE.get());
        simpleLunarBlock("neptunian_methane_ice", ModBlocks.NEPTUNIAN_METHANE_ICE.get());
        simpleLunarBlock("neptunian_nitrogen_ice_ore", ModBlocks.NEPTUNIAN_NITROGEN_ICE_ORE.get());
        simpleLunarBlock("neptunian_methane_ice_ore", ModBlocks.NEPTUNIAN_METHANE_ICE_ORE.get());
        simpleLunarBlock("neptunian_platinum_group_ore", ModBlocks.NEPTUNIAN_PLATINUM_GROUP_ORE.get());
        simpleLunarBlock("neptunian_iridium_ore", ModBlocks.NEPTUNIAN_IRIDIUM_ORE.get());
        simpleLunarBlock("plutonian_nitrogen_ice", ModBlocks.PLUTONIAN_NITROGEN_ICE.get());
        simpleLunarBlock("plutonian_methane_ice", ModBlocks.PLUTONIAN_METHANE_ICE.get());
        simpleLunarBlock("plutonian_water_ice_rock", ModBlocks.PLUTONIAN_WATER_ICE_ROCK.get());
        simpleLunarBlock("plutonian_carbonaceous_chondrite", ModBlocks.PLUTONIAN_CARBONACEOUS_CHONDRITE.get());
        simpleLunarBlock("plutonian_pluto_stone_ore", ModBlocks.PLUTONIAN_PLUTO_STONE_ORE.get());
        simpleLunarBlock("plutonian_iron_nickel_sulfide_ore", ModBlocks.PLUTONIAN_IRON_NICKEL_SULFIDE_ORE.get());
    }

    private void ionianBlocks() {
        simpleLunarBlock("ionian_sulfur_block", ModBlocks.IONIAN_SULFUR_BLOCK.get());
        simpleLunarBlock("ionian_volcanic_rock", ModBlocks.IONIAN_VOLCANIC_ROCK.get());
        simpleLunarBlock("ionian_sulfide_ore", ModBlocks.IONIAN_SULFIDE_ORE.get());
        simpleLunarBlock("ionian_volcanic_glass", ModBlocks.IONIAN_VOLCANIC_GLASS.get());
    }

    private void petroleumBlocks() {
        simpleLunarBlock("oil_sand_ore", ModBlocks.OIL_SAND_ORE.get());
        simpleLunarBlock("oil_shale_ore", ModBlocks.OIL_SHALE_ORE.get());
    }

    private void planetaryResourceBlocks() {
        for (PlanetaryResource planet : PlanetaryResource.PLANETS) {
            simpleLunarBlock(planet.surfaceBlockName(), ModBlocks.PLANETARY_SURFACE_BLOCKS.get(planet.id()).get());
            simpleLunarBlock(planet.oreBlockName(), ModBlocks.PLANETARY_RESOURCE_ORES.get(planet.id()).get());
        }
    }

    private void cropBlock(CropBlock block, String name) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(CropBlock.AGE);
            ModelFile model = models().withExistingParent(name + "_stage" + age, mcLoc("block/crop"))
                    .texture("crop", modLoc("block/" + name + "_stage" + age))
                    .renderType("cutout");
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model)};
        });
    }

    private void tallCropBlock(TallIndustrialCropBlock block, String name) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(CropBlock.AGE);
            DoubleBlockHalf half = state.getValue(TallIndustrialCropBlock.HALF);
            String halfName = half == DoubleBlockHalf.LOWER ? "lower" : "upper";
            ModelFile model = models().withExistingParent(name + "_" + halfName + "_stage" + age, mcLoc("block/crop"))
                    .texture("crop", modLoc("block/" + name + "_" + halfName + "_stage" + age))
                    .renderType("cutout");
            return new net.minecraftforge.client.model.generators.ConfiguredModel[]{new net.minecraftforge.client.model.generators.ConfiguredModel(model)};
        });
    }
}
