package com.halfsword.ultratech.command;

import com.halfsword.ultratech.content.SpaceBody;
import com.halfsword.ultratech.research.PlayerMiningRobotSavedData;
import com.halfsword.ultratech.research.PlayerProbeSavedData;
import com.halfsword.ultratech.research.SpaceInstrumentDeployment;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.List;

public final class UltraTechSpaceCommand {
    private UltraTechSpaceCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("utspace")
                .then(Commands.literal("deploy")
                        .executes(context -> deployMiningRobots(context.getSource(),
                                List.of(context.getSource().getPlayerOrException()), 4))
                        .then(Commands.argument("robotsPerBody", IntegerArgumentType.integer(1, 64))
                                .executes(context -> deployMiningRobots(context.getSource(),
                                        List.of(context.getSource().getPlayerOrException()),
                                        IntegerArgumentType.getInteger(context, "robotsPerBody")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> deployMiningRobots(context.getSource(),
                                                EntityArgument.getPlayers(context, "targets"),
                                                IntegerArgumentType.getInteger(context, "robotsPerBody"))))))
                .then(instrumentRoot());

        dispatcher.register(root);
        dispatcher.register(Commands.literal("utspacedeploy")
                .executes(context -> deployMiningRobots(context.getSource(),
                        List.of(context.getSource().getPlayerOrException()), 4))
                .then(Commands.argument("robotsPerBody", IntegerArgumentType.integer(1, 64))
                        .executes(context -> deployMiningRobots(context.getSource(),
                                List.of(context.getSource().getPlayerOrException()),
                                IntegerArgumentType.getInteger(context, "robotsPerBody")))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> instrumentRoot() {
        return Commands.literal("instruments")
                .then(instrumentAction("add", true))
                .then(instrumentAction("remove", false));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> instrumentAction(String name, boolean deploy) {
        LiteralArgumentBuilder<CommandSourceStack> action = Commands.literal(name)
                .then(instrumentTarget("all", SpaceInstrumentDeployment.ALL_BODIES, deploy));
        for (SpaceBody body : SpaceBody.IMPLEMENTED) {
            action.then(instrumentTarget(body.chartBody(), body.index(), deploy));
        }
        return action;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> instrumentTarget(String name, int bodyIndex, boolean deploy) {
        return Commands.literal(name)
                .executes(context -> applyInstruments(context.getSource(),
                        List.of(context.getSource().getPlayerOrException()), bodyIndex, deploy))
                .then(Commands.argument("targets", EntityArgument.players())
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> applyInstruments(context.getSource(),
                                EntityArgument.getPlayers(context, "targets"), bodyIndex, deploy)));
    }

    private static int applyInstruments(CommandSourceStack source, Collection<ServerPlayer> targets, int bodyIndex, boolean deploy) {
        SpaceInstrumentDeployment.Result result = SpaceInstrumentDeployment.apply(source.getServer(), targets, bodyIndex, deploy);
        source.sendSuccess(result::sourceMessage, true);
        return result.probeChanges() + result.relayChanges() + result.robotChanges();
    }

    private static int deployMiningRobots(CommandSourceStack source, Collection<ServerPlayer> targets, int robotsPerBody) {
        PlayerProbeSavedData probeData = PlayerProbeSavedData.get(source.getServer());
        PlayerMiningRobotSavedData miningData = PlayerMiningRobotSavedData.get(source.getServer());
        int totalInserted = 0;
        for (ServerPlayer player : targets) {
            PlayerProbeSavedData.ProbeState probes = probeData.getOrCreate(player.getUUID());
            PlayerMiningRobotSavedData.MiningState mining = miningData.getOrCreate(player.getUUID());
            int inserted = mining.deployAllDiscovered(probes, robotsPerBody);
            totalInserted += inserted;
            player.displayClientMessage(Component.translatable("message.ultratech.space_command.deploy.self", inserted), true);
        }
        miningData.setDirty();
        int insertedTotal = totalInserted;
        int playerCount = targets.size();
        source.sendSuccess(() -> Component.translatable("message.ultratech.space_command.deploy.success", insertedTotal, playerCount), true);
        return totalInserted;
    }
}
