package com.halfsword.ultratech.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.content.FusionFacility;
import com.halfsword.ultratech.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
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

/**
 * Recipes consumed by the UltraTech controlled assembly decks.  Third-party
 * ingredients are guarded by Forge mod-loaded conditions in the generated
 * JSON, so this serializer is never asked to resolve an absent mod item.
 */
public final class FusionAssemblyRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final FusionFacility facility;
    private final int unlockStage;
    private final String researchId;
    private final List<CountedIngredient> ingredients;
    private final ItemStack result;
    private final List<String> requiredMods;

    public FusionAssemblyRecipe(ResourceLocation id, FusionFacility facility, int unlockStage, String researchId,
                                List<CountedIngredient> ingredients, ItemStack result, List<String> requiredMods) {
        this.id = id;
        this.facility = facility;
        this.unlockStage = unlockStage;
        this.researchId = researchId;
        this.ingredients = List.copyOf(ingredients);
        this.result = result.copy();
        this.requiredMods = List.copyOf(requiredMods);
    }

    @Override
    public boolean matches(Container container, Level level) {
        for (CountedIngredient counted : ingredients) {
            int found = 0;
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (counted.ingredient.test(stack)) {
                    found += stack.getCount();
                }
            }
            if (found < counted.count) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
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
        return ModRecipes.FUSION_ASSEMBLY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FUSION_ASSEMBLY_TYPE;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> values = NonNullList.create();
        ingredients.forEach(entry -> values.add(entry.ingredient));
        return values;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public FusionFacility facility() {
        return facility;
    }

    public int unlockStage() {
        return unlockStage;
    }

    public String researchId() {
        return researchId;
    }

    public List<CountedIngredient> countedIngredients() {
        return ingredients;
    }

    public List<String> requiredMods() {
        return requiredMods;
    }

    public record CountedIngredient(Ingredient ingredient, int count) {
        public static CountedIngredient fromJson(JsonObject json) {
            Ingredient ingredient = json.has("ingredient")
                    ? Ingredient.fromJson(json.get("ingredient"))
                    : Ingredient.fromJson(json);
            return new CountedIngredient(ingredient, Math.max(1, GsonHelper.getAsInt(json, "count", 1)));
        }

        public void toNetwork(FriendlyByteBuf buffer) {
            ingredient.toNetwork(buffer);
            buffer.writeVarInt(count);
        }

        public static CountedIngredient fromNetwork(FriendlyByteBuf buffer) {
            return new CountedIngredient(Ingredient.fromNetwork(buffer), buffer.readVarInt());
        }
    }

    public static final class Serializer implements RecipeSerializer<FusionAssemblyRecipe> {
        @Override
        public FusionAssemblyRecipe fromJson(ResourceLocation id, JsonObject json) {
            FusionFacility facility = FusionFacility.byId(GsonHelper.getAsString(json, "facility"));
            int stage = GsonHelper.getAsInt(json, "unlock_stage", facility.requiredStage());
            String research = GsonHelper.getAsString(json, "research", "");
            List<CountedIngredient> ingredients = new ArrayList<>();
            GsonHelper.getAsJsonArray(json, "ingredients").forEach(element ->
                    ingredients.add(CountedIngredient.fromJson(GsonHelper.convertToJsonObject(element, "ingredients"))));
            JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
            ItemStack result = new ItemStack(ForgeRegistries.ITEMS.getValue(
                    ResourceLocation.parse(GsonHelper.getAsString(resultJson, "item"))),
                    GsonHelper.getAsInt(resultJson, "count", 1));
            List<String> requiredMods = new ArrayList<>();
            if (json.has("required_mods")) {
                JsonArray mods = GsonHelper.getAsJsonArray(json, "required_mods");
                mods.forEach(entry -> requiredMods.add(entry.getAsString()));
            }
            return new FusionAssemblyRecipe(id, facility, stage, research, ingredients, result, requiredMods);
        }

        @Override
        public @Nullable FusionAssemblyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            FusionFacility facility = FusionFacility.byId(buffer.readUtf());
            int stage = buffer.readVarInt();
            String research = buffer.readUtf();
            int ingredientCount = buffer.readVarInt();
            List<CountedIngredient> ingredients = new ArrayList<>();
            for (int index = 0; index < ingredientCount; index++) {
                ingredients.add(CountedIngredient.fromNetwork(buffer));
            }
            ItemStack result = buffer.readItem();
            int requiredModCount = buffer.readVarInt();
            List<String> requiredMods = new ArrayList<>();
            for (int index = 0; index < requiredModCount; index++) {
                requiredMods.add(buffer.readUtf());
            }
            return new FusionAssemblyRecipe(id, facility, stage, research, ingredients, result, requiredMods);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, FusionAssemblyRecipe recipe) {
            buffer.writeUtf(recipe.facility.id());
            buffer.writeVarInt(recipe.unlockStage);
            buffer.writeUtf(recipe.researchId);
            buffer.writeVarInt(recipe.ingredients.size());
            recipe.ingredients.forEach(entry -> entry.toNetwork(buffer));
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.requiredMods.size());
            recipe.requiredMods.forEach(buffer::writeUtf);
        }
    }
}
