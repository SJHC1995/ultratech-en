package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.menu.AtmosphericExtractorMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModFluids;
import com.halfsword.ultratech.world.UltraTechDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AtmosphericExtractorBlockEntity extends BlockEntity implements MenuProvider {
    private static final int CAPACITY_MB = 8_000;
    private static final int BASE_PRODUCTION_MB = 100;
    private static final int SATURN_HYDROGEN_PRODUCTION_MB = 180;
    private static final int CLOUD_BONUS_Y = 200;
    private static final int MAX_CORROSION = 10_000;
    private static final int CLOUD_CORROSION_PER_TICK = 2;

    private final FluidTank tank = new FluidTank(CAPACITY_MB) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return isSupportedOutput(stack);
        }

        @Override
        protected void onContentsChanged() {
            AtmosphericExtractorBlockEntity.this.setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };
    private final IFluidHandler outputOnlyHandler = new OutputOnlyFluidHandler();
    private LazyOptional<IFluidHandler> lazyFluid = LazyOptional.empty();
    private int lastProduction;
    private int corrosion;
    private int status;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> tank.getFluidAmount();
                case 1 -> tank.getCapacity();
                case 2 -> lastProduction;
                case 3 -> corrosion;
                case 4 -> MAX_CORROSION;
                case 5 -> status;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 3) {
                corrosion = MthClamp(value, 0, MAX_CORROSION);
            } else if (index == 5) {
                status = value;
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public AtmosphericExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ATMOSPHERIC_EXTRACTOR.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AtmosphericExtractorBlockEntity extractor) {
        extractor.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        lastProduction = 0;
        if (!level.dimension().equals(UltraTechDimensions.VENUSIAN)
                && !level.dimension().equals(UltraTechDimensions.SATURNIAN)) {
            status = 1;
            setChanged(level, pos, state);
            return;
        }
        if (tank.getFluidAmount() >= tank.getCapacity()) {
            status = 2;
            setChanged(level, pos, state);
            return;
        }
        if (level.dimension().equals(UltraTechDimensions.SATURNIAN)) {
            tickSaturnOrbit(level, pos, state);
            return;
        }
        int produced = pos.getY() > CLOUD_BONUS_Y ? BASE_PRODUCTION_MB * 2 : BASE_PRODUCTION_MB;
        if (corrosion >= MAX_CORROSION) {
            produced = Math.max(10, produced / 4);
            status = 4;
        } else if (pos.getY() > CLOUD_BONUS_Y) {
            corrosion = Math.min(MAX_CORROSION, corrosion + CLOUD_CORROSION_PER_TICK);
            status = 3;
        } else {
            corrosion = Math.max(0, corrosion - 1);
            status = 5;
        }
        ModFluids.FluidSet acid = ModFluids.FLUID_SETS.get("sulfuric_acid");
        if (acid != null) {
            lastProduction = tank.fill(new FluidStack(acid.source.get(), produced), IFluidHandler.FluidAction.EXECUTE);
        }
        setChanged(level, pos, state);
    }

    private void tickSaturnOrbit(Level level, BlockPos pos, BlockState state) {
        ModFluids.FluidSet hydrogen = ModFluids.FLUID_SETS.get("liquid_hydrogen");
        if (hydrogen == null) {
            status = 1;
            setChanged(level, pos, state);
            return;
        }
        corrosion = Math.max(0, corrosion - 1);
        status = 6;
        lastProduction = tank.fill(new FluidStack(hydrogen.source.get(), SATURN_HYDROGEN_PRODUCTION_MB),
                IFluidHandler.FluidAction.EXECUTE);
        setChanged(level, pos, state);
    }

    private static int MthClamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static boolean isSupportedOutput(FluidStack stack) {
        ModFluids.FluidSet acid = ModFluids.FLUID_SETS.get("sulfuric_acid");
        ModFluids.FluidSet hydrogen = ModFluids.FLUID_SETS.get("liquid_hydrogen");
        return !stack.isEmpty()
                && ((acid != null && (stack.getFluid().isSame(acid.source.get()) || stack.getFluid().isSame(acid.flowing.get())))
                || (hydrogen != null && (stack.getFluid().isSame(hydrogen.source.get()) || stack.getFluid().isSame(hydrogen.flowing.get()))));
    }

    public ContainerData getData() {
        return data;
    }

    public FluidStack getFluidStack() {
        return tank.getFluid().copy();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.atmospheric_extractor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AtmosphericExtractorMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyFluid = LazyOptional.of(() -> outputOnlyHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyFluid.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return lazyFluid.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("tank", tank.writeToNBT(new CompoundTag()));
        tag.putInt("last_production", lastProduction);
        tag.putInt("corrosion", corrosion);
        tag.putInt("status", status);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("tank")) {
            tank.readFromNBT(tag.getCompound("tank"));
        }
        lastProduction = tag.getInt("last_production");
        corrosion = tag.getInt("corrosion");
        status = tag.getInt("status");
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            load(tag);
        }
    }

    private class OutputOnlyFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return tank.getTanks();
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int tankIndex) {
            return tank.getFluidInTank(tankIndex);
        }

        @Override
        public int getTankCapacity(int tankIndex) {
            return tank.getTankCapacity(tankIndex);
        }

        @Override
        public boolean isFluidValid(int tankIndex, @NotNull FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public @NotNull FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public @NotNull FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }
}
