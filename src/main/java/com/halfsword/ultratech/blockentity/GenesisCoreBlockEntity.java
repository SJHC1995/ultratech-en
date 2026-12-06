package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.StageResearchPlan;
import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public final class GenesisCoreBlockEntity extends AbstractElectricMachineBlockEntity {
    private static final int INPUT_FE = 6_000;
    private static final int SHARD_LIFETIME = 600;
    private int shardTicks;
    private int constantOffsetBasisPoints;
    private boolean collapsed;
    private UUID authorizedResearcher;

    public GenesisCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENESIS_CORE.get(), pos, state, machine("genesis_core"), 0, stack -> false, 1, true);
    }

    @Override
    protected boolean acceptsItem(int slot, ItemStack stack) {
        return slot == 0 && stack.is(EndgameMachineItemAccess.chemicalCrystal("cosmic_shard"));
    }

    @Override
    protected ElectricTickResult runElectricMachine(Level level, BlockPos pos, BlockState state) {
        if (collapsed) {
            return ElectricTickResult.stopped(constantOffsetBasisPoints, 0, 2);
        }
        if (!hasFinalResearch(level)) {
            return ElectricTickResult.stopped(constantOffsetBasisPoints, 0, 3);
        }
        if (shardTicks <= 0 && itemHandler().getStackInSlot(0).is(EndgameMachineItemAccess.chemicalCrystal("cosmic_shard"))) {
            itemHandler().extractItem(0, 1, false);
            shardTicks = SHARD_LIFETIME;
        }
        boolean powered = shardTicks > 0 && consumeExternalEnergy(level, pos, INPUT_FE);
        if (!powered) {
            constantOffsetBasisPoints = Math.max(0, constantOffsetBasisPoints - 3);
            return ElectricTickResult.stopped(constantOffsetBasisPoints, Math.max(0, 100 - constantOffsetBasisPoints / 10), 0);
        }
        shardTicks--;
        constantOffsetBasisPoints = Math.min(1_000, constantOffsetBasisPoints + 2);
        if (constantOffsetBasisPoints > 500 && level.random.nextFloat() < 0.02F) {
            collapsed = true;
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    10.0F, Level.ExplosionInteraction.BLOCK);
            return ElectricTickResult.stopped(constantOffsetBasisPoints, 0, 2);
        }
        int stability = Math.max(0, 100 - constantOffsetBasisPoints / 10);
        return new ElectricTickResult(true, scaledEndgameOutput(360_000, constantOffsetBasisPoints / 100),
                constantOffsetBasisPoints, stability, 1);
    }

    public void authorize(ServerPlayer player) {
        authorizedResearcher = player.getUUID();
        setChanged();
    }

    private boolean hasFinalResearch(Level level) {
        if (!(level instanceof ServerLevel serverLevel) || authorizedResearcher == null) {
            return false;
        }
        return StageResearchPlan.finalBranchesComplete(
                PlayerResearchSavedData.get(serverLevel.getServer()).getOrCreate(authorizedResearcher));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("genesis_shard_ticks", shardTicks);
        tag.putInt("genesis_constant_offset", constantOffsetBasisPoints);
        tag.putBoolean("genesis_collapsed", collapsed);
        if (authorizedResearcher != null) {
            tag.putUUID("genesis_authorized_researcher", authorizedResearcher);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        shardTicks = Math.max(0, Math.min(SHARD_LIFETIME, tag.getInt("genesis_shard_ticks")));
        constantOffsetBasisPoints = Math.max(0, Math.min(1_000, tag.getInt("genesis_constant_offset")));
        collapsed = tag.getBoolean("genesis_collapsed");
        authorizedResearcher = tag.hasUUID("genesis_authorized_researcher")
                ? tag.getUUID("genesis_authorized_researcher") : null;
    }
}
