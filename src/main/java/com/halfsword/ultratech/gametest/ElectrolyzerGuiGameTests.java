package com.halfsword.ultratech.gametest;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.blockentity.IndustrialProcessMachineBlockEntity;
import com.halfsword.ultratech.blockentity.ProcessPorts;
import com.halfsword.ultratech.menu.ElectrolyzerMenuData;
import com.halfsword.ultratech.menu.IndustrialProcessMachineMenu;
import com.halfsword.ultratech.menu.WaterElectrolyzerLayout;
import com.halfsword.ultratech.registry.ModBlocks;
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
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(UltraTech.MODID)
@PrefixGameTestTemplate(false)
public final class ElectrolyzerGuiGameTests {
    private ElectrolyzerGuiGameTests() {}

    @GameTest(template = "inventory_safety", batch = "electrolyzer_gui")
    public static void signedWireWordsAndSlots(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("water_electrolyzer").get());
        IndustrialProcessMachineBlockEntity machine = (IndustrialProcessMachineBlockEntity) helper.getBlockEntity(pos);
        machine.onLoad();
        machine.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElseThrow(IllegalStateException::new)
                .fill(new FluidStack(Fluids.WATER, 3000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 60; i++) machine.getCapability(ForgeCapabilities.ENERGY)
                .orElseThrow(IllegalStateException::new).receiveEnergy(1200, false);
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "electrolyzer-gui"));
        IndustrialProcessMachineMenu menu = new IndustrialProcessMachineMenu(1, player.getInventory(), machine);
        int top = ProcessPorts.FLUIDS + Direction.UP.ordinal();
        for (int i = 0; i < 3; i++) machine.configurePort(top);
        machine.configurePort(ProcessPorts.FLUIDS + Direction.DOWN.ordinal());
        helper.assertTrue(!machine.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).isPresent(),
                "Test needs a closed top and remapped bottom");
        SimpleContainerData mirror = new SimpleContainerData(ElectrolyzerMenuData.SIZE + ProcessPorts.SIZE);
        int[] count = {0};
        menu.setSynchronizer(new ContainerSynchronizer() {
            @Override public void sendInitialData(AbstractContainerMenu container, NonNullList<ItemStack> items,
                                                 ItemStack carried, int[] words) {
                count[0] = words.length;
                for (int index = IndustrialProcessMachineBlockEntity.DATA_COUNT; index < words.length; index++)
                    mirror.set(index - IndustrialProcessMachineBlockEntity.DATA_COUNT, (short) words[index]);
            }
            @Override public void sendSlotChange(AbstractContainerMenu container, int slot, ItemStack stack) {}
            @Override public void sendCarriedChange(AbstractContainerMenu container, ItemStack stack) {}
            @Override public void sendDataChange(AbstractContainerMenu container, int index, int value) {}
        });
        helper.assertTrue(count[0] == 15 + 40 + 18, "Expected base, instrument and port words");
        helper.assertTrue(mirror.get(ElectrolyzerMenuData.SIZE + top) == ProcessPorts.CLOSED,
                "Port word did not reach the client mirror");
        helper.assertTrue(ElectrolyzerMenuData.fluid(mirror, 3).isEmpty(),
                "Remapping bottom to input must not mirror water in the product gauge");
        helper.assertTrue(ElectrolyzerMenuData.integer(mirror, 0) == 60000,
                "Energy must survive signed 16-bit container transport");
        helper.assertTrue(ElectrolyzerMenuData.integer(mirror, 2) == 60000, "Capacity sign was lost");
        helper.assertTrue(ElectrolyzerMenuData.fluid(mirror, 0).getAmount() == 3000
                && ElectrolyzerMenuData.fluid(mirror, 0).getFluid() == Fluids.WATER,
                "Live input identity or amount did not reach the client mirror");
        helper.assertTrue(ElectrolyzerMenuData.capacity(mirror, 0) == 4000, "Per-tank capacity mismatch");
        helper.assertTrue(menu.slots.size() == 42, "Real inventory indices/count changed");
        helper.assertTrue(WaterElectrolyzerLayout.WIDTH == 176 && WaterElectrolyzerLayout.HEIGHT == 222,
                "Refined screen dimensions changed");
        helper.assertTrue(WaterElectrolyzerLayout.gaugePixels(0,4000) == 0
                && WaterElectrolyzerLayout.gaugePixels(1,4000) == 2
                && WaterElectrolyzerLayout.gaugePixels(165,4000) == 2
                && WaterElectrolyzerLayout.gaugePixels(330,4000) == 3
                && WaterElectrolyzerLayout.gaugePixels(4000,4000) == 40,
                "Minimum visibility must not turn an empty gauge into a nonempty one");
        helper.assertTrue(menu.slots.get(0).x == 8 && menu.slots.get(0).y == 106
                && menu.slots.get(3).x == 116 && menu.slots.get(6).y == 140
                && menu.slots.get(33).y == 198, "Buffers and player inventory no longer share the proposed grid");
        for (int a = 0; a < menu.slots.size(); a++) {
            var first = menu.slots.get(a);
            helper.assertTrue(first.x >= 1 && first.y >= 1
                    && first.x + 17 < WaterElectrolyzerLayout.WIDTH
                    && first.y + 17 < WaterElectrolyzerLayout.HEIGHT, "Slot frame outside GUI");
            for (int b = a + 1; b < menu.slots.size(); b++) {
                var second = menu.slots.get(b);
                helper.assertTrue(!(first.x < second.x + 16 && first.x + 16 > second.x
                        && first.y < second.y + 16 && first.y + 16 > second.y), "Real slots overlap");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "inventory_safety", batch = "electrolyzer_gui")
    public static void otherProcessMenuKeepsContract(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.INDUSTRIAL_PROCESS_MACHINES.get("primitive_kiln").get());
        IndustrialProcessMachineBlockEntity machine = (IndustrialProcessMachineBlockEntity) helper.getBlockEntity(pos);
        machine.onLoad();
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "kiln-gui"));
        IndustrialProcessMachineMenu menu = new IndustrialProcessMachineMenu(1, player.getInventory(), machine);
        int[] words = {0};
        menu.setSynchronizer(new ContainerSynchronizer() {
            @Override public void sendInitialData(AbstractContainerMenu container, NonNullList<ItemStack> items,
                                                 ItemStack carried, int[] initial) { words[0] = initial.length; }
            @Override public void sendSlotChange(AbstractContainerMenu container, int slot, ItemStack stack) {}
            @Override public void sendCarriedChange(AbstractContainerMenu container, ItemStack stack) {}
            @Override public void sendDataChange(AbstractContainerMenu container, int index, int value) {}
        });
        helper.assertTrue(words[0] == 15 && !menu.isWaterElectrolyzer(), "Another process menu got extra sync data");
        helper.assertTrue(menu.slots.get(0).x == 43 && menu.slots.get(0).y == 16
                && menu.slots.get(6).x == 8 && menu.slots.get(6).y == 84,
                "Primitive kiln or its player inventory moved");
        helper.succeed();
    }
}
