package com.halfsword.ultratech.util;

import com.halfsword.ultratech.registry.ModFluids;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

public final class FluidContainerTransferHelper {
    private FluidContainerTransferHelper() {
    }

    public static boolean isFluidContainer(ItemStack stack) {
        return !stack.isEmpty() && FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent();
    }

    public static boolean transferHeldItem(Player player, InteractionHand hand, IFluidHandler target) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return false;
        }
        TransferResult result = transferOne(held.copyWithCount(1), target);
        if (!result.transferred()) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            if (held.getCount() == 1) {
                player.setItemInHand(hand, result.container());
            } else {
                held.shrink(1);
                giveOrDrop(player, result.container());
            }
        }
        return true;
    }

    public static boolean transferCarriedItem(AbstractContainerMenu menu, Player player, IFluidHandler target) {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return false;
        }
        TransferResult result = transferOne(carried.copyWithCount(1), target);
        if (!result.transferred()) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            if (carried.getCount() == 1) {
                menu.setCarried(result.container());
            } else {
                carried.shrink(1);
                menu.setCarried(carried);
                giveOrDrop(player, result.container());
            }
        }
        menu.broadcastChanges();
        return true;
    }

    private static TransferResult transferOne(ItemStack singleContainer, IFluidHandler target) {
        return FluidUtil.getFluidHandler(singleContainer)
                .map(itemHandler -> {
                    if (tryDrainItemIntoTarget(itemHandler, target)) {
                        return TransferResult.success(itemHandler.getContainer());
                    }
                    if (tryFillItemFromTarget(itemHandler, target)) {
                        return TransferResult.success(itemHandler.getContainer());
                    }
                    return TransferResult.failed(singleContainer);
                })
                .orElseGet(() -> TransferResult.failed(singleContainer));
    }

    private static boolean tryDrainItemIntoTarget(IFluidHandlerItem itemHandler, IFluidHandler target) {
        for (int tank = 0; tank < itemHandler.getTanks(); tank++) {
            FluidStack contained = itemHandler.getFluidInTank(tank);
            if (contained.isEmpty()) {
                continue;
            }
            FluidStack simulatedDrain = itemHandler.drain(contained.copy(), IFluidHandler.FluidAction.SIMULATE);
            if (simulatedDrain.isEmpty()) {
                continue;
            }
            FluidStack targetStack = normalizeForTarget(simulatedDrain, target);
            int accepted = target.fill(targetStack, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = itemHandler.drain(new FluidStack(contained.getFluid(), accepted), IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) {
                continue;
            }
            target.fill(new FluidStack(targetStack.getFluid(), drained.getAmount()), IFluidHandler.FluidAction.EXECUTE);
            return true;
        }
        return false;
    }

    private static boolean tryFillItemFromTarget(IFluidHandlerItem itemHandler, IFluidHandler target) {
        for (int tank = 0; tank < target.getTanks(); tank++) {
            FluidStack stored = target.getFluidInTank(tank);
            if (stored.isEmpty()) {
                continue;
            }
            FluidStack containerStack = stored.copy();
            int accepted = itemHandler.fill(containerStack, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                containerStack = normalizeForContainer(stored);
                accepted = itemHandler.fill(containerStack, IFluidHandler.FluidAction.SIMULATE);
            }
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = target.drain(new FluidStack(stored.getFluid(), accepted), IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) {
                continue;
            }
            itemHandler.fill(new FluidStack(containerStack.getFluid(), drained.getAmount()), IFluidHandler.FluidAction.EXECUTE);
            return true;
        }
        return false;
    }

    private static FluidStack normalizeForTarget(FluidStack stack, IFluidHandler target) {
        if (isDistilledWater(stack.getFluid())) {
            FluidStack vanillaWater = new FluidStack(Fluids.WATER, stack.getAmount());
            if (target.fill(stack, IFluidHandler.FluidAction.SIMULATE) <= 0
                    && target.fill(vanillaWater, IFluidHandler.FluidAction.SIMULATE) > 0) {
                return vanillaWater;
            }
        }
        return stack.copy();
    }

    private static FluidStack normalizeForContainer(FluidStack stack) {
        if (stack.getFluid().isSame(Fluids.WATER)) {
            ModFluids.FluidSet distilled = ModFluids.FLUID_SETS.get("distilled_water");
            if (distilled != null) {
                return new FluidStack(distilled.source.get(), stack.getAmount());
            }
        }
        return stack.copy();
    }

    private static boolean isDistilledWater(Fluid fluid) {
        ModFluids.FluidSet distilled = ModFluids.FLUID_SETS.get("distilled_water");
        return distilled != null && (fluid.isSame(distilled.source.get()) || fluid.isSame(distilled.flowing.get()));
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }

    private record TransferResult(boolean transferred, ItemStack container) {
        static TransferResult success(ItemStack container) {
            return new TransferResult(true, container.copy());
        }

        static TransferResult failed(ItemStack container) {
            return new TransferResult(false, container.copy());
        }
    }
}
