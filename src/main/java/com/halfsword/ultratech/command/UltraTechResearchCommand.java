package com.halfsword.ultratech.command;

import com.halfsword.ultratech.research.PlayerResearchSavedData;
import com.halfsword.ultratech.content.UltraResearchCatalog;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;

public final class UltraTechResearchCommand {
    private UltraTechResearchCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("utresearch")
                .then(Commands.literal("stage")
                        .then(Commands.argument("level", IntegerArgumentType.integer(0, 30))
                                .executes(context -> setStage(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "level"),
                                        List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> setStage(context.getSource(),
                                                IntegerArgumentType.getInteger(context, "level"),
                                                EntityArgument.getPlayers(context, "targets"))))))
                .then(Commands.literal("set")
                        .then(Commands.argument("level", IntegerArgumentType.integer(0, 30))
                                .executes(context -> setStage(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "level"),
                                        List.of(context.getSource().getPlayerOrException())))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> setStage(context.getSource(),
                                                IntegerArgumentType.getInteger(context, "level"),
                                                EntityArgument.getPlayers(context, "targets"))))))
                .then(Commands.literal("clear")
                        .executes(context -> clearResearch(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> clearResearch(context.getSource(), EntityArgument.getPlayers(context, "targets")))));

        for (int stage = 0; stage <= 30; stage++) {
            final int level = stage;
            root.then(Commands.literal("stage" + level)
                    .executes(context -> setStage(context.getSource(), level, List.of(context.getSource().getPlayerOrException())))
                    .then(Commands.argument("targets", EntityArgument.players())
                            .requires(source -> source.hasPermission(2))
                            .executes(context -> setStage(context.getSource(), level, EntityArgument.getPlayers(context, "targets")))));
            root.then(Commands.literal("set" + level)
                    .executes(context -> setStage(context.getSource(), level, List.of(context.getSource().getPlayerOrException())))
                    .then(Commands.argument("targets", EntityArgument.players())
                            .requires(source -> source.hasPermission(2))
                            .executes(context -> setStage(context.getSource(), level, EntityArgument.getPlayers(context, "targets")))));
        }

        dispatcher.register(root);
        dispatcher.register(Commands.literal("researchclear")
                .executes(context -> clearResearch(context.getSource(), List.of(context.getSource().getPlayerOrException())))
                .then(Commands.argument("targets", EntityArgument.players())
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> clearResearch(context.getSource(), EntityArgument.getPlayers(context, "targets")))));
    }

    private static int setStage30(CommandSourceStack source, Collection<ServerPlayer> targets) {
        return setStage(source, 30, targets);
    }

    private static int setStage(CommandSourceStack source, int stage, Collection<ServerPlayer> targets) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(source.getServer());
        int clampedStage = Math.max(0, Math.min(30, stage));
        for (ServerPlayer player : targets) {
            PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
            research.setUnlockedStage(clampedStage);
            research.setComputeStored(BigInteger.ZERO);
            if (clampedStage >= 30) {
                research.unlockAllBlueprints(UltraResearchCatalog.researchEntries().stream()
                        .filter(entry -> !entry.stageMachine())
                        .map(UltraResearchCatalog.ResearchEntry::id)
                        .toList());
            }
            player.displayClientMessage(Component.translatable("message.ultratech.research_command.stage.self", clampedStage), true);
        }
        savedData.setDirty();
        source.sendSuccess(() -> Component.translatable("message.ultratech.research_command.stage.success", clampedStage, targets.size()), true);
        return targets.size();
    }

    private static int clearResearch(CommandSourceStack source, Collection<ServerPlayer> targets) {
        PlayerResearchSavedData savedData = PlayerResearchSavedData.get(source.getServer());
        for (ServerPlayer player : targets) {
            PlayerResearchSavedData.PlayerResearch research = savedData.getOrCreate(player.getUUID());
            research.setUnlockedStage(0);
            research.setComputeStored(BigInteger.ZERO);
            research.clearKnowledge();
            research.clearResearchedBlueprints();
            player.displayClientMessage(Component.translatable("message.ultratech.research_command.clear.self"), true);
        }
        savedData.setDirty();
        source.sendSuccess(() -> Component.translatable("message.ultratech.research_command.clear.success", targets.size()), true);
        return targets.size();
    }
}
