package com.halfsword.ultratech.loot;

import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.registry.ModLootModifiers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

public class AnimalFatLootModifier extends LootModifier {
    public static final Codec<AnimalFatLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance).and(instance.group(
                    Codec.FLOAT.fieldOf("chance").forGetter(modifier -> modifier.chance),
                    Codec.INT.fieldOf("min_count").forGetter(modifier -> modifier.minCount),
                    Codec.INT.fieldOf("max_count").forGetter(modifier -> modifier.maxCount)
            )).apply(instance, AnimalFatLootModifier::new));

    private final float chance;
    private final int minCount;
    private final int maxCount;

    public AnimalFatLootModifier(LootItemCondition[] conditions, float chance, int minCount, int maxCount) {
        super(conditions);
        this.chance = Mth.clamp(chance, 0.0F, 1.0F);
        this.minCount = Math.max(0, Math.min(minCount, maxCount));
        this.maxCount = Math.max(this.minCount, maxCount);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();
        if (maxCount > 0 && random.nextFloat() <= chance) {
            int count = Mth.nextInt(random, minCount, maxCount);
            if (count > 0) {
                generatedLoot.add(new ItemStack(ModItems.ANIMAL_FAT.get(), count));
            }
        }

        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return ModLootModifiers.ANIMAL_FAT.get();
    }
}
