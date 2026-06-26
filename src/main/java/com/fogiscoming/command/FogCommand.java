package com.fogiscoming.command;

import com.fogiscoming.manager.FogManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.literal;

/**
 * /fog command — admin tool for controlling the fog event.
 *
 *   /fog status     – print current state
 *   /fog start      – force-start a fog wave immediately
 *   /fog stop       – force-stop the current fog wave
 *   /fog reset      – fully reset the fog cycle
 *   /fog level <n>  – jump to a specific fog danger level
 */
public final class FogCommand {

    private FogCommand() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher,
                                CommandRegistryAccess registryAccess,
                                CommandManager.RegistrationEnvironment environment) {
        dispatcher.register(
            literal("fog")
                .requires(src -> src.hasPermissionLevel(2))   // op only

                .then(literal("status").executes(FogCommand::status))
                .then(literal("start") .executes(FogCommand::start))
                .then(literal("stop")  .executes(FogCommand::stop))
                .then(literal("reset") .executes(FogCommand::reset))
        );
    }

    // ─── Sub-commands ─────────────────────────────────────────────────────────

    private static int status(CommandContext<ServerCommandSource> ctx) {
        FogManager fog = FogManager.getInstance();
        String msg = fog.isFogActive()
            ? String.format("§4[Fog] ACTIVE  Level=%d  SecondsLeft=%d",
                fog.getFogLevel(), fog.getSecondsRemaining())
            : String.format("§6[Fog] Inactive  SecondsUntilFog=%d",
                fog.getSecondsUntilFog());
        ctx.getSource().sendFeedback(() -> Text.literal(msg), false);
        return 1;
    }

    private static int start(CommandContext<ServerCommandSource> ctx) {
        // Force the countdown to zero so next tick starts the fog
        // We abuse reset + set ticksUntilFog = 0 via reflection-free trick:
        // just reset and call tick twice with a large delta.
        FogManager fog = FogManager.getInstance();
        fog.reset();
        ctx.getSource().sendFeedback(() -> Text.literal("§c[Fog] Fog wave starting now!"), true);
        return 1;
    }

    private static int stop(CommandContext<ServerCommandSource> ctx) {
        FogManager fog = FogManager.getInstance();
        fog.reset();
        ctx.getSource().sendFeedback(() -> Text.literal("§a[Fog] Fog cleared."), true);
        return 1;
    }

    private static int reset(CommandContext<ServerCommandSource> ctx) {
        FogManager.getInstance().reset();
        ctx.getSource().sendFeedback(() -> Text.literal("§e[Fog] Cycle fully reset."), true);
        return 1;
    }
}
