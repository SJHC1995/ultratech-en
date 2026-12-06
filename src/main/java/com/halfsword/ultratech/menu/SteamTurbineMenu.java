package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.SteamTurbineBlockEntity;
import com.halfsword.ultratech.content.SteamTurbineTier;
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

public class SteamTurbineMenu extends BaseMachineContainer {
    private final SteamTurbineBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public SteamTurbineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(14));
    }

    public SteamTurbineMenu(int containerId, Inventory playerInventory, SteamTurbineBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getTurbineData());
    }

    private SteamTurbineMenu(int containerId, Inventory playerInventory, SteamTurbineBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.STEAM_TURBINE.get(), containerId, data);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addStandardPlayerInventory(playerInventory);
    }

    private static SteamTurbineBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof SteamTurbineBlockEntity turbine) {
            return turbine;
        }
        throw new IllegalStateException("Steam turbine block entity was missing on client menu open");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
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
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player,
                blockEntity.tier() == SteamTurbineTier.HIGH_PRESSURE ? ModBlocks.HIGH_PRESSURE_STEAM_TURBINE.get() : ModBlocks.LOW_PRESSURE_STEAM_TURBINE.get());
    }

    public int steam() { return data.get(0); }
    public int maxSteam() { return data.get(1); }
    public int outputMilliSu() { return data.get(2); }
    public int deliveredMilliSu() { return data.get(3); }
    public int maintenancePercent() { return data.get(4); }
    public boolean connected() { return data.get(5) != 0; }
    public boolean idling() { return data.get(6) != 0; }
    public boolean missingSteam() { return data.get(7) != 0; }
    public int steamPerTick() { return data.get(8); }
    public int outputScaleMilliSu() { return Math.max(1, data.get(9)); }
    public int tier() { return data.get(10); }
    public int rpm() { return data.get(11); }
    public int pressureKpa() { return data.get(12); }
    public int bladeTemperature() { return data.get(13); }

    public int steamScaled(int height) {
        return maxSteam() == 0 ? 0 : steam() * height / maxSteam();
    }

    public int outputScaled(int width) {
        return Math.min(width, outputMilliSu() * width / outputScaleMilliSu());
    }
}
