package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CritCheck extends Check {
    public CritCheck(CheckManager manager) {
        super("Crit", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (state.isMoveExempt() || player.isGliding() || player.isTouchingWater() || player.isClimbing()) return;
        // Classic packet-crit: claims falling with fallDistance > 0 while standing flat on ground
        if (state.lastOnGround && player.fallDistance > 0.0f && player.fallDistance < 0.2f && state.airTicks == 0) {
            flag(player, state, 1.5, String.format("packet crit fall=%.3f ground=true", player.fallDistance), false);
        }
    }
}
