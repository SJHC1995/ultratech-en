package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.MechanicalGearboxBlockEntity;
import com.halfsword.ultratech.item.GearGroupItem;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class MechanicalGearboxMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = 1;
    private final MechanicalGearboxBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public MechanicalGearboxMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(20));
    }

    public MechanicalGearboxMenu(int containerId, Inventory playerInventory, MechanicalGearboxBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getGearboxData());
    }

    private MechanicalGearboxMenu(int containerId, Inventory playerInventory, MechanicalGearboxBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.MECHANICAL_GEARBOX.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), MechanicalGearboxBlockEntity.GEAR_GROUP_SLOT, 162, 49) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof GearGroupItem;
            }
        });
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
        addDataSlots(data);
    }

    private static MechanicalGearboxBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof MechanicalGearboxBlockEntity gearbox) {
            return gearbox;
        }
        throw new IllegalStateException("Mechanical gearbox block entity was missing on client menu open");
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 116 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 174));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof GearGroupItem) {
            if (!moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(net.minecraft.world.inventory.ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player,
                ModBlocks.STAGE_MACHINES.get("mechanical_gearbox").get());
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        blockEntity.handleMenuButton(id);
        return true;
    }

    public int gearRatioHundredths() { return data.get(0); }
    public int inputMilliSu() { return data.get(1); }
    public int outputMilliSu() { return data.get(2); }
    public int pushedMilliSu() { return data.get(3); }
    public int efficiencyPermille() { return data.get(4); }
    public int inputSources() { return data.get(5); }
    public int outputTargets() { return data.get(6); }
    public int maintenancePercent() { return data.get(7); }
    public boolean connected() { return data.get(8) != 0; }
    public boolean idling() { return data.get(9) != 0; }
    public int sideMode(int ordinal) { return data.get(10 + ordinal); }
    public int gearDurability() { return data.get(16); }
    public int gearMaxDurability() { return data.get(17); }
    public boolean missingGearGroup() { return data.get(18) != 0; }
    public int gearMaxRatioHundredths() { return data.get(19); }

    public int inputScaled(int width) {
        return Math.min(width, inputMilliSu() * width / 64_000);
    }

    public int outputScaled(int width) {
        return Math.min(width, outputMilliSu() * width / 256_000);
    }

    public int pushedScaled(int width) {
        return Math.min(width, pushedMilliSu() * width / 256_000);
    }

    public int efficiencyScaled(int width) {
        return efficiencyPermille() * width / 1000;
    }

    public int ratioScaled(int width) {
        int min = 25;
        int max = gearMaxRatioHundredths() > 0 ? Math.min(400, gearMaxRatioHundredths()) : 400;
        return Math.max(0, Math.min(width, (gearRatioHundredths() - min) * width / (max - min)));
    }
}
