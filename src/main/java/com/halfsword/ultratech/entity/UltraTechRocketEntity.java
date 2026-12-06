package com.halfsword.ultratech.entity;

import com.halfsword.ultratech.registry.ModEntityTypes;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UltraTechRocketEntity extends Entity implements PlayerRideable {
    private static final EntityDataAccessor<Boolean> LAUNCHING =
            SynchedEntityData.defineId(UltraTechRocketEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> LAUNCHED =
            SynchedEntityData.defineId(UltraTechRocketEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> COUNTDOWN =
            SynchedEntityData.defineId(UltraTechRocketEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FUEL =
            SynchedEntityData.defineId(UltraTechRocketEntity.class, EntityDataSerializers.INT);

    private static final int COUNTDOWN_TICKS = 120;
    private static final int FUEL_PER_LAUNCH = 16;
    private static final double TARGET_Y = 1000.0D;
    private double ascentSpeed = 0.15D;

    public UltraTechRocketEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(LAUNCHING, false);
        entityData.define(LAUNCHED, false);
        entityData.define(COUNTDOWN, 0);
        entityData.define(FUEL, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(LAUNCHING, tag.getBoolean("launching"));
        entityData.set(LAUNCHED, tag.getBoolean("launched"));
        entityData.set(COUNTDOWN, tag.getInt("countdown"));
        entityData.set(FUEL, tag.getInt("fuel"));
        ascentSpeed = tag.contains("ascent_speed") ? tag.getDouble("ascent_speed") : 0.15D;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("launching", isLaunching());
        tag.putBoolean("launched", hasLaunched());
        tag.putInt("countdown", countdown());
        tag.putInt("fuel", fuel());
        tag.putDouble("ascent_speed", ascentSpeed);
    }

    @Override
    public @NotNull InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.SOLID_ROCKET_FUEL.get()) && !hasLaunched()) {
            if (!level().isClientSide()) {
                int needed = Math.max(0, FUEL_PER_LAUNCH - fuel());
                int inserted = Math.min(needed, held.getCount());
                if (inserted > 0) {
                    entityData.set(FUEL, fuel() + inserted);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(inserted);
                    }
                    player.displayClientMessage(Component.translatable("message.ultratech.rocket.fueled", fuel(), FUEL_PER_LAUNCH), true);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (!player.isShiftKeyDown() && getPassengers().isEmpty()) {
            player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (!player.isShiftKeyDown() && !getPassengers().isEmpty()) {
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        if (player.isShiftKeyDown() && player.equals(getControllingPassenger()) && !isLaunching() && !hasLaunched()) {
            startCountdown(player);
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            setDeltaMovement(getDeltaMovement().multiply(0.8D, 1.0D, 0.8D));
        }
        if (isLaunching()) {
            tickCountdown();
        } else if (hasLaunched()) {
            tickAscent();
        } else {
            LivingEntity rider = getControllingPassenger();
            if (rider != null && rider.zza > 0.0F && fuel() >= FUEL_PER_LAUNCH) {
                startCountdown(rider);
            }
        }
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (onGround() && !hasLaunched()) {
            setDeltaMovement(getDeltaMovement().multiply(0.65D, 0.0D, 0.65D));
        }
        if (level().isClientSide()) {
            spawnClientParticles();
        }
    }

    private void tickCountdown() {
        int next = countdown() - 1;
        entityData.set(COUNTDOWN, next);
        setDeltaMovement(Vec3.ZERO);
        if (next <= 0) {
            entityData.set(LAUNCHING, false);
            entityData.set(LAUNCHED, true);
            level().playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, 1.7F);
        }
    }

    private void tickAscent() {
        ascentSpeed = Math.min(3.75D, ascentSpeed + 0.018D);
        double remaining = TARGET_Y + 6.0D - getY();
        double ySpeed = remaining <= 10.0D ? Math.max(0.05D, remaining * 0.12D) : ascentSpeed;
        setDeltaMovement(0.0D, ySpeed, 0.0D);
        if (!level().isClientSide() && getY() >= TARGET_Y + 4.0D) {
            if (getControllingPassenger() instanceof ServerPlayer player) {
                player.stopRiding();
                player.teleportTo(player.serverLevel(), player.getX(), TARGET_Y + 1.0D, player.getZ(), java.util.Collections.emptySet(), player.getYRot(), player.getXRot());
                player.resetFallDistance();
            }
            discard();
        }
    }

    private void startCountdown(LivingEntity rider) {
        if (level().isClientSide() || isLaunching() || hasLaunched()) {
            return;
        }
        if (fuel() < FUEL_PER_LAUNCH) {
            if (rider instanceof Player player) {
                player.displayClientMessage(Component.translatable("message.ultratech.rocket.need_fuel", FUEL_PER_LAUNCH), true);
            }
            return;
        }
        entityData.set(FUEL, fuel() - FUEL_PER_LAUNCH);
        entityData.set(LAUNCHING, true);
        entityData.set(COUNTDOWN, COUNTDOWN_TICKS);
        level().playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    private void spawnClientParticles() {
        if (isLaunching()) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.1D, getZ(),
                        random.nextDouble() * 0.12D - 0.06D, 0.02D, random.nextDouble() * 0.12D - 0.06D);
            }
        }
        if (hasLaunched()) {
            for (int i = 0; i < 12; i++) {
                level().addParticle(ParticleTypes.FLAME, getX(), getY() - 0.1D, getZ(),
                        random.nextDouble() * 0.18D - 0.09D, -0.08D, random.nextDouble() * 0.18D - 0.09D);
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX(), getY() - 0.15D, getZ(),
                        random.nextDouble() * 0.12D - 0.06D, -0.02D, random.nextDouble() * 0.12D - 0.06D);
            }
        }
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = getFirstPassenger();
        return passenger instanceof LivingEntity living ? living : null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        callback.accept(passenger, getX(), getY() + getPassengersRidingOffset() + passenger.getMyRidingOffset(), getZ());
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.15D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        if (!level().isClientSide() && amount > 0.0F) {
            ejectPassengers();
            dropVehicle();
            discard();
        }
        return true;
    }

    @Override
    public boolean isAttackable() {
        return !isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return entity.canBeCollidedWith() && !isPassengerOfSameVehicle(entity);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
    }

    private void dropVehicle() {
        if (level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            spawnAtLocation(ModItems.ULTRATECH_ROCKET.get());
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.ULTRATECH_ROCKET.get());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < Mth.square(128.0D);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    public boolean isLaunching() {
        return entityData.get(LAUNCHING);
    }

    public boolean hasLaunched() {
        return entityData.get(LAUNCHED);
    }

    public int countdown() {
        return entityData.get(COUNTDOWN);
    }

    public int fuel() {
        return entityData.get(FUEL);
    }

    public float engineGlow(float partialTick) {
        if (hasLaunched()) {
            return 1.0F;
        }
        if (isLaunching()) {
            return 0.25F + 0.75F * (1.0F - countdown() / (float) COUNTDOWN_TICKS);
        }
        return fuel() > 0 ? 0.15F : 0.0F;
    }

    public static UltraTechRocketEntity create(Level level, BlockPos pos) {
        UltraTechRocketEntity rocket = new UltraTechRocketEntity(ModEntityTypes.ULTRATECH_ROCKET.get(), level);
        rocket.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        return rocket;
    }
}
