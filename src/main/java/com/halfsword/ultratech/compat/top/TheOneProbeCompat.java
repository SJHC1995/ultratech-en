package com.halfsword.ultratech.compat.top;

import com.halfsword.ultratech.UltraTech;
import com.halfsword.ultratech.block.WaterWheelBlock;
import com.halfsword.ultratech.block.WaterWheelPlaceholderBlock;
import com.halfsword.ultratech.blockentity.BasicCrusherBlockEntity;
import com.halfsword.ultratech.blockentity.CreativeEnergyCoreBlockEntity;
import com.halfsword.ultratech.blockentity.ConduitBundleBlockEntity;
import com.halfsword.ultratech.blockentity.WaterWheelBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import mcjty.theoneprobe.api.IBlockDisplayOverride;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.IProgressStyle;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.NumberFormat;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.items.ItemStackHandler;

import java.util.function.Function;

public class TheOneProbeCompat {
    public static void register() {
        InterModComms.sendTo("theoneprobe", "getTheOneProbe", GetTheOneProbe::new);
    }

    public static class GetTheOneProbe implements Function<ITheOneProbe, Void> {
        @Override
        public Void apply(ITheOneProbe probe) {
            probe.registerBlockDisplayOverride(new UltraTechBlockDisplayOverride());
            probe.registerProvider(new UltraTechProbeProvider());
            return null;
        }
    }

    private static class UltraTechBlockDisplayOverride implements IBlockDisplayOverride {
        @Override
        public boolean overrideStandardInfo(ProbeMode mode, IProbeInfo probeInfo, Player player, Level level, BlockState blockState, IProbeHitData data) {
            if (!(blockState.getBlock() instanceof WaterWheelPlaceholderBlock)) {
                return false;
            }
            BlockPos masterPos = WaterWheelBlock.masterFromPart(data.getPos(), blockState);
            BlockState masterState = level.getBlockState(masterPos);
            if (!(masterState.getBlock() instanceof WaterWheelBlock)) {
                return false;
            }
            probeInfo.itemLabel(new ItemStack(ModBlocks.STAGE_MACHINES.get("water_wheel").get()));
            return true;
        }
    }

    private static class UltraTechProbeProvider implements IProbeInfoProvider {
        @Override
        public ResourceLocation getID() {
            return UltraTech.id("top_provider");
        }

        @Override
        public void addProbeInfo(ProbeMode mode, IProbeInfo probeInfo, Player player, Level level, BlockState blockState, IProbeHitData data) {
            BlockEntity blockEntity = level.getBlockEntity(data.getPos());
            if (blockState.getBlock() instanceof WaterWheelPlaceholderBlock) {
                BlockPos masterPos = WaterWheelBlock.masterFromPart(data.getPos(), blockState);
                blockEntity = level.getBlockEntity(masterPos);
            }
            if (blockEntity instanceof ConduitBundleBlockEntity bundle) {
                addConduitInfo(mode, probeInfo, bundle);
            } else if (blockEntity instanceof BasicCrusherBlockEntity crusher) {
                addCrusherInfo(probeInfo, crusher);
            } else if (blockEntity instanceof CreativeEnergyCoreBlockEntity core) {
                addCreativeEnergyCoreInfo(probeInfo, core);
            } else if (blockEntity instanceof WaterWheelBlockEntity wheel) {
                addWaterWheelInfo(probeInfo, wheel);
            }
        }

        private void addConduitInfo(ProbeMode mode, IProbeInfo info, ConduitBundleBlockEntity bundle) {
            // Read the server-owned installed catalog; never trust picked-stack NBT.
            // Recovery stacks are plain count-one catalog items and are not consumed.
            java.util.List<ItemStack> installed = bundle.installedConduitDrops();
            if (installed.isEmpty()) return;
            if (installed.size() == 1) {
                ItemStack stack = installed.get(0);
                info.horizontal().item(stack).text(stack.getHoverName());
                return;
            }
            info.text(Component.translatable("top.ultratech.conduit_bundle.installed",
                    installed.size(), ConduitBundleBlockEntity.MAX_CONDUIT_KINDS));
            if (mode == ProbeMode.EXTENDED || mode == ProbeMode.DEBUG) {
                for (ItemStack stack : installed) info.horizontal().item(stack).text(stack.getHoverName());
            } else {
                IProbeInfo row = info.horizontal();
                for (ItemStack stack : installed) row.item(stack);
            }
        }

