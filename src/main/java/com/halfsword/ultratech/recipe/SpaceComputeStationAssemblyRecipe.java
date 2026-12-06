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

@SuppressWarnings({"deprecation", "removal"})

public class SpaceComputeStationAssemblyRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final AssemblyKind assemblyKind;
    private final int tier;
    private final List<Entry> entries;
    private final ItemStack result;
    private final long computeCost;
    private final long energyCost;

    public SpaceComputeStationAssemblyRecipe(ResourceLocation id, int tier, List<Entry> entries, ItemStack result, long computeCost, long energyCost) {
        this(id, AssemblyKind.SPACE_COMPUTE_STATION, tier, entries, result, computeCost, energyCost);
    }

    public SpaceComputeStationAssemblyRecipe(ResourceLocation id, AssemblyKind assemblyKind, int tier, List<Entry> entries, ItemStack result, long computeCost, long energyCost) {
        this.id = id;
        this.assemblyKind = assemblyKind;
        this.tier = Math.max(1, Math.min(7, tier));
        this.entries = List.copyOf(entries);
        this.result = result;
        this.computeCost = Math.max(0L, computeCost);
        this.energyCost = Math.max(0L, energyCost);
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

    public ItemStack getResultItem() {
        return result.copy();
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return switch (assemblyKind) {
            case SPACE_COMPUTE_STATION -> ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_SERIALIZER.get();
            case PLANETARY_PROBE -> ModRecipes.PLANETARY_PROBE_ASSEMBLY_SERIALIZER.get();
            case RELAY_SIGNAL_STATION -> ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_SERIALIZER.get();
        };
    }

    @Override
    public RecipeType<?> getType() {
        return switch (assemblyKind) {
            case SPACE_COMPUTE_STATION -> ModRecipes.SPACE_COMPUTE_STATION_ASSEMBLY_TYPE;
            case PLANETARY_PROBE -> ModRecipes.PLANETARY_PROBE_ASSEMBLY_TYPE;
            case RELAY_SIGNAL_STATION -> ModRecipes.RELAY_SIGNAL_STATION_ASSEMBLY_TYPE;
        };
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        entries.forEach(entry -> ingredients.add(entry.ingredient()));
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public int tier() {
        return tier;
    }

    public AssemblyKind assemblyKind() {
        return assemblyKind;
    }

    public List<Entry> entries() {
        return entries;
    }

    public long computeCost() {
        return computeCost;
    }

    public long energyCost() {
        return energyCost;
    }

    @SuppressWarnings({"deprecation", "removal"})

    public record Entry(Ingredient ingredient, int count, String group) {
    }

    @SuppressWarnings({"deprecation", "removal"})

    public enum AssemblyKind {
        SPACE_COMPUTE_STATION,
        PLANETARY_PROBE,
        RELAY_SIGNAL_STATION
    }

    public static class Serializer implements RecipeSerializer<SpaceComputeStationAssemblyRecipe> {
        private final AssemblyKind assemblyKind;

        public Serializer() {
            this(AssemblyKind.SPACE_COMPUTE_STATION);
        }

        public Serializer(AssemblyKind assemblyKind) {
            this.assemblyKind = assemblyKind;
        }

        @Override
        public SpaceComputeStationAssemblyRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            int tier = json.get("tier").getAsInt();
            long computeCost = json.has("compute_cost") ? json.get("compute_cost").getAsLong() : 0L;
            long energyCost = json.has("energy_cost") ? json.get("energy_cost").getAsLong() : 0L;
            JsonObject resultJson = json.getAsJsonObject("result");
            ResourceLocation itemId = ResourceLocation.parse(resultJson.get("item").getAsString());
            int resultCount = resultJson.has("count") ? resultJson.get("count").getAsInt() : 1;
            ItemStack result = new ItemStack(ForgeRegistries.ITEMS.getValue(itemId), resultCount);

            List<Entry> entries = new ArrayList<>();
            JsonArray materials = json.getAsJsonArray("materials");
            for (int i = 0; i < materials.size(); i++) {
                JsonObject material = materials.get(i).getAsJsonObject();
                Ingredient ingredient = Ingredient.fromJson(material.get("ingredient"));
                int count = material.get("count").getAsInt();
                String group = material.has("group") ? material.get("group").getAsString() : "misc";
                entries.add(new Entry(ingredient, count, group));
            }
            return new SpaceComputeStationAssemblyRecipe(recipeId, assemblyKind, tier, entries, result, computeCost, energyCost);
        }

        @Override
        public @Nullable SpaceComputeStationAssemblyRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            int tier = buffer.readVarInt();
            long computeCost = buffer.readVarLong();
            long energyCost = buffer.readVarLong();
            ItemStack result = buffer.readItem();
            int size = buffer.readVarInt();
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                entries.add(new Entry(Ingredient.fromNetwork(buffer), buffer.readVarInt(), buffer.readUtf()));
            }
            return new SpaceComputeStationAssemblyRecipe(recipeId, assemblyKind, tier, entries, result, computeCost, energyCost);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, SpaceComputeStationAssemblyRecipe recipe) {
            buffer.writeVarInt(recipe.tier);
            buffer.writeVarLong(recipe.computeCost);
            buffer.writeVarLong(recipe.energyCost);
            buffer.writeItem(recipe.result);
            buffer.writeVarInt(recipe.entries.size());
            for (Entry entry : recipe.entries) {
                entry.ingredient().toNetwork(buffer);
                buffer.writeVarInt(entry.count());
                buffer.writeUtf(entry.group());
            }
        }
    }
}
