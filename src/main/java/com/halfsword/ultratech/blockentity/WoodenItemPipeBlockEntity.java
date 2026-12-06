package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

public class WoodenItemPipeBlockEntity extends BlockEntity implements SideModeBlockEntity {
    private int transferCooldown;
    private final int[] sideModes = new int[Direction.values().length];

    public WoodenItemPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WOODEN_ITEM_PIPE.get(), pos, state);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WoodenItemPipeBlockEntity pipe) {
        if (pipe.transferCooldown > 0) {
            pipe.transferCooldown--;
            return;
        }
        pipe.transferCooldown = 20;
        pipe.transferOneItem(level, pos);
    }

    private void transferOneItem(Level level, BlockPos pos) {
        for (Direction from : Direction.values()) {
            if (!canSideInput(from)) {
                continue;
            }
            BlockEntity sourceEntity = level.getBlockEntity(pos.relative(from));
            if (sourceEntity == null) {
                continue;
            }
            IItemHandler source = sourceEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, from.getOpposite()).orElse(null);
            if (source == null) {
                continue;
            }
            for (Direction to : Direction.values()) {
                if (to == from) {
                    continue;
                }
                if (!canSideOutput(to)) {
                    continue;
                }
                BlockEntity targetEntity = level.getBlockEntity(pos.relative(to));
                if (targetEntity == null) {
                    continue;
                }
                IItemHandler target = targetEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, to.getOpposite()).orElse(null);
                if (target != null && moveOne(source, target)) {
                    setChanged(level, pos, getBlockState());
                    return;
                }
            }
        }
    }

    private boolean moveOne(IItemHandler source, IItemHandler target) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack simulatedExtract = source.extractItem(sourceSlot, 1, true);
            if (simulatedExtract.isEmpty()) {
                continue;
            }
            ItemStack remaining = insert(target, simulatedExtract.copy(), true);
            if (remaining.isEmpty()) {
                ItemStack extracted = source.extractItem(sourceSlot, 1, false);
                insert(target, extracted, false);
                return true;
            }
        }
        return false;
    }

    private ItemStack insert(IItemHandler target, ItemStack stack, boolean simulate) {
        ItemStack remaining = stack;
        for (int slot = 0; slot < target.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = target.insertItem(slot, remaining, simulate);
        }
        return remaining;
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        sideModes[direction.ordinal()] = SideModeBlockEntity.clampMode(mode);
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("transfer_cooldown", transferCooldown);
        tag.putIntArray("side_modes", sideModes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        transferCooldown = tag.getInt("transfer_cooldown");
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = SideModeBlockEntity.clampMode(modes[i]);
            }
        }
    }
}
