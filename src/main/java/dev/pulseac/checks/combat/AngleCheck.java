package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class AngleCheck extends Check {
    public AngleCheck(CheckManager manager) {
        super("Angle", "Combat", manager);
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (target == null) return;
        Vec3d eyePos = player.getEyePos();
        Vec3d targetCenter = target.getBoundingBox().getCenter();
        Vec3d toTarget = targetCenter.subtract(eyePos);
        double dist = toTarget.length();
        if (dist < 1.2) return; // Close melee collisions can naturally exceed FOV

        Vec3d look = player.getRotationVec(1.0f).normalize();
        double dot = Math.max(-1.0, Math.min(1.0, look.dotProduct(toTarget.normalize())));
        double angleDeg = Math.toDegrees(Math.acos(dot));

        if (angleDeg > config.maxAttackAngleDegrees) {
            flag(player, state, 1.5, String.format("angle=%.1f° > %.1f°", angleDeg, config.maxAttackAngleDegrees), false);
        }
    }
}
