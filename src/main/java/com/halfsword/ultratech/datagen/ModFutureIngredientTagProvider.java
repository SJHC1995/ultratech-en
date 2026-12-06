package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.AlloyComponent;
import com.halfsword.ultratech.content.CasingFunction;
import com.halfsword.ultratech.content.FastenerType;
import com.halfsword.ultratech.content.MagneticCoreMaterial;
import com.halfsword.ultratech.content.PressureLevel;
import com.halfsword.ultratech.content.SealMaterial;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Fills currently referenced "future" recipe tags that do not yet have a full
 * dedicated subsystem. This keeps generated recipes loadable and craftable
 * while those subsystem ingredients are expanded later.
 */
@SuppressWarnings({"deprecation", "removal"})
public class ModFutureIngredientTagProvider implements DataProvider {
    private final PackOutput output;

    public ModFutureIngredientTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        technicalCoreTags(futures, cache);
        tierCasingTags(futures, cache);
        tierCableTags(futures, cache);
        specialMaterialTags(futures, cache);
        electromagneticInputTags(futures, cache);
        mechanicalInputTags(futures, cache);
        vanillaWoodTags(futures, cache);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void vanillaWoodTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        futures.add(saveVanillaTag(cache, "logs", List.of(BuiltInRegistries.ITEM.getKey(ModBlocks.RUBBER_LOG.get().asItem()).toString())));
    }

    private void technicalCoreTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        add(futures, cache, "future/sensors/sensor", Items.OBSERVER, Items.COMPARATOR);
        add(futures, cache, "future/sensors/controller", Items.COMPARATOR, Items.REPEATER);
        add(futures, cache, "future/sensors/display", Items.GLOWSTONE_DUST, Items.AMETHYST_SHARD);
        add(futures, cache, "future/sensors/protection", Items.IRON_BARS, Items.REDSTONE);
        add(futures, cache, "future/sensors/cooling", Items.BLUE_ICE, Items.PACKED_ICE);
    }

    private void tierCasingTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        add(futures, cache, "future/casings/basic", casing("copper"));
        add(futures, cache, "future/casings/advanced", casing("steel"));
        add(futures, cache, "future/casings/elite", casing("titanium"));
        add(futures, cache, "future/casings/ultimate", casing("tungsten"));
        add(futures, cache, "future/casings/singularity", casing("quantum"));
        add(futures, cache, "future/casings/spacetime", casing("spacetime"));
        add(futures, cache, "future/casings/cosmic", casing("cosmic"));
        add(futures, cache, "future/casings/nihility", casing("nihility"));
    }

    private void tierCableTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        add(futures, cache, "future/cables/low_voltage", component("copper", AlloyComponent.CABLE));
        add(futures, cache, "future/cables/medium_voltage", component("aluminum", AlloyComponent.CABLE));
        add(futures, cache, "future/cables/high_voltage", component("gold", AlloyComponent.CABLE));
        add(futures, cache, "future/cables/extra_high_voltage", component("silver", AlloyComponent.CABLE));
        add(futures, cache, "future/cables/ultra_high_voltage", component("tungsten", AlloyComponent.CABLE));
        add(futures, cache, "future/cables/superconducting", component("niobium_titanium", AlloyComponent.CABLE));
    }

    private void specialMaterialTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        add(futures, cache, "future/alloys/niobium_titanium", component("niobium_titanium", AlloyComponent.INGOT));
        add(futures, cache, "future/alloys/niobium_tin", component("niobium_titanium", AlloyComponent.INGOT));
        add(futures, cache, "future/alloys/superconducting", component("niobium_titanium", AlloyComponent.INGOT));
        add(futures, cache, "future/alloys/high_temperature_superconductor", component("quantum_alloy", AlloyComponent.INGOT));
        add(futures, cache, "future/alloys/void", component("void_alloy", AlloyComponent.INGOT));
        add(futures, cache, "future/ingots/shadow", component("shadow_alloy", AlloyComponent.INGOT));

        addMaterialAlias(futures, cache, "shadow", "shadow_alloy");
        addMaterialAlias(futures, cache, "quantum", "quantum_alloy");
        addMaterialAlias(futures, cache, "spacetime", "spacetime_alloy");
        addMaterialAlias(futures, cache, "cosmic", "cosmic_alloy");
        addMaterialAlias(futures, cache, "nihility", "nihility_alloy");
        addMaterialAlias(futures, cache, "dark_matter", "nihility_alloy");

        add(futures, cache, "future/plates/wood", Items.OAK_PLANKS);
        add(futures, cache, "future/rods/wood", Items.STICK);
        add(futures, cache, "future/gears/wood", Items.OAK_PLANKS);
        add(futures, cache, "future/plates/stone", Items.SMOOTH_STONE);
        add(futures, cache, "future/plates/carbon_fiber", casing("carbon_fiber"));
    }

    private void addMaterialAlias(List<CompletableFuture<?>> futures, CachedOutput cache, String alias, String materialId) {
        add(futures, cache, "future/plates/" + alias, component(materialId, AlloyComponent.PLATE));
        add(futures, cache, "future/rods/" + alias, component(materialId, AlloyComponent.ROD));
        add(futures, cache, "future/gears/" + alias, component(materialId, AlloyComponent.GEAR));
    }

    private void electromagneticInputTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        add(futures, cache, "future/wire_bundles/copper", ModItems.COPPER_WIRE.get());
        add(futures, cache, "future/wire_bundles/gold", ModItems.GOLD_WIRE.get());
        add(futures, cache, "future/wire_bundles/silver", component("silver", AlloyComponent.CABLE));
        add(futures, cache, "future/coolants/liquid_helium", Items.BLUE_ICE, Items.PACKED_ICE);
        add(futures, cache, "future/crystals/void", Items.ENDER_PEARL, Items.AMETHYST_SHARD);
        add(futures, cache, "future/crystals/spacetime", Items.ECHO_SHARD, Items.AMETHYST_SHARD);

        for (String id : List.of("enamel", "polyester", "polyimide", "mica", "ceramic", "glass", "teflon",
                "peek", "pps", "pei", "lcp", "pai", "rubber")) {
            add(futures, cache, "future/insulations/" + id, insulationFallback(id));
        }

        for (MagneticCoreMaterial material : MagneticCoreMaterial.MATERIALS) {
            add(futures, cache, "future/magnetic_core_materials/" + material.id(), magneticFallback(material.id()));
        }
    }

    private void mechanicalInputTags(List<CompletableFuture<?>> futures, CachedOutput cache) {
        for (FastenerType type : FastenerType.TYPES) {
            add(futures, cache, "future/forming_dies/" + type.id(), Items.IRON_INGOT, Items.ANVIL);
        }
        for (SealMaterial material : SealMaterial.MATERIALS) {
            add(futures, cache, "future/seal_materials/" + material.id(), sealFallback(material.id()));
        }
        for (PressureLevel pressureLevel : PressureLevel.LEVELS) {
            add(futures, cache, "future/pressure_frames/" + pressureLevel.id(), Items.IRON_BARS, Items.COPPER_INGOT);
            add(futures, cache, "future/pipes/" + pressureLevel.id(), Items.COPPER_INGOT, Items.IRON_BARS);
        }
        for (String flow : List.of("flow_1x", "flow_2x", "flow_4x", "flow_8x", "flow_16x", "flow_32x")) {
            add(futures, cache, "future/fluid_channels/" + flow, Items.GLASS, Items.COPPER_INGOT);
        }
        add(futures, cache, "future/connector_housings/pipe_connector", Items.COPPER_INGOT, Items.IRON_INGOT);
        add(futures, cache, "future/connector_housings/cable_connector", Items.COPPER_INGOT, Items.REDSTONE);
        add(futures, cache, "future/connector_housings/fluid_coupler", Items.COPPER_INGOT, Items.GLASS);
    }

    private ItemLike insulationFallback(String id) {
        return switch (id) {
            case "ceramic" -> Items.BRICK;
            case "glass" -> Items.GLASS;
            case "mica" -> Items.QUARTZ;
            case "rubber" -> Items.SLIME_BALL;
            case "teflon", "peek", "pps", "pei", "lcp", "pai" -> Items.WHITE_WOOL;
            default -> Items.PAPER;
        };
    }

    private ItemLike magneticFallback(String id) {
        return switch (id) {
            case "neodymium_magnet", "neodymium_iron_boron", "samarium_cobalt", "samarium_iron_nitrogen" -> Items.LAPIS_LAZULI;
            case "amorphous", "nanocrystalline" -> Items.AMETHYST_SHARD;
            case "silicon_steel" -> component("silicon", AlloyComponent.INGOT);
            default -> Items.IRON_INGOT;
        };
    }

    private ItemLike sealFallback(String id) {
        return switch (id) {
            case "rubber", "silicone", "ptfe" -> Items.SLIME_BALL;
            case "metal_graphite" -> Items.FLINT;
            case "carbon_fiber" -> casing("carbon_fiber");
            case "ceramic", "alumina" -> Items.BRICK;
            case "diamond" -> Items.DIAMOND;
            case "boron_nitride", "silicon_carbide" -> Items.QUARTZ;
            default -> Items.SLIME_BALL;
        };
    }

    private ItemLike casing(String materialId) {
        return ModItems.CASING_ITEMS.get(materialId).get(CasingFunction.NORMAL).get();
    }

    private ItemLike component(String materialId, AlloyComponent component) {
        return ModItems.MATERIAL_COMPONENT_ITEMS.get(materialId).get(component).get();
    }

    private void add(List<CompletableFuture<?>> futures, CachedOutput cache, String tagPath, ItemLike... values) {
        List<String> ids = new ArrayList<>();
        for (ItemLike value : values) {
            Item item = value.asItem();
            if (item != Items.AIR) {
                ids.add(BuiltInRegistries.ITEM.getKey(item).toString());
            }
        }
        futures.add(saveTag(cache, tagPath, ids));
    }

    private CompletableFuture<?> saveTag(CachedOutput cache, String tagPath, List<String> values) {
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        tag.add("values", array);

        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("ultratech")
                .resolve("tags")
                .resolve("items")
                .resolve(tagPath + ".json");
        return DataProvider.saveStable(cache, tag, path);
    }

    private CompletableFuture<?> saveVanillaTag(CachedOutput cache, String tagPath, List<String> values) {
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        tag.add("values", array);

        Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve("minecraft")
                .resolve("tags")
                .resolve("items")
                .resolve(tagPath + ".json");
        return DataProvider.saveStable(cache, tag, path);
    }

    @Override
    public String getName() {
        return "UltraTech Future Ingredient Item Tags";
    }
}
