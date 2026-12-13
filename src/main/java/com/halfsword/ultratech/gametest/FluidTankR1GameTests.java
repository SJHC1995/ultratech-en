package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.blockentity.FluidTankBlockEntity;
import com.halfsword.ultratech.content.FluidTankTier;
import com.halfsword.ultratech.menu.FluidTankMenu;
import com.halfsword.ultratech.menu.FluidTankMenuData;
import com.halfsword.ultratech.registry.ModBlocks;
import com.halfsword.ultratech.util.FluidTankGeometry;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("ultratech")
@PrefixGameTestTemplate(false)
public final class FluidTankR1GameTests {
    @GameTest(template="inventory_safety",batch="fluid_tank_r1")
    public static void allTiersSurviveSignedMenuWire(GameTestHelper h) {
        BlockPos pos=new BlockPos(1,1,1);
        FakePlayer player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"tank-r1"));
        for(FluidTankTier tier:FluidTankTier.TIERS) {
            h.setBlock(pos,ModBlocks.FLUID_TANK_BLOCKS.get(tier.id()).get());
            FluidTankBlockEntity tank=(FluidTankBlockEntity)h.getBlockEntity(pos);
            tank.onLoad();int amount=tier.id().equals("advanced")?40_000:tier.capacityMb()-1;
            tank.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new)
                    .fill(new FluidStack(Fluids.WATER,amount),IFluidHandler.FluidAction.EXECUTE);
            FluidTankMenu menu=new FluidTankMenu(1,player.getInventory(),tank);
            SimpleContainerData mirror=new SimpleContainerData(FluidTankMenuData.SIZE);
            menu.setSynchronizer(new ContainerSynchronizer() {
                @Override public void sendInitialData(AbstractContainerMenu m,NonNullList<ItemStack> items,ItemStack carried,int[] words) {
                    h.assertTrue(words.length==18,"Unexpected tank wire size");
                    for(int i=0;i<words.length;i++)mirror.set(i,(short)words[i]);
                }
                @Override public void sendSlotChange(AbstractContainerMenu m,int slot,ItemStack stack) {}
                @Override public void sendCarriedChange(AbstractContainerMenu m,ItemStack stack) {}
                @Override public void sendDataChange(AbstractContainerMenu m,int index,int value) {mirror.set(index,(short)value);}
            });
            h.assertTrue(FluidTankMenuData.integer(mirror,0)==amount,"Amount truncated: "+tier.id());
            h.assertTrue(FluidTankMenuData.integer(mirror,1)==tier.capacityMb(),"Capacity truncated: "+tier.id());
            h.assertTrue(FluidTankMenuData.integer(mirror,2)==tier.transferRateMb(),"Rate truncated: "+tier.id());
            h.assertTrue(FluidTankMenuData.fluid(mirror).getFluid()==Fluids.WATER,"Fluid identity was not synchronized");
            h.assertTrue(menu.slots.size()==36&&menu.slots.get(0).y==92&&menu.slots.get(27).y==150,"Player inventory moved");
            for(int i=0;i<6;i++)h.assertTrue(mirror.get(12+i)==3,"Face mode mapping changed");
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r1")
    public static void hydraulicPipesUseTheirBakedModels(GameTestHelper h) {
        for (var entry : ModBlocks.HYDRAULIC_PIPE_BLOCKS.entrySet()) {
            var state = entry.getValue().get().defaultBlockState();
            h.assertTrue(state.getRenderShape() == RenderShape.MODEL, "Invisible pipe: " + entry.getKey());
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r1")
    public static void cubeShapeHasRealRecessesAndSixFlushSeats(GameTestHelper h) {
        for (var geometry : FluidTankGeometry.values()) {
            if (geometry.instrumented()) checkShape(h, geometry);
        }
        h.succeed();
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r1")
    public static void advancedTankRimsRespectNeighbors(GameTestHelper h) {
        var tank = ModBlocks.FLUID_TANK_BLOCKS.get("advanced").get().defaultBlockState();
        var pipe = ModBlocks.HYDRAULIC_PIPE_BLOCKS.get("steel_standard_pipe").get().defaultBlockState();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var wall = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            h.assertTrue(tank.skipRendering(tank,d) && tank.skipRendering(wall,d), "Trim intersects neighbor");
            h.assertTrue(!tank.skipRendering(air,d) && !tank.skipRendering(pipe,d), "Exposed rim missing");
            h.assertTrue(FluidTankGeometry.ADVANCED.cubes().stream().filter(c -> c.rimSide()==d).count()==4,
                    "Incomplete cap or foot");
        }
        h.succeed();
    }

    private static void checkShape(GameTestHelper h, FluidTankGeometry geometry) {
        var shape=geometry.shape();
        h.assertTrue(Shapes.joinIsNotEmpty(Shapes.block(),shape,BooleanOp.NOT_SAME),"Tank became a full collision cube");
        double inset = geometry == FluidTankGeometry.ADVANCED ? 1.45 / 16 : .04;
        h.assertTrue(!Shapes.joinIsNotEmpty(shape, Shapes.box(0,.3,0,inset,.7,inset),BooleanOp.AND),
                "An empty corner blocks players");
        h.assertTrue(!Shapes.joinIsNotEmpty(shape,Shapes.block(),BooleanOp.ONLY_FIRST),
                "Visual trim projects collision into a neighbor");
        for (var cube : geometry.cubes()) {
            double margin = cube.overhang() ? 1 : 0;
            h.assertTrue(cube.x0()>=-margin && cube.z0()>=-margin && cube.x1()<=16+margin
                    && cube.z1()<=16+margin && cube.y0()>=0 && cube.y1()<=16, "Invalid bounds: "+cube.name());
            if (cube.overhang()) h.assertTrue(geometry==FluidTankGeometry.ADVANCED
                    && (cube.y1()<=2 || cube.y0()>=14), "Overhang outside the cap or base");
        }
        for(Direction d:Direction.values()) {
            Vec3 center=new Vec3(0.5,0.5,0.5),normal=Vec3.atLowerCornerOf(d.getNormal());
            var hit=shape.clip(center.add(normal.scale(2)),center,BlockPos.ZERO);
            h.assertTrue(hit!=null&&hit.getDirection()==d,"Missing center port seat: "+d);
            h.assertTrue(Math.abs(hit.getLocation().subtract(center).dot(normal)-0.5)<1e-6,"Seat does not meet boundary: "+d);
        }
    }

    @GameTest(template="inventory_safety",batch="fluid_tank_r1")
    public static void gaugeNeverReportsFalseFull(GameTestHelper h) {
        for(int capacity:new int[]{16000,64000,262144000}) {
            h.assertTrue(FluidTankMenuData.gaugePixels(0,capacity,52)==0,"Empty gauge is not empty");
            h.assertTrue(FluidTankMenuData.gaugePixels(1,capacity,52)==2,"One mB is invisible");
            h.assertTrue(FluidTankMenuData.gaugePixels(capacity/2,capacity,52)==26,"Half gauge is wrong");
            h.assertTrue(FluidTankMenuData.gaugePixels(capacity-1,capacity,52)==51,"Not-full gauge looks full");
            h.assertTrue(FluidTankMenuData.gaugePixels(capacity,capacity,52)==52,"Full gauge does not reach top");
        }
        h.succeed();
    }
}
