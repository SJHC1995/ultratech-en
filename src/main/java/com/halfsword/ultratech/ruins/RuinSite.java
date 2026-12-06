package com.halfsword.ultratech.ruins;

import net.minecraft.core.BlockPos;

public record RuinSite(RuinPlanet planet, int regionX, int regionZ, int slot, int x, int y, int z,
                       int variant, boolean underground) {
    public String id() {
        return planet.id() + ":" + regionX + ":" + regionZ + ":" + slot;
    }

    public BlockPos center() {
        return new BlockPos(x, y, z);
    }

    public RuinSite withY(int surfaceY) {
        return new RuinSite(planet, regionX, regionZ, slot, x, surfaceY, z, variant, underground);
    }
}
