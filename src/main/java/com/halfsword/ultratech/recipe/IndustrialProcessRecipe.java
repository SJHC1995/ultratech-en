package com.halfsword.ultratech.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.halfsword.ultratech.registry.ModRecipes;
import com.halfsword.ultratech.content.StageBalanceProfile;
import com.halfsword.ultratech.util.ProcessInputInventory;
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
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class IndustrialProcessRecipe implements Recipe<Container> {
    public static final int DEFAULT_PROCESSING_TIME = 160;

    private final ResourceLocation id;
    private final String machine;
    private final List<CountedIngredient> ingredients;
    private final List<FluidEntry> fluidInputs;
    private final List<ItemStack> results;
    private final List<FluidEntry> fluidResults;
    private final int energyPerTick;
    private final int processingTime;
    private final int unlockStage;
    private final long minimumFloPs;
    private final String integrationRoute;
    private final List<String> requiredMods;

    public IndustrialProcessRecipe(ResourceLocation id, String machine, List<CountedIngredient> ingredients,
                                   List<FluidEntry> fluidInputs, List<ItemStack> results,
                                   List<FluidEntry> fluidResults, int energyPerTick, int processingTime) {
        this(id, machine, ingredients, fluidInputs, results, fluidResults, energyPerTick, processingTime,
                StageBalanceProfile.inferRecipeStage(id, machine, results.isEmpty() ? "" :
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(results.get(0).getItem()).toString()),
                0L, "", List.of());
    }

    public IndustrialProcessRecipe(ResourceLocation id, String machine, List<CountedIngredient> ingredients,
                                   List<FluidEntry> fluidInputs, List<ItemStack> results,
                                   List<FluidEntry> fluidResults, int energyPerTick, int processingTime,
                                   int unlockStage, long minimumFloPs, String integrationRoute,
                                   List<String> requiredMods) {
        this.id = id;
        this.machine = machine;
        this.ingredients = List.copyOf(ingredients);
        this.fluidInputs = List.copyOf(fluidInputs);
        this.results = List.copyOf(results);
        this.fluidResults = List.copyOf(fluidResults);
        this.energyPerTick = Math.max(0, energyPerTick);
        this.processingTime = Math.max(1, processingTime);
        this.unlockStage = Math.max(0, Math.min(30, unlockStage));
        this.minimumFloPs = Math.max(0L, minimumFloPs);
        this.integrationRoute = integrationRoute == null ? "" : integrationRoute;
        this.requiredMods = List.copyOf(requiredMods == null ? List.of() : requiredMods);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return planItemInputs(container).isPresent();
    }

    public Optional<List<ItemStack>> planItemInputs(Container container) {
        return ProcessInputInventory.planItems(container, ingredients);
    }

    public Optional<List<FluidStack>> planFluidInputs(List<FluidStack> stored) {
        return ProcessInputInventory.planFluids(stored, fluidInputs);
    }

    public String machine() {
        return machine;
    }

    public List<CountedIngredient> countedIngredients() {
        return ingredients;
    }

    public List<FluidEntry> fluidInputs() {
        return fluidInputs;
    }

    public List<ItemStack> itemResults() {
        return results.stream().map(ItemStack::copy).toList();
    }

    public List<FluidEntry> fluidResults() {
        return fluidResults;
    }

    public int energyPerTick() {
        return energyPerTick;
    }

    public int processingTime() {
        return processingTime;
    }

    public int unlockStage() {
        return unlockStage;
    }

    public long minimumFloPs() {
        return minimumFloPs;
    }

    public String integrationRoute() {
        return integrationRoute;
    }

    public List<String> requiredMods() {
        return requiredMods;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return results.isEmpty() ? ItemStack.EMPTY : results.get(0).copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        ingredients.forEach(entry -> list.add(entry.ingredient()));
        return list;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.INDUSTRIAL_PROCESS_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.INDUSTRIAL_PROCESS_TYPE;
    }

    public record CountedIngredient(Ingredient ingredient, int count) {
        public static CountedIngredient fromJson(JsonObject json) {
            Ingredient ingredient = json.has("ingredient")
                    ? Ingredient.fromJson(json.get("ingredient"))
                    : Ingredient.fromJson(json);
            int count = GsonHelper.getAsInt(json, "count", 1);
            return new CountedIngredient(ingredient, Math.max(1, count));
        }

        public void toNetwork(FriendlyByteBuf buffer) {
            ingredient.toNetwork(buffer);
            buffer.writeVarInt(count);
        }

        public static CountedIngredient fromNetwork(FriendlyByteBuf buffer) {
            return new CountedIngredient(Ingredient.fromNetwork(buffer), buffer.readVarInt());
        }
    }

    public record FluidEntry(ResourceLocation fluidId, int amount) {
        public Fluid fluid() {
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            return fluid == null ? net.minecraft.world.level.material.Fluids.EMPTY : fluid;
        }

        public static FluidEntry fromJson(JsonObject json) {
            ResourceLocation fluidId = ResourceLocation.parse(GsonHelper.getAsString(json, "fluid"));
            int amount = GsonHelper.getAsInt(json, "amount", 0);
            return new FluidEntry(fluidId, Math.max(0, amount));
        }

        public void toNetwork(FriendlyByteBuf buffer) {
            buffer.writeResourceLocation(fluidId);
            buffer.writeVarInt(amount);
        }

        public static FluidEntry fromNetwork(FriendlyByteBuf buffer) {
            return new FluidEntry(buffer.readResourceLocation(), buffer.readVarInt());
        }
    }

    public static class Serializer implements RecipeSerializer<IndustrialProcessRecipe> {
        @Override
        public IndustrialProcessRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            String machine = GsonHelper.getAsString(json, "machine");
            List<CountedIngredient> ingredients = countedIngredients(json, "ingredients");
            List<FluidEntry> fluidInputs = fluidEntries(json, "fluid_inputs");
            List<ItemStack> results = itemResults(json);
            List<FluidEntry> fluidResults = fluidEntries(json, "fluid_results");
            int energyPerTick = GsonHelper.getAsInt(json, "energy_per_tick", 0);
            int processingTime = GsonHelper.getAsInt(json, "processing_time", DEFAULT_PROCESSING_TIME);
            String primaryResult = results.isEmpty() ? "" :
                    net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(results.get(0).getItem()).toString();
            int unlockStage = GsonHelper.getAsInt(json, "unlock_stage",
                    StageBalanceProfile.inferRecipeStage(recipeId, machine, primaryResult));
            long minimumFloPs = GsonHelper.getAsLong(json, "minimum_flops",
                    StageBalanceProfile.forStage(Math.max(1, unlockStage)).minimumFloPsFor(Math.max(1, unlockStage)));
            String integrationRoute = GsonHelper.getAsString(json, "integration_route", "");
            List<String> requiredMods = stringEntries(json, "required_mods");
            return new IndustrialProcessRecipe(recipeId, machine, ingredients, fluidInputs, results, fluidResults,
                    energyPerTick, processingTime, unlockStage, minimumFloPs, integrationRoute, requiredMods);
        }

        private static List<CountedIngredient> countedIngredients(JsonObject json, String name) {
            List<CountedIngredient> entries = new ArrayList<>();
            if (!json.has(name)) {
                return entries;
            }
            JsonArray array = GsonHelper.getAsJsonArray(json, name);
            array.forEach(element -> entries.add(CountedIngredient.fromJson(GsonHelper.convertToJsonObject(element, name))));
            return entries;
        }

        private static List<ItemStack> itemResults(JsonObject json) {
            List<ItemStack> entries = new ArrayList<>();
            if (!json.has("results")) {
                if (json.has("result")) {
                    entries.add(ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")));
                }
                return entries;
            }
            JsonArray array = GsonHelper.getAsJsonArray(json, "results");
            array.forEach(element -> entries.add(ShapedRecipe.itemStackFromJson(GsonHelper.convertToJsonObject(element, "results"))));
            return entries;
        }

        private static List<FluidEntry> fluidEntries(JsonObject json, String name) {
            List<FluidEntry> entries = new ArrayList<>();
            if (!json.has(name)) {
                return entries;
            }
            JsonArray array = GsonHelper.getAsJsonArray(json, name);
            array.forEach(element -> entries.add(FluidEntry.fromJson(GsonHelper.convertToJsonObject(element, name))));
            return entries;
        }

        private static List<String> stringEntries(JsonObject json, String name) {
            List<String> entries = new ArrayList<>();
            if (!json.has(name) || !json.get(name).isJsonArray()) {
                return entries;
            }
            json.getAsJsonArray(name).forEach(element -> {
                if (element.isJsonPrimitive()) entries.add(element.getAsString());
            });
            return entries;
        }

        @Override
        public IndustrialProcessRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            String machine = buffer.readUtf();
            List<CountedIngredient> ingredients = readCountedIngredients(buffer);
            List<FluidEntry> fluidInputs = readFluidEntries(buffer);
            int resultCount = buffer.readVarInt();
            List<ItemStack> results = new ArrayList<>();
            for (int i = 0; i < resultCount; i++) {
                results.add(buffer.readItem());
            }
            List<FluidEntry> fluidResults = readFluidEntries(buffer);
            int energyPerTick = buffer.readVarInt();
            int processingTime = buffer.readVarInt();
            int unlockStage = buffer.readVarInt();
            long minimumFloPs = buffer.readVarLong();
            String integrationRoute = buffer.readUtf();
            int modCount = buffer.readVarInt();
            List<String> requiredMods = new ArrayList<>();
            for (int index = 0; index < modCount; index++) {
                requiredMods.add(buffer.readUtf());
            }
            return new IndustrialProcessRecipe(recipeId, machine, ingredients, fluidInputs, results, fluidResults,
                    energyPerTick, processingTime, unlockStage, minimumFloPs, integrationRoute, requiredMods);
        }

        private static List<CountedIngredient> readCountedIngredients(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            List<CountedIngredient> entries = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                entries.add(CountedIngredient.fromNetwork(buffer));
            }
            return entries;
        }

        private static List<FluidEntry> readFluidEntries(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            List<FluidEntry> entries = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                entries.add(FluidEntry.fromNetwork(buffer));
            }
            return entries;
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, IndustrialProcessRecipe recipe) {
            buffer.writeUtf(recipe.machine);
            buffer.writeVarInt(recipe.ingredients.size());
            recipe.ingredients.forEach(entry -> entry.toNetwork(buffer));
            writeFluidEntries(buffer, recipe.fluidInputs);
            buffer.writeVarInt(recipe.results.size());
            recipe.results.forEach(buffer::writeItem);
            writeFluidEntries(buffer, recipe.fluidResults);
            buffer.writeVarInt(recipe.energyPerTick);
            buffer.writeVarInt(recipe.processingTime);
            buffer.writeVarInt(recipe.unlockStage);
            buffer.writeVarLong(recipe.minimumFloPs);
            buffer.writeUtf(recipe.integrationRoute);
            buffer.writeVarInt(recipe.requiredMods.size());
            recipe.requiredMods.forEach(buffer::writeUtf);
        }

        private static void writeFluidEntries(FriendlyByteBuf buffer, List<FluidEntry> entries) {
            buffer.writeVarInt(entries.size());
            entries.forEach(entry -> entry.toNetwork(buffer));
        }
    }
}
