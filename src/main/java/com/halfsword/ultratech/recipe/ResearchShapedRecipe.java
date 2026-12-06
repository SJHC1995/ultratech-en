package com.halfsword.ultratech.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SuppressWarnings({"deprecation", "removal"})

public class ResearchShapedRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients;
    private final ItemStack result;
    private final int stage;
    private final int researchCost;

    public ResearchShapedRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result, int stage, int researchCost) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result;
        this.stage = stage;
        this.researchCost = researchCost;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RESEARCH_SHAPED_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RESEARCH_SHAPED_TYPE;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public int stage() {
        return stage;
    }

    public int researchCost() {
        return researchCost;
    }

    public static class Serializer implements RecipeSerializer<ResearchShapedRecipe> {
        @Override
        public ResearchShapedRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            JsonObject resultJson = json.getAsJsonObject("result");
            ResourceLocation itemId = ResourceLocation.parse(resultJson.get("item").getAsString());
            int count = resultJson.has("count") ? resultJson.get("count").getAsInt() : 1;
            ItemStack result = new ItemStack(ForgeRegistries.ITEMS.getValue(itemId), count);
            int stage = json.get("stage").getAsInt();
            int cost = json.get("research_cost").getAsInt();

            JsonObject key = json.getAsJsonObject("key");
            JsonArray pattern = json.getAsJsonArray("pattern");
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int row = 0; row < pattern.size(); row++) {
                String line = pattern.get(row).getAsString();
                for (int i = 0; i < line.length(); i++) {
                    char symbol = line.charAt(i);
                    if (symbol == ' ') {
                        continue;
                    }
                    JsonObject ingredientJson = key.getAsJsonObject(String.valueOf(symbol));
                    if (ingredientJson != null) {
                        ingredients.add(Ingredient.fromJson(ingredientJson));
                    }
                }
            }
            return new ResearchShapedRecipe(recipeId, ingredients, result, stage, cost);
        }

        @Override
        public @Nullable ResearchShapedRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.create();
            for (int i = 0; i < count; i++) {
                ingredients.add(Ingredient.fromNetwork(buffer));
            }
            ItemStack result = buffer.readItem();
            int stage = buffer.readVarInt();
            int cost = buffer.readVarInt();
            return new ResearchShapedRecipe(recipeId, ingredients, result, stage, cost);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ResearchShapedRecipe recipe) {
            buffer.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                ingredient.toNetwork(buffer);
            }
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.stage);
            buffer.writeVarInt(recipe.researchCost);
        }
    }
}
