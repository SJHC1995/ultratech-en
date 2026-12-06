package com.halfsword.ultratech.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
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
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Describes a process whose output is intended to feed a later step in the
 * same industrial material loop. Machine controllers can consume the exposed
 * item and fluid entries directly while recipe viewers can present the entire
 * loop, including catalyst and recovery information.
 */
@SuppressWarnings({"deprecation", "removal"})
public final class IndustrialLoopRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final List<CountedIngredient> itemInputs;
    private final List<FluidEntry> fluidInputs;
    private final OutputEntry output;
    private final List<OutputEntry> byproducts;
    private final int energyCost;
    private final int processingTime;
    private final String loopCondition;
    @Nullable
    private final Catalyst catalyst;
    private final int unlockStage;
    private final String integrationLinkId;

    public IndustrialLoopRecipe(ResourceLocation id, List<CountedIngredient> itemInputs,
                                List<FluidEntry> fluidInputs, OutputEntry output,
                                List<OutputEntry> byproducts, int energyCost,
                                int processingTime, String loopCondition,
                                @Nullable Catalyst catalyst, int unlockStage,
                                String integrationLinkId) {
        this.id = id;
        this.itemInputs = List.copyOf(itemInputs);
        this.fluidInputs = List.copyOf(fluidInputs);
        this.output = output;
        this.byproducts = List.copyOf(byproducts);
        this.energyCost = Math.max(0, energyCost);
        this.processingTime = Math.max(1, processingTime);
        this.loopCondition = loopCondition == null ? "" : loopCondition;
        this.catalyst = catalyst;
        this.unlockStage = Math.max(0, unlockStage);
        this.integrationLinkId = integrationLinkId == null ? "" : integrationLinkId;
    }

    @Override
    public boolean matches(Container container, Level level) {
        for (CountedIngredient input : itemInputs) {
            if (!contains(container, input.ingredient(), input.count())) {
                return false;
            }
        }
        return catalyst == null || contains(container, catalyst.ingredient(), catalyst.count());
    }

    private static boolean contains(Container container, Ingredient ingredient, int required) {
        int found = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (ingredient.test(stack)) {
                found += stack.getCount();
            }
        }
        return found >= required;
    }

    public List<CountedIngredient> itemInputs() {
        return itemInputs;
    }

    public List<FluidEntry> fluidInputs() {
        return fluidInputs;
    }

    public OutputEntry output() {
        return output;
    }

    public List<OutputEntry> byproducts() {
        return byproducts;
    }

    public int energyCost() {
        return energyCost;
    }

    public int processingTime() {
        return processingTime;
    }

    public String loopCondition() {
        return loopCondition;
    }

    public int unlockStage() {
        return unlockStage;
    }

    public String integrationLinkId() {
        return integrationLinkId;
    }

    public String displayNameKey() {
        return "recipe." + id.getNamespace() + ".industrial_loop." + loopPath() + ".name";
    }

    public String descriptionKey() {
        return "recipe." + id.getNamespace() + ".industrial_loop." + loopPath() + ".description";
    }

    private String loopPath() {
        String path = id.getPath();
        String prefix = "industrial_loops/";
        if (path.startsWith(prefix)) {
            path = path.substring(prefix.length());
        }
        return path.replace('/', '.');
    }

    @Nullable
    public Catalyst catalyst() {
        return catalyst;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return output.itemResult();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return output.itemResult();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        itemInputs.forEach(entry -> ingredients.add(entry.ingredient()));
        if (catalyst != null) {
            ingredients.add(catalyst.ingredient());
        }
        return ingredients;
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
        return ModRecipes.INDUSTRIAL_LOOP_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.INDUSTRIAL_LOOP_TYPE;
    }

    @SuppressWarnings({"deprecation", "removal"})

    public record CountedIngredient(Ingredient ingredient, int count) {
        private static CountedIngredient fromJson(JsonObject json) {
            Ingredient ingredient = json.has("ingredient")
                    ? Ingredient.fromJson(json.get("ingredient"))
                    : Ingredient.fromJson(json);
            return new CountedIngredient(ingredient, Math.max(1, GsonHelper.getAsInt(json, "count", 1)));
        }

        private void toNetwork(FriendlyByteBuf buffer) {
            ingredient.toNetwork(buffer);
            buffer.writeVarInt(count);
        }

        private static CountedIngredient fromNetwork(FriendlyByteBuf buffer) {
            return new CountedIngredient(Ingredient.fromNetwork(buffer), buffer.readVarInt());
        }
    }

    @SuppressWarnings({"deprecation", "removal"})

    public record FluidEntry(ResourceLocation fluidId, int amount) {
        public Fluid fluid() {
            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
            return fluid == null ? Fluids.EMPTY : fluid;
        }

        private static FluidEntry fromJson(JsonObject json) {
            return new FluidEntry(ResourceLocation.parse(GsonHelper.getAsString(json, "fluid")),
                    Math.max(1, GsonHelper.getAsInt(json, "amount", 1)));
        }

        private void toNetwork(FriendlyByteBuf buffer) {
            buffer.writeResourceLocation(fluidId);
            buffer.writeVarInt(amount);
        }

        private static FluidEntry fromNetwork(FriendlyByteBuf buffer) {
            return new FluidEntry(buffer.readResourceLocation(), buffer.readVarInt());
        }
    }

    @SuppressWarnings({"deprecation", "removal"})

    public record OutputEntry(@Nullable ItemStack item, @Nullable FluidEntry fluid) {
        public OutputEntry {
            if ((item == null) == (fluid == null)) {
                throw new IllegalArgumentException("An industrial loop output must contain exactly one item or fluid.");
            }
        }

        public static OutputEntry item(ItemStack stack) {
            return new OutputEntry(stack.copy(), null);
        }

        public static OutputEntry fluid(FluidEntry entry) {
            return new OutputEntry(null, entry);
        }

        public boolean isItem() {
            return item != null;
        }

        public ItemStack itemResult() {
            return item == null ? ItemStack.EMPTY : item.copy();
        }

        private static OutputEntry fromJson(JsonObject json) {
            if (json.has("item")) {
                return item(ShapedRecipe.itemStackFromJson(json));
            }
            if (json.has("fluid")) {
                return fluid(FluidEntry.fromJson(json));
            }
            throw new IllegalArgumentException("Industrial loop output requires either an item or fluid.");
        }

        private void toNetwork(FriendlyByteBuf buffer) {
            buffer.writeBoolean(isItem());
            if (isItem()) {
                buffer.writeItem(item);
            } else {
                fluid.toNetwork(buffer);
            }
        }

        private static OutputEntry fromNetwork(FriendlyByteBuf buffer) {
            return buffer.readBoolean() ? item(buffer.readItem()) : fluid(FluidEntry.fromNetwork(buffer));
        }
    }

    @SuppressWarnings({"deprecation", "removal"})

    public record Catalyst(Ingredient ingredient, int count, boolean consumed) {
        private static Catalyst fromJson(JsonObject json) {
            Ingredient ingredient = json.has("ingredient")
                    ? Ingredient.fromJson(json.get("ingredient"))
                    : Ingredient.fromJson(json);
            return new Catalyst(ingredient, Math.max(1, GsonHelper.getAsInt(json, "count", 1)),
                    GsonHelper.getAsBoolean(json, "consumed", false));
        }

        private void toNetwork(FriendlyByteBuf buffer) {
            ingredient.toNetwork(buffer);
            buffer.writeVarInt(count);
            buffer.writeBoolean(consumed);
        }

        private static Catalyst fromNetwork(FriendlyByteBuf buffer) {
            return new Catalyst(Ingredient.fromNetwork(buffer), buffer.readVarInt(), buffer.readBoolean());
        }
    }

    public static final class Serializer implements RecipeSerializer<IndustrialLoopRecipe> {
        @Override
        public IndustrialLoopRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
            JsonObject inputs = GsonHelper.getAsJsonObject(json, "inputs");
            List<CountedIngredient> itemInputs = countedIngredients(inputs);
            List<FluidEntry> fluidInputs = fluidEntries(inputs);
            OutputEntry output = OutputEntry.fromJson(GsonHelper.getAsJsonObject(json, "output"));
            List<OutputEntry> byproducts = outputEntries(json, "byproducts");
            int energyCost = GsonHelper.getAsInt(json, "energy_cost", 0);
            int processingTime = GsonHelper.getAsInt(json, "processing_time", 160);
            String loopCondition = GsonHelper.getAsString(json, "loop_condition", "");
            Catalyst catalyst = json.has("catalyst") ? Catalyst.fromJson(GsonHelper.getAsJsonObject(json, "catalyst")) : null;
            return new IndustrialLoopRecipe(recipeId, itemInputs, fluidInputs, output, byproducts,
                    energyCost, processingTime, loopCondition, catalyst,
                    GsonHelper.getAsInt(json, "unlock_stage", 0),
                    GsonHelper.getAsString(json, "integration_link", ""));
        }

        private static List<CountedIngredient> countedIngredients(JsonObject inputs) {
            List<CountedIngredient> entries = new ArrayList<>();
            if (!inputs.has("items")) {
                return entries;
            }
            GsonHelper.getAsJsonArray(inputs, "items").forEach(element ->
                    entries.add(CountedIngredient.fromJson(GsonHelper.convertToJsonObject(element, "items"))));
            return entries;
        }

        private static List<FluidEntry> fluidEntries(JsonObject inputs) {
            List<FluidEntry> entries = new ArrayList<>();
            if (!inputs.has("fluids")) {
                return entries;
            }
            GsonHelper.getAsJsonArray(inputs, "fluids").forEach(element ->
                    entries.add(FluidEntry.fromJson(GsonHelper.convertToJsonObject(element, "fluids"))));
            return entries;
        }

        private static List<OutputEntry> outputEntries(JsonObject json, String key) {
            List<OutputEntry> entries = new ArrayList<>();
            if (!json.has(key)) {
                return entries;
            }
            JsonArray array = GsonHelper.getAsJsonArray(json, key);
            array.forEach(element -> entries.add(OutputEntry.fromJson(GsonHelper.convertToJsonObject(element, key))));
            return entries;
        }

        @Override
        public IndustrialLoopRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
            List<CountedIngredient> itemInputs = readCountedIngredients(buffer);
            List<FluidEntry> fluidInputs = readFluidEntries(buffer);
            OutputEntry output = OutputEntry.fromNetwork(buffer);
            int byproductCount = buffer.readVarInt();
            List<OutputEntry> byproducts = new ArrayList<>();
            for (int index = 0; index < byproductCount; index++) {
                byproducts.add(OutputEntry.fromNetwork(buffer));
            }
            int energyCost = buffer.readVarInt();
            int processingTime = buffer.readVarInt();
            String loopCondition = buffer.readUtf();
            Catalyst catalyst = buffer.readBoolean() ? Catalyst.fromNetwork(buffer) : null;
            int unlockStage = buffer.readVarInt();
            String integrationLinkId = buffer.readUtf();
            return new IndustrialLoopRecipe(recipeId, itemInputs, fluidInputs, output, byproducts,
                    energyCost, processingTime, loopCondition, catalyst, unlockStage, integrationLinkId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, IndustrialLoopRecipe recipe) {
            buffer.writeVarInt(recipe.itemInputs.size());
            recipe.itemInputs.forEach(entry -> entry.toNetwork(buffer));
            buffer.writeVarInt(recipe.fluidInputs.size());
            recipe.fluidInputs.forEach(entry -> entry.toNetwork(buffer));
            recipe.output.toNetwork(buffer);
            buffer.writeVarInt(recipe.byproducts.size());
            recipe.byproducts.forEach(entry -> entry.toNetwork(buffer));
            buffer.writeVarInt(recipe.energyCost);
            buffer.writeVarInt(recipe.processingTime);
            buffer.writeUtf(recipe.loopCondition);
            buffer.writeBoolean(recipe.catalyst != null);
            if (recipe.catalyst != null) {
                recipe.catalyst.toNetwork(buffer);
            }
            buffer.writeVarInt(recipe.unlockStage);
            buffer.writeUtf(recipe.integrationLinkId);
        }

        private static List<CountedIngredient> readCountedIngredients(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            List<CountedIngredient> entries = new ArrayList<>();
            for (int index = 0; index < count; index++) {
                entries.add(CountedIngredient.fromNetwork(buffer));
            }
            return entries;
        }

        private static List<FluidEntry> readFluidEntries(FriendlyByteBuf buffer) {
            int count = buffer.readVarInt();
            List<FluidEntry> entries = new ArrayList<>();
            for (int index = 0; index < count; index++) {
                entries.add(FluidEntry.fromNetwork(buffer));
            }
            return entries;
        }
    }
}
