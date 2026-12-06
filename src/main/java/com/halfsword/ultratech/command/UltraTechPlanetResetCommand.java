package com.halfsword.ultratech.command;

import com.halfsword.ultratech.item.PlanetResetSealItem;
import com.halfsword.ultratech.registry.ModItems;
import com.halfsword.ultratech.util.DimensionResetManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;

public final class UltraTechPlanetResetCommand {
    private UltraTechPlanetResetCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("utplanetseal")
                .requires(source -> source.hasPermission(4))
                .then(Commands.literal("set")
                        .then(Commands.argument("dimension", ResourceLocationArgument.id())
                                .executes(context -> setHeldSealTarget(context.getSource(), ResourceLocationArgument.getId(context, "dimension")))))
                .then(Commands.literal("schedule")
                        .then(Commands.argument("dimension", ResourceLocationArgument.id())
                                .executes(context -> schedule(context.getSource(), ResourceLocationArgument.getId(context, "dimension")))))
                .then(Commands.literal("clearqueue")
                        .executes(context -> clearQueue(context.getSource()))));
    }

    private static int setHeldSealTarget(CommandSourceStack source, ResourceLocation dimension) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.PLANET_RESET_SEAL.get())) {
            stack = player.getOffhandItem();
        }
        if (!stack.is(ModItems.PLANET_RESET_SEAL.get())) {
            source.sendFailure(Component.translatable("command.ultratech.planet_reset_seal.need_held"));
            return 0;
        }
        PlanetResetSealItem.setTargetDimension(stack, dimension);
        source.sendSuccess(() -> Component.translatable("command.ultratech.planet_reset_seal.set", dimension.toString()).withStyle(ChatFormatting.AQUA), true);
        return 1;
    }

    private static int schedule(CommandSourceStack source, ResourceLocation dimension) {
        try {
            DimensionResetManager.scheduleReset(source.getServer(), dimension);
            source.sendSuccess(() -> Component.translatable("command.ultratech.planet_reset_seal.scheduled", dimension.toString()).withStyle(ChatFormatting.GOLD), true);
            return 1;
        } catch (IOException exception) {
            source.sendFailure(Component.translatable("command.ultratech.planet_reset_seal.schedule_failed"));
            return 0;
        }
    }

    private static int clearQueue(CommandSourceStack source) {
        try {
            DimensionResetManager.clearQueue(source.getServer());
            source.sendSuccess(() -> Component.translatable("command.ultratech.planet_reset_seal.clearqueue").withStyle(ChatFormatting.GREEN), true);
            return 1;
        } catch (IOException exception) {
            source.sendFailure(Component.translatable("command.ultratech.planet_reset_seal.clearqueue_failed"));
            return 0;
        }
    }
}
