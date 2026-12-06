package com.halfsword.ultratech.blueprint;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.Map;

/**
 * Runtime-only industrial blueprint recipe. These recipes are deliberately
 * hard-coded because blueprint research is a progression system, not a
 * player-editable crafting format.
 */
public record BlueprintRecipe(
        String blueprintId,
        String displayNameKey,
        BlueprintCategory category,
        int unlockStage,
        List<String> prerequisites,
        Map<Item, Integer> requiredItems,
        Map<Fluid, Integer> requiredFluids,
        long requiredFE,
        double requiredCompute,
        int researchTime,
        Item outputBlueprint,
        String facilityOutputKey,
        String facilityConsumptionKey,
        BlueprintLocationRestriction locationRestriction
) {
    public ResourceLocation id() {
        return ResourceLocation.tryParse(blueprintId);
    }

    public int constructionAmount(Item item) {
        return Math.max(1, (int) Math.ceil(requiredItems.getOrDefault(item, 0) * 0.20D));
    }

    public int constructionFluidAmount(Fluid fluid) {
        return Math.max(1, (int) Math.ceil(requiredFluids.getOrDefault(fluid, 0) * 0.20D));
    }
}
