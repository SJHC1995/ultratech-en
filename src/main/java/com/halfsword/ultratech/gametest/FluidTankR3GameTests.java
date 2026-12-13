package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.FluidTankGauge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder("ultratech")
@PrefixGameTestTemplate(false)
public final class FluidTankR3GameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    private static FluidTankBlockEntity tank(GameTestHelper h) {
        h.setBlock(POS, ModBlocks.FLUID_TANK_BLOCKS.get("basic").get());
        var t = (FluidTankBlockEntity) h.getBlockEntity(POS);
        for (Direction face : Direction.values()) t.setSideMode(face, 0);
        return t;
    }

    private static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    @GameTest(template="inventory_safety", batch="fluid_tank_r3")
    public static void tankMeterCountsCommittedTransfers(GameTestHelper h) {
        var t = tank(h);
        var face = t.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.NORTH).orElseThrow(AssertionError::new);
        var direct = t.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(AssertionError::new);
        h.assertTrue(face.fill(water(900), EXECUTE) == 0, "Closed face accepted fluid");
        t.setSideMode(Direction.NORTH, 1);
        face.fill(water(900), SIMULATE);
        face.fill(water(80), EXECUTE);
        h.assertTrue(face.drain(10, EXECUTE).isEmpty(), "Input drained");
        FluidTankBlockEntity.serverTick(h.getLevel(), t.getBlockPos(), t.getBlockState(), t);
        direct.fill(water(20), EXECUTE);
        t.setSideMode(Direction.NORTH, 2);
        face.drain(10, SIMULATE);
        face.drain(water(15), EXECUTE);
        direct.drain(5, EXECUTE);
        t.setSideMode(Direction.NORTH, 0);
        h.assertTrue(t.getFluidStack().getAmount() == 80, "Unexpected storage delta");
        var data = t.getTankData();
        h.runAfterDelay(1, () -> {
            direct.drain(1, EXECUTE);
            h.assertTrue(data.get(3) == 100 && data.get(4) == 20, "External transfer omitted or double-counted");
        });
        h.runAfterDelay(2, () -> h.assertTrue(data.get(3) == 0 && data.get(4) == 1, "Next tick lost"));
        h.runAfterDelay(3, () -> {
            h.assertTrue(data.get(3) == 0 && data.get(4) == 0, "Idle rate persisted");
            h.succeed();
        });
    }

    @GameTest(template="inventory_safety", batch="fluid_tank_r3")
    public static void tankPartialRejectionKeepsTag(GameTestHelper h) {
        var t = tank(h);
        var sink = new FluidTank(1000) {
            @Override public int fill(FluidStack resource, FluidAction action) {
                return super.fill(action.simulate() ? resource : new FluidStack(resource, Math.min(37,resource.getAmount())), action);
            }
        };
        var next = POS.east();
        h.setBlock(next, ModBlocks.CREATIVE_ENERGY_CORE.get());
        var cap = LazyOptional.of(() -> sink);
        h.getLevel().setBlockEntity(new CreativeEnergyCoreBlockEntity(h.absolutePos(next),
                ModBlocks.CREATIVE_ENERGY_CORE.get().defaultBlockState()) {
            @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> type, @Nullable Direction side) {
                return type == ForgeCapabilities.FLUID_HANDLER ? cap.cast() : super.getCapability(type,side);
            }
            @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
        });
        var tagged = water(300);
        tagged.getOrCreateTag().putString("grade", "A");
        t.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(AssertionError::new).fill(tagged, EXECUTE);
        t.setSideMode(Direction.EAST, 2);
        FluidTankBlockEntity.serverTick(h.getLevel(), t.getBlockPos(), t.getBlockState(), t);
        t.setSideMode(Direction.EAST, 0);
        h.assertTrue(t.getFluidStack().isFluidEqual(tagged) && t.getFluidStack().getAmount() == 263
                && sink.getFluidAmount() == 37 && sink.getFluid().isFluidEqual(tagged), "Tagged rollback lost fluid");
        h.runAfterDelay(1, () -> {
            h.assertTrue(t.getTankData().get(3) == 300 && t.getTankData().get(4) == 37, "Rollback counted as throughput");
            h.succeed();
        });
    }

    @GameTest(template="inventory_safety", batch="fluid_tank_r3")
    public static void tankModePacketWhileEmpty(GameTestHelper h) {
        var t = tank(h);
        var mirror = new FluidTankBlockEntity(t.getBlockPos(), t.getBlockState());
        for (var face : Direction.values()) {
            for (int mode=0; mode<4; mode++) {
                t.setSideMode(face,mode);
                mirror.onDataPacket(null,t.getUpdatePacket());
                h.assertTrue(mirror.getSideMode(face)==mode && mirror.getFluidStack().isEmpty(),"Stale empty port");
            }
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety", batch="fluid_tank_r3")
    public static void tankMotionIsBounded(GameTestHelper h) {
        var m = new FluidTankGauge.Motion();
        h.assertTrue(m.sample(water(4000),16000,0)==2.25, "Initial level animated from empty");
        m.sample(water(12000),16000,1);
        h.assertTrue(m.sample(water(12000),16000,2)==4.5, "Incorrect midpoint");
        h.assertTrue(m.sample(water(8000),16000,2)==4.5, "Discontinuous retarget");
        h.assertTrue(m.sample(water(16000),16000,2.1)==9, "Full did not snap");
        h.assertTrue(m.sample(water(15999),16000,2.2)==8.5, "Partial looks full");
        h.assertTrue(m.sample(new FluidStack(Fluids.LAVA,4000),16000,2.3)==2.25, "Old fluid leaked");
        h.assertTrue(m.sample(FluidStack.EMPTY,16000,2.4)==0, "Phantom fluid");
        h.assertTrue(m.sample(water(8000),16000,10)==4.5, "Stale tracking state");
        h.succeed();
    }
}
