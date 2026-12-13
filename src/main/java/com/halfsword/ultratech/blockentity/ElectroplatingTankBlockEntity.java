package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.content.IndustrialProcessMachine;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import net.minecraftforge.registries.ForgeRegistries;

/** Visual projection only. The existing process tanks remain the sole inventory. */
public final class ElectroplatingTankBlockEntity extends IndustrialProcessMachineBlockEntity {
    public static final ModelProperty<List<Bath>> BATHS = new ModelProperty<>();
    public static final int STEPS = 16;
    public record Bath(Fluid fluid, int step) {}
    private static final Bath EMPTY = new Bath(Fluids.EMPTY, 0);
    private List<Bath> baths = List.of(EMPTY, EMPTY, EMPTY);
    private volatile ModelData modelData = ModelData.EMPTY;

    ElectroplatingTankBlockEntity(BlockPos pos, BlockState state, IndustrialProcessMachine machine) {
        super(pos, state, machine);
    }

    private Bath sample(int slot) {
        var input = processInputs();
        var stack = input.getFluidInTank(slot);
        if (stack.isEmpty()) return EMPTY;
        int capacity = input.getTankCapacity(slot);
        int step = Math.min(STEPS, (stack.getAmount() * STEPS + capacity - 1) / capacity);
        Bath old = baths.get(slot);
        return old.fluid == stack.getFluid() && old.step == step ? old : new Bath(stack.getFluid(), step);
    }

    void publishLevels() {
        Bath a = sample(0), b = sample(1), c = sample(2);
        if (a == baths.get(0) && b == baths.get(1) && c == baths.get(2)) return;
        baths = List.of(a, b, c);
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < baths.size(); i++) {
            Bath bath = sample(i);
            if (bath.step == 0) continue;
            tag.putString("fluid" + i, ForgeRegistries.FLUIDS.getKey(bath.fluid).toString());
            tag.putInt("level" + i, bath.step);
        }
        // A nonempty tag also transmits the transition back to three empty cells.
        tag.putBoolean("plating", true);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private static Bath read(CompoundTag tag, int slot) {
        int step = tag.getInt("level" + slot);
        if (step < 1 || step > STEPS) return EMPTY;
        var id = ResourceLocation.tryParse(tag.getString("fluid" + slot));
        Fluid fluid = id == null ? null : ForgeRegistries.FLUIDS.getValue(id);
        return fluid == null || fluid == Fluids.EMPTY ? EMPTY : new Bath(fluid, step);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        var next = List.of(read(tag, 0), read(tag, 1), read(tag, 2));
        if (baths.equals(next)) return;
        baths = next;
        modelData = ModelData.builder().with(BATHS, baths).build();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) handleUpdateTag(packet.getTag());
    }

    @Override
    public ModelData getModelData() { return modelData; }
}
