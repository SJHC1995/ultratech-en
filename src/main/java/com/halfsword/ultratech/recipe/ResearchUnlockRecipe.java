package com.halfsword.ultratech.recipe;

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

@SuppressWarnings({"deprecation", "removal"})

public class ResearchUnlockRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient researchData;
    private final ItemStack result;
    private final int stage;
    private final int researchCost;

    public ResearchUnlockRecipe(ResourceLocation id, Ingredient researchData, ItemStack result, int stage, int researchCost) {
        this.id = id;
        this.researchData = researchData;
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
        return ModRecipes.RESEARCH_UNLOCK_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RESEARCH_UNLOCK_TYPE;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(researchData);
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

    public static class Serializer implements RecipeSerializer<ResearchUnlockRecipe> {
        @Override
        public ResearchUnlockRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            Ingredient research = Ingredient.fromJson(json.get("research_data"));
            JsonObject resultJson = json.getAsJsonObject("result");
            ResourceLocation itemId = ResourceLocation.parse(resultJson.get("item").getAsString());
            int count = resultJson.has("count") ? resultJson.get("count").getAsInt() : 1;
            ItemStack result = new ItemStack(ForgeRegistries.ITEMS.getValue(itemId), count);
            int stage = json.get("stage").getAsInt();
            int cost = json.get("research_cost").getAsInt();
            return new ResearchUnlockRecipe(recipeId, research, result, stage, cost);
        }

        @Override
        public @Nullable ResearchUnlockRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            Ingredient research = Ingredient.fromNetwork(buffer);
            ItemStack result = buffer.readItem();
            int stage = buffer.readVarInt();
            int cost = buffer.readVarInt();
            return new ResearchUnlockRecipe(recipeId, research, result, stage, cost);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ResearchUnlockRecipe recipe) {
            recipe.researchData.toNetwork(buffer);
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.stage);
            buffer.writeVarInt(recipe.researchCost);
        }
    }
}
