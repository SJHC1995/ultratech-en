package com.halfsword.ultratech.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Writes the custom industrial-loop JSON and the inventory-based recipe unlock.
 */
@SuppressWarnings({"deprecation", "removal"})
final class IndustrialLoopFinishedRecipe implements FinishedRecipe {
    private final ResourceLocation id;
    private final List<IndustrialLoopRecipeBuilder.ItemInput> itemInputs;
    private final List<IndustrialLoopRecipeBuilder.FluidInput> fluidInputs;
    private final IndustrialLoopRecipeBuilder.LoopOutput output;
    private final List<IndustrialLoopRecipeBuilder.LoopOutput> byproducts;
    private final int energyCost;
    private final int processingTime;
    private final String loopCondition;
    @Nullable
    private final IndustrialLoopRecipeBuilder.CatalystInput catalyst;
    private final Item unlockItem;
    @Nullable
    private final IndustrialIntegrationLink.Link integrationLink;

    IndustrialLoopFinishedRecipe(ResourceLocation id,
                                 List<IndustrialLoopRecipeBuilder.ItemInput> itemInputs,
                                 List<IndustrialLoopRecipeBuilder.FluidInput> fluidInputs,
                                 IndustrialLoopRecipeBuilder.LoopOutput output,
                                 List<IndustrialLoopRecipeBuilder.LoopOutput> byproducts,
                                 int energyCost, int processingTime, String loopCondition,
                                 @Nullable IndustrialLoopRecipeBuilder.CatalystInput catalyst,
                                 Item unlockItem,
                                 @Nullable IndustrialIntegrationLink.Link integrationLink) {
        this.id = id;
        this.itemInputs = List.copyOf(itemInputs);
        this.fluidInputs = List.copyOf(fluidInputs);
        this.output = output;
        this.byproducts = List.copyOf(byproducts);
        this.energyCost = energyCost;
        this.processingTime = processingTime;
        this.loopCondition = loopCondition;
        this.catalyst = catalyst;
        this.unlockItem = unlockItem;
        this.integrationLink = integrationLink;
    }

    @Override
    public void serializeRecipeData(JsonObject json) {
        JsonObject inputs = new JsonObject();
        if (!itemInputs.isEmpty()) {
            JsonArray items = new JsonArray();
            itemInputs.forEach(input -> items.add(itemInputJson(input)));
            inputs.add("items", items);
        }
        if (!fluidInputs.isEmpty()) {
            JsonArray fluids = new JsonArray();
            fluidInputs.forEach(input -> fluids.add(fluidJson(input)));
            inputs.add("fluids", fluids);
        }
        json.add("inputs", inputs);
        json.add("output", outputJson(output));
        if (!byproducts.isEmpty()) {
            JsonArray entries = new JsonArray();
            byproducts.forEach(entry -> entries.add(outputJson(entry)));
            json.add("byproducts", entries);
        }
        json.addProperty("energy_cost", energyCost);
        json.addProperty("processing_time", processingTime);
        if (!loopCondition.isBlank()) {
            json.addProperty("loop_condition", loopCondition);
        }
        if (catalyst != null) {
            JsonObject catalystJson = new JsonObject();
            catalystJson.add("ingredient", catalyst.ingredient().toJson());
            catalystJson.addProperty("count", catalyst.count());
            catalystJson.addProperty("consumed", catalyst.consumed());
            json.add("catalyst", catalystJson);
        }
        if (integrationLink != null) {
            json.addProperty("integration_link", integrationLink.id());
            json.addProperty("unlock_stage", integrationLink.unlockStage());
            json.addProperty("research_cost", integrationLink.researchCost());
        }
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getType() {
        return ModRecipes.INDUSTRIAL_LOOP_SERIALIZER.get();
    }

    @Override
    public JsonObject serializeAdvancement() {
        ResourceLocation unlockItemId = BuiltInRegistries.ITEM.getKey(unlockItem);
        JsonObject advancement = new JsonObject();
        advancement.addProperty("parent", "minecraft:recipes/root");

        JsonObject criteria = new JsonObject();
        JsonObject hasInput = new JsonObject();
        hasInput.addProperty("trigger", "minecraft:inventory_changed");
        JsonObject inputConditions = new JsonObject();
        JsonArray inventoryItems = new JsonArray();
        JsonObject itemPredicate = new JsonObject();
        JsonArray matchingItems = new JsonArray();
        matchingItems.add(unlockItemId.toString());
        itemPredicate.add("items", matchingItems);
        inventoryItems.add(itemPredicate);
        inputConditions.add("items", inventoryItems);
        hasInput.add("conditions", inputConditions);
        criteria.add("has_" + unlockItemId.getPath(), hasInput);

        JsonObject hasRecipe = new JsonObject();
        hasRecipe.addProperty("trigger", "minecraft:recipe_unlocked");
        JsonObject recipeConditions = new JsonObject();
        recipeConditions.addProperty("recipe", id.toString());
        hasRecipe.add("conditions", recipeConditions);
        criteria.add("has_the_recipe", hasRecipe);
        advancement.add("criteria", criteria);

        JsonArray requirements = new JsonArray();
        JsonArray inputRequirement = new JsonArray();
        inputRequirement.add("has_" + unlockItemId.getPath());
        requirements.add(inputRequirement);
        JsonArray recipeRequirement = new JsonArray();
        recipeRequirement.add("has_the_recipe");
        requirements.add(recipeRequirement);
        advancement.add("requirements", requirements);

        JsonObject rewards = new JsonObject();
        JsonArray recipes = new JsonArray();
        recipes.add(id.toString());
        rewards.add("recipes", recipes);
        advancement.add("rewards", rewards);
        return advancement;
    }

    @Override
    public ResourceLocation getAdvancementId() {
        String path = id.getPath();
        String prefix = "industrial_loops/";
        if (path.startsWith(prefix)) {
            path = path.substring(prefix.length());
        }
        return UltraTech.id("recipes/industrial_loop/" + path);
    }

    private static JsonObject itemInputJson(IndustrialLoopRecipeBuilder.ItemInput input) {
        JsonObject json = new JsonObject();
        json.add("ingredient", input.ingredient().toJson());
        json.addProperty("count", input.count());
        return json;
    }

    private static JsonObject fluidJson(IndustrialLoopRecipeBuilder.FluidInput input) {
        JsonObject json = new JsonObject();
        json.addProperty("fluid", input.fluid().toString());
        json.addProperty("amount", input.amount());
        return json;
    }

    private static JsonObject outputJson(IndustrialLoopRecipeBuilder.LoopOutput entry) {
        if (entry.isItem()) {
            ItemStack stack = entry.item();
            JsonObject json = new JsonObject();
            json.addProperty("item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            if (stack.getCount() != 1) {
                json.addProperty("count", stack.getCount());
            }
            return json;
        }
        return fluidJson(entry.fluid());
    }
}
