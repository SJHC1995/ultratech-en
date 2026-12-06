package com.halfsword.ultratech.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

/**
 * Persisted reservation state for AE2 pattern requests. The contract stores
 * only identifiers and counts so it remains valid in Core mode and across
 * optional-mod removal.
 */
public final class ProductionContract {
    public enum State {
        RESERVED,
        DISPATCHING,
        AWAITING_RETURN,
        COMPLETE,
        CANCELLED,
        FAILED,
        RECOVERY
    }

    private final UUID id;
    private final String teamKey;
    private final String recipeId;
    private final BlockPos machinePos;
    private final int contractTier;
    private final long createdGameTime;
    private long expiryGameTime;
    private State state;
    private String status;

    public ProductionContract(UUID id, String teamKey, String recipeId, BlockPos machinePos, int contractTier,
                              long createdGameTime, long expiryGameTime, State state, String status) {
        this.id = id;
        this.teamKey = teamKey == null ? "" : teamKey;
        this.recipeId = recipeId == null ? "" : recipeId;
        this.machinePos = machinePos == null ? BlockPos.ZERO : machinePos;
        this.contractTier = Math.max(0, Math.min(2, contractTier));
        this.createdGameTime = Math.max(0L, createdGameTime);
        this.expiryGameTime = Math.max(this.createdGameTime, expiryGameTime);
        this.state = state == null ? State.RESERVED : state;
        this.status = status == null ? "" : status;
    }

    public static ProductionContract reserve(String teamKey, String recipeId, BlockPos machinePos, int tier,
                                             long gameTime, long timeoutTicks) {
        return new ProductionContract(UUID.randomUUID(), teamKey, recipeId, machinePos, tier, gameTime,
                gameTime + Math.max(20L, timeoutTicks), State.RESERVED, "waiting_for_material");
    }

    public UUID id() { return id; }
    public String teamKey() { return teamKey; }
    public String recipeId() { return recipeId; }
    public BlockPos machinePos() { return machinePos; }
    public int contractTier() { return contractTier; }
    public State state() { return state; }
    public String status() { return status; }
    public boolean terminal() {
        return state == State.COMPLETE || state == State.CANCELLED || state == State.FAILED || state == State.RECOVERY;
    }

    public void transition(State next, String nextStatus, long gameTime, long timeoutTicks) {
        if (terminal()) return;
        state = next == null ? state : next;
        status = nextStatus == null ? "" : nextStatus;
        expiryGameTime = Math.max(gameTime, gameTime + Math.max(20L, timeoutTicks));
    }

    public void expireIfNecessary(long gameTime) {
        if (!terminal() && gameTime > expiryGameTime) {
            state = State.RECOVERY;
            status = "restart_or_network_timeout";
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("id", id);
        tag.putString("team", teamKey);
        tag.putString("recipe", recipeId);
        tag.putLong("machine_pos", machinePos.asLong());
        tag.putInt("tier", contractTier);
        tag.putLong("created", createdGameTime);
        tag.putLong("expires", expiryGameTime);
        tag.putString("state", state.name());
        tag.putString("status", status);
        return tag;
    }

    public static ProductionContract load(CompoundTag tag) {
        State state;
        try {
            state = State.valueOf(tag.getString("state"));
        } catch (IllegalArgumentException ignored) {
            state = State.RECOVERY;
        }
        return new ProductionContract(
                tag.hasUUID("id") ? tag.getUUID("id") : UUID.randomUUID(),
                tag.getString("team"), tag.getString("recipe"), BlockPos.of(tag.getLong("machine_pos")),
                tag.getInt("tier"), tag.getLong("created"), tag.getLong("expires"), state, tag.getString("status"));
    }
}
