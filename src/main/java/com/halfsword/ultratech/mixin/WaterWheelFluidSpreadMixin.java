package com.halfsword.ultratech.mixin;

import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.block.WaterWheelPlaceholderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowingFluid.class)
public class WaterWheelFluidSpreadMixin {
    @Inject(
            method = "canPassThrough(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ultratech$limitWaterWheelTopFlow(BlockGetter level, Fluid fluid, BlockPos fromPos, BlockState fromState,
                                                  Direction direction, BlockPos toPos, BlockState toState,
                                                  FluidState toFluidState, CallbackInfoReturnable<Boolean> cir) {
        if (ultratech$isWaterWheelStructure(level, toPos, toState)) {
            cir.setReturnValue(false);
            return;
        }

        if (direction.getAxis() == Direction.Axis.Y) {
            return;
        }

        if (ultratech$isWaterWheelTopAxialFlow(level, fromPos, direction)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean ultratech$isWaterWheelStructure(BlockGetter level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof WaterWheelBlock) {
            return true;
        }
        if (state.getBlock() instanceof WaterWheelPlaceholderBlock) {
            BlockPos masterPos = WaterWheelBlock.masterFromPart(pos, state);
            return level.getBlockState(masterPos).getBlock() instanceof WaterWheelBlock;
        }
        return false;
    }

    private static boolean ultratech$isWaterWheelTopAxialFlow(BlockGetter level, BlockPos fluidPos, Direction direction) {
        BlockPos belowPos = fluidPos.below();
        BlockState belowState = level.getBlockState(belowPos);

        if (belowState.getBlock() instanceof WaterWheelPlaceholderBlock) {
            belowPos = WaterWheelBlock.masterFromPart(belowPos, belowState);
            belowState = level.getBlockState(belowPos);
        } else if (!(belowState.getBlock() instanceof WaterWheelBlock)) {
            return false;
        }

        return belowState.getBlock() instanceof WaterWheelBlock
                && belowState.hasProperty(WaterWheelBlock.FACING)
                && belowState.getValue(WaterWheelBlock.FACING).getAxis() == direction.getAxis();
    }
}
