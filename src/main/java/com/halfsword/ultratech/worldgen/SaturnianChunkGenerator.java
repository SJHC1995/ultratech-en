package com.halfsword.ultratech.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeSource;

/**
 * Saturn is an orbital observation dimension.  The generator deliberately
 * returns an empty volume; its cloud bands and ring system are client-side sky effects.
 */
public class SaturnianChunkGenerator extends SpaceChunkGenerator {
    public static final Codec<SaturnianChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                            BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource))
                    .apply(instance, SaturnianChunkGenerator::new));

    public SaturnianChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }
}
