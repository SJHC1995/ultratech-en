package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.FluidTankGauge;
import com.halfsword.ultratech.util.FluidTankGeometry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("ultratech")
@PrefixGameTestTemplate(false)
public final class FluidTankWorldGaugeGameTests {
    @GameTest(template="inventory_safety",batch="fluid_tank_world")
    public static void worldGaugeHasHonestEndpoints(GameTestHelper h) {
        int[] amounts = {0,1,4000,8000,12000,15999,16000};
        double[] expected = {0,.5,2.25,4.5,6.75,8.5,9};
        for (int i=0;i<amounts.length;i++) h.assertTrue(
                Math.abs(FluidTankGauge.displayHeightPx(amounts[i],16000)-expected[i])<1e-8,"Incorrect sight height");
        h.assertTrue(FluidTankGauge.displayHeightPx(-1,16000)==0
                &&FluidTankGauge.displayHeightPx(1,0)==0,"Invalid tank draws fluid");
        for (var tier:FluidTankTier.TIERS) {
            h.assertTrue(FluidTankGauge.displayHeightPx(tier.capacityMb()-1,tier.capacityMb())<9,"Partial reads full");
            h.assertTrue(FluidTankGeometry.forTier(tier.id()).instrumented()==(tier.id().equals("basic") || tier.id().equals("advanced")),"Renderer affects other tier");
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_world")
    public static void worldGaugePlanesAreVisibleAndOutward(GameTestHelper h) {
        for (var geometry : FluidTankGeometry.values()) {
            if (geometry.instrumented()) checkPlanes(h, geometry);
        }
        h.succeed();
    }

    private static void checkPlanes(GameTestHelper h, FluidTankGeometry geometry) {
        h.assertTrue(geometry.gauges().size()==4,"Missing gauge");
        for (var g:geometry.gauges().values()) {
            double x=(g.leftX()+g.rightX())/2,z=(g.leftZ()+g.rightZ())/2;
            h.assertTrue(!inside(geometry,x,8,z),"Gauge center buried in opaque shell");
            h.assertTrue(inside(geometry,x-g.facing().getStepX()*.11,8,z-g.facing().getStepZ()*.11),"No opaque backing behind gauge");
            h.assertTrue(inside(geometry,g.leftX(),8,g.leftZ())&&inside(geometry,g.rightX(),8,g.rightZ()),"Seam overlaps not hidden");
            double dx=g.rightX()-g.leftX(),dz=g.rightZ()-g.leftZ();
            h.assertTrue((-dz)*g.facing().getStepX()+dx*g.facing().getStepZ()>0,"Wrong face winding");
        }
    }

    private static boolean inside(FluidTankGeometry geometry,double x,double y,double z) {
        return geometry.cubes().stream().anyMatch(c->x>c.x0()&&x<c.x1()
                &&y>c.y0()&&y<c.y1()&&z>c.z0()&&z<c.z1());
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_world")
    public static void worldGaugePacketNeedsNoOpenMenu(GameTestHelper h) {
        BlockPos pos=new BlockPos(1,1,1);
        h.setBlock(pos,ModBlocks.FLUID_TANK_BLOCKS.get("basic").get());
        var source=(FluidTankBlockEntity)h.getBlockEntity(pos);
        var handler=source.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(()->new AssertionError("No fluid handler"));
        h.assertTrue(handler.fill(new FluidStack(Fluids.WATER,8000),IFluidHandler.FluidAction.EXECUTE)==8000,"Fill failed");
        var mirror=new FluidTankBlockEntity(source.getBlockPos(),source.getBlockState());
        mirror.load(source.getUpdateTag());
        h.assertTrue(mirror.getFluidStack().getAmount()==8000,"Initial tracking tag lost amount");
        handler.drain(7999,IFluidHandler.FluidAction.EXECUTE);
        mirror.onDataPacket(null,source.getUpdatePacket());
        h.assertTrue(mirror.getFluidStack().getAmount()==1,"Delta packet needs a menu");
        handler.drain(1,IFluidHandler.FluidAction.EXECUTE);
        mirror.onDataPacket(null,source.getUpdatePacket());
        h.assertTrue(mirror.getFluidStack().isEmpty(),"Empty packet left phantom liquid");
        handler.fill(new FluidStack(Fluids.LAVA,16000),IFluidHandler.FluidAction.EXECUTE);
        mirror.onDataPacket(null,source.getUpdatePacket());
        h.assertTrue(mirror.getFluidStack().getFluid()==Fluids.LAVA&&mirror.getFluidStack().getAmount()==16000,"Fluid replacement lost");
        mirror.getFluidStack().setAmount(1);
        h.assertTrue(mirror.getFluidStack().getAmount()==16000,"Read getter exposes mutable stored state");
        h.succeed();
    }
}
