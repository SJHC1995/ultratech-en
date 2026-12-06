package com.halfsword.ultratech.item;

import com.halfsword.ultratech.multiblock.FormableMultiblockController;
import com.halfsword.ultratech.multiblock.MultiblockValidationIssue;
import com.halfsword.ultratech.multiblock.MultiblockValidationResult;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.Nullable;

public class MultiblockAssemblyWrenchItem extends Item {
    public MultiblockAssemblyWrenchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (context.getPlayer() instanceof ServerPlayer player
                && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FormableMultiblockController controller) {
            useOnController(player, context.getHand(), controller);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    public static void useOnController(ServerPlayer player, InteractionHand hand, FormableMultiblockController controller) {
        if (player.isShiftKeyDown() && controller.isFormed()) {
            controller.disassemble();
            player.displayClientMessage(Component.translatable("message.ultratech.multiblock.disassembled"), true);
            return;
        }

        MultiblockValidationResult result = controller.attemptForm();
        if (result.isFormed()) {
            player.displayClientMessage(Component.translatable("message.ultratech.multiblock.formed",
                    controller.getDisplayName()), true);
            return;
        }

        @Nullable MultiblockValidationIssue issue = result.firstIssue();
        if (issue != null) {
            player.displayClientMessage(Component.translatable("message.ultratech.multiblock.invalid",
                    Component.translatable(issue.expected().requirementKey()),
                    issue.worldPos().getX(), issue.worldPos().getY(), issue.worldPos().getZ()), true);
        }
    }
}
