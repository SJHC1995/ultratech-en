package com.halfsword.ultratech.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

/** Logical binding only; actual AE2 API calls stay behind an optional bridge. */
public record IndustrialNetworkBinding(UUID networkId, String controllerId, BlockPos controllerPos, int tier) {
    public IndustrialNetworkBinding {
        controllerId = controllerId == null ? "" : controllerId;
        tier = Math.max(0, Math.min(2, tier));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("network_id", networkId);
        tag.putString("controller_id", controllerId);
        tag.putLong("controller_pos", controllerPos.asLong());
        tag.putInt("tier", tier);
        return tag;
    }

    public static IndustrialNetworkBinding load(CompoundTag tag) {
        return new IndustrialNetworkBinding(
                tag.hasUUID("network_id") ? tag.getUUID("network_id") : UUID.randomUUID(),
                tag.getString("controller_id"),
                BlockPos.of(tag.getLong("controller_pos")),
                tag.getInt("tier"));
    }
}
