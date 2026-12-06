package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blockentity.WirelessPowerNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PortableChargerItem extends Item {
    public static final int CAPACITY = 250_000;
    public static final int TRANSFER = 12_000;

    public PortableChargerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            int moved = stack.getCapability(ForgeCapabilities.ENERGY).map(energy ->
                    WirelessPowerNetwork.chargePlayerInventory(player, TRANSFER, amount -> energy.extractEnergy(amount, false))
            ).orElse(0);
            player.displayClientMessage(Component.translatable("message.ultratech.portable_charger.charged", moved), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ICapabilityProvider() {
            private final LazyOptional<IEnergyStorage> energy = LazyOptional.of(() -> new PortableEnergyItemStackStorage(stack, CAPACITY, TRANSFER, TRANSFER));
            @Override
            public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
                return cap == ForgeCapabilities.ENERGY ? energy.cast() : LazyOptional.empty();
            }
        };
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }
    @Override
    public int getBarWidth(ItemStack stack) { return stack.getCapability(ForgeCapabilities.ENERGY).map(e -> Math.round(13.0F * e.getEnergyStored() / e.getMaxEnergyStored())).orElse(0); }
    @Override
    public int getBarColor(ItemStack stack) { return 0x38D7FF; }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int energy = stack.getCapability(ForgeCapabilities.ENERGY).map(IEnergyStorage::getEnergyStored).orElse(0);
        TechTooltip.stage(tooltip, 13);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.energy_buffer", energy + "/" + CAPACITY, "FE", TechTooltip.ENERGY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.transfer_rate", TRANSFER, "FE/t", TechTooltip.PRIMARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.loss", 0, "%", TechTooltip.SECONDARY);
        TechTooltip.parameter(tooltip, "tooltip.ultratech.param.coverage", Component.translatable("wireless_range.ultratech.inventory"), "", TechTooltip.INFO);
        TechTooltip.texture32(tooltip);
    }
}
