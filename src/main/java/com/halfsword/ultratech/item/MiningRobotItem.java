package com.halfsword.ultratech.item;

import com.halfsword.ultratech.content.MiningRobotKind;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class MiningRobotItem extends Item {
    private final MiningRobotKind kind;
    private final int tier;

    public MiningRobotItem(Properties properties, MiningRobotKind kind, int tier) {
        super(properties);
        this.kind = kind;
        this.tier = Math.max(1, Math.min(7, tier));
    }

    public MiningRobotKind kind() {
        return kind;
    }

    public int tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ultratech.mining_robot.kind", Component.translatable(kind.nameKey())));
        tooltip.add(Component.translatable("tooltip.ultratech.mining_robot.tier", tier));
        tooltip.add(Component.translatable("tooltip.ultratech.mining_robot.environment", minBodyHint()));
        tooltip.add(Component.translatable("tooltip.ultratech.mining_robot.cluster"));
    }

    private Component minBodyHint() {
        if (tier >= 5) {
            return Component.translatable("tooltip.ultratech.mining_robot.environment.deep");
        }
        if (tier >= 3) {
            return Component.translatable("tooltip.ultratech.mining_robot.environment.hot");
        }
        return Component.translatable("tooltip.ultratech.mining_robot.environment.basic");
    }
}
