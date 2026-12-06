package com.halfsword.ultratech.blockentity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public interface MaintainableMachine {
    boolean repairWithWrench(Player player, InteractionHand hand);

    int maintenancePercent();
}
