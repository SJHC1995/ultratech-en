package com.halfsword.ultratech.menu;

import com.halfsword.ultratech.blockentity.ResearchTerminalBlockEntity;
import com.halfsword.ultratech.item.IdentityCardItem;
import com.halfsword.ultratech.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.math.BigInteger;
import java.util.Locale;
import java.util.UUID;

public class ResearchTerminalMenu extends AbstractContainerMenu {
    public static final int MACHINE_SLOT_COUNT = ResearchTerminalBlockEntity.SLOT_COUNT;
    public static final int DATA_SLOT_COUNT = 36;

    private final ResearchTerminalBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;
    private final UUID playerId;

    public ResearchTerminalMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), playerInventory.player.getUUID(), new SimpleContainerData(DATA_SLOT_COUNT));
    }

    public ResearchTerminalMenu(int containerId, Inventory playerInventory, ResearchTerminalBlockEntity blockEntity, UUID playerId) {
        this(containerId, playerInventory, blockEntity, playerId, blockEntity.createDataFor(playerId));
    }

    private ResearchTerminalMenu(int containerId, Inventory playerInventory, ResearchTerminalBlockEntity blockEntity, UUID playerId, ContainerData data) {
        super(ModMenuTypes.RESEARCH_TERMINAL.get(), containerId);
        this.blockEntity = blockEntity;
        this.level = playerInventory.player.level();
        this.data = data;
        this.playerId = playerId;
        addDataSlots(data);
    }

    private static ResearchTerminalBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (blockEntity instanceof ResearchTerminalBlockEntity terminal) {
            return terminal;
        }
        throw new IllegalStateException("Research terminal block entity was missing on client menu open");
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            if (id == 0) {
                blockEntity.requestResearch(serverPlayer);
                return true;
            }
            if (id == 1) {
                blockEntity.upgradeSpaceSuitTier(serverPlayer);
                return true;
            }
        }
        if (id == 0) {
            if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                blockEntity.requestResearch(serverPlayer);
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !blockEntity.isRemoved()
                && level.getBlockEntity(blockEntity.getBlockPos()) == blockEntity
                && player.distanceToSqr(blockEntity.getBlockPos().getX() + 0.5D, blockEntity.getBlockPos().getY() + 0.5D, blockEntity.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    public int progressHundredths() { return data.get(0); }
    public int progressPercent() { return progressHundredths() / 100; }
    public String progressPercentText() { return String.format(Locale.ROOT, "%.2f%%", progressHundredths() / 100.0D); }
    public int maxProgress() { return data.get(1); }
    public int energy() { return data.get(2); }
    public int maxEnergy() { return data.get(3); }
    public String energyDisplay() { return formatCompact(data.get(21), data.get(22)); }
    public String energyCapacityDisplay() { return formatCompact(data.get(23), data.get(24)); }
    public String computeStoredDisplay() { return formatComputeCompact(data.get(4), data.get(5)); }
    public String computeCapacityDisplay() { return formatComputeCompact(data.get(6), data.get(7)); }
    public String productionPerTickDisplay() { return formatComputeCompact(data.get(8), data.get(9)); }
    public boolean hasProduction() { return data.get(8) != 0; }
    public boolean hasComputeSupply(BigInteger requiredPerTick) {
        if (data.get(8) < 0) {
            return true;
        }
        if (requiredPerTick == null || requiredPerTick.signum() <= 0) {
            return true;
        }
        return compactAsBigInteger(data.get(8), data.get(9))
                .compareTo(requiredPerTick) >= 0;
    }
    public String estimatedCompletionText() {
        double production = compactAsDouble(data.get(8), data.get(9));
        double remaining = Math.max(0.0D,
                compactAsDouble(data.get(14), data.get(15)) - compactAsDouble(data.get(4), data.get(5)));
        if (production <= 0.0D || !Double.isFinite(production)) {
            return "--";
        }
        long seconds = Math.max(0L, (long) Math.ceil(remaining / production / 20.0D));
        if (seconds >= 3_600L) {
            return (seconds / 3_600L) + "h " + (seconds % 3_600L) / 60L + "m";
        }
        if (seconds >= 60L) {
            return (seconds / 60L) + "m " + (seconds % 60L) + "s";
        }
        return seconds + "s";
    }
    public int unlockedStage() { return data.get(10); }
    public int queueStage() { return data.get(11); }
    public int processorTierIndex() { return data.get(12); }
    public int storageTierIndex() { return data.get(13); }
    public String researchCostDisplay() { return formatComputeCompact(data.get(14), data.get(15)); }
    public String energyCostDisplay() { return formatCompact(data.get(16), data.get(17)); }
    public boolean canRunResearch() { return data.get(18) > 0; }
    public int processorDurabilityPercent() { return data.get(19); }
    public int storageDurabilityPercent() { return data.get(20); }
    public int terminalTierIndex() { return data.get(25); }
    public int terminalStageCap() { return data.get(26); }
    public boolean researchRequested() { return data.get(27) > 0; }
    public boolean researchRequestRejected() { return data.get(32) > 0; }
    public int completedBranchCount() { return data.get(33); }
    public int requiredBranchCount() { return data.get(34); }
    public boolean finalBranchesComplete() { return data.get(35) > 0; }
    public int spaceSuitTier() { return data.get(28); }
    public boolean hasAuthorizedIdentityCard(Player player) {
        return player.getInventory().items.stream()
                .anyMatch(stack -> stack.getItem() instanceof IdentityCardItem
                        && IdentityCardItem.isBound(stack)
                        && playerId.equals(IdentityCardItem.ownerUuid(stack)));
    }
    public int onlineDeviceCount() { return data.get(30); }
    public String spaceSuitUpgradeCostDisplay() { return formatComputeCompact(data.get(31), 0); }
    public BlockPos terminalPosition() { return blockEntity.terminalPosition(); }

    public int energyScaled(int width) {
        return (int) Math.min(width, Math.max(0L, energy()) * width / Math.max(1, maxEnergy()));
    }

    public int computeScaled(int width) {
        if (data.get(6) < 0) {
            return width;
        }
        double capacity = compactAsDouble(data.get(6), data.get(7));
        if (capacity <= 0.0D) {
            return 0;
        }
        double ratio = compactAsDouble(data.get(4), data.get(5)) / capacity;
        return (int) Math.min(width, Math.max(0.0D, ratio) * width);
    }

    public int researchScaled(int width) {
        return (int) Math.min(width, Math.max(0L, progressHundredths()) * width / Math.max(1L, maxProgress()));
    }

    private static double compactAsDouble(int mantissa, int exponent) {
        if (mantissa < 0) {
            return Double.POSITIVE_INFINITY;
        }
        if (mantissa <= 0) {
            return 0.0D;
        }
        return mantissa * Math.pow(10.0D, exponent);
    }

    private static String formatCompact(int mantissa, int exponent) {
        if (mantissa < 0) {
            return "\u221E";
        }
        if (mantissa <= 0) {
            return "0";
        }
        BigInteger value = BigInteger.valueOf(mantissa).multiply(BigInteger.TEN.pow(Math.max(0, exponent)));
        return com.halfsword.ultratech.content.ComputeTier.formatAmount(value);
    }

    private static String formatComputeCompact(int mantissa, int exponent) {
        if (mantissa < 0) {
            return "\u221E";
        }
        if (mantissa <= 0) {
            return "0 FloPS";
        }
        BigInteger value = BigInteger.valueOf(mantissa).multiply(BigInteger.TEN.pow(Math.max(0, exponent)));
        return com.halfsword.ultratech.content.ComputeTier.formatCompute(value);
    }

    private static BigInteger compactAsBigInteger(int mantissa, int exponent) {
        if (mantissa <= 0) {
            return BigInteger.ZERO;
        }
        return BigInteger.valueOf(mantissa).multiply(BigInteger.TEN.pow(Math.max(0, exponent)));
    }
}
