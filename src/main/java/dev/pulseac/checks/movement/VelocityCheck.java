package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/**
 * Detects AntiKB / 0% Velocity by comparing actual movement after taking knockback.
 */
public final class VelocityCheck extends Check {
    public VelocityCheck(CheckManager manager) {
        super("Velocity", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.pendingKbTicks <= 0) return;
        if (player.isGliding() || player.hasVehicle() || player.isTouchingWater() || player.isInLava()) {
            state.pendingKbTicks = 0;
            return;
        }

        double actualHoriz = Math.hypot(to.x - from.x, to.z - from.z);
        state.maxHorizSinceKb = Math.max(state.maxHorizSinceKb, actualHoriz);
        state.pendingKbTicks--;

        if (state.pendingKbTicks == 0) {
            // Player took a melee hit but barely moved at all across 4 ticks
            if (state.maxHorizSinceKb < config.velocityMinResponse) {
                flag(player, state, 1.5,
                        String.format("kb-resp=%.3f < %.3f", state.maxHorizSinceKb, config.velocityMinResponse),
                        false);
            }
            state.maxHorizSinceKb = 0.0;
        }
    }
}
