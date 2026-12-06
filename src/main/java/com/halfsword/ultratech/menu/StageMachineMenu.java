package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.AbstractElectricMachineBlockEntity;
import com.halfsword.ultratech.blockentity.StageMachineBlockEntity;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.SlotItemHandler;

public class StageMachineMenu extends BaseMachineContainer {
    private final StageMachineBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public StageMachineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(21));
    }

    public StageMachineMenu(int containerId, Inventory playerInventory, StageMachineBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private StageMachineMenu(int containerId, Inventory playerInventory, StageMachineBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.STAGE_MACHINE.get(), containerId, data);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addStandardPlayerInventory(playerInventory);
        addMachineSlots();
    }

    private static StageMachineBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof StageMachineBlockEntity machine) {
            return machine;
        }
        throw new IllegalStateException("Stage machine block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        if (!(blockEntity instanceof AbstractElectricMachineBlockEntity electricMachine)) {
            return;
        }
        addInputGrid(electricMachine.getItemHandler(), 0, Math.min(9, electricMachine.itemSlotCount()));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        if (index < 36) {
            if (!moveItemStackTo(source, 36, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 0, 36, false)) {
            return ItemStack.EMPTY;
        }
        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (button == 1 && clickType == ClickType.PICKUP && FluidContainerTransferHelper.isFluidContainer(getCarried())) {
            boolean transferred = blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER)
                    .map(handler -> FluidContainerTransferHelper.transferCarriedItem(this, player, handler))
                    .orElse(false);
            if (transferred) {
                blockEntity.setChanged();
                return;
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return ModBlocks.STAGE_MACHINES.values().stream().anyMatch(block -> stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, block.get()));
    }

    public int fluidScaled(int width) {
        int max = data.get(8);
        return max == 0 ? 0 : data.get(7) * width / max;
    }

    public int energy() { return data.get(2); }
    public int maxEnergy() { return data.get(3); }
    public int powerRate() { return data.get(4); }
    public int computeRequirement() { return data.get(5); }
    public int stage() { return data.get(6); }
    public int fluid() { return data.get(7); }
    public int maxFluid() { return data.get(8); }
    public int realtimeOutputMilliSu() { return data.get(9); }
    public int deliveredMilliSu() { return data.get(10); }
    public int maintenancePercent() { return data.get(11); }
    public boolean connected() { return data.get(12) != 0; }
    public boolean idling() { return data.get(13) != 0; }
    public int targetType() { return data.get(14); }
    public int environmentPrimary() { return data.get(15); }
    public int environmentSecondary() { return data.get(16); }
    public int environmentTertiary() { return data.get(17); }
    public boolean validInput() { return data.get(14) != 0; }
    public int primaryMetric() { return data.get(15); }
    public int secondaryMetric() { return data.get(16); }
    public int tertiaryMetric() { return data.get(17); }
    public boolean isUniqueGenerator() {
        return switch (getMachine().id()) {
            case "stirling_engine", "piston_combustion_engine", "turbo_combustion_engine",
                    "gas_turbine", "thermoelectric_generator", "dc_converter_station",
                    "ac_substation_tower", "photovoltaic_matrix", "solar_thermal_collector",
                    "fission_reactor", "breeder_reactor", "muon_generator",
                    "molten_salt_reactor", "deuterium_fusion_reactor", "helium_fusion_reactor",
                    "proton_accelerator", "tokamak_ring", "laser_fusion_chamber",
                    "strange_matter_compressor", "degenerate_matter_generator",
                    "antimatter_collector", "casimir_extractor", "singularity_generator",
                    "void_energy_siphon", "cosmic_gate", "nihility_engine", "genesis_core" -> true;
            default -> false;
        };
    }
    public int realtimeOutputScaled(int width) {
        int max = data.get(18);
        return max == 0 ? 0 : Math.min(width, data.get(9) * width / max);
    }
    public int auxiliaryMultiplierBps() { return data.get(19); }
    public int auxiliaryKindOrdinal() { return data.get(20); }
    public StageMachine getMachine() { return blockEntity.getMachine(); }
}
