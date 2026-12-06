package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.blueprint.ModBlueprintRecipes;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class AutomationFacilityBlockEntity extends BlockEntity {
    private String blueprintId = "";
    private UUID owner;
    private int constructionTicks;
    private int constructionTotal;

    public AutomationFacilityBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTOMATION_FACILITY.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AutomationFacilityBlockEntity facility) {
        if (facility.constructionTicks > 0) {
            facility.constructionTicks--;
            facility.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    public void beginConstruction(String id, UUID owner, int ticks) {
        blueprintId = id;
        this.owner = owner;
        constructionTotal = Math.max(1, ticks);
        constructionTicks = constructionTotal;
        setChanged();
    }

    public boolean isOperational() {
        return !blueprintId.isBlank() && constructionTicks <= 0 && ModBlueprintRecipes.byId(blueprintId).isPresent();
    }

    public int progressPercent() {
        return constructionTotal <= 0 ? 100 : Math.min(100, Math.max(0, (constructionTotal - constructionTicks) * 100 / constructionTotal));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("blueprint_id", blueprintId);
        tag.putInt("construction_ticks", constructionTicks);
        tag.putInt("construction_total", constructionTotal);
        if (owner != null) tag.putUUID("owner", owner);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        blueprintId = tag.getString("blueprint_id");
        constructionTicks = tag.getInt("construction_ticks");
        constructionTotal = tag.getInt("construction_total");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
