package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class TimerCheck extends Check {
    public TimerCheck(CheckManager manager) {
        super("Timer", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (state.isMoveExempt()) return;
        int rate = state.recordMoveAndGetRate(System.currentTimeMillis());
        if (rate > config.maxMovePacketsPerSecond) {
            flag(player, state, 1.0, String.format("packets/s=%d > %d", rate, config.maxMovePacketsPerSecond), false);
        }
    }
}
