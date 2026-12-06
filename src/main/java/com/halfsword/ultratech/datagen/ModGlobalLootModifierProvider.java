package com.halfsword.ultratech.datagen;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.loot.AnimalFatLootModifier;
import com.halfsword.ultratech.loot.KnowledgeBookFragmentLootModifier;
import com.halfsword.ultratech.loot.StellarResearchDataLootModifier;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output) {
        super(output, UltraTech.MODID);
    }

    @Override
    protected void start() {
        animalFat("cow", 0.85F, 1, 3);
        animalFat("pig", 0.80F, 1, 3);
        animalFat("sheep", 0.70F, 1, 2);
        animalFat("goat", 0.65F, 1, 2);
        animalFat("hoglin", 1.0F, 2, 5);
        animalFat("chicken", 0.35F, 1, 1);
        animalFat("rabbit", 0.30F, 1, 1);
        add("knowledge_book_fragments_from_ruins", new KnowledgeBookFragmentLootModifier(new LootItemCondition[0], 0.42F));
        add("stellar_research_data_from_ruins", new StellarResearchDataLootModifier(new LootItemCondition[0], 0.32F));
    }

    private void animalFat(String entityName, float chance, int minCount, int maxCount) {
        add("animal_fat_from_" + entityName, new AnimalFatLootModifier(
                new LootItemCondition[]{
                        LootTableIdCondition.builder(ResourceLocation.fromNamespaceAndPath("minecraft", "entities/" + entityName)).build()
                },
                chance,
                minCount,
                maxCount
        ));
    }
}
