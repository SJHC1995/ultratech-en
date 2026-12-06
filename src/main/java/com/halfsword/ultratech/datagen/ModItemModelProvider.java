package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.EndgameTechMaterial;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings({"deprecation", "removal"})

public class ModItemModelProvider extends ItemModelProvider {
    private static final Map<String, String> ANIMATED_ENDGAME_ALLOY_MODELS = Map.ofEntries(
            Map.entry("shadow_alloy_ingot", "shadow_alloy"),
            Map.entry("quantum_alloy_ingot", "quantum_alloy"),
            Map.entry("spacetime_alloy_ingot", "spacetime_alloy"),
            Map.entry("void_alloy_ingot", "void_alloy"),
            Map.entry("cosmic_alloy_ingot", "cosmic_alloy"),
            Map.entry("nihility_alloy_ingot", "nihility_alloy")
    );
    private static final Set<String> ANIMATED_ENDGAME_TECH_MODELS = EndgameTechMaterial.MATERIALS.stream()
            .map(EndgameTechMaterial::id)
            .collect(Collectors.toUnmodifiableSet());
    private static final Set<String> ANIMATED_SINGULARITY_ALLOY_MODELS = Set.of(
            "singularity_alloy_ingot",
            "singularity_alloy_plate",
            "singularity_alloy_rod",
            "singularity_alloy_gear",
            "singularity_alloy_ring",
            "singularity_alloy_screw",
            "singularity_alloy_wire",
            "singularity_alloy_cable",
            "singularity_alloy_casing"
    );
    private final ExistingFileHelper existingFileHelper;

    public ModItemModelProvider(net.minecraft.data.PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, UltraTech.MODID, existingFileHelper);
        this.existingFileHelper = existingFileHelper;
    }

    private void trackGeneratedItemTexture(Item item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        if (UltraTech.MODID.equals(key.getNamespace())) {
            existingFileHelper.trackGenerated(UltraTech.id("item/" + key.getPath()), PackType.CLIENT_RESOURCES, ".png", "textures");
        }
    }

    @Override
    protected void registerModels() {
        ModItems.ITEMS.getEntries().stream()
                .map(RegistryObject::get)
                .forEach(this::itemModel);
    }

    private void itemModel(Item item) {
        if (item == ModBlocks.RUBBER_TREE_SEEDS.get()) {
            return;
        }

        if (item == ModItems.MULTIBLOCK_ASSEMBLY_WRENCH.get()) {
            singleTexture("multiblock_assembly_wrench", mcLoc("item/generated"), "layer0",
                    UltraTech.id("block/industrial_steel_block"));
            return;
        }

        if (item == ModItems.KNOWLEDGE_BOOK.get()) {
            singleTexture("knowledge_book", mcLoc("item/generated"), "layer0", mcLoc("item/book"));
            return;
        }

        if (item == ModBlocks.INDUSTRIAL_HEMP_SEEDS.get()
                || item == ModBlocks.SORGHUM_SEEDS.get()
                || item == ModBlocks.BLUEBERRY_SEEDS.get()
                || item == ModBlocks.CALENDULA_SEEDS.get()
                || item == ModBlocks.OIL_PALM_SEEDS.get()
                || item == ModBlocks.CASTOR_SEEDS.get()
                || item == ModBlocks.SISAL_SEEDS.get()
                || item == ModBlocks.JOJOBA_SEEDS.get()) {
            trackGeneratedItemTexture(item);
            basicItem(item);
            return;
        }

        if (item instanceof BlockItem) {
            return;
        }

        if (ModItems.EXTENDED_AGRICULTURE_FUSION_ITEMS.values().stream()
                .map(RegistryObject::get)
                .anyMatch(item::equals)) {
            // The fusion catalogue is intentionally code/data-only for this
            // iteration.  Reuse an authored industrial surface instead of
            // tracking 512 non-existent placeholder textures.
            singleTexture(BuiltInRegistries.ITEM.getKey(item).getPath(), mcLoc("item/generated"), "layer0",
                    UltraTech.id("block/industrial_steel_block"));
            return;
        }

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
        String animatedAlloyId = ANIMATED_ENDGAME_ALLOY_MODELS.get(key.getPath());
        if (animatedAlloyId != null) {
            // The texture sidecar generated with the strip supplies the
            // 0->9->1 Minecraft animation loop.  Keeping this mapping in
            // DataGen makes the runtime item model consume the authored
            // animation instead of relying on an unreferenced filename.
            singleTexture(key.getPath(), mcLoc("item/generated"), "layer0",
                    UltraTech.id("item/alloy/" + animatedAlloyId + "_animated"));
            return;
        }
        if (ANIMATED_ENDGAME_TECH_MODELS.contains(key.getPath())
                || ANIMATED_SINGULARITY_ALLOY_MODELS.contains(key.getPath())) {
            // Every terminal material and every singularity-alloy component
            // in the creative tab uses a dedicated authored 10-frame strip.
            // Frame 0 is the source icon; later frames keep its silhouette
            // and add only the series-specific particles and emission.
            singleTexture(key.getPath(), mcLoc("item/generated"), "layer0",
                    UltraTech.id("item/endgame_animated/" + key.getPath() + "_animated"));
            return;
        }
        if (UltraTech.MODID.equals(key.getNamespace())
                && existingFileHelper.exists(UltraTech.id("item/" + key.getPath()), PackType.CLIENT_RESOURCES, ".json", "models")) {
            return;
        }

        if (item == ModItems.CREATIVE_COMPUTE_PROCESSOR.get()
                || item == ModItems.CREATIVE_COMPUTE_STORAGE.get()) {
            return;
        }

        trackGeneratedItemTexture(item);
        basicItem(item);
    }
}
