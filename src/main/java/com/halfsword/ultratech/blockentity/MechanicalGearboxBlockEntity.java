package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.IStrainEnergyStorage;
import com.halfsword.ultratech.block.MechanicalGearboxBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.item.GearGroupItem;
import com.halfsword.ultratech.menu.MechanicalGearboxMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class MechanicalGearboxBlockEntity extends StageMachineBlockEntity implements MenuProvider, MaintainableMachine, SideModeBlockEntity {
    public static final int GEAR_GROUP_SLOT = 0;
    public static final int MODE_DISABLED = 0;
    public static final int MODE_INPUT = 1;
    public static final int MODE_OUTPUT = 2;
    public static final int MODE_BOTH = 3;
    private static final int DATA_COUNT = 20;
    private static final int MAX_INPUT_CHANNELS = Direction.values().length;
    private static final int GEAR_WEAR_THRESHOLD = 20_000;

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof GearGroupItem;
        }
    };
    private final SideStrainEndpoint[] sideEndpoints = new SideStrainEndpoint[Direction.values().length];
    private final Map<Direction, LazyOptional<IStrainEnergyStorage>> sideCaps = new EnumMap<>(Direction.class);
    private final int[] sideModes = new int[Direction.values().length];
    private LazyOptional<IItemHandler> lazyItem = LazyOptional.empty();

    private int ratioSteps = 15; // 0.25 + 15 * 0.05 = 1.00
    private int maintenanceMilli = 100_000;
    private int gearWearProgress;
    private int pendingInputMilliSu;
    private int pendingInputMask;
    private int tickInputMilliSu;
    private int tickOutputMilliSu;
    private int tickPushedMilliSu;
    private int efficiencyPermille = 950;
    private int inputSources;
    private int outputTargets;
    private boolean connected;
    private boolean idling;
    private boolean missingGearGroup;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> ratioHundredths();
                case 1 -> tickInputMilliSu;
                case 2 -> tickOutputMilliSu;
                case 3 -> tickPushedMilliSu;
                case 4 -> efficiencyPermille;
                case 5 -> inputSources;
                case 6 -> outputTargets;
                case 7 -> maintenancePercent();
                case 8 -> connected ? 1 : 0;
                case 9 -> idling ? 1 : 0;
                case 10, 11, 12, 13, 14, 15 -> sideModes[index - 10];
                case 16 -> gearDurabilityRemaining();
                case 17 -> gearDurabilityMax();
                case 18 -> missingGearGroup ? 1 : 0;
                case 19 -> installedGearMaxRatioHundredths();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                setRatioHundredths(value);
            } else if (index >= 10 && index <= 15) {
                sideModes[index - 10] = clampMode(value);
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public MechanicalGearboxBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        super(ModBlockEntities.MECHANICAL_GEARBOX.get(), pos, state, machine);
        for (Direction direction : Direction.values()) {
            sideModes[direction.ordinal()] = MODE_BOTH;
            sideEndpoints[direction.ordinal()] = new SideStrainEndpoint(direction);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MechanicalGearboxBlockEntity gearbox) {
        gearbox.tickServer(level, pos, state);
    }

    private void tickServer(Level level, BlockPos pos, BlockState state) {
        decayGearboxMaintenance();
        clampRatioToInstalledGearGroup();

        tickInputMilliSu = pendingInputMilliSu;
        inputSources = Integer.bitCount(pendingInputMask);
        pendingInputMilliSu = 0;
        pendingInputMask = 0;

        double ratio = gearRatio();
        missingGearGroup = tickInputMilliSu > 0 && !hasUsableGearGroup();
        double baseEfficiency = UltraTechConfig.GEARBOX_BASE_EFFICIENCY.get()
                - UltraTechConfig.GEARBOX_RATIO_EFFICIENCY_PENALTY.get() * Math.abs(ratio - 1.0D);
        baseEfficiency = Math.max(0.0D, Math.min(1.0D, baseEfficiency));
        if (UltraTechConfig.ENABLE_MAINTENANCE.get() && maintenancePercent() < 50) {
            baseEfficiency *= Math.max(0.0D, maintenancePercent() / 50.0D);
        }
        efficiencyPermille = (int) Math.round(baseEfficiency * 1000.0D);
        tickOutputMilliSu = tickInputMilliSu <= 0 || missingGearGroup ? 0 : (int) Math.round(tickInputMilliSu * ratio * baseEfficiency);
        damageGearGroupIfWorking(level, tickOutputMilliSu);
        tickPushedMilliSu = pushOutput(level, pos, tickOutputMilliSu);
        connected = tickPushedMilliSu > 0;
        idling = missingGearGroup || (tickOutputMilliSu > 0 && tickPushedMilliSu < tickOutputMilliSu);

        boolean active = tickOutputMilliSu > 0;
        if (state.hasProperty(MechanicalGearboxBlock.ACTIVE) && state.getValue(MechanicalGearboxBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(MechanicalGearboxBlock.ACTIVE, active), 3);
        }
        setChanged(level, pos, state);
    }

    private boolean hasUsableGearGroup() {
        ItemStack gearGroup = itemHandler.getStackInSlot(GEAR_GROUP_SLOT);
        return !gearGroup.isEmpty()
                && gearGroup.getItem() instanceof GearGroupItem
                && (!gearGroup.isDamageableItem() || gearGroup.getDamageValue() < gearGroup.getMaxDamage());
    }

    private int installedGearMaxRatioHundredths() {
        ItemStack gearGroup = itemHandler.getStackInSlot(GEAR_GROUP_SLOT);
        if (gearGroup.getItem() instanceof GearGroupItem gearGroupItem) {
            return gearGroupItem.tier().maxRatioHundredths();
        }
        return 0;
    }

    private void clampRatioToInstalledGearGroup() {
        int maxByGear = installedGearMaxRatioHundredths();
        if (maxByGear <= 0) {
            return;
        }
        int current = ratioHundredths();
        if (current > maxByGear) {
            setRatioHundredths(maxByGear);
        }
    }

    private void damageGearGroupIfWorking(Level level, int outputMilliSu) {
        if (outputMilliSu <= 0) {
            return;
        }
        ItemStack gearGroup = itemHandler.getStackInSlot(GEAR_GROUP_SLOT);
        if (gearGroup.isEmpty() || !(gearGroup.getItem() instanceof GearGroupItem)) {
            return;
        }
        int ratioHundredths = Math.max(25, ratioHundredths());
        int outputLoad = Math.max(0, outputMilliSu / 8_000);
        int wear = Math.max(1, ratioHundredths * ratioHundredths / 100 + outputLoad);
        gearWearProgress += wear;
        int damage = gearWearProgress / GEAR_WEAR_THRESHOLD;
        if (damage <= 0) {
            return;
        }
        gearWearProgress %= GEAR_WEAR_THRESHOLD;
        if (gearGroup.isDamageableItem()) {
            int nextDamage = gearGroup.getDamageValue() + damage;
            if (nextDamage >= gearGroup.getMaxDamage()) {
                gearGroup.shrink(1);
                if (!gearGroup.isEmpty()) {
                    gearGroup.setDamageValue(0);
                }
            } else {
                gearGroup.setDamageValue(nextDamage);
            }
        } else {
            gearGroup.shrink(1);
        }
        itemHandler.setStackInSlot(GEAR_GROUP_SLOT, gearGroup);
        setChanged(level, worldPosition, getBlockState());
    }

    private int gearDurabilityRemaining() {
        ItemStack gearGroup = itemHandler.getStackInSlot(GEAR_GROUP_SLOT);
        if (gearGroup.isEmpty() || !gearGroup.isDamageableItem()) {
            return 0;
        }
        return Math.max(0, gearGroup.getMaxDamage() - gearGroup.getDamageValue());
    }

    private int gearDurabilityMax() {
        ItemStack gearGroup = itemHandler.getStackInSlot(GEAR_GROUP_SLOT);
        if (gearGroup.isEmpty() || !gearGroup.isDamageableItem()) {
            return 0;
        }
        return gearGroup.getMaxDamage();
    }

    private int pushOutput(Level level, BlockPos pos, int amount) {
        int remaining = Math.max(0, amount);
        int pushed = 0;
        int targets = 0;
        for (Direction direction : Direction.values()) {
            if (remaining <= 0) {
                break;
            }
            if (!canSideOutput(direction)) {
                continue;
            }
            BlockEntity target = level.getBlockEntity(pos.relative(direction));
            if (target == null) {
                continue;
            }
            int offered = Math.max(1, remaining / Math.max(1, remainingOutputSides(direction)));
            int moved = target.getCapability(CapabilityStrainEnergy.STRAIN, direction.getOpposite())
                    .map(storage -> storage.canReceive() ? storage.receiveStrain(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                pushed += moved;
                remaining -= moved;
                targets++;
            }
        }
        outputTargets = targets;
        return pushed;
    }

    private int remainingOutputSides(Direction current) {
        int count = 0;
        boolean started = false;
        for (Direction direction : Direction.values()) {
            if (direction == current) {
                started = true;
            }
            if (started && canSideOutput(direction)) {
                count++;
            }
        }
        return Math.max(1, count);
    }

    @Override
    public int getSideMode(Direction direction) {
        return sideModes[direction.ordinal()];
    }

    @Override
    public void setSideMode(Direction direction, int mode) {
        sideModes[direction.ordinal()] = SideModeBlockEntity.clampMode(mode);
        setChanged();
    }

    @Override
    public boolean canSideInput(Direction side) {
        int mode = sideModes[side.ordinal()];
        return mode == MODE_INPUT || mode == MODE_BOTH;
    }

    @Override
    public boolean canSideOutput(Direction side) {
        int mode = sideModes[side.ordinal()];
        return mode == MODE_OUTPUT || mode == MODE_BOTH;
    }

    public void handleMenuButton(int buttonId) {
        if (buttonId == 0) {
            adjustGearRatio(-1);
        } else if (buttonId == 1) {
            adjustGearRatio(1);
        } else if (buttonId == 2) {
            setGearRatio(1.0D);
        } else if (buttonId >= 10 && buttonId < 16) {
            cycleSideMode(Direction.values()[buttonId - 10]);
        }
    }

    public void adjustGearRatio(int steps) {
        int min = ratioToSteps(UltraTechConfig.GEARBOX_RATIO_MIN.get());
        int max = ratioToSteps(effectiveMaxGearRatio());
        ratioSteps = Math.max(min, Math.min(max, ratioSteps + steps));
        setChanged();
    }

    private void setGearRatio(double ratio) {
        int min = ratioToSteps(UltraTechConfig.GEARBOX_RATIO_MIN.get());
        int max = ratioToSteps(effectiveMaxGearRatio());
        ratioSteps = Math.max(min, Math.min(max, ratioToSteps(ratio)));
        setChanged();
    }

    private double effectiveMaxGearRatio() {
        int maxByGear = installedGearMaxRatioHundredths();
        double configured = UltraTechConfig.GEARBOX_RATIO_MAX.get();
        if (maxByGear <= 0) {
            return configured;
        }
        return Math.min(configured, maxByGear / 100.0D);
    }

    private void setRatioHundredths(int hundredths) {
        setGearRatio(hundredths / 100.0D);
    }

    public double gearRatio() {
        return 0.25D + ratioSteps * UltraTechConfig.GEARBOX_RATIO_STEP.get();
    }

    private int ratioHundredths() {
        return (int) Math.round(gearRatio() * 100.0D);
    }

    private int ratioToSteps(double ratio) {
        return (int) Math.round((ratio - 0.25D) / UltraTechConfig.GEARBOX_RATIO_STEP.get());
    }

    private void cycleSideMode(Direction direction) {
        sideModes[direction.ordinal()] = switch (sideModes[direction.ordinal()]) {
            case MODE_BOTH -> MODE_INPUT;
            case MODE_INPUT -> MODE_OUTPUT;
            case MODE_OUTPUT -> MODE_DISABLED;
            default -> MODE_BOTH;
        };
        setChanged();
    }

    private static int clampMode(int value) {
        return Math.max(MODE_DISABLED, Math.min(MODE_BOTH, value));
    }

    private void decayGearboxMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.GEARBOX_MAINTENANCE_DECAY_PER_TICK.get() * 1000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        maintenanceMilli = Math.min(100_000, maintenanceMilli + WrenchItem.repairPercent(stack, UltraTechConfig.GEARBOX_WRENCH_REPAIR_PER_USE.get()) * 1000);
        WrenchItem.damageOne(stack, player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1000));
    }

    public ContainerData getGearboxData() {
        return data;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public int getCurrentOutputMilliSu() {
        return tickOutputMilliSu;
    }

    public int getCurrentInputMilliSu() {
        return tickInputMilliSu;
    }

    public int getCurrentPushedMilliSu() {
        return tickPushedMilliSu;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.mechanical_gearbox");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MechanicalGearboxMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyItem = LazyOptional.of(() -> itemHandler);
        for (Direction direction : Direction.values()) {
            sideCaps.put(direction, LazyOptional.of(() -> sideEndpoints[direction.ordinal()]));
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyItem.invalidate();
        sideCaps.values().forEach(LazyOptional::invalidate);
        sideCaps.clear();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return lazyItem.cast();
        }
        if (capability == CapabilityStrainEnergy.STRAIN) {
            Direction actualSide = side == null ? Direction.NORTH : side;
            return sideCaps.computeIfAbsent(actualSide, direction -> LazyOptional.of(() -> sideEndpoints[direction.ordinal()])).cast();
        }
        return LazyOptional.empty();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("items", itemHandler.serializeNBT());
        tag.putInt("ratio_steps", ratioSteps);
        tag.putInt("maintenance_milli", maintenanceMilli);
        tag.putInt("gear_wear_progress", gearWearProgress);
        int[] modes = new int[sideModes.length];
        System.arraycopy(sideModes, 0, modes, 0, sideModes.length);
        tag.putIntArray("side_modes", modes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("items")) {
            itemHandler.deserializeNBT(tag.getCompound("items"));
        }
        if (tag.contains("ratio_steps")) {
            ratioSteps = tag.getInt("ratio_steps");
        }
        if (tag.contains("maintenance_milli")) {
            maintenanceMilli = tag.getInt("maintenance_milli");
        }
        if (tag.contains("gear_wear_progress")) {
            gearWearProgress = tag.getInt("gear_wear_progress");
        }
        if (tag.contains("side_modes")) {
            int[] modes = tag.getIntArray("side_modes");
            for (int i = 0; i < Math.min(sideModes.length, modes.length); i++) {
                sideModes[i] = clampMode(modes[i]);
            }
        }
    }

    private class SideStrainEndpoint implements IStrainEnergyStorage {
        private final Direction side;

        private SideStrainEndpoint(Direction side) {
            this.side = side;
        }

        @Override
        public int receiveStrain(int maxReceive, boolean simulate) {
            if (!canSideInput(side) || maxReceive <= 0) {
                return 0;
            }
            int bit = 1 << side.ordinal();
            if ((pendingInputMask & bit) == 0 && Integer.bitCount(pendingInputMask) >= MAX_INPUT_CHANNELS) {
                return 0;
            }
            int accepted = Math.min(maxReceive, UltraTechConfig.GEARBOX_MAX_INPUT_PER_SIDE_MILLI_SU.get());
            if (!simulate) {
                pendingInputMilliSu = Math.min(Integer.MAX_VALUE / 2, pendingInputMilliSu + accepted);
                pendingInputMask |= bit;
            }
            return accepted;
        }

        @Override
        public int extractStrain(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getStrainStored() {
            return 0;
        }

        @Override
        public int getMaxStrainStored() {
            return 0;
        }

        @Override
        public boolean canReceive() {
            return canSideInput(side);
        }

        @Override
        public boolean canExtract() {
            return false;
        }
    }
}

