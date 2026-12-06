package com.halfsword.ultratech.loot;

import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModLootModifiers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@SuppressWarnings({"deprecation", "removal"})

public class KnowledgeBookFragmentLootModifier extends LootModifier {
    public static final Codec<KnowledgeBookFragmentLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance)
                    .and(Codec.FLOAT.fieldOf("chance").forGetter(modifier -> modifier.chance))
                    .apply(instance, KnowledgeBookFragmentLootModifier::new));

    private static final Set<ResourceLocation> RUIN_LOOT_TABLES = Set.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/abandoned_mineshaft"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/ancient_city"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/desert_pyramid"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/jungle_temple"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/ruined_portal"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/simple_dungeon"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/stronghold_corridor"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/underwater_ruin_big"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/underwater_ruin_small"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/woodland_mansion")
    );

    private final float chance;

    public KnowledgeBookFragmentLootModifier(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = Mth.clamp(chance, 0.0F, 1.0F);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ResourceLocation lootTable = context.getQueriedLootTableId();
        RandomSource random = context.getRandom();
        if (!RUIN_LOOT_TABLES.contains(lootTable) || random.nextFloat() > chance) {
            return generatedLoot;
        }
        int stage = Mth.nextInt(random, 1, 4);
        generatedLoot.add(new ItemStack(ModItems.knowledgeBookFragment(stage, Mth.nextInt(random, 1, 8)).get()));
        if (random.nextFloat() < 0.18F) {
            generatedLoot.add(new ItemStack(ModItems.knowledgeBookFragment(Mth.nextInt(random, 1, 4), Mth.nextInt(random, 1, 8)).get()));
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return ModLootModifiers.KNOWLEDGE_BOOK_FRAGMENTS.get();
    }
}
