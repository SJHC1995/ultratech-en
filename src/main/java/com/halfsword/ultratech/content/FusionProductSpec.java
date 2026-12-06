package com.halfsword.ultratech.content;

import java.util.List;

/**
 * A single, data-driven fusion product.  {@code ingredients} stores verified
 * resource locations only; products which need a third-party add-on not
 * present in the verified dependency ledger are represented by their required
 * mod list and are not silently substituted.
 */
public record FusionProductSpec(
        String id,
        FusionProductCategory category,
        FusionFacility facility,
        int stage,
        String researchId,
        String englishName,
        String chineseName,
        String purpose,
        List<String> requiredMods,
        List<String> ingredients
) {
    public FusionProductSpec {
        requiredMods = List.copyOf(requiredMods);
        ingredients = List.copyOf(ingredients);
    }
}
