package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class TriggerCheck extends Check {
    public TriggerCheck(CheckManager manager) {
        super("Trigger", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        long now = System.currentTimeMillis();
        if (state.lastTargetEnterMs > 0L) {
            long reaction = now - state.lastTargetEnterMs;
            if (reaction >= 0L && reaction <= config.triggerBotMinReactionMs) {
                state.suspiciousFastReactions++;
                state.lastTargetEnterMs = 0L;
                if (state.suspiciousFastReactions >= 3) {
                    flag(player, state, 1.6,
                            String.format("reaction=%dms (streak=%d)", reaction, state.suspiciousFastReactions),
                            false);
                }
            } else if (reaction > 120L) {
                state.suspiciousFastReactions = Math.max(0, state.suspiciousFastReactions - 1);
            }
        }
    }
}
