package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Universal mouse-sensitivity GCD check.
 * Real Minecraft camera input quantizes yaw/pitch deltas by:
 *   gcd = (sens * 0.6 + 0.2)^3 * 8 * 0.15
 * Unfixed or post-jittered AimAssist / KillAura rotations break this divisor.
 */
public final class AimGCDCheck extends Check {
    public AimGCDCheck(CheckManager manager) {
        super("AimGCD", "Combat", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt()) return;

        double dPitch = state.lastDeltaPitch;
        double prevPitch = state.prevDeltaPitch;
        if (dPitch < 0.15 || dPitch > 25.0 || prevPitch < 0.15 || prevPitch > 25.0) return;
        // Only check while player has recently engaged in combat (reduces idle noise)
        if (System.currentTimeMillis() - state.lastAttackMs > 3000L) return;

        double gcd = computeGcd(dPitch, prevPitch);
        if (gcd < 0.0025 && state.lastDeltaYaw > 0.25f) {
            state.gcdBuffer += 1.0;
            if (state.gcdBuffer >= 5.0) {
                state.gcdBuffer = 2.0;
                flag(player, state, 1.4,
                        String.format("gcd=%.5f dP=%.3f pP=%.3f", gcd, dPitch, prevPitch),
                        false);
            }
        } else if (gcd > 0.02) {
            state.gcdBuffer = Math.max(0.0, state.gcdBuffer - 0.6);
        }
    }

    private static double computeGcd(double a, double b) {
        double x = Math.abs(a);
        double y = Math.abs(b);
        double min = 0.001;
        int iterations = 0;
        while (y > min && iterations++ < 25) {
            double temp = x % y;
            x = y;
            y = temp;
        }
        return x;
    }
}
