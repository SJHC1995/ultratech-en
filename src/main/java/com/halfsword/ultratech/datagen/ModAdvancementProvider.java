package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Generates UltraTech's player-facing progression tree. Criteria intentionally
 * use vanilla triggers so the generated data remains compatible with datapacks.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class ModAdvancementProvider extends AdvancementProvider {
    private static final ResourceLocation VANILLA_STONE_BACKGROUND =
            ResourceLocation.withDefaultNamespace("textures/gui/advancements/backgrounds/stone.png");

    public ModAdvancementProvider(PackOutput output, java.util.concurrent.CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, List.of(new UltraTechAdvancements()));
    }

    private static final class UltraTechAdvancements implements AdvancementSubProvider {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<Advancement> consumer) {
            Advancement industrialRoot = automaticRoot(consumer, "industrial/root", ModItems.WOODEN_FRAME.get());
            Advancement firstMachine = itemAdvancement(consumer, "industrial/first_machine", industrialRoot,
                    stage("animal_power_millstone"), FrameType.TASK, false, stageCriteria(), RequirementsStrategy.OR);
            Advancement threeMachines = itemAdvancement(consumer, "industrial/three_machines", firstMachine,
                    stage("mechanical_gearbox"), FrameType.GOAL, false, criteria(
                            "millstone", stage("animal_power_millstone"),
                            "gearbox", stage("mechanical_gearbox"),
                            "boiler", stage("low_pressure_boiler")), RequirementsStrategy.AND);
            Advancement firstSu = itemAdvancement(consumer, "industrial/first_su", industrialRoot,
                    stage("water_wheel"), FrameType.TASK, false, criteria(
                            "animal_mill", stage("animal_power_millstone"),
                            "water_wheel", stage("water_wheel"),
                            "windmill", stage("windmill_tower")), RequirementsStrategy.OR);
            itemAdvancement(consumer, "industrial/su_network", firstSu, ModBlocks.STRAIN_ENERGY_PIPE.get(),
                    FrameType.GOAL, false, criteria("strain_pipe", ModBlocks.STRAIN_ENERGY_PIPE.get()), RequirementsStrategy.AND);
            itemAdvancement(consumer, "industrial/first_gear", industrialRoot, ModItems.WOODEN_GEAR.get(),
                    FrameType.TASK, false, criteria("wooden_gear", ModItems.WOODEN_GEAR.get()), RequirementsStrategy.AND);
            integrationAdvancements(consumer, industrialRoot);

            Advancement firstFe = itemAdvancement(consumer, "energy/first_fe", firstSu, stage("dc_converter_station"),
                    FrameType.GOAL, false, criteria("dc_converter", stage("dc_converter_station")), RequirementsStrategy.AND);
            Advancement solar = machineAdvancement(consumer, "energy/solar_power", firstFe, "photovoltaic_matrix");
            machineAdvancement(consumer, "energy/solar_thermal", solar, "solar_thermal_collector");
            Advancement fission = machineAdvancement(consumer, "energy/fission_power", firstFe, "fission_reactor");
            machineAdvancement(consumer, "energy/breeder_power", fission, "breeder_reactor");
            machineAdvancement(consumer, "energy/molten_salt", fission, "molten_salt_reactor");
            Advancement deuterium = machineAdvancement(consumer, "energy/fusion_deuterium", firstFe, "deuterium_fusion_reactor");
            Advancement helium = machineAdvancement(consumer, "energy/fusion_helium", deuterium, "helium_fusion_reactor");
            machineAdvancement(consumer, "energy/proton_chain", helium, "proton_accelerator");
            machineAdvancement(consumer, "energy/tokamak", deuterium, "tokamak_ring");
            machineAdvancement(consumer, "energy/laser_fusion", deuterium, "laser_fusion_chamber");
            Advancement antimatter = machineAdvancement(consumer, "energy/antimatter", firstFe, "antimatter_collector");
            machineAdvancement(consumer, "energy/casimir", antimatter, "casimir_extractor");
            machineAdvancement(consumer, "energy/genesis", firstFe, "genesis_core");

            Advancement firstIngot = itemAdvancement(consumer, "materials/first_ingot", null, ModItems.TIN_INGOT.get(),
                    FrameType.TASK, false, criteria(
                            "tin", ModItems.TIN_INGOT.get(),
                            "lead", ModItems.LEAD_INGOT.get(),
                            "silver", ModItems.SILVER_INGOT.get(),
                            "nickel", ModItems.NICKEL_INGOT.get()), RequirementsStrategy.OR);
            itemAdvancement(consumer, "materials/alloy_bronze", firstIngot, alloyIngot("bronze"),
                    FrameType.TASK, false, criteria("bronze", alloyIngot("bronze")), RequirementsStrategy.AND);
            itemAdvancement(consumer, "materials/alloy_steel", firstIngot, alloyIngot("steel"),
                    FrameType.TASK, false, criteria("steel", alloyIngot("steel")), RequirementsStrategy.AND);
            itemAdvancement(consumer, "materials/alloy_titanium", firstIngot, alloyIngot("titanium_alloy"),
                    FrameType.GOAL, false, criteria("titanium_alloy", alloyIngot("titanium_alloy")), RequirementsStrategy.AND);
            Advancement shadow = itemAdvancement(consumer, "materials/endgame_shadow", firstIngot, alloyIngot("shadow_alloy"),
                    FrameType.GOAL, false, criteria("shadow_alloy", alloyIngot("shadow_alloy")), RequirementsStrategy.AND);
            Advancement quantum = itemAdvancement(consumer, "materials/endgame_quantum", shadow, alloyIngot("quantum_alloy"),
                    FrameType.GOAL, false, criteria("quantum_alloy", alloyIngot("quantum_alloy")), RequirementsStrategy.AND);
            Advancement spacetime = itemAdvancement(consumer, "materials/endgame_spacetime", quantum, alloyIngot("spacetime_alloy"),
                    FrameType.GOAL, false, criteria("spacetime_alloy", alloyIngot("spacetime_alloy")), RequirementsStrategy.AND);
            Advancement cosmic = itemAdvancement(consumer, "materials/endgame_cosmic", spacetime, alloyIngot("cosmic_alloy"),
                    FrameType.CHALLENGE, false, criteria("cosmic_alloy", alloyIngot("cosmic_alloy")), RequirementsStrategy.AND);
            Advancement nihility = itemAdvancement(consumer, "materials/endgame_nihility", cosmic, alloyIngot("nihility_alloy"),
                    FrameType.CHALLENGE, false, criteria("nihility_alloy", alloyIngot("nihility_alloy")), RequirementsStrategy.AND);
            itemAdvancement(consumer, "materials/all_endgame", nihility, alloyIngot("nihility_alloy"),
                    FrameType.CHALLENGE, false, criteria(
                            "shadow", alloyIngot("shadow_alloy"),
                            "quantum", alloyIngot("quantum_alloy"),
                            "spacetime", alloyIngot("spacetime_alloy"),
                            "cosmic", alloyIngot("cosmic_alloy"),
                            "nihility", alloyIngot("nihility_alloy")), RequirementsStrategy.AND);

            Advancement firstProbe = itemAdvancement(consumer, "space/first_probe", null, ModItems.PLANETARY_PROBE.get(),
                    FrameType.TASK, false, criteria("probe", ModItems.PLANETARY_PROBE.get()), RequirementsStrategy.AND);
            Advancement moon = dimensionAdvancement(consumer, "space/probe_moon", firstProbe, ModItems.MOON_ROCK_FRAGMENT.get(), UltraTechDimensions.MOON);
            itemAdvancement(consumer, "space/relay_moon", moon, ModItems.RELAY_SIGNAL_STATION.get(),
                    FrameType.TASK, false, criteria("relay", ModItems.RELAY_SIGNAL_STATION.get()), RequirementsStrategy.AND);
            Advancement mars = dimensionAdvancement(consumer, "space/probe_mars", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.MARTIAN);
            itemAdvancement(consumer, "space/relay_mars", mars, ModItems.RELAY_SIGNAL_STATION.get(),
                    FrameType.TASK, false, criteria("relay", ModItems.RELAY_SIGNAL_STATION.get()), RequirementsStrategy.AND);
            dimensionAdvancement(consumer, "space/probe_mercury", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.MERCURIAN);
            dimensionAdvancement(consumer, "space/probe_venus", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.VENUSIAN);
            dimensionAdvancement(consumer, "space/probe_ceres", firstProbe, ModItems.CERES_ICE_DRILL_BIT.get(), UltraTechDimensions.CERES);
            dimensionAdvancement(consumer, "space/probe_vesta", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.VESTA);
            dimensionAdvancement(consumer, "space/probe_io", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.IONIAN);
            dimensionAdvancement(consumer, "space/probe_pluto", firstProbe, ModItems.PLANETARY_PROBE.get(), UltraTechDimensions.PLUTONIAN);
            itemAdvancement(consumer, "space/space_station", firstProbe, ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(1).get(),
                    FrameType.GOAL, false, criteria("station_package", ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(1).get()), RequirementsStrategy.AND);

            Advancement plantCrop = itemAdvancement(consumer, "agriculture/plant_crop", null, ModBlocks.SORGHUM_SEEDS.get(),
                    FrameType.TASK, false, criteria(
                            "sorghum_seed", ModBlocks.SORGHUM_SEEDS.get(),
                            "rubber_seed", ModBlocks.RUBBER_TREE_SEEDS.get(),
                            "oil_palm_seed", ModBlocks.OIL_PALM_SEEDS.get(),
                            "castor_seed", ModBlocks.CASTOR_SEEDS.get(),
                            "sisal_seed", ModBlocks.SISAL_SEEDS.get(),
                            "jojoba_seed", ModBlocks.JOJOBA_SEEDS.get()), RequirementsStrategy.OR);
            Advancement sorghum = itemAdvancement(consumer, "agriculture/harvest_sorghum", plantCrop, ModItems.SORGHUM.get(),
                    FrameType.TASK, false, criteria("sorghum", ModItems.SORGHUM.get()), RequirementsStrategy.AND);
            Advancement bioethanol = itemAdvancement(consumer, "agriculture/bioethanol", sorghum, sorghumItem("bioplastic_pellet"),
                    FrameType.TASK, false, criteria("bioplastic_pellet", sorghumItem("bioplastic_pellet")), RequirementsStrategy.AND);
            itemAdvancement(consumer, "agriculture/bioplastic", bioethanol, sorghumItem("bioplastic_part"),
                    FrameType.GOAL, false, criteria("bioplastic_part", sorghumItem("bioplastic_part")), RequirementsStrategy.AND);
            Advancement rubber = itemAdvancement(consumer, "agriculture/rubber", plantCrop, ModItems.RUBBER_TREE_FRUIT.get(),
                    FrameType.TASK, false, criteria("rubber_fruit", ModItems.RUBBER_TREE_FRUIT.get()), RequirementsStrategy.AND);
            Advancement vulcanized = itemAdvancement(consumer, "agriculture/vulcanized", rubber, rubberItem("industrial_rubber"),
                    FrameType.GOAL, false, criteria("industrial_rubber", rubberItem("industrial_rubber")), RequirementsStrategy.AND);
            Advancement palmOil = itemAdvancement(consumer, "agriculture/palm_oil", plantCrop, ModItems.OIL_PALM_FRUIT.get(),
                    FrameType.TASK, false, criteria("palm_fruit", ModItems.OIL_PALM_FRUIT.get()), RequirementsStrategy.AND);
            Advancement biodiesel = itemAdvancement(consumer, "agriculture/biodiesel", palmOil, palmItem("palm_biodiesel"),
                    FrameType.GOAL, false, criteria("palm_biodiesel", palmItem("palm_biodiesel")), RequirementsStrategy.AND);
            Advancement castor = itemAdvancement(consumer, "agriculture/castor_oil", plantCrop, ModItems.CASTOR_BEAN.get(),
                    FrameType.TASK, false, criteria("castor_bean", ModItems.CASTOR_BEAN.get()), RequirementsStrategy.AND);
            Advancement nylon = itemAdvancement(consumer, "agriculture/nylon", castor, castorItem("nylon_11_pellet"),
                    FrameType.GOAL, false, criteria("nylon_11", castorItem("nylon_11_pellet")), RequirementsStrategy.AND);
            Advancement sisal = itemAdvancement(consumer, "agriculture/sisal", plantCrop, ModItems.SISAL_BUNDLE.get(),
                    FrameType.TASK, false, criteria("sisal_bundle", ModItems.SISAL_BUNDLE.get()), RequirementsStrategy.AND);
            Advancement rope = itemAdvancement(consumer, "agriculture/rope", sisal, sisalItem("sisal_rope"),
                    FrameType.GOAL, false, criteria("sisal_rope", sisalItem("sisal_rope")), RequirementsStrategy.AND);
            Advancement jojoba = itemAdvancement(consumer, "agriculture/jojoba", plantCrop, ModItems.JOJOBA_BEAN.get(),
                    FrameType.TASK, false, criteria("jojoba_bean", ModItems.JOJOBA_BEAN.get()), RequirementsStrategy.AND);
            Advancement lubricant = itemAdvancement(consumer, "agriculture/precision_oil", jojoba, jojobaItem("precision_lubricant"),
                    FrameType.GOAL, false, criteria("precision_lubricant", jojobaItem("precision_lubricant")), RequirementsStrategy.AND);
            itemAdvancement(consumer, "agriculture/all_plants", lubricant, jojobaItem("precision_lubricant"),
                    FrameType.CHALLENGE, false, criteria(
                            "bioplastic", sorghumItem("bioplastic_part"),
                            "rubber", rubberItem("industrial_rubber"),
                            "biodiesel", palmItem("palm_biodiesel"),
                            "nylon", castorItem("nylon_11_pellet"),
                            "rope", sisalItem("sisal_rope"),
                            "lubricant", jojobaItem("precision_lubricant")), RequirementsStrategy.AND);

            Advancement endgameMaterial = itemAdvancement(consumer, "endgame/endgame_material", null, alloyIngot("shadow_alloy"),
                    FrameType.GOAL, false, criteria(
                            "shadow", alloyIngot("shadow_alloy"),
                            "quantum", alloyIngot("quantum_alloy"),
                            "spacetime", alloyIngot("spacetime_alloy"),
                            "cosmic", alloyIngot("cosmic_alloy"),
                            "nihility", alloyIngot("nihility_alloy")), RequirementsStrategy.OR);
            Advancement dysonCloud = itemAdvancement(consumer, "endgame/dyson_cloud", endgameMaterial, alloyIngot("cosmic_alloy"),
                    FrameType.GOAL, false, criteria("cosmic_alloy", alloyIngot("cosmic_alloy")), RequirementsStrategy.AND);
            Advancement dyson50 = itemAdvancement(consumer, "endgame/dyson_50", dysonCloud, ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(5).get(),
                    FrameType.CHALLENGE, false, criteria("tier5_station", ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(5).get()), RequirementsStrategy.AND);
            itemAdvancement(consumer, "endgame/dyson_complete", dyson50, ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(7).get(),
                    FrameType.CHALLENGE, false, criteria("tier7_station", ModItems.SPACE_COMPUTE_STATION_ASSEMBLY_PACKAGES.get(7).get()), RequirementsStrategy.AND);
            Advancement interstellar = itemAdvancement(consumer, "endgame/interstellar", endgameMaterial, ModItems.INTERSTELLAR_TRADE_DATA.get(),
                    FrameType.GOAL, false, criteria("interstellar_data", ModItems.INTERSTELLAR_TRADE_DATA.get()), RequirementsStrategy.AND);
            dimensionAdvancement(consumer, "endgame/proxima", interstellar, ModItems.INTERSTELLAR_TRADE_DATA.get(), UltraTechDimensions.SPACE);
            machineAdvancement(consumer, "endgame/genesis_core", endgameMaterial, "genesis_core");

            Advancement hiddenRoot = automaticRoot(consumer, "hidden/root", ModItems.KILO_VISION5.get(), true);
            itemAdvancement(consumer, "hidden/cdk", hiddenRoot, ModItems.KILO_VISION5.get(),
                    FrameType.CHALLENGE, true, criteria("kilo_vision5", ModItems.KILO_VISION5.get()), RequirementsStrategy.AND);
            dimensionAdvancement(consumer, "hidden/moon_survivor", hiddenRoot, ModItems.SPACE_HELMET.get(), UltraTechDimensions.MOON, true);
            machineAdvancement(consumer, "hidden/reactor_meltdown", hiddenRoot, "fission_reactor", true);
            dimensionAdvancement(consumer, "hidden/space_walk", hiddenRoot, ModItems.ORBITAL_ASCENT_DEVICE.get(), UltraTechDimensions.SPACE, true);
            itemAdvancement(consumer, "hidden/max_energy", hiddenRoot, ModItems.QUANTUM_ENERGY_LINK.get(),
                    FrameType.CHALLENGE, true, criteria(
                            "su", ModBlocks.KINETIC_OUTPUT_SHAFT.get(),
                            "fe", stage("dc_converter_station"),
                            "wireless", ModItems.QUANTUM_ENERGY_LINK.get()), RequirementsStrategy.AND);
        }
    }

    private static Advancement automaticRoot(Consumer<Advancement> consumer, String path, ItemLike icon) {
        return automaticRoot(consumer, path, icon, false);
    }

    private static void integrationAdvancements(Consumer<Advancement> consumer, Advancement parent) {
        for (IndustrialIntegrationLink.Link link : IndustrialIntegrationLink.LINKS) {
            ItemLike representative = representativeOutput(link);
            Advancement.Builder.advancement()
                    .parent(parent)
                    .display(representative, Component.translatable(link.titleKey()),
                            Component.translatable(link.recommendationKey()), null,
                            FrameType.GOAL, true, true, false)
                    .addCriterion("route_complete", InventoryChangeTrigger.TriggerInstance.hasItems(representative))
                    .save(consumer, id("integration/" + link.id()));
        }
    }

    private static ItemLike representativeOutput(IndustrialIntegrationLink.Link link) {
        for (IndustrialIntegrationLink.Endpoint endpoint : link.outputs()) {
            if (endpoint.fluid()) {
                if (!endpoint.id().getNamespace().equals(UltraTech.MODID)) {
                    continue;
                }
                Item bucket = ForgeRegistries.ITEMS.getValue(
                        UltraTech.id(endpoint.id().getPath() + "_bucket"));
                if (bucket != null) {
                    return bucket;
                }
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(endpoint.id());
            if (item != null) {
                return item;
            }
        }
        return ModBlocks.RESEARCH_TERMINAL.get();
    }

    private static Advancement automaticRoot(Consumer<Advancement> consumer, String path, ItemLike icon, boolean hidden) {
        return Advancement.Builder.advancement()
                .display(icon, title(path), description(path), VANILLA_STONE_BACKGROUND, FrameType.TASK, false, false, hidden)
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(consumer, id(path));
    }

    private static Advancement machineAdvancement(Consumer<Advancement> consumer, String path, Advancement parent, String machineId) {
        return machineAdvancement(consumer, path, parent, machineId, false);
    }

    private static Advancement machineAdvancement(Consumer<Advancement> consumer, String path, Advancement parent, String machineId, boolean hidden) {
        ItemLike machine = stage(machineId);
        return itemAdvancement(consumer, path, parent, machine, FrameType.GOAL, hidden,
                criteria(machineId, machine), RequirementsStrategy.AND);
    }

    private static Advancement dimensionAdvancement(Consumer<Advancement> consumer, String path, Advancement parent,
                                                    ItemLike icon, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
        return dimensionAdvancement(consumer, path, parent, icon, dimension, false);
    }

    private static Advancement dimensionAdvancement(Consumer<Advancement> consumer, String path, Advancement parent,
                                                    ItemLike icon, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
                                                    boolean hidden) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(path), description(path), null, FrameType.GOAL, true, true, hidden)
                .addCriterion("arrive", ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(dimension))
                .save(consumer, id(path));
    }

    private static Advancement itemAdvancement(Consumer<Advancement> consumer, String path, Advancement parent, ItemLike icon,
                                               FrameType frame, boolean hidden, Map<String, ItemLike> criterionItems,
                                               RequirementsStrategy requirements) {
        Advancement.Builder builder = Advancement.Builder.advancement()
                .display(icon, title(path), description(path), null, frame, true, true, hidden)
                .requirements(requirements);
        if (parent != null) {
            builder.parent(parent);
        }
        criterionItems.forEach((name, item) -> builder.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(item)));
        return builder.save(consumer, id(path));
    }

    private static Map<String, ItemLike> stageCriteria() {
        Map<String, ItemLike> criteria = new LinkedHashMap<>();
        for (StageMachine machine : StageMachine.MACHINES) {
            criteria.put(machine.id(), stage(machine.id()));
        }
        return criteria;
    }

    private static Map<String, ItemLike> criteria(Object... values) {
        if (values.length % 2 != 0) {
            throw new IllegalArgumentException("Criteria must be name/item pairs.");
        }
        Map<String, ItemLike> criteria = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            criteria.put((String) values[index], (ItemLike) values[index + 1]);
        }
        return criteria;
    }

    private static ItemLike stage(String id) {
        return value(ModBlocks.STAGE_MACHINES, id);
    }

    private static ItemLike alloyIngot(String id) {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get(id).get(AlloyComponent.INGOT).get();
    }

    private static ItemLike sorghumItem(String id) {
        return value(ModItems.SORGHUM_BIOPLASTIC_ITEMS, id);
    }

    private static ItemLike rubberItem(String id) {
        return value(ModItems.RUBBER_TREE_ITEMS, id);
    }

    private static ItemLike palmItem(String id) {
        return value(ModItems.OIL_PALM_ITEMS, id);
    }

    private static ItemLike castorItem(String id) {
        return value(ModItems.CASTOR_ITEMS, id);
    }

    private static ItemLike sisalItem(String id) {
        return value(ModItems.SISAL_ITEMS, id);
    }

    private static ItemLike jojobaItem(String id) {
        return value(ModItems.JOJOBA_ITEMS, id);
    }

    private static <T extends ItemLike> T value(Map<String, RegistryObject<T>> values, String id) {
        RegistryObject<T> value = values.get(id);
        if (value == null) {
            throw new IllegalStateException("Missing advancement item registration: " + id);
        }
        return value.get();
    }

    private static Component title(String path) {
        return Component.translatable("advancements.ultratech." + path.replace('/', '.') + ".title");
    }

    private static Component description(String path) {
        return Component.translatable("advancements.ultratech." + path.replace('/', '.') + ".description");
    }

    private static String id(String path) {
        return UltraTech.MODID + ":" + path;
    }
}
