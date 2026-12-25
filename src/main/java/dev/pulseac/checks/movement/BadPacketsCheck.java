package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class BadPacketsCheck extends Check {
    public BadPacketsCheck(CheckManager manager) {
        super("BadPackets", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!Double.isFinite(to.x) || !Double.isFinite(to.y) || !Double.isFinite(to.z)) {
            flag(player, state, 5.0, "non-finite position", true);
            return;
        }
        if (!Float.isFinite(state.lastPitch) || !Float.isFinite(state.lastYaw)) {
            flag(player, state, 5.0, "non-finite rotation", false);
            return;
        }
        if (Math.abs(state.lastPitch) > 90.001f) {
            flag(player, state, 3.0, String.format("invalid pitch=%.2f", state.lastPitch), false);
            return;
        }
        if (player.isSprinting() && player.getHungerManager().getFoodLevel() <= 6
                && !player.getAbilities().allowFlying && !player.hasVehicle()) {
            flag(player, state, 1.2, "sprint with low hunger=" + player.getHungerManager().getFoodLevel(), true);
        }
    }
}
