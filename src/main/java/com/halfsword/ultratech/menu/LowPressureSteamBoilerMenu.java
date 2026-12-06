package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.LowPressureSteamBoilerBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import com.halfsword.ultratech.util.FluidContainerTransferHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public class LowPressureSteamBoilerMenu extends AbstractContainerMenu {
    private final LowPressureSteamBoilerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public LowPressureSteamBoilerMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(20));
    }

    public LowPressureSteamBoilerMenu(int containerId, Inventory playerInventory, LowPressureSteamBoilerBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getBoilerData());
    }

    private LowPressureSteamBoilerMenu(int containerId, Inventory playerInventory, LowPressureSteamBoilerBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.LOW_PRESSURE_STEAM_BOILER.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), LowPressureSteamBoilerBlockEntity.FUEL_SLOT, 145, 68));
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static LowPressureSteamBoilerBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof LowPressureSteamBoilerBlockEntity boiler) {
            return boiler;
        }
        throw new IllegalStateException("Low pressure steam boiler block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 92 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 150));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack source = slot.getItem();
        ItemStack copy = source.copy();
        int machineEnd = 1;
        int inventoryEnd = machineEnd + 27;
        if (index < machineEnd) {
            if (!moveItemStackTo(source, machineEnd, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (ForgeHooks.getBurnTime(source, RecipeType.SMELTING) > 0) {
            if (!moveItemStackTo(source, LowPressureSteamBoilerBlockEntity.FUEL_SLOT, LowPressureSteamBoilerBlockEntity.FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < inventoryEnd) {
            if (!moveItemStackTo(source, inventoryEnd, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, machineEnd, inventoryEnd, false)) {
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
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player,
                ModBlocks.STAGE_MACHINES.get("low_pressure_boiler").get());
    }

    public int water() { return data.get(0); }
    public int maxWater() { return data.get(1); }
    public int fuelCount() { return data.get(2); }
    public int burnTime() { return data.get(3); }
    public int maxBurnTime() { return data.get(4); }
    public int temperatureCenti() { return data.get(5); }
    public int steamProduced() { return data.get(6); }
    public int steam() { return data.get(7); }
    public int maintenancePercent() { return data.get(8); }
    public int maxSteam() { return data.get(9); }
    public boolean idling() { return data.get(10) != 0; }
    public boolean preheating() { return data.get(11) != 0; }
    public boolean missingWater() { return data.get(12) != 0; }
    public boolean missingFuel() { return data.get(13) != 0; }
    public int preheatPercent() { return data.get(14); }
    public int waterPerTick() { return data.get(15); }
    public int waterPullPerTick() { return data.get(16); }
    public int maxTempCenti() { return data.get(17); }
    public int workTempCenti() { return data.get(18); }
    public int steamOutputScale() { return Math.max(1, data.get(19)); }

    public int waterScaled(int height) {
        return maxWater() == 0 ? 0 : water() * height / maxWater();
    }

    public int fuelScaled(int width) {
        return maxBurnTime() == 0 ? 0 : burnTime() * width / maxBurnTime();
    }

    public int tempScaled(int width) {
        return Math.max(0, Math.min(width, (temperatureCenti() - 2_000) * width / Math.max(1, maxTempCenti() - 2_000)));
    }

    public int steamScaled(int height) {
        return maxSteam() == 0 ? 0 : steam() * height / maxSteam();
    }

    public int outputScaled(int width) {
        return Math.min(width, steamProduced() * width / steamOutputScale());
    }
}
