package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CpsCheck extends Check {
    public CpsCheck(CheckManager manager) {
        super("CPS", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        int cps = state.recordAttackAndGetCps(System.currentTimeMillis());
        if (cps > config.maxCps) {
            flag(player, state, 1.0, String.format("cps=%d > %d", cps, config.maxCps), false);
        }
    }
}
