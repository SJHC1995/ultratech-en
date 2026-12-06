package com.halfsword.ultratech.command;

import com.halfsword.ultratech.content.ProgressionAudit;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * Development and acceptance-world entry point for the progression contract.
 * The command uses the live server RecipeManager, not generated-file counts.
 */
public final class UltraTechAuditCommand {
    private UltraTechAuditCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("utaudit")
                .requires(source -> source.hasPermission(2))
                .executes(context -> run(context.getSource())));
    }

    private static int run(CommandSourceStack source) {
        ProgressionAudit.Report report = ProgressionAudit.run(source.getServer());
        int errors = (int) report.findings().stream()
                .filter(finding -> finding.severity() == ProgressionAudit.Severity.ERROR)
                .count();
        int warnings = (int) report.findings().stream()
                .filter(finding -> finding.severity() == ProgressionAudit.Severity.WARNING)
                .count();
        source.sendSuccess(() -> Component.literal("UltraTech audit: " + report.researchCount()
                + " research, " + report.linkCount() + " links, " + report.milestoneCount()
                + " milestones, " + errors + " errors, " + warnings + " warnings."), false);
        report.findings().stream()
                .limit(12)
                .forEach(finding -> source.sendFailure(Component.literal("["
                        + finding.riskTag().id() + "] " + finding.subject() + ": " + finding.message())));
        return errors == 0 ? 1 : 0;
    }
}
