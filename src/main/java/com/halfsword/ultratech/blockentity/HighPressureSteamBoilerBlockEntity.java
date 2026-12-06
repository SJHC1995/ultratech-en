package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.block.HighPressureSteamBoilerBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.menu.HighPressureSteamBoilerMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HighPressureSteamBoilerBlockEntity extends StageMachineBlockEntity implements MenuProvider, MaintainableMachine {
    public static final int FUEL_SLOT = 0;
    private static final int WATER_CAPACITY = 8_000;
    private static final int STEAM_CAPACITY = 6_000;
    private static final int STEAM_PER_TICK = 24;
    private static final int AMBIENT_TEMP_CENTI = 2_000;
    private static final int WORK_TEMP_CENTI = 20_000;
    private static final int MAX_TEMP_CENTI = 24_000;

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return getBurnTime(stack) > 0;
        }
    };
    private final FluidTank waterTank = new FluidTank(WATER_CAPACITY, HighPressureSteamBoilerBlockEntity::isBoilerWater);
    private final FluidTank steamTank = new FluidTank(STEAM_CAPACITY, HighPressureSteamBoilerBlockEntity::isHighPressureSteam);
    private final IFluidHandler fluidHandler = new BoilerFluidHandler();
    private LazyOptional<IItemHandler> lazyItem = LazyOptional.empty();
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();

    private int burnTime;
    private int maxBurnTime;
    private int temperatureCenti = AMBIENT_TEMP_CENTI;
    private int pressurePermille;
    private int steamProduced;
    private int maintenanceMilli = 100_000;
    private boolean idling;
    private boolean preheating;
    private boolean missingWater;
    private boolean missingFuel;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> waterTank.getFluidAmount();
                case 1 -> waterTank.getCapacity();
                case 2 -> itemHandler.getStackInSlot(FUEL_SLOT).getCount();
                case 3 -> burnTime;
                case 4 -> maxBurnTime;
                case 5 -> temperatureCenti;
                case 6 -> pressurePermille / 10;
                case 7 -> steamProduced;
                case 8 -> steamTank.getFluidAmount();
                case 9 -> maintenancePercent();
                case 10 -> steamTank.getCapacity();
                case 11 -> idling ? 1 : 0;
                case 12 -> preheating ? 1 : 0;
                case 13 -> missingWater ? 1 : 0;
                case 14 -> missingFuel ? 1 : 0;
                case 15 -> preheatPercent();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 3) {
                burnTime = value;
            }
        }

        @Override
        public int getCount() {
            return 16;
        }
    };

    public HighPressureSteamBoilerBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        super(ModBlockEntities.HIGH_PRESSURE_STEAM_BOILER.get(), pos, state, machine);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HighPressureSteamBoilerBlockEntity boiler) {
        boiler.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        decayMaintenance();
        pullWater(level, pos);

        missingFuel = burnTime <= 0 && !consumeFuel();
        missingWater = waterTank.getFluidAmount() < UltraTechConfig.HIGH_PRESSURE_BOILER_WATER_PER_TICK.get();
        boolean steamFull = steamTank.getFluidAmount() >= steamTank.getCapacity();
        boolean canHeat = burnTime > 0 && !missingWater && !steamFull && maintenancePercent() >= 30;

        if (canHeat) {
            burnTime--;
            waterTank.drain(UltraTechConfig.HIGH_PRESSURE_BOILER_WATER_PER_TICK.get(), IFluidHandler.FluidAction.EXECUTE);
            double configuredRise = UltraTechConfig.HIGH_PRESSURE_BOILER_TEMP_RISE_PER_TICK.get();
            double preheatRise = (WORK_TEMP_CENTI - AMBIENT_TEMP_CENTI) / 100.0D
                    / Math.max(1, UltraTechConfig.HIGH_PRESSURE_BOILER_PREHEAT_TICKS.get());
            temperatureCenti = Math.min(MAX_TEMP_CENTI, temperatureCenti + (int) Math.round(Math.max(configuredRise, preheatRise) * 100.0D));
        } else {
            temperatureCenti = Math.max(AMBIENT_TEMP_CENTI, temperatureCenti - (int) Math.round(UltraTechConfig.HIGH_PRESSURE_BOILER_TEMP_FALL_PER_TICK.get() * 100.0D));
        }

        updatePressure(canHeat);
        preheating = canHeat && temperatureCenti < WORK_TEMP_CENTI;
        steamProduced = 0;
        if (temperatureCenti >= WORK_TEMP_CENTI && canHeat && pressurePermille >= 200) {
            steamProduced = steamTank.fill(highPressureSteam(STEAM_PER_TICK), IFluidHandler.FluidAction.EXECUTE);
        }
        idling = steamFull;

        boolean active = steamProduced > 0;
        boolean overpressure = pressurePermille >= 900;
        if (state.hasProperty(HighPressureSteamBoilerBlock.ACTIVE)) {
            BlockState newState = state
                    .setValue(HighPressureSteamBoilerBlock.ACTIVE, active)
                    .setValue(HighPressureSteamBoilerBlock.PREHEATING, preheating)
                    .setValue(HighPressureSteamBoilerBlock.OVERPRESSURE, overpressure);
            if (newState != state) {
                level.setBlock(pos, newState, 3);
            }
        }
        setChanged(level, pos, state);
    }

    private void updatePressure(boolean canHeat) {
        int maintenance = maintenancePercent();
        int maxPressure = maintenance < 50 ? 700 : 1000;
        if (canHeat && temperatureCenti >= WORK_TEMP_CENTI && maintenance >= 30) {
            pressurePermille += (int) Math.round(UltraTechConfig.HIGH_PRESSURE_BOILER_PRESSURE_RISE_PER_TICK.get() * 10.0D);
        } else {
            pressurePermille -= (int) Math.round(UltraTechConfig.HIGH_PRESSURE_BOILER_PRESSURE_FALL_PER_TICK.get() * 10.0D);
        }
        pressurePermille = Math.max(0, Math.min(maxPressure, pressurePermille));
    }

    private void pullWater(Level level, BlockPos pos) {
        int space = waterTank.getCapacity() - waterTank.getFluidAmount();
        if (space <= 0) {
            return;
        }
        int amount = Math.min(space, UltraTechConfig.HIGH_PRESSURE_BOILER_WATER_PULL_PER_TICK.get());
        for (Direction direction : Direction.values()) {
            BlockEntity neighbor = level.getBlockEntity(pos.relative(direction));
            if (neighbor == null) {
                continue;
            }
            IFluidHandler handler = neighbor.getCapability(ForgeCapabilities.FLUID_HANDLER, direction.getOpposite()).orElse(null);
            if (handler == null) {
                continue;
            }
            FluidStack drained = handler.drain(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.SIMULATE);
            if (!drained.isEmpty() && drained.getFluid().isSame(Fluids.WATER)) {
                int accepted = waterTank.fill(drained, IFluidHandler.FluidAction.SIMULATE);
                if (accepted > 0) {
                    waterTank.fill(handler.drain(new FluidStack(Fluids.WATER, accepted), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
                    return;
                }
            }
        }
    }

    private boolean consumeFuel() {
        ItemStack fuel = itemHandler.getStackInSlot(FUEL_SLOT);
        int burn = getBurnTime(fuel);
        if (burn <= 0) {
            return false;
        }
        burnTime = Math.max(burn, 1800);
        maxBurnTime = burnTime;
        fuel.shrink(1);
        return true;
    }

    private int getBurnTime(ItemStack stack) {
        return stack.isEmpty() ? 0 : Math.max(0, ForgeHooks.getBurnTime(stack, RecipeType.SMELTING));
    }

    private static boolean isBoilerWater(FluidStack stack) {
        if (stack.getFluid().isSame(Fluids.WATER)) {
            return true;
        }
        ModFluids.FluidSet distilled = ModFluids.FLUID_SETS.get("distilled_water");
        return distilled != null && stack.getFluid().isSame(distilled.source.get());
    }

    private static boolean isHighPressureSteam(FluidStack stack) {
        ModFluids.FluidSet steam = ModFluids.FLUID_SETS.get("high_pressure_steam");
        return steam != null && (stack.getFluid().isSame(steam.source.get()) || stack.getFluid().isSame(steam.flowing.get()));
    }

    private static FluidStack highPressureSteam(int amount) {
        return new FluidStack(ModFluids.FLUID_SETS.get("high_pressure_steam").source.get(), amount);
    }

    private int preheatPercent() {
        return Math.max(0, Math.min(100, (temperatureCenti - AMBIENT_TEMP_CENTI) * 100 / (WORK_TEMP_CENTI - AMBIENT_TEMP_CENTI)));
    }

    @Override
    protected void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.HIGH_PRESSURE_BOILER_MAINTENANCE_DECAY_PER_TICK.get() * 1000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        maintenanceMilli = Math.min(100_000, maintenanceMilli + WrenchItem.repairPercent(stack, 15) * 1000);
        WrenchItem.damageOne(stack, player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1000));
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getBoilerData() {
        return data;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.high_pressure_boiler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new HighPressureSteamBoilerMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItem = LazyOptional.of(() -> itemHandler);
        lazyFluid = LazyOptional.of(() -> fluidHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItem.invalidate();
        lazyFluid.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) return lazyItem.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return lazyFluid.cast();
        return LazyOptional.empty();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", itemHandler.serializeNBT());
        tag.put("water", waterTank.writeToNBT(new CompoundTag()));
        tag.put("steam", steamTank.writeToNBT(new CompoundTag()));
        tag.putInt("burn_time", burnTime);
        tag.putInt("max_burn_time", maxBurnTime);
        tag.putInt("temperature_centi", temperatureCenti);
        tag.putInt("pressure_permille", pressurePermille);
        tag.putInt("maintenance_milli", maintenanceMilli);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) itemHandler.deserializeNBT(tag.getCompound("items"));
        if (tag.contains("water")) waterTank.readFromNBT(tag.getCompound("water"));
        if (tag.contains("steam")) steamTank.readFromNBT(tag.getCompound("steam"));
        burnTime = tag.getInt("burn_time");
        maxBurnTime = tag.getInt("max_burn_time");
        if (tag.contains("temperature_centi")) temperatureCenti = tag.getInt("temperature_centi");
        if (tag.contains("pressure_permille")) pressurePermille = tag.getInt("pressure_permille");
        if (tag.contains("maintenance_milli")) maintenanceMilli = tag.getInt("maintenance_milli");
    }

    private class BoilerFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tank) {
            return tank == 0 ? steamTank.getFluid() : waterTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? steamTank.getCapacity() : waterTank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
            return tank == 1 && isBoilerWater(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isBoilerWater(resource) ? waterTank.fill(resource, action) : 0;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            return isHighPressureSteam(resource) ? steamTank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            return steamTank.drain(maxDrain, action);
        }
    }
}

