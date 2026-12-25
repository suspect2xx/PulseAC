package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class RotationCheck extends Check {
    public RotationCheck(CheckManager manager) {
        super("Rotation", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (!state.initialized) return;
        float dYaw = state.lastDeltaYaw;
        float dPitch = state.lastDeltaPitch;
        if (dYaw >= config.rotationSnapThreshold && dPitch < 0.05f) {
            flag(player, state, 1.2, String.format("snap dYaw=%.1f dPitch=%.3f", dYaw, dPitch), false);
        }
    }
}
