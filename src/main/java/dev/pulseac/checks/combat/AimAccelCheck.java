package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Universal AimAccel / Snap-stop check.
 * Detects unnatural instant deceleration from fast rotation straight onto a hit.
 */
public final class AimAccelCheck extends Check {
    public AimAccelCheck(CheckManager manager) {
        super("AimAccel", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (!state.initialized) return;
        float prev = state.prevDeltaYaw;
        float curr = state.lastDeltaYaw;
        // Snapped rapidly on previous tick, then abruptly froze onto target on attack tick
        if (prev >= 22.0f && curr <= 1.2f) {
            state.aimSnapStreak++;
            if (state.aimSnapStreak >= 2) {
                state.aimSnapStreak = 0;
                flag(player, state, 1.6,
                        String.format("snap-stop prev=%.1f° -> curr=%.2f°", prev, curr),
                        false);
            }
        } else if (curr > 4.0f) {
            state.aimSnapStreak = Math.max(0, state.aimSnapStreak - 1);
        }
    }
}
