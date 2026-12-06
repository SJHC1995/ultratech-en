package com.halfsword.ultratech.blockentity;

import com.halfsword.ultratech.item.WrenchItem;

import com.halfsword.ultratech.api.strain.CapabilityStrainEnergy;
import com.halfsword.ultratech.api.strain.RealtimeStrainOutput;
import com.halfsword.ultratech.block.AnimalMillBlock;
import com.halfsword.ultratech.config.UltraTechConfig;
import com.halfsword.ultratech.content.StageMachine;
import com.halfsword.ultratech.content.SpiralAuxiliaryKind;
import com.halfsword.ultratech.menu.AnimalMillMenu;
import com.halfsword.ultratech.registry.ModBlockEntities;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public class AnimalMillBlockEntity extends BlockEntity implements MenuProvider, MaintainableMachine {
    public static final int FEED_SLOT = 0;
    public static final int INPUT_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;
    public static final int OUTPUT_BAR_MAX_MILLI_SU = 25_000;
    private static final int MAX_PROGRESS = 100;
    private static final int HARD_MAX_TETHERED_ANIMALS = 2;
    private static final Random RANDOM = new Random();

    private StageMachine machine;
    private final RealtimeStrainOutput strainOutput = new RealtimeStrainOutput();
    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == FEED_SLOT) {
                return stack.is(ModItems.HAY_FEED.get());
            }
            if (slot == INPUT_SLOT) {
                return stack.is(Items.WHEAT);
            }
            return false;
        }
    };
    private LazyOptional<com.halfsword.ultratech.api.strain.IStrainEnergyStorage> lazyStrain = LazyOptional.empty();
    private LazyOptional<IItemHandler> lazyItems = LazyOptional.empty();
    private int progress;
    private int feedTicks;
    private int animalCount;
    private int outputMilliSu;
    private int deliveredMilliSu;
    private int maintenanceMilli = 100_000;
    private int targetType;
    private boolean working;
    private boolean connected;
    private boolean idling;
    @Nullable
    private SpiralAuxiliaryKind auxiliaryKind;
    private final List<UUID> boundAnimalIds = new ArrayList<>(HARD_MAX_TETHERED_ANIMALS);

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> MAX_PROGRESS;
                case 2 -> feedTicks;
                case 3 -> animalCount;
                case 4 -> outputMilliSu;
                case 5 -> deliveredMilliSu;
                case 6 -> OUTPUT_BAR_MAX_MILLI_SU;
                case 7 -> working ? 1 : 0;
                case 8 -> maintenancePercent();
                case 9 -> connected ? 1 : 0;
                case 10 -> idling ? 1 : 0;
                case 11 -> targetType;
                case 12 -> auxiliaryKind == null ? -1 : auxiliaryKind.ordinal();
                case 13 -> auxiliaryKind == null ? 10_000 : auxiliaryKind.outputMultiplierBps();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) progress = value;
        }

        @Override
        public int getCount() {
            return 14;
        }
    };

    public AnimalMillBlockEntity(BlockPos pos, BlockState state) {
        this(pos, state, resolveMachine(state));
    }

    public AnimalMillBlockEntity(BlockPos pos, BlockState state, StageMachine machine) {
        super(ModBlockEntities.ANIMAL_MILL.get(), pos, state);
        this.machine = machine;
    }

    private static StageMachine resolveMachine(BlockState state) {
        if (state.getBlock() instanceof AnimalMillBlock block) {
            return block.machine();
        }
        return StageMachine.MACHINES.get(0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AnimalMillBlockEntity mill) {
        mill.machine = resolveMachine(state);
        mill.auxiliaryKind = SpiralAuxiliarySupport.find(level, pos, mill.machine.stage());
        mill.decayMaintenance();
        mill.animalCount = mill.countBoundAnimals(level);
        mill.working = mill.ensureFeed();
        mill.outputMilliSu = 0;
        mill.deliveredMilliSu = 0;
        mill.connected = false;
        mill.idling = false;
        mill.targetType = RealtimeStrainOutputHelper.TARGET_NONE;

        if (mill.working) {
            if (level instanceof ServerLevel serverLevel) {
                mill.guideBoundAnimals(serverLevel);
            }
            mill.feedTicks--;
            double rawOutput = UltraTechConfig.ANIMAL_MILL_BASE_SU.get()
                    + mill.animalCount * UltraTechConfig.ANIMAL_MILL_SU_PER_ANIMAL.get();
            mill.outputMilliSu = SpiralAuxiliarySupport.scale(mill.applyMaintenance(rawOutput), mill.auxiliaryKind);
            boolean grinding = mill.canGrind() && mill.outputMilliSu >= 2_000;
            int exportMilliSu = Math.max(0, mill.outputMilliSu - (grinding ? 2_000 : 0));
            mill.strainOutput.setOutputMilliSu(exportMilliSu);
            RealtimeStrainOutputHelper.Result result = RealtimeStrainOutputHelper.push(level, pos, exportMilliSu);
            mill.deliveredMilliSu = result.deliveredMilliSu();
            mill.connected = result.connected();
            mill.idling = result.idling() || exportMilliSu > 0 && !result.connected();
            mill.targetType = result.targetType();

            if (grinding) {
                mill.progress++;
                if (mill.progress >= MAX_PROGRESS) {
                    mill.finishGrinding();
                    mill.progress = 0;
                }
            } else if (mill.progress != 0) {
                mill.progress = 0;
            }
        } else {
            mill.progress = 0;
            mill.strainOutput.setOutputMilliSu(0);
        }

        if (state.hasProperty(AnimalMillBlock.ACTIVE) && state.getValue(AnimalMillBlock.ACTIVE) != mill.working) {
            level.setBlock(pos, state.setValue(AnimalMillBlock.ACTIVE, mill.working), 3);
        }
        setChanged(level, pos, state);
    }

    private void decayMaintenance() {
        if (!UltraTechConfig.ENABLE_MAINTENANCE.get()) {
            maintenanceMilli = 100_000;
            return;
        }
        int decayMilli = (int) Math.round(UltraTechConfig.MAINTENANCE_DECAY_PER_TICK.get() * 1000.0D);
        maintenanceMilli = Math.max(0, maintenanceMilli - Math.max(0, decayMilli));
    }

    private int applyMaintenance(double rawOutputSu) {
        double multiplier = 1.0D;
        if (UltraTechConfig.ENABLE_MAINTENANCE.get() && maintenancePercent() < 30) {
            multiplier = 0.1D + (maintenancePercent() / 30.0D) * 0.4D;
        }
        return Math.max(0, (int) Math.round(rawOutputSu * multiplier * 1000.0D));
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

    private boolean ensureFeed() {
        if (feedTicks > 0) {
            return true;
        }
        ItemStack feed = itemHandler.getStackInSlot(FEED_SLOT);
        if (!feed.isEmpty() && feed.is(ModItems.HAY_FEED.get())) {
            feed.shrink(1);
            feedTicks = UltraTechConfig.ANIMAL_MILL_FEED_TICKS_PER_ITEM.get();
            return true;
        }
        return false;
    }

    public int bindPlayerLeashedAnimals(ServerPlayer player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        cleanupBoundAnimals(serverLevel);
        int room = maxBoundAnimals() - boundAnimalIds.size();
        if (room <= 0) {
            player.displayClientMessage(Component.translatable("message.ultratech.animal_mill.no_space", maxBoundAnimals()), true);
            return 0;
        }

        AABB area = new AABB(worldPosition).inflate(7.0D);
        int bound = 0;
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, area)) {
            if (bound >= room) {
                break;
            }
            if (!(mob instanceof Animal animal) || !isValidDriveAnimal(animal)) {
                continue;
            }
            if (boundAnimalIds.contains(mob.getUUID()) || mob.getLeashHolder() != player) {
                continue;
            }
            // The vanilla leash is cleared so it no longer renders from the main shaft/fence knot.
            // UltraTech renders a custom leash from the moving tracking rod in AnimalMillRenderer.
            mob.dropLeash(true, false);
            boundAnimalIds.add(mob.getUUID());
            bound++;
        }

        if (bound > 0) {
            serverLevel.gameEvent(GameEvent.BLOCK_ATTACH, worldPosition, GameEvent.Context.of(player));
            setChanged();
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            player.displayClientMessage(Component.translatable("message.ultratech.animal_mill.bound", bound, maxBoundAnimals()), true);
        } else {
            player.displayClientMessage(Component.translatable("message.ultratech.animal_mill.none"), true);
        }
        return bound;
    }

    public int releaseBoundAnimals(ServerPlayer player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return 0;
        }
        int released = 0;
        for (UUID uuid : new ArrayList<>(boundAnimalIds)) {
            Entity entity = serverLevel.getEntity(uuid);
            if (entity instanceof Mob mob) {
                if (mob.isLeashed()) {
                    mob.dropLeash(true, true);
                }
                released++;
            }
        }
        boundAnimalIds.clear();
        setChanged();
        serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        player.displayClientMessage(Component.translatable("message.ultratech.animal_mill.released", released), true);
        return released;
    }

    private void guideBoundAnimals(ServerLevel serverLevel) {
        if (boundAnimalIds.isEmpty()) {
            return;
        }
        double centerX = worldPosition.getX() + 0.5D;
        double centerY = worldPosition.getY();
        double centerZ = worldPosition.getZ() + 0.5D;
        double radius = 3.15D;
        Direction facing = getBlockState().hasProperty(AnimalMillBlock.FACING) ? getBlockState().getValue(AnimalMillBlock.FACING) : Direction.NORTH;
        double baseAngle = Math.toRadians(((int) facing.toYRot() + 180) % 360) + Math.toRadians(serverLevel.getGameTime() * 3.0D);
        int slot = 0;
        int count = Math.max(1, boundAnimalIds.size());
        for (UUID uuid : boundAnimalIds) {
            Entity entity = serverLevel.getEntity(uuid);
            if (!(entity instanceof Mob mob) || !mob.isAlive()) {
                slot++;
                continue;
            }
            double angle = baseAngle + slot * (Math.PI * 2.0D / count);
            double targetX = centerX + Math.sin(angle) * radius;
            double targetZ = centerZ + Math.cos(angle) * radius;
            if (mob.distanceToSqr(targetX, centerY, targetZ) > 0.45D) {
                mob.getNavigation().moveTo(targetX, centerY, targetZ, 0.75D);
            }
            mob.setYRot((float) Math.toDegrees(angle));
            mob.yHeadRot = mob.getYRot();
            slot++;
        }
    }

    private int countBoundAnimals(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return animalCount;
        }
        cleanupBoundAnimals(serverLevel);
        return Math.min(maxBoundAnimals(), boundAnimalIds.size());
    }

    public List<UUID> getBoundAnimalIds() {
        return Collections.unmodifiableList(boundAnimalIds);
    }

    private void cleanupBoundAnimals(ServerLevel serverLevel) {
        Iterator<UUID> iterator = boundAnimalIds.iterator();
        while (iterator.hasNext()) {
            Entity entity = serverLevel.getEntity(iterator.next());
            if (!(entity instanceof Animal animal)
                    || !animal.isAlive()
                    || !isValidDriveAnimal(animal)
                    || animal.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) > 100.0D) {
                iterator.remove();
            }
        }
        while (boundAnimalIds.size() > maxBoundAnimals()) {
            boundAnimalIds.remove(boundAnimalIds.size() - 1);
        }
    }

    private int maxBoundAnimals() {
        return Math.max(0, Math.min(HARD_MAX_TETHERED_ANIMALS, UltraTechConfig.ANIMAL_MILL_MAX_ANIMALS.get()));
    }

    private boolean isValidDriveAnimal(Animal animal) {
        return animal instanceof Cow || animal instanceof Sheep || animal instanceof AbstractHorse;
    }

    private boolean canGrind() {
        ItemStack input = itemHandler.getStackInSlot(INPUT_SLOT);
        ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
        return input.is(Items.WHEAT) && (output.isEmpty() || (output.is(ModItems.FLOUR.get()) && output.getCount() < output.getMaxStackSize()));
    }

    private void finishGrinding() {
        if (!canGrind()) {
            return;
        }
        itemHandler.getStackInSlot(INPUT_SLOT).shrink(1);
        if (RANDOM.nextBoolean()) {
            ItemStack output = itemHandler.getStackInSlot(OUTPUT_SLOT);
            if (output.isEmpty()) {
                itemHandler.setStackInSlot(OUTPUT_SLOT, new ItemStack(ModItems.FLOUR.get()));
            } else if (output.is(ModItems.FLOUR.get())) {
                output.grow(1);
            }
        }
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getData() {
        return data;
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < itemHandler.getSlots(); slot++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), itemHandler.getStackInSlot(slot));
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ultratech.animal_power_millstone");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AnimalMillMenu(containerId, playerInventory, this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        lazyStrain = LazyOptional.of(() -> strainOutput);
        lazyItems = LazyOptional.of(() -> itemHandler);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        lazyStrain.invalidate();
        lazyItems.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        if (capability == CapabilityStrainEnergy.STRAIN) {
            return lazyStrain.cast();
        }
        if (capability == net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) {
            return lazyItems.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("progress", progress);
        tag.putInt("feed_ticks", feedTicks);
        tag.putInt("maintenance_milli", maintenanceMilli);
        ListTag animals = new ListTag();
        for (UUID uuid : boundAnimalIds) {
            CompoundTag animalTag = new CompoundTag();
            animalTag.putUUID("id", uuid);
            animals.add(animalTag);
        }
        tag.put("bound_animals", animals);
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
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet) {
        CompoundTag tag = packet.getTag();
        if (tag != null) {
            load(tag);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("inventory"));
        progress = tag.getInt("progress");
        feedTicks = tag.getInt("feed_ticks");
        if (tag.contains("maintenance_milli")) {
            maintenanceMilli = tag.getInt("maintenance_milli");
        }
        boundAnimalIds.clear();
        ListTag animals = tag.getList("bound_animals", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < animals.size() && boundAnimalIds.size() < HARD_MAX_TETHERED_ANIMALS; i++) {
            CompoundTag animalTag = animals.getCompound(i);
            if (animalTag.hasUUID("id")) {
                boundAnimalIds.add(animalTag.getUUID("id"));
            }
        }
    }
}

