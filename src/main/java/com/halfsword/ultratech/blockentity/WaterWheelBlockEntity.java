package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.block.WoodenAqueductBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.menu.WaterWheelMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WaterWheelBlockEntity extends BlockEntity implements MenuProvider, MaintainableMachine {
    public static final int OUTPUT_BAR_MAX_MILLI_SU = 10_000;
    private static final int DRIVEN_OUTPUT_MILLI_SU = 10_000;
    private static final int WHEEL_RADIUS_BLOCKS = 2;
    private static final int WHEEL_CENTER_Y_OFFSET = 2;
    private static final float ROTATION_DEGREES_PER_TICK = 9.0F;

    private StageMachine machine;
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();
    private int speedLevel;
    private int immersionDepth;
    private int outputMilliSu;
    private int deliveredMilliSu;
    private int maintenanceMilli = 100_000;
    private int targetType;
    private int flowScore;
    private float renderAngle;
    private boolean working;
    private boolean connected;
    private boolean idling;
    @Nullable
    private SpiralAuxiliaryKind auxiliaryKind;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> speedLevel;
                case 1 -> immersionDepth;
                case 2 -> outputMilliSu;
                case 3 -> deliveredMilliSu;
                case 4 -> working ? 1 : 0;
                case 5 -> OUTPUT_BAR_MAX_MILLI_SU;
                case 6 -> maintenancePercent();
                case 7 -> connected ? 1 : 0;
                case 8 -> idling ? 1 : 0;
                case 9 -> targetType;
                case 10 -> flowScore;
                case 11 -> auxiliaryKind == null ? -1 : auxiliaryKind.ordinal();
                case 12 -> auxiliaryKind == null ? 10_000 : auxiliaryKind.outputMultiplierBps();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 13;
        }
    };

    public WaterWheelBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, resolveMachine(state));
    }

    public WaterWheelBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        super(ModBlockEntities.WATER_WHEEL.get(), pos, state);
        this.machine = machine;
    }

    private static StageMachine resolveMachine(BlockState state) {
        if (state.getBlock() instanceof WaterWheelBlock block) {
            return block.machine();
        }
        return StageMachine.MACHINES.stream().filter(machine -> machine.id().equals("water_wheel")).findFirst().orElse(StageMachine.MACHINES.get(1));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterWheelBlockEntity wheel) {
        wheel.machine = resolveMachine(state);
        wheel.auxiliaryKind = SpiralAuxiliarySupport.find(level, pos, wheel.machine.stage());
        WaterWheelBlock.clearOutputSocket(level, pos, state.getValue(WaterWheelBlock.FACING));
        wheel.decayMaintenance();
        int previousFlowScore = wheel.flowScore;
        boolean previousWorking = wheel.working;
        FlowResult flow = wheel.calculateFlow(level, pos, state);
        wheel.flowScore = flow.score();
        wheel.speedLevel = Math.abs(flow.score());
        wheel.immersionDepth = flow.contactCount();
        wheel.working = flow.score() != 0;
        wheel.outputMilliSu = 0;
        wheel.deliveredMilliSu = 0;
        wheel.connected = false;
        wheel.idling = false;
        wheel.targetType = RealtimeStrainOutputHelper.TARGET_NONE;

        if (wheel.working) {
            wheel.outputMilliSu = SpiralAuxiliarySupport.scale(DRIVEN_OUTPUT_MILLI_SU, wheel.auxiliaryKind);
            wheel.strainOutput.setOutputMilliSu(wheel.outputMilliSu);
            RealtimeStrainOutputHelper.Result result = wheel.pushToAxleOutputShafts(level, pos, state, wheel.outputMilliSu);
            wheel.deliveredMilliSu = result.deliveredMilliSu();
            wheel.connected = result.connected();
            wheel.idling = result.idling() || wheel.outputMilliSu > 0 && !result.connected();
            wheel.targetType = result.targetType();
        } else {
            wheel.strainOutput.setOutputMilliSu(0);
        }

        if (state.hasProperty(WaterWheelBlock.ACTIVE) && state.getValue(WaterWheelBlock.ACTIVE) != wheel.working) {
            level.setBlock(pos, state.setValue(WaterWheelBlock.ACTIVE, wheel.working), 3);
            state = level.getBlockState(pos);
        }
        if (previousFlowScore != wheel.flowScore || previousWorking != wheel.working) {
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        setChanged(level, pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WaterWheelBlockEntity wheel) {
        if (wheel.flowScore != 0) {
            wheel.renderAngle = (wheel.renderAngle + wheel.flowScore * ROTATION_DEGREES_PER_TICK) % 360.0F;
        }
    }

    private RealtimeStrainOutputHelper.Result pushToAxleOutputShafts(Level level, BlockPos pos, BlockState state, int outputMilliSu) {
        Direction facing = state.getValue(WaterWheelBlock.FACING);
        BlockPos center = pos.above(WHEEL_CENTER_Y_OFFSET);
        int remaining = Math.max(0, outputMilliSu);
        int delivered = 0;
        boolean connected = false;

        BlockState centerState = level.getBlockState(center);
        if (centerState.getBlock() instanceof com.halfsword.ultratech.block.KineticOutputShaftBlock
                && centerState.hasProperty(com.halfsword.ultratech.block.KineticOutputShaftBlock.FACING)
                && centerState.getValue(com.halfsword.ultratech.block.KineticOutputShaftBlock.FACING).getAxis() == facing.getAxis()) {
            BlockEntity target = level.getBlockEntity(center);
            if (target instanceof KineticOutputShaftBlockEntity) {
                connected = true;
                int offeredToCenter = remaining;
                int moved = target.getCapability(CapabilityStrainEnergy.STRAIN, Direction.DOWN)
                        .map(storage -> storage.canReceive() ? storage.receiveStrain(offeredToCenter, false) : 0)
                        .orElse(0);
                if (moved > 0) {
                    delivered += moved;
                    remaining -= moved;
                }
            }
        }

        for (Direction side : new Direction[]{facing, facing.getOpposite()}) {
            BlockPos targetPos = center.relative(side);
            BlockState targetState = level.getBlockState(targetPos);
            if (!(targetState.getBlock() instanceof com.halfsword.ultratech.block.KineticOutputShaftBlock)
                    || !targetState.hasProperty(com.halfsword.ultratech.block.KineticOutputShaftBlock.FACING)
                    || targetState.getValue(com.halfsword.ultratech.block.KineticOutputShaftBlock.FACING).getAxis() != facing.getAxis()) {
                continue;
            }
            BlockEntity target = level.getBlockEntity(targetPos);
            if (!(target instanceof KineticOutputShaftBlockEntity)) {
                continue;
            }
            connected = true;
            if (remaining <= 0) {
                continue;
            }
            int offered = remaining;
            int moved = target.getCapability(CapabilityStrainEnergy.STRAIN, side.getOpposite())
                    .map(storage -> storage.canReceive() ? storage.receiveStrain(offered, false) : 0)
                    .orElse(0);
            if (moved > 0) {
                delivered += moved;
                remaining -= moved;
            }
        }

        return new RealtimeStrainOutputHelper.Result(delivered, remaining,
                connected ? RealtimeStrainOutputHelper.TARGET_OTHER : RealtimeStrainOutputHelper.TARGET_NONE,
                connected);
    }

    private void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.MAINTENANCE_DECAY_PER_TICK.get() * 1000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    @Override
    public boolean repairWithWrench(Player player, InteractionHand hand) {
        if (maintenanceMilli >= 100_000) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        maintenanceMilli = Math.min(100_000, maintenanceMilli + WrenchItem.repairPercent(stack, UltraTechConfig.WRENCH_REPAIR_PER_USE.get()) * 1000);
        WrenchItem.damageOne(stack, player, hand);
        setChanged();
        return true;
    }

    @Override
    public int maintenancePercent() {
        return Math.max(0, Math.min(100, maintenanceMilli / 1000));
    }

    private FlowResult calculateFlow(Level level, BlockPos pos, BlockState wheelState) {
        Direction facing = wheelState.getValue(WaterWheelBlock.FACING);
        Direction.Axis axis = facing.getAxis();
        BlockPos center = pos.above(WHEEL_CENTER_Y_OFFSET);
        FlowAccumulator accumulator = new FlowAccumulator();
        double torque = accumulator.sampleWheelContacts(level, center, WaterWheelBlock.widthDirection(facing), axis);
        if (Math.abs(torque) <= 0.01D) {
            return new FlowResult(0, accumulator.contacts());
        }
        return new FlowResult(torque > 0.0D ? 1 : -1, accumulator.contacts());
    }

    private static Vec3 getFlowVectorAtPosition(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof WoodenAqueductBlock && state.hasProperty(WoodenAqueductBlock.FACING)) {
            return Vec3.atLowerCornerOf(state.getValue(WoodenAqueductBlock.FACING).getNormal());
        }
        if (state.getBlock() instanceof BubbleColumnBlock && state.hasProperty(BubbleColumnBlock.DRAG_DOWN)) {
            return new Vec3(0.0D, state.getValue(BubbleColumnBlock.DRAG_DOWN) ? -1.0D : 1.0D, 0.0D);
        }
        FluidState fluid = level.getFluidState(pos);
        return fluid.isEmpty() ? Vec3.ZERO : fluid.getFlow(level, pos);
    }

    private record FlowResult(int score, int contactCount) {}

    private static final class FlowAccumulator {
        private int contacts;

        private double sampleWheelContacts(Level level, BlockPos center, Direction widthDirection, Direction.Axis axis) {
            double torque = 0.0D;
            Vec3 widthVector = Vec3.atLowerCornerOf(widthDirection.getNormal());

            // The fixed 5x5 mask has four open pockets and empty corners. Sample outside contacts
            // plus the four pockets so water can drive the wheel without a separate fake water render.
            for (int width = -1; width <= 1; width++) {
                torque += sampleTorque(level, center, widthDirection, widthVector, width, WHEEL_RADIUS_BLOCKS + 1);
                torque += sampleTorque(level, center, widthDirection, widthVector, width, -WHEEL_RADIUS_BLOCKS - 1);
            }
            for (int vertical = -1; vertical <= 1; vertical++) {
                torque += sampleTorque(level, center, widthDirection, widthVector, -WHEEL_RADIUS_BLOCKS - 1, vertical);
                torque += sampleTorque(level, center, widthDirection, widthVector, WHEEL_RADIUS_BLOCKS + 1, vertical);
            }

            for (int vertical : new int[]{-1, 1}) {
                for (int width : new int[]{-1, 1}) {
                    torque += sampleTorque(level, center, widthDirection, widthVector, width, vertical);
                }
            }
            return axis == Direction.Axis.X ? -torque : torque;
        }

        private double sampleTorque(Level level, BlockPos center, Direction widthDirection, Vec3 widthVector,
                                    int width, int vertical) {
            Vec3 flow = sample(level, center.relative(widthDirection, width).above(vertical));
            if (flow.lengthSqr() <= 0.0D) {
                return 0.0D;
            }
            return width * flow.y - vertical * flow.dot(widthVector);
        }

        private Vec3 sample(Level level, BlockPos pos) {
            Vec3 flow = getFlowVectorAtPosition(level, pos);
            if (flow.lengthSqr() > 0.0D || hasFluidContact(level, pos)) {
                contacts++;
            }
            return flow;
        }

        private static boolean hasFluidContact(Level level, BlockPos pos) {
            BlockState state = level.getBlockState(pos);
            return state.getBlock() instanceof WoodenAqueductBlock
                    || state.getBlock() instanceof BubbleColumnBlock
                    || !level.getFluidState(pos).isEmpty();
        }

        private int contacts() {
            return contacts;
        }
    }

    public ContainerData getData() {
        return data;
    }

    public int getRenderFlowScore() {
        return flowScore;
    }

    public float getRenderAngle(float partialTick) {
        return flowScore == 0 ? renderAngle : renderAngle + flowScore * ROTATION_DEGREES_PER_TICK * partialTick;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition.offset(-3, 0, -3), worldPosition.offset(4, 6, 4));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.water_wheel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new WaterWheelMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyStrain = LazyOptional.of(() -> strainOutput);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyStrain.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("speed_level", speedLevel);
        tag.putInt("immersion_depth", immersionDepth);
        tag.putInt("flow_score", flowScore);
        tag.putInt("maintenance_milli", maintenanceMilli);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        speedLevel = tag.getInt("speed_level");
        immersionDepth = tag.getInt("immersion_depth");
        flowScore = tag.getInt("flow_score");
        if (tag.contains("maintenance_milli")) {
            maintenanceMilli = tag.getInt("maintenance_milli");
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        load(pkt.getTag());
    }
}

