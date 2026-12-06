package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.loot.AnimalFatLootModifier;
import com.halfsword.ultratech.loot.KnowledgeBookFragmentLootModifier;
import com.halfsword.ultratech.loot.StellarResearchDataLootModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, UltraTech.MODID);

    public static final RegistryObject<Codec<AnimalFatLootModifier>> ANIMAL_FAT =
            LOOT_MODIFIER_SERIALIZERS.register("animal_fat", () -> AnimalFatLootModifier.CODEC);

    public static final RegistryObject<Codec<KnowledgeBookFragmentLootModifier>> KNOWLEDGE_BOOK_FRAGMENTS =
            LOOT_MODIFIER_SERIALIZERS.register("knowledge_book_fragments", () -> KnowledgeBookFragmentLootModifier.CODEC);

    public static final RegistryObject<Codec<StellarResearchDataLootModifier>> STELLAR_RESEARCH_DATA =
            LOOT_MODIFIER_SERIALIZERS.register("stellar_research_data", () -> StellarResearchDataLootModifier.CODEC);

    public static void register(IEventBus eventBus) {
        LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
