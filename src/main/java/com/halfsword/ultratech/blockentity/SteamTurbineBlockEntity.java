package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.block.SteamTurbineBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.SteamTurbineTier;
import com.halfsword.ultratech.item.WrenchItem;
import com.halfsword.ultratech.menu.SteamTurbineMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SteamTurbineBlockEntity extends StageMachineBlockEntity implements MenuProvider, MaintainableMachine {
    private SteamTurbineTier tier;
    private final FluidTank steamTank;
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();

    private int realtimeOutputMilliSu;
    private int deliveredMilliSu;
    private int maintenanceMilli = 100_000;
    private boolean connected;
    private boolean idling;
    private boolean missingSteam;
    private int rpm;
    private int steamPressureKpa;
    private int bladeTemperature;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> steamTank.getFluidAmount();
                case 1 -> steamTank.getCapacity();
                case 2 -> realtimeOutputMilliSu;
                case 3 -> deliveredMilliSu;
                case 4 -> maintenancePercent();
                case 5 -> connected ? 1 : 0;
                case 6 -> idling ? 1 : 0;
                case 7 -> missingSteam ? 1 : 0;
                case 8 -> tier.steamPerTick();
                case 9 -> Math.max(1, tier.outputMilliSu());
                case 10 -> tier.tier();
                case 11 -> rpm;
                case 12 -> steamPressureKpa;
                case 13 -> bladeTemperature;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 14;
        }
    };

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state, SteamTurbineTier tier) {
        super(ModBlockEntities.STEAM_TURBINE.get(), pos, state, com.halfsword.ultratech.content.StageMachine.MACHINES.get(0));
        this.tier = tier;
        this.steamTank = new FluidTank(tier.tankCapacity(), stack -> tier.isRequiredSteam(stack.getFluid())) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SteamTurbineBlockEntity turbine) {
        turbine.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        resolveTier(state);
        decayMaintenance();

        int availableSteam = steamTank.getFluidAmount();
        int requestedSteam = tier.steamPerTick();
        int nominalPressure = tier == SteamTurbineTier.HIGH_PRESSURE ? 1_600 : 800;
        steamPressureKpa = steamTank.getCapacity() <= 0 ? 0
                : availableSteam * nominalPressure / steamTank.getCapacity();
        missingSteam = availableSteam <= 0;
        boolean canRun = !missingSteam && maintenancePercent() >= 20;
        realtimeOutputMilliSu = 0;

        if (canRun) {
            int consumed = steamTank.drain(Math.min(requestedSteam, availableSteam), IFluidHandler.FluidAction.EXECUTE).getAmount();
            double steamRatio = Math.min(1.0D, consumed / (double) requestedSteam);
            double multiplier = UltraTechConfig.ENABLE_MAINTENANCE.get() && maintenancePercent() < 50 ? 0.65D : 1.0D;
            realtimeOutputMilliSu = Math.max(0, (int) Math.round(tier.outputMilliSu() * steamRatio * multiplier));
        }
        rpm = Math.max(0, realtimeOutputMilliSu * 3_600 / Math.max(1, tier.outputMilliSu()));
        int targetBladeTemperature = realtimeOutputMilliSu > 0 ? 280 + rpm / 5 : 30;
        bladeTemperature += (targetBladeTemperature - bladeTemperature) / (realtimeOutputMilliSu > 0 ? 6 : 10);
        bladeTemperature = Math.max(30, Math.min(1_200, bladeTemperature));

        strainOutput.setOutputMilliSu(realtimeOutputMilliSu);
        RealtimeStrainOutputHelper.Result result = RealtimeStrainOutputHelper.push(level, pos, realtimeOutputMilliSu);
        deliveredMilliSu = result.deliveredMilliSu();
        connected = result.connected();
        idling = realtimeOutputMilliSu > 0 && result.discardedMilliSu() > 0;

        if (state.hasProperty(SteamTurbineBlock.ACTIVE)) {
            BlockState newState = state.setValue(SteamTurbineBlock.ACTIVE, realtimeOutputMilliSu > 0);
            if (newState != state) {
                level.setBlock(pos, newState, 3);
            }
        }
        setChanged(level, pos, state);
    }

    private void resolveTier(BlockState state) {
        if (state.getBlock() instanceof SteamTurbineBlock block) {
            tier = block.tier();
        }
    }

    @Override
    protected void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.MAINTENANCE_DECAY_PER_TICK.get() * 900.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        maintenanceMilli = Math.min(100_000, maintenanceMilli
                + WrenchItem.repairPercent(player.getItemInHand(hand), UltraTechConfig.WRENCH_REPAIR_PER_USE.get()) * 1000);
        WrenchItem.damageOne(player.getItemInHand(hand), player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1000));
    }

    public ContainerData getTurbineData() {
        return data;
    }

    public IFluidHandler getFluidHandler() {
        return steamTank;
    }

    public SteamTurbineTier tier() {
        return tier;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(tier.containerKey());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SteamTurbineMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyFluid = LazyOptional.of(() -> steamTank);
        lazyStrain = LazyOptional.of(() -> strainOutput);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyFluid.invalidate();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return lazyFluid.cast();
        }
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("turbine_tier", tier.name());
        tag.put("steam", steamTank.writeToNBT(new CompoundTag()));
        tag.putInt("maintenance_milli", maintenanceMilli);
        tag.putInt("rpm", rpm);
        tag.putInt("steam_pressure_kpa", steamPressureKpa);
        tag.putInt("blade_temperature", bladeTemperature);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("turbine_tier")) {
            try {
                tier = SteamTurbineTier.valueOf(tag.getString("turbine_tier"));
            } catch (IllegalArgumentException ignored) {
                tier = SteamTurbineTier.LOW_PRESSURE;
            }
        }
        if (tag.contains("steam")) {
            steamTank.readFromNBT(tag.getCompound("steam"));
        }
        if (tag.contains("maintenance_milli")) {
            maintenanceMilli = tag.getInt("maintenance_milli");
        }
        rpm = tag.getInt("rpm");
        steamPressureKpa = tag.getInt("steam_pressure_kpa");
        bladeTemperature = Math.max(30, tag.getInt("blade_temperature"));
    }
}
