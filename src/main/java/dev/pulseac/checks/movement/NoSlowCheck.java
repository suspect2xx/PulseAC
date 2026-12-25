package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Detects moving too fast horizontally while actively using an item (eating, blocking shield, drawing bow).
 */
public final class NoSlowCheck extends Check {
    public NoSlowCheck(CheckManager manager) {
        super("NoSlow", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt() || !player.isUsingItem()) return;
        if (player.hasVehicle() || player.isGliding() || player.isTouchingWater() || player.isInLava()) return;
        if (player.getItemUseTime() < 4) return; // Ignore initial tick transition

        double horiz = Math.hypot(to.x - from.x, to.z - from.z);
        double maxUsingSpeed = onGround ? 0.19 : 0.28;
        if (horiz > maxUsingSpeed && horiz < 1.2) {
            state.noSlowStreak++;
            if (state.noSlowStreak >= 4) {
                state.noSlowStreak = 1;
                flag(player, state, 1.4,
                        String.format("using-speed=%.3f > %.2f (t=%d)", horiz, maxUsingSpeed, player.getItemUseTime()),
                        true);
            }
        } else {
            state.noSlowStreak = Math.max(0, state.noSlowStreak - 1);
        }
    }
}
