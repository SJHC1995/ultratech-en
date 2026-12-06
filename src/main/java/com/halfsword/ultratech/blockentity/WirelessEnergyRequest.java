package com.halfsword.ultratech.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Objects;
import java.util.UUID;

public record WirelessEnergyRequest(UUID owner, String terminalId, long requestedFe, long acceptedFe, long gameTime) {
    public WirelessEnergyRequest {
        requestedFe = Math.max(0L, requestedFe);
        acceptedFe = Math.max(0L, Math.min(requestedFe, acceptedFe));
    }

    public static String terminalId(ResourceKey<Level> dimension, BlockPos pos) {
        Objects.requireNonNull(dimension, "dimension");
        Objects.requireNonNull(pos, "pos");
        return dimension.location() + "@" + pos.asLong();
    }
}
