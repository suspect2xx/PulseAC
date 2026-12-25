package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Universal AimAssist tracking / smoothness check.
 * Detects abnormally consistent yaw lock-on or constant-ratio smoothing
 * against a combat target while both entities are moving — catches even GCD-fixed AimAssist.
 */
public final class AimAssistCheck extends Check {
    public AimAssistCheck(CheckManager manager) {
        super("AimAssist", "Combat", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt()) return;
        if (System.currentTimeMillis() - state.lastAttackMs > 2500L) {
            state.aimLockStreak = 0;
            return;
        }

        Entity target = state.lastAttackedEntity;
        if (!(target instanceof LivingEntity living) || !living.isAlive()) {
            state.aimLockStreak = 0;
            return;
        }

        double dist = player.distanceTo(living);
        if (dist < 1.3 || dist > 6.0) return;

        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double horizSpeed = Math.sqrt(dx * dx + dz * dz);
        double dYaw = state.lastDeltaYaw;

        // Calculate exact ideal yaw toward target center
        Vec3d eye = player.getEyePos();
        Vec3d targetCenter = living.getBoundingBox().getCenter();
        double idealYaw = Math.toDegrees(Math.atan2(targetCenter.z - eye.z, targetCenter.x - eye.x)) - 90.0;
        double yawError = Math.abs(PlayerState.wrapAngle((float) (state.lastYaw - idealYaw)));

        // Smooth lock-on while moving AND turning camera
        if (horizSpeed > 0.11 && dYaw > 0.8 && dYaw < 35.0) {
            if (yawError <= config.aimAssistLockDegrees) {
                state.aimLockStreak++;
                if (state.aimLockStreak >= config.aimAssistMinStreak) {
                    state.aimLockStreak = config.aimAssistMinStreak / 2;
                    flag(player, state, 1.5,
                            String.format("lock yawErr=%.2f° dYaw=%.2f dist=%.2f", yawError, dYaw, dist),
                            false);
                }
            } else {
                state.aimLockStreak = Math.max(0, state.aimLockStreak - 1);
            }

            // Detect ultra-consistent lerp-like delta yaw ratio (synthetic smoothing)
            double deltaChange = Math.abs(dYaw - state.prevDeltaYaw);
            if (dYaw > 2.5 && deltaChange < 0.08 && state.prevDeltaYaw > 2.5) {
                state.aimSmoothStreak++;
                if (state.aimSmoothStreak >= 6) {
                    state.aimSmoothStreak = 2;
                    flag(player, state, 1.3,
                            String.format("constant smooth dYaw=%.2f dChange=%.3f", dYaw, deltaChange),
                            false);
                }
            } else {
                state.aimSmoothStreak = Math.max(0, state.aimSmoothStreak - 1);
            }
        }
    }
}
