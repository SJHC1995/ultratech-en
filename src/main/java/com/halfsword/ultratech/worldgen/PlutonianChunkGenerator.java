package com.halfsword.ultratech.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class PlutonianChunkGenerator extends OuterPlanetChunkGenerator {
    public static final Codec<PlutonianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource),
                            Codec.LONG.optionalFieldOf("salt", 0L).forGetter(generator -> generator.salt))
                    .apply(instance, PlutonianChunkGenerator::new));

    public PlutonianChunkGenerator(BiomeSource biomeSource, long salt) {
        super(biomeSource, salt, Profile.PLUTO);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }
}
