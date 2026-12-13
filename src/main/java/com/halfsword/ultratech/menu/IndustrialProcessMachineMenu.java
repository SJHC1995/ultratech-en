package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.content.IndustrialProcessMachine;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.items.SlotItemHandler;

public class IndustrialProcessMachineMenu extends BaseMachineContainer {
    private static final int MACHINE_SLOT_COUNT = IndustrialProcessMachineBlockEntity.SLOT_COUNT;
    private final IndustrialProcessMachineBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;
    private final boolean primitiveKiln;
    private final ContainerData electrolyzerData;

    public IndustrialProcessMachineMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData),
                new SimpleContainerData(IndustrialProcessMachineBlockEntity.DATA_COUNT));
    }

    public IndustrialProcessMachineMenu(int containerId, Inventory playerInventory, IndustrialProcessMachineBlockEntity blockEntity) {
        this(containerId, playerInventory, blockEntity, blockEntity.getData());
    }

    private IndustrialProcessMachineMenu(int containerId, Inventory playerInventory,
                                         IndustrialProcessMachineBlockEntity blockEntity, ContainerData data) {
        super(ModMenuTypes.INDUSTRIAL_PROCESS_MACHINE.get(), containerId, data);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        this.primitiveKiln = "primitive_kiln".equals(blockEntity.getMachine().id());
        this.electrolyzerData = isWaterElectrolyzer()
                ? level.isClientSide ? new SimpleContainerData(ElectrolyzerMenuData.SIZE)
                    : ElectrolyzerMenuData.server(blockEntity, data)
                : null;
        if (electrolyzerData != null) addDataSlots(electrolyzerData);
        addMachineSlots();
        if (isWaterElectrolyzer()) {
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 9; column++) {
                    addSlot(new Slot(playerInventory, column + row * 9 + 9,
                            WaterElectrolyzerLayout.INVENTORY_X + column * 18,
                            WaterElectrolyzerLayout.INVENTORY_Y + row * 18));
                }
            }
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column,
                        WaterElectrolyzerLayout.INVENTORY_X + column * 18,
                        WaterElectrolyzerLayout.HOTBAR_Y));
            }
        } else {
            addStandardPlayerInventory(playerInventory);
        }
    }

    private static IndustrialProcessMachineBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof IndustrialProcessMachineBlockEntity processMachine) {
            return processMachine;
        }
        throw new IllegalStateException("Industrial process machine block entity was missing on client menu open");
    }

    private void addMachineSlots() {
        if (isWaterElectrolyzer()) {
            for (int slot = 0; slot < 3; slot++) {
                addSlot(new SlotItemHandler(blockEntity.getItemHandler(), slot,
                        WaterElectrolyzerLayout.inputX(slot), WaterElectrolyzerLayout.BUFFER_Y));
            }
            for (int slot = 0; slot < 3; slot++) {
                addSlot(new SlotItemHandler(blockEntity.getItemHandler(), slot + 3,
                        WaterElectrolyzerLayout.outputX(slot), WaterElectrolyzerLayout.BUFFER_Y) {
                    @Override public boolean mayPlace(ItemStack stack) { return false; }
                });
            }
            return;
        }
        if (primitiveKiln) {
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 0, 43, 16));
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 1, 67, 16));
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 2, 56, 52));
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 3, 116, 34) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 4, -1000, -1000) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 5, -1000, -1000) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            return;
        }
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 0, 30, 26));
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 1, 30, 48));
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 2, 30, 70));
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 3, 122, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 4, 122, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), 5, 122, 70) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copiedStack = ItemStack.EMPTY;
        Slot sourceSlot = slots.get(index);
        if (sourceSlot.hasItem()) {
            ItemStack sourceStack = sourceSlot.getItem();
            copiedStack = sourceStack.copy();
            if (index < MACHINE_SLOT_COUNT) {
                if (!moveItemStackTo(sourceStack, MACHINE_SLOT_COUNT, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (primitiveKiln && ForgeHooks.getBurnTime(sourceStack, RecipeType.SMELTING) > 0) {
                if (!moveItemStackTo(sourceStack, IndustrialProcessMachineBlockEntity.KILN_FUEL_SLOT,
                        IndustrialProcessMachineBlockEntity.KILN_FUEL_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(sourceStack, IndustrialProcessMachineBlockEntity.INPUT_START,
                    IndustrialProcessMachineBlockEntity.INPUT_START + IndustrialProcessMachineBlockEntity.INPUT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
            if (sourceStack.isEmpty()) {
                sourceSlot.set(ItemStack.EMPTY);
            } else {
                sourceSlot.setChanged();
            }
        }
        return copiedStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return ModBlocks.INDUSTRIAL_PROCESS_MACHINES.values().stream().anyMatch(block ->
                stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, block.get()));
    }

    public IndustrialProcessMachine machine() {
        return blockEntity.getMachine();
    }

    public boolean isWaterElectrolyzer() { return "water_electrolyzer".equals(machine().id()); }

    public net.minecraftforge.fluids.FluidStack electrolyzerTank(int tank) {
        return electrolyzerData == null ? net.minecraftforge.fluids.FluidStack.EMPTY
                : ElectrolyzerMenuData.fluid(electrolyzerData, tank);
    }

    public int electrolyzerTankCapacity(int tank) {
        return electrolyzerData == null ? 0 : ElectrolyzerMenuData.capacity(electrolyzerData, tank);
    }

    public int electrolyzerEnergy() {
        return electrolyzerData == null ? energy() : ElectrolyzerMenuData.integer(electrolyzerData, 0);
    }

    public int electrolyzerEnergyCapacity() {
        return electrolyzerData == null ? maxEnergy() : ElectrolyzerMenuData.integer(electrolyzerData, 2);
    }

    public java.util.Optional<com.halfsword.ultratech.recipe.IndustrialProcessRecipe> electrolyzerRecipe() {
        return level.getRecipeManager().byKey(com.halfsword.ultratech.UltraTech.id(
                        "industrial_process/electrochemistry/water_electrolysis"))
                .filter(recipe -> recipe instanceof com.halfsword.ultratech.recipe.IndustrialProcessRecipe)
                .map(recipe -> (com.halfsword.ultratech.recipe.IndustrialProcessRecipe) recipe)
                .filter(recipe -> recipe.machine().equals(machine().id()));
    }

    public int inputFluidScaled(int width) {
        return data.get(5) == 0 ? 0 : data.get(4) * width / data.get(5);
    }

    public int outputFluidScaled(int width) {
        return data.get(7) == 0 ? 0 : data.get(6) * width / data.get(7);
    }

    public int energy() {
        return data.get(2);
    }

    public int maxEnergy() {
        return data.get(3);
    }

    public int inputFluid() {
        return data.get(4);
    }

    public int inputCapacity() {
        return data.get(5);
    }

    public int outputFluid() {
        return data.get(6);
    }

    public int outputCapacity() {
        return data.get(7);
    }

    public int energyPerTick() {
        return data.get(8);
    }

    public int kilnBurnScaled(int height) {
        return data.get(10) == 0 ? 0 : data.get(9) * height / data.get(10);
    }

    public boolean isPrimitiveKiln() {
        return primitiveKiln;
    }

    public int machineStatusPrimary() {
        return data.get(11);
    }

    public int machineStatusSecondary() {
        return data.get(12);
    }

    public boolean integrationInputAvailable() {
        return data.get(13) > 0;
    }

    public boolean integrationOutputBlocked() {
        return data.get(14) > 0;
    }
}
