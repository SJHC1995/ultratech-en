package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.content.IndustrialIntegrationLink;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Data generator builder for material-recovery and closed-loop process recipes.
 */
public final class IndustrialLoopRecipeBuilder {
    private final Consumer<net.minecraft.data.recipes.FinishedRecipe> consumer;
    private final ResourceLocation id;
    private final List<ItemInput> itemInputs = new ArrayList<>();
    private final List<FluidInput> fluidInputs = new ArrayList<>();
    private final List<LoopOutput> byproducts = new ArrayList<>();
    @Nullable
    private LoopOutput output;
    @Nullable
    private CatalystInput catalyst;
    @Nullable
    private ItemLike unlockItem;
    private int energyCost;
    private int processingTime = 160;
    private String loopCondition = "";
    @Nullable
    private IndustrialIntegrationLink.Link integrationLink;

    private IndustrialLoopRecipeBuilder(Consumer<net.minecraft.data.recipes.FinishedRecipe> consumer, ResourceLocation id) {
        this.consumer = consumer;
        this.id = id;
    }

    public static IndustrialLoopRecipeBuilder loop(Consumer<net.minecraft.data.recipes.FinishedRecipe> consumer, String path) {
        return new IndustrialLoopRecipeBuilder(consumer, UltraTech.id(path));
    }

    public IndustrialLoopRecipeBuilder input(ItemLike item) {
        return input(item, 1);
    }

    public IndustrialLoopRecipeBuilder input(ItemLike item, int count) {
        itemInputs.add(new ItemInput(Ingredient.of(item), Math.max(1, count)));
        if (unlockItem == null) {
            unlockItem = item;
        }
        return this;
    }

    public IndustrialLoopRecipeBuilder fluidInput(String fluidId, int amount) {
        fluidInputs.add(new FluidInput(location(fluidId), Math.max(1, amount)));
        return this;
    }

    public IndustrialLoopRecipeBuilder output(ItemLike item) {
        return output(item, 1);
    }

    public IndustrialLoopRecipeBuilder output(ItemLike item, int count) {
        return output(LoopOutput.item(new ItemStack(item, Math.max(1, count))));
    }

    public IndustrialLoopRecipeBuilder fluidOutput(String fluidId, int amount) {
        return output(LoopOutput.fluid(new FluidInput(location(fluidId), Math.max(1, amount))));
    }

    public IndustrialLoopRecipeBuilder byproduct(ItemLike item) {
        return byproduct(item, 1);
    }

    public IndustrialLoopRecipeBuilder byproduct(ItemLike item, int count) {
        byproducts.add(LoopOutput.item(new ItemStack(item, Math.max(1, count))));
        return this;
    }

    public IndustrialLoopRecipeBuilder fluidByproduct(String fluidId, int amount) {
        byproducts.add(LoopOutput.fluid(new FluidInput(location(fluidId), Math.max(1, amount))));
        return this;
    }

    public IndustrialLoopRecipeBuilder catalyst(ItemLike item, boolean consumed) {
        return catalyst(item, 1, consumed);
    }

    public IndustrialLoopRecipeBuilder catalyst(ItemLike item, int count, boolean consumed) {
        catalyst = new CatalystInput(Ingredient.of(item), Math.max(1, count), consumed);
        if (unlockItem == null) {
            unlockItem = item;
        }
        return this;
    }

    public IndustrialLoopRecipeBuilder unlockedBy(ItemLike item) {
        unlockItem = item;
        return this;
    }

    public IndustrialLoopRecipeBuilder energyCost(int energyCost) {
        this.energyCost = Math.max(0, energyCost);
        return this;
    }

    public IndustrialLoopRecipeBuilder processingTime(int processingTime) {
        this.processingTime = Math.max(1, processingTime);
        return this;
    }

    public IndustrialLoopRecipeBuilder loopCondition(String translationKey) {
        loopCondition = translationKey;
        return this;
    }

    public IndustrialLoopRecipeBuilder integration(IndustrialIntegrationLink.Link link) {
        integrationLink = link;
        return this;
    }

    public void save() {
        if (output == null) {
            throw new IllegalStateException("Industrial loop recipe " + id + " is missing its primary output.");
        }
        if (unlockItem == null) {
            throw new IllegalStateException("Industrial loop recipe " + id + " requires an item unlock condition.");
        }
        consumer.accept(new IndustrialLoopFinishedRecipe(id, itemInputs, fluidInputs, output, byproducts,
                energyCost, processingTime, loopCondition, catalyst, unlockItem.asItem(), integrationLink));
    }

    private IndustrialLoopRecipeBuilder output(LoopOutput value) {
        if (output != null) {
            throw new IllegalStateException("Industrial loop recipe " + id + " already has a primary output.");
        }
        output = value;
        return this;
    }

    private static ResourceLocation location(String id) {
        int separator = id.indexOf(':');
        return separator >= 0
                ? ResourceLocation.fromNamespaceAndPath(id.substring(0, separator), id.substring(separator + 1))
                : UltraTech.id(id);
    }

    record ItemInput(Ingredient ingredient, int count) {
    }

    record FluidInput(ResourceLocation fluid, int amount) {
    }

    record LoopOutput(@Nullable ItemStack item, @Nullable FluidInput fluid) {
        LoopOutput {
            if ((item == null) == (fluid == null)) {
                throw new IllegalArgumentException("Loop outputs must contain exactly one item or fluid.");
            }
        }

        static LoopOutput item(ItemStack stack) {
            return new LoopOutput(stack.copy(), null);
        }

        static LoopOutput fluid(FluidInput fluid) {
            return new LoopOutput(null, fluid);
        }

        boolean isItem() {
            return item != null;
        }
    }

    record CatalystInput(Ingredient ingredient, int count, boolean consumed) {
    }
}
