package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class SpeedCheck extends Check {
    public SpeedCheck(CheckManager manager) {
        super("Speed", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt() || player.isGliding() || player.hasVehicle()) return;
        if (player.isTouchingWater() || player.isInLava() || player.isClimbing()) return;

        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);

        double maxSpeed = config.maxHorizontalSpeed;
        if (player.hasStatusEffect(StatusEffects.SPEED)) {
            int amp = player.getStatusEffect(StatusEffects.SPEED).getAmplifier() + 1;
            maxSpeed *= (1.0 + 0.25 * amp);
        }
        if (state.airTicks > 0 && state.airTicks <= 12) {
            maxSpeed += 0.25; // Jump/sprint-jump momentum buffer
        }

        if (horiz > maxSpeed && horiz < 8.0) { // >=8 handled as teleport/lag
            flag(player, state, Math.min(3.0, 1.0 + (horiz - maxSpeed) * 2.5),
                    String.format("speed=%.3f > %.3f", horiz, maxSpeed),
                    true);
        }
    }
}
