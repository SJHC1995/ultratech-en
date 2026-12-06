package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.CosmicMegamachineBlockEntity;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public final class CosmicMegamachineMenu extends BaseMachineContainer {
    private final CosmicMegamachineBlockEntity machine;
    private final Level level;
    private final ContainerData data;

    public CosmicMegamachineMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, getMachine(inventory, buffer), new SimpleContainerData(15));
    }

    public CosmicMegamachineMenu(int id, Inventory inventory, CosmicMegamachineBlockEntity machine) {
        this(id, inventory, machine, machine.data());
    }

    private CosmicMegamachineMenu(int id, Inventory inventory, CosmicMegamachineBlockEntity machine, ContainerData data) {
        super(ModMenuTypes.COSMIC_MEGAMACHINE.get(), id, data);
        this.machine = machine;
        this.level = inventory.player.level();
        this.data = data;
        for (int slot = 0; slot < 6; slot++) {
            addSlot(new SlotItemHandler(machine.inventory(), slot, 16 + (slot % 3) * 18, 28 + (slot / 3) * 18));
        }
        for (int slot = CosmicMegamachineBlockEntity.OUTPUT_START;
             slot < CosmicMegamachineBlockEntity.OUTPUT_START + 4; slot++) {
            addSlot(new SlotItemHandler(machine.inventory(), slot,
                    136 + ((slot - CosmicMegamachineBlockEntity.OUTPUT_START) % 2) * 18,
                    28 + ((slot - CosmicMegamachineBlockEntity.OUTPUT_START) / 2) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        addStandardPlayerInventory(inventory);
    }

    private static CosmicMegamachineBlockEntity getMachine(Inventory inventory, FriendlyByteBuf buffer) {
        BlockEntity entity = inventory.player.level().getBlockEntity(buffer.readBlockPos());
        if (entity instanceof CosmicMegamachineBlockEntity machine) return machine;
        throw new IllegalStateException("Cosmic megamachine was missing when opening its menu");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, machine.getBlockPos()), player, machine.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 10) {
            if (!moveItemStackTo(stack, 10, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 6, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }

    public BlockPos machinePos() { return machine.getBlockPos(); }
    @Override public int progressScaled(int width) { return data.get(1) == 0 ? 0 : data.get(0) * width / data.get(1); }
    @Override public int progressPercent() { return data.get(1) == 0 ? 0 : data.get(0) * 100 / data.get(1); }
    @Override public int energyScaled(int width) { return data.get(3) == 0 ? 0 : data.get(2) * width / data.get(3); }
    @Override public int storedEnergy() { return data.get(2); }
    @Override public int energyCapacity() { return data.get(3); }
    public int kindOrdinal() { return data.get(4); }
    public int status() { return data.get(5); }
    public boolean formed() { return data.get(6) != 0; }
    public int metric() { return data.get(7); }
    public int outputRate() { return data.get(8); }
    public int selectedInterval() { return data.get(9); }
    public int inputCount() { return data.get(10); }
    public int outputCount() { return data.get(11); }
    public int shellProgress() { return data.get(12); }
    public int requiredShellBlocks() { return data.get(13); }
    public int requiredVents() { return data.get(14); }
}
