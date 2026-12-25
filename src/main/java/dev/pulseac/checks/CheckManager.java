package dev.pulseac.checks;

import dev.pulseac.checks.combat.AimAccelCheck;
import dev.pulseac.checks.combat.AimAssistCheck;
import dev.pulseac.checks.combat.AimGCDCheck;
import dev.pulseac.checks.combat.AngleCheck;
import dev.pulseac.checks.combat.AutoTotemCheck;
import dev.pulseac.checks.combat.CpsCheck;
import dev.pulseac.checks.combat.CritCheck;
import dev.pulseac.checks.combat.HitboxCheck;
import dev.pulseac.checks.combat.ReachCheck;
import dev.pulseac.checks.combat.RotationCheck;
import dev.pulseac.checks.movement.BadPacketsCheck;
import dev.pulseac.checks.movement.FlyCheck;
import dev.pulseac.checks.movement.JesusCheck;
import dev.pulseac.checks.movement.NoFallCheck;
import dev.pulseac.checks.movement.NoSlowCheck;
import dev.pulseac.checks.movement.SpeedCheck;
import dev.pulseac.checks.movement.SpiderCheck;
import dev.pulseac.checks.movement.TimerCheck;
import dev.pulseac.checks.movement.VelocityCheck;
import dev.pulseac.checks.combat.TriggerCheck;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import dev.pulseac.util.BotDetector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CheckManager {
    private final List<Check> checks = new ArrayList<>();
    private final Map<UUID, PlayerState> states = new ConcurrentHashMap<>();
    private GuardConfig config;

    public CheckManager(GuardConfig config) {
        this.config = config;
        registerChecks();
    }

    private void registerChecks() {
        checks.add(new ReachCheck(this));
        checks.add(new HitboxCheck(this));
        checks.add(new AngleCheck(this));
        checks.add(new TriggerCheck(this));
        checks.add(new CpsCheck(this));
        checks.add(new RotationCheck(this));
        checks.add(new AimGCDCheck(this));
        checks.add(new AimAssistCheck(this));
        checks.add(new AimAccelCheck(this));
        checks.add(new AutoTotemCheck(this));
        checks.add(new CritCheck(this));
        checks.add(new SpeedCheck(this));
        checks.add(new FlyCheck(this));
        checks.add(new SpiderCheck(this));
        checks.add(new JesusCheck(this));
        checks.add(new NoSlowCheck(this));
        checks.add(new VelocityCheck(this));
        checks.add(new BadPacketsCheck(this));
        checks.add(new NoFallCheck(this));
        checks.add(new TimerCheck(this));
    }

    public List<Check> getChecks() {
        return Collections.unmodifiableList(checks);
    }

    public GuardConfig getConfig() {
        return config;
    }

    public void setConfig(GuardConfig config) {
        this.config = config;
    }

    public PlayerState getState(ServerPlayerEntity player) {
        return states.computeIfAbsent(player.getUuid(), id -> new PlayerState(config.alertsEnabledByDefault));
    }

    public void removeState(UUID uuid) {
        states.remove(uuid);
    }

    public void tickServer(MinecraftServer server) {
        boolean decayTick = (server.getTicks() % 20) == 0;
        long nowMs = System.currentTimeMillis();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            PlayerState state = getState(player);
            state.positionHistory.record(player.getBoundingBox(), nowMs);
            state.tickExemptions();
            if (player.isGliding()) {
                state.grantElytraExemption(10);
            }
            if (decayTick && config.vlDecayPerSecond > 0) {
                state.decayAll(config.vlDecayPerSecond);
            }
            if (!BotDetector.isExempt(player, config) && !player.isCreative() && !player.isSpectator()) {
                updateTargetTracking(player, state);
                checkAutoTotem(player, state);
            }
        }
    }

    private void checkAutoTotem(ServerPlayerEntity player, PlayerState state) {
        if (!config.enabled || !config.isCheckEnabled("AutoTotem")) return;
        boolean hasTotemNow = player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
        if (state.hadOffhandTotem && !hasTotemNow) {
            state.ticksSinceTotemLost = 0;
        } else if (!hasTotemNow) {
            state.ticksSinceTotemLost++;
        } else if (!state.hadOffhandTotem && hasTotemNow) {
            if (state.ticksSinceTotemLost <= 1) {
                for (Check check : checks) {
                    if (check.getName().equals("AutoTotem")) {
                        handleViolation(check, player, state, 1.8,
                                "refill=" + state.ticksSinceTotemLost + "t", false);
                        break;
                    }
                }
            }
            state.ticksSinceTotemLost = 100;
        }
        state.hadOffhandTotem = hasTotemNow;
    }

    private void updateTargetTracking(ServerPlayerEntity player, PlayerState state) {
        Vec3d eye = player.getEyePos();
        Vec3d end = eye.add(player.getRotationVec(1.0f).normalize().multiply(4.2));
        Box searchBox = player.getBoundingBox().expand(4.5);
        boolean lookingAtLiving = false;
        for (Entity entity : player.getWorld().getOtherEntities(player, searchBox, e -> e instanceof LivingEntity && e.isAlive())) {
            if (entity.getBoundingBox().expand(0.15).raycast(eye, end).isPresent()) {
                lookingAtLiving = true;
                break;
            }
        }
        if (lookingAtLiving && !state.currentlyLookingAtTarget) {
            state.lastTargetEnterMs = System.currentTimeMillis();
        }
        state.currentlyLookingAtTarget = lookingAtLiving;
    }

    public void onMove(ServerPlayerEntity player, Vec3d from, Vec3d to, float yaw, float pitch, boolean onGround) {
        if (!config.enabled) return;
        if (BotDetector.isExempt(player, config)) return;
        if (player.isCreative() || player.isSpectator() || player.getAbilities().flying) return;

        PlayerState state = getState(player);
        // Detect server/datapack teleports (>8 blocks in 1 packet) so setbacks never send you back to the old arena!
        if (from.squaredDistanceTo(to) > 64.0) {
            state.lastGroundPos = to;
            state.lastPos = to;
            state.airTicks = 0;
            state.accumulatedFallDistance = 0.0;
            state.grantTeleportExemption(40);
            state.updatePosition(to, yaw, pitch, onGround);
            return;
        }
        for (Check check : checks) {
            if (check.isEnabled(config)) {
                check.onMove(player, state, from, to, onGround, config);
            }
        }
        state.updatePosition(to, yaw, pitch, onGround);
    }

    public void onAttack(ServerPlayerEntity player, Entity target) {
        if (!config.enabled) return;
        if (BotDetector.isExempt(player, config)) return;
        if (player.isCreative() || player.isSpectator()) return;

        PlayerState state = getState(player);
        state.lastAttackMs = System.currentTimeMillis();
        state.lastAttackedEntity = target;
        for (Check check : checks) {
            if (check.isEnabled(config)) {
                check.onAttack(player, state, target, config);
            }
        }
    }

    public void handleViolation(Check check, ServerPlayerEntity player, PlayerState state, double vlDelta, String details, boolean allowSetback) {
        double totalVl = state.addViolation(check.getName(), vlDelta);
        double checkVl = state.getViolations(check.getName());

        long now = System.currentTimeMillis();
        if (now - state.lastAlertMs >= 350L) {
            state.lastAlertMs = now;
            broadcastAlert(player, check, checkVl, totalVl, details);
        }

        if (allowSetback && config.setbackEnabled && state.lastGroundPos != null && checkVl >= 3.0) {
            state.grantTeleportExemption(10);
            Vec3d back = state.lastGroundPos;
            player.networkHandler.requestTeleport(back.x, back.y, back.z, player.getYaw(), player.getPitch());
        }

        if (config.kickEnabled && totalVl >= config.maxVlBeforeKick) {
            state.resetViolations();
            boolean ru = "ru".equalsIgnoreCase(config.language);
            String kickMsg = ru
                    ? "§c[pulseac] §fВы подозреваетесь в читах: §e" + check.getName() + "\n§7(" + details + ")"
                    : "§c[pulseac] §fSuspected of cheating: §e" + check.getName() + "\n§7(" + details + ")";
            player.networkHandler.disconnect(Text.literal(kickMsg));
            return;
        }

        handlePunishments(player, state, check, totalVl);
    }

    private void handlePunishments(ServerPlayerEntity player, PlayerState state, Check check, double totalVl) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        long now = System.currentTimeMillis();
        boolean ru = "ru".equalsIgnoreCase(config.language);
        String name = player.getName().getString();
        String vlStr = String.format("%.1f", totalVl);

        if (config.punishBanEnabled && totalVl >= config.banVlThreshold) {
            state.resetViolations();
            dispatchCommand(server, config.banCommand, name, check.getName(), vlStr);
            return;
        }

        if (config.punishCheckEnabled && totalVl >= config.checkVlThreshold && (now - state.lastCheckPunishMs) >= 30_000L) {
            state.lastCheckPunishMs = now;
            dispatchCommand(server, config.checkCommand, name, check.getName(), vlStr);
            return;
        }

        if (config.punishWarnEnabled && totalVl >= config.warnVlThreshold
                && (now - state.lastWarnMs) >= config.warnCooldownSeconds * 1000L) {
            state.lastWarnMs = now;
            String warnMsg = ru
                    ? "§c[pulseac] §fПредупреждение: зафиксирована подозрительная активность (§e" + check.getName() + "§f)."
                    : "§c[pulseac] §fWarning: suspicious activity detected (§e" + check.getName() + "§f).";
            player.sendMessage(Text.literal(warnMsg), false);
            dispatchCommand(server, config.warnCommand, name, check.getName(), vlStr);
        }
    }

    private static void dispatchCommand(MinecraftServer server, String template, String playerName, String checkName, String vl) {
        if (template == null || template.isBlank()) return;
        String cmd = template
                .replace("%player%", playerName)
                .replace("%check%", checkName)
                .replace("%vl%", vl);
        server.getCommandManager().executeWithPrefix(server.getCommandSource(), cmd);
    }

    private void broadcastAlert(ServerPlayerEntity suspect, Check check, double checkVl, double totalVl, String details) {
        MinecraftServer server = suspect.getServer();
        if (server == null) return;

        boolean ru = "ru".equalsIgnoreCase(config.language);
        String verb = ru ? " подозревается в читах (" : " is suspected of cheating (";

        Text msg = Text.empty()
                .append(Text.literal("[pulseac] ").formatted(Formatting.GOLD, Formatting.BOLD))
                .append(Text.literal(suspect.getName().getString()).formatted(Formatting.YELLOW))
                .append(Text.literal(verb).formatted(Formatting.GRAY))
                .append(Text.literal(check.getName()).formatted(Formatting.RED, Formatting.BOLD))
                .append(Text.literal(String.format(") [VL %.1f/%.1f] ", checkVl, totalVl)).formatted(Formatting.DARK_GRAY))
                .append(Text.literal(details).formatted(Formatting.GRAY));

        for (ServerPlayerEntity online : server.getPlayerManager().getPlayerList()) {
            if (online.hasPermissionLevel(2) && getState(online).alertsEnabled) {
                online.sendMessage(msg, false);
            }
        }
    }
}
