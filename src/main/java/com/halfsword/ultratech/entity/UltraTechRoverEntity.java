package com.halfsword.ultratech.entity;

import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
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

public class UltraTechRoverEntity extends Entity implements PlayerRideable {
    private float speed;
    private float wheelSpin;
    private float steering;

    public UltraTechRoverEntity(EntityType<?> type, Level level) {
        super(type, level);
        setMaxUpStep(1.0F);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        speed = tag.getFloat("speed");
        wheelSpin = tag.getFloat("wheel_spin");
        steering = tag.getFloat("steering");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("speed", speed);
        tag.putFloat("wheel_spin", wheelSpin);
        tag.putFloat("steering", steering);
    }

    @Override
    public @NotNull InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown() && getPassengers().size() < 2) {
            player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public void tick() {
        super.tick();
        handleMovement();
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(0.78D, 0.0D, 0.78D));
        } else {
            setDeltaMovement(getDeltaMovement().add(0.0D, -0.035D, 0.0D).multiply(0.99D, 0.98D, 0.99D));
        }
        wheelSpin += Math.abs(speed) * 0.8F;
    }

    private void handleMovement() {
        Entity passenger = getControllingPassenger();
        float forward = passenger instanceof LivingEntity living ? living.zza : 0.0F;
        float strafe = passenger instanceof LivingEntity living ? living.xxa : 0.0F;
        if (forward != 0.0F) {
            speed += forward * 0.025F;
        } else {
            speed *= 0.92F;
        }
        speed = Mth.clamp(speed, -0.18F, 0.42F);
        if (Math.abs(speed) > 0.02F) {
            steering = Mth.clamp(steering + strafe * 0.08F, -0.65F, 0.65F);
        } else {
            steering *= 0.7F;
        }
        setYRot(getYRot() - steering * speed * 9.0F);
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        Vec3 current = getDeltaMovement();
        setDeltaMovement(-Mth.sin(yaw) * speed, current.y, Mth.cos(yaw) * speed);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < 2;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        int index = getPassengers().indexOf(passenger);
        double zOffset = index == 0 ? -0.28D : 0.48D;
        Vec3 offset = new Vec3(0.0D, getPassengersRidingOffset() + passenger.getMyRidingOffset(), zOffset)
                .yRot(-getYRot() * Mth.DEG_TO_RAD);
        callback.accept(passenger, getX() + offset.x, getY() + offset.y, getZ() + offset.z);
        passenger.setYRot(passenger.getYRot() + steering * 2.0F);
        passenger.setYHeadRot(passenger.getYRot());
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.55D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        if (!level().isClientSide() && amount > 0.0F) {
            if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                spawnAtLocation(ModItems.PLANETARY_ROVER.get());
            }
            discard();
        }
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.PLANETARY_ROVER.get());
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    public float wheelSpin(float partialTick) {
        return wheelSpin + Math.abs(speed) * partialTick * 0.8F;
    }

    public float steering() {
        return steering;
    }
}
