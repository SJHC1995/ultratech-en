package com.halfsword.ultratech.registry;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.worldgen.LunarChunkGenerator;
import com.halfsword.ultratech.worldgen.CeresChunkGenerator;
import com.halfsword.ultratech.worldgen.IonianChunkGenerator;
import com.halfsword.ultratech.worldgen.MartianChunkGenerator;
import com.halfsword.ultratech.worldgen.MercurianChunkGenerator;
import com.halfsword.ultratech.worldgen.NeptunianChunkGenerator;
import com.halfsword.ultratech.worldgen.PlutonianChunkGenerator;
import com.halfsword.ultratech.worldgen.SaturnianChunkGenerator;
import com.halfsword.ultratech.worldgen.SpaceChunkGenerator;
import com.halfsword.ultratech.worldgen.UranianChunkGenerator;
import com.halfsword.ultratech.worldgen.VenusianChunkGenerator;
import com.halfsword.ultratech.worldgen.VestaChunkGenerator;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.RegisterEvent;

public final class ModWorldGen {
    private ModWorldGen() {
    }

    public static void register(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("lunar"), () -> LunarChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("martian"), () -> MartianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("mercurian"), () -> MercurianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("venusian"), () -> VenusianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("ceres"), () -> CeresChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("vesta"), () -> VestaChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("ionian"), () -> IonianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("saturnian"), () -> SaturnianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("uranian"), () -> UranianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("neptunian"), () -> NeptunianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("plutonian"), () -> PlutonianChunkGenerator.CODEC);
        event.register(Registries.CHUNK_GENERATOR, UltraTech.id("space"), () -> SpaceChunkGenerator.CODEC);
    }
}
