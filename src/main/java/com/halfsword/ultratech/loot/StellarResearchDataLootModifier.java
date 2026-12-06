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

public class StellarResearchDataLootModifier extends LootModifier {
    public static final Codec<StellarResearchDataLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance)
                    .and(Codec.FLOAT.fieldOf("chance").forGetter(modifier -> modifier.chance))
                    .apply(instance, StellarResearchDataLootModifier::new));

    private static final Set<ResourceLocation> STELLAR_RUIN_LOOT_TABLES = Set.of(
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/end_city_treasure"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/ancient_city"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/bastion_treasure"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "chests/stronghold_library")
    );

    private final float chance;

    public StellarResearchDataLootModifier(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = Mth.clamp(chance, 0.0F, 1.0F);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();
        if (STELLAR_RUIN_LOOT_TABLES.contains(context.getQueriedLootTableId()) && random.nextFloat() <= chance) {
            generatedLoot.add(new ItemStack(ModItems.STELLAR_RUIN_DATA.get()));
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return ModLootModifiers.STELLAR_RESEARCH_DATA.get();
    }
}
