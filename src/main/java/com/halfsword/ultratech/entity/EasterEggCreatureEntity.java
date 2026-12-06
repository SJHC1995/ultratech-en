package com.halfsword.ultratech.entity;

import com.halfsword.ultratech.registry.ModEntityTypes;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

@SuppressWarnings({"deprecation", "removal"})

public final class EasterEggCreatureEntity extends PathfinderMob {
    private int lifeTicks;
    private ItemStack stolenGear = ItemStack.EMPTY;
    private BlockPos fluidTarget;
    private boolean harmlessGhostFragment;

    public EasterEggCreatureEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.JUMP_STRENGTH, 0.55D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RandomStrollGoal(this, 1.15D));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        lifeTicks++;
        if (getType() == ModEntityTypes.GEAR_MOUSE.get()) {
            if (stolenGear.isEmpty() && lifeTicks % 20 == 0) {
                stealNearbyGear();
            }
            if (lifeTicks > 600) {
                discard();
            }
        } else if (getType() == ModEntityTypes.PIPE_GHOST.get()) {
            if (!harmlessGhostFragment && lifeTicks == 1) {
                fluidTarget = findNearestFluidHandler();
            }
            if (!harmlessGhostFragment && fluidTarget != null) {
                getNavigation().moveTo(fluidTarget.getX() + 0.5D, fluidTarget.getY() + 0.5D, fluidTarget.getZ() + 0.5D, 1.1D);
            }
            if (lifeTicks % 8 == 0) {
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 0.45D, getZ(), 0.0D, 0.01D, 0.0D);
            }
            if (!harmlessGhostFragment && lifeTicks == 80) {
                corruptOneFluidTank();
            }
            if (lifeTicks > 120) {
                discard();
            }
        } else if (lifeTicks > 6000) {
            discard();
        }
    }

    private void stealNearbyGear() {
        BlockPos.betweenClosedStream(blockPosition().offset(-4, -2, -4), blockPosition().offset(4, 2, 4)).forEach(pos -> {
            if (!stolenGear.isEmpty() || level().getBlockEntity(pos) == null) {
                return;
            }
            level().getBlockEntity(pos).getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(handler -> stealGear(handler));
        });
    }

    private void stealGear(IItemHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack candidate = handler.getStackInSlot(slot);
            if (!candidate.isEmpty() && candidate.getItem().builtInRegistryHolder().key().location().getPath().contains("gear")) {
                stolenGear = handler.extractItem(slot, 1, false);
                return;
            }
        }
    }

    private void corruptOneFluidTank() {
        BlockPos target = fluidTarget != null ? fluidTarget : findNearestFluidHandler();
        if (target == null) {
            return;
        }
        BlockEntity blockEntity = level().getBlockEntity(target);
        if (blockEntity == null) {
            return;
        }
        blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(handler -> {
            FluidStack drained = handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) {
                return;
            }
            FluidStack replacement = new FluidStack(drained.getFluid() == Fluids.WATER ? Fluids.LAVA : Fluids.WATER,
                    drained.getAmount());
            int filled = handler.fill(replacement, IFluidHandler.FluidAction.EXECUTE);
            if (filled < drained.getAmount()) {
                handler.fill(new FluidStack(drained.getFluid(), drained.getAmount() - filled), IFluidHandler.FluidAction.EXECUTE);
            }
            level().addParticle(ParticleTypes.SOUL, target.getX() + 0.5D, target.getY() + 0.7D, target.getZ() + 0.5D,
                    0, 0.02D, 0);
        });
    }

    private BlockPos findNearestFluidHandler() {
        BlockPos closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (BlockPos candidate : BlockPos.betweenClosed(blockPosition().offset(-8, -3, -8), blockPosition().offset(8, 3, 8))) {
            BlockEntity blockEntity = level().getBlockEntity(candidate);
            if (blockEntity == null || !blockEntity.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent()) {
                continue;
            }
            double distance = candidate.distSqr(blockPosition());
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = candidate.immutable();
            }
        }
        return closest;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && getType() == ModEntityTypes.PIPE_GHOST.get()
                && source.getEntity() instanceof Player && lifeTicks < 80) {
            for (int index = 0; index < 3; index++) {
                EasterEggCreatureEntity fragment = ModEntityTypes.PIPE_GHOST.get().create(level());
                if (fragment != null) {
                    fragment.harmlessGhostFragment = true;
                    fragment.moveTo(getX() + (random.nextDouble() - 0.5D) * 2.0D, getY(),
                            getZ() + (random.nextDouble() - 0.5D) * 2.0D);
                    level().addFreshEntity(fragment);
                }
            }
            discard();
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && getType() == ModEntityTypes.GEAR_MOUSE.get()) {
            if (!stolenGear.isEmpty()) {
                spawnAtLocation(stolenGear);
            }
            discard();
            return InteractionResult.CONSUME;
        }
        if (!level().isClientSide && getType() == ModEntityTypes.INDUSTRIAL_CAT.get()
                && player.getItemInHand(hand).is(Items.IRON_INGOT)) {
            if (!player.getAbilities().instabuild) {
                player.getItemInHand(hand).shrink(1);
            }
            float roll = random.nextFloat();
            ItemStack reward = roll < 0.40F ? new ItemStack(ModItems.CAT_ORE.get())
                    : roll < 0.70F ? new ItemStack(ModItems.FLUFFY_COIL.get())
                    : ItemStack.EMPTY;
            if (!reward.isEmpty()) {
                spawnAtLocation(reward);
            } else if (roll < 0.90F && !isVehicle()) {
                player.startRiding(this, true);
            } else {
                spawnAtLocation(new ItemStack(ModBlocks.CAT_PAW_PRINT.get()));
                discard();
            }
            level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.CAT_PURR,
                    net.minecraft.sounds.SoundSource.NEUTRAL, 0.85F, 1.0F);
            return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }
}
