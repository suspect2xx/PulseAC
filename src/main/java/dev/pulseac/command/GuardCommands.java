package dev.pulseac.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;

public final class GuardCommands {
    private GuardCommands() {}

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, CheckManager manager) {
        dispatcher.register(buildRoot("pulseac", manager));
        dispatcher.register(buildRoot("pulse", manager));
        dispatcher.register(buildRoot("ac", manager));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> buildRoot(String literal, CheckManager manager) {
        return CommandManager.literal(literal)
                .requires(source -> source.hasPermissionLevel(2))
                .executes(ctx -> {
                    boolean on = manager.getConfig().enabled;
                    ctx.getSource().sendFeedback(() -> Text.literal("§6§lPulseAC v0.1.0-alpha §7[" + (on ? "§aВКЛ" : "§cВЫКЛ") + "§7] | Команды: §eon, off, alerts, checks, toggle <check>, status <player>, reset <player>, exempt <player>, reload"), false);
                    return 1;
                })
                .then(CommandManager.literal("on")
                        .executes(ctx -> {
                            GuardConfig cfg = manager.getConfig();
                            cfg.enabled = true;
                            cfg.save();
                            ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §aАнтичит ВКЛЮЧЁН!"), true);
                            return 1;
                        }))
                .then(CommandManager.literal("off")
                        .executes(ctx -> {
                            GuardConfig cfg = manager.getConfig();
                            cfg.enabled = false;
                            cfg.save();
                            ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §cАнтичит ВЫКЛЮЧЕН!"), true);
                            return 1;
                        }))
                .then(CommandManager.literal("lang")
                        .then(CommandManager.argument("code", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("ru");
                                    builder.suggest("en");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    String code = StringArgumentType.getString(ctx, "code").toLowerCase();
                                    if (!code.equals("ru") && !code.equals("en")) {
                                        ctx.getSource().sendError(Text.literal("§cSupported languages / Доступные языки: ru, en"));
                                        return 0;
                                    }
                                    GuardConfig cfg = manager.getConfig();
                                    cfg.language = code;
                                    cfg.save();
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                            code.equals("ru")
                                                    ? "§6[pulseac] §aЯзык уведомлений: §fРусский (ru)"
                                                    : "§6[pulseac] §aAlert language: §fEnglish (en)"
                                    ), true);
                                    return 1;
                                })))
                .then(CommandManager.literal("alerts")
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            PlayerState state = manager.getState(player);
                            state.alertsEnabled = !state.alertsEnabled;
                            ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §7Уведомления: " + (state.alertsEnabled ? "§aВКЛ" : "§cВЫКЛ")), false);
                            return 1;
                        }))
                .then(CommandManager.literal("checks")
                        .executes(ctx -> {
                            GuardConfig cfg = manager.getConfig();
                            ctx.getSource().sendFeedback(() -> Text.literal("§6§lpulseac Checks:"), false);
                            for (Check check : manager.getChecks()) {
                                boolean on = cfg.isCheckEnabled(check.getName());
                                ctx.getSource().sendFeedback(() -> Text.literal(
                                        " §8• §f" + check.getName() + " §7[" + check.getCategory() + "] — " + (on ? "§aON" : "§cOFF")
                                ), false);
                            }
                            return 1;
                        }))
                .then(CommandManager.literal("toggle")
                        .then(CommandManager.argument("check", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    for (Check check : manager.getChecks()) {
                                        builder.suggest(check.getName());
                                    }
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "check");
                                    GuardConfig cfg = manager.getConfig();
                                    boolean next = !cfg.isCheckEnabled(name);
                                    cfg.setCheckEnabled(name, next);
                                    cfg.save();
                                    ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §fCheck §e" + name + " §7→ " + (next ? "§aON" : "§cOFF")), true);
                                    return 1;
                                })))
                .then(CommandManager.literal("status")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    PlayerState state = manager.getState(target);
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                            String.format("§6[pulseac] §e%s §7| Total VL: §c%.1f §7| Ping: §f%dms",
                                                    target.getName().getString(), state.getTotalViolations(), target.networkHandler.getLatency())
                                    ), false);
                                    for (Map.Entry<String, Double> e : state.getViolationsSnapshot().entrySet()) {
                                        if (e.getValue() > 0.0) {
                                            ctx.getSource().sendFeedback(() -> Text.literal(
                                                    String.format("  §8- §f%s: §c%.1f", e.getKey(), e.getValue())
                                            ), false);
                                        }
                                    }
                                    return 1;
                                })))
                .then(CommandManager.literal("reset")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    manager.getState(target).resetViolations();
                                    ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §aVL сброшен для §e" + target.getName().getString()), true);
                                    return 1;
                                })))
                .then(CommandManager.literal("exempt")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    String name = target.getName().getString();
                                    GuardConfig cfg = manager.getConfig();
                                    boolean added;
                                    if (cfg.exemptNames.contains(name)) {
                                        cfg.exemptNames.remove(name);
                                        added = false;
                                    } else {
                                        cfg.exemptNames.add(name);
                                        added = true;
                                    }
                                    cfg.save();
                                    ctx.getSource().sendFeedback(() -> Text.literal(
                                            "§6[pulseac] §e" + name + " §7" + (added ? "§aдобавлен в исключения" : "§cудалён из исключений")
                                    ), true);
                                    return 1;
                                })))
                .then(CommandManager.literal("reload")
                        .executes(ctx -> {
                            manager.setConfig(GuardConfig.load());
                            ctx.getSource().sendFeedback(() -> Text.literal("§6[pulseac] §aКонфиг pulseac.json перезагружен!").formatted(Formatting.GREEN), true);
                            return 1;
                        }));
    }
}