        private void addWaterWheelInfo(IProbeInfo probeInfo, WaterWheelBlockEntity wheel) {
            int outputMilliSu = wheel.getData().get(2);
            int deliveredMilliSu = wheel.getData().get(3);
            int contacts = wheel.getData().get(1);
            int flowScore = wheel.getData().get(10);
            probeInfo.text(Component.translatable("top.ultratech.water_wheel.output",
                    String.format(java.util.Locale.ROOT, "%.2f", outputMilliSu / 1000.0D)));
            probeInfo.text(Component.translatable("top.ultratech.water_wheel.delivered",
                    String.format(java.util.Locale.ROOT, "%.2f", deliveredMilliSu / 1000.0D)));
            probeInfo.text(Component.translatable("top.ultratech.water_wheel.contacts", contacts));
            probeInfo.text(Component.translatable("top.ultratech.water_wheel.flow", flowScore));
        }

        private void addCreativeEnergyCoreInfo(IProbeInfo probeInfo, CreativeEnergyCoreBlockEntity core) {
            probeInfo.text(Component.translatable("top.ultratech.machine.creative_energy_core"));
            probeInfo.text(Component.translatable("top.ultratech.creative_energy_core.per_side_output",
                    CreativeEnergyCoreBlockEntity.formatFe(CreativeEnergyCoreBlockEntity.PER_SIDE_OUTPUT)));
            probeInfo.text(Component.translatable("top.ultratech.creative_energy_core.last_output",
                    CreativeEnergyCoreBlockEntity.formatFe(core.lastOutputPerTick())));
        }

        private void addCrusherInfo(IProbeInfo probeInfo, BasicCrusherBlockEntity crusher) {
            probeInfo.text(Component.translatable("top.ultratech.machine.basic_crusher"));

            IProgressStyle progressStyle = probeInfo.defaultProgressStyle()
                    .copy()
                    .suffix(Component.literal("%"))
                    .numberFormat(NumberFormat.NONE)
                    .width(120)
                    .height(8)
                    .borderColor(0xFF111820)
                    .backgroundColor(0xFF25313D)
                    .filledColor(0xFFFFA43A)
                    .alternateFilledColor(0xFFFF5A21);

            int maxProgress = Math.max(1, crusher.getMaxProgress());
            int progressPercent = crusher.getProgress() * 100 / maxProgress;
            probeInfo.progress(progressPercent, 100, progressStyle);

            IProgressStyle fuelStyle = probeInfo.defaultProgressStyle()
                    .copy()
                    .suffix(Component.literal(" t"))
                    .numberFormat(NumberFormat.FULL)
                    .width(120)
                    .height(8)
                    .borderColor(0xFF111820)
                    .backgroundColor(0xFF251A12)
                    .filledColor(0xFFFFE86A)
                    .alternateFilledColor(0xFFFF5B1A);

            probeInfo.progress(crusher.getBurnTime(), Math.max(1, crusher.getMaxBurnTime()), fuelStyle);

            ItemStackHandler handler = crusher.getItemHandler();
            ItemStack input = handler.getStackInSlot(BasicCrusherBlockEntity.INPUT_SLOT);
            ItemStack output = handler.getStackInSlot(BasicCrusherBlockEntity.OUTPUT_SLOT);

            IProbeInfo row = probeInfo.horizontal();
            if (!input.isEmpty()) {
                row.item(input).text(Component.translatable("top.ultratech.input"));
            }
            if (!output.isEmpty()) {
                row.item(output).text(Component.translatable("top.ultratech.output"));
            }
        }
    }
}
