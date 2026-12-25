package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class ReachCheck extends Check {
    private final CheckManager manager;

    public ReachCheck(CheckManager manager) {
        super("Reach", "Combat", manager);
        this.manager = manager;
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (target == null) return;
        Vec3d eyePos = player.getEyePos();
        int pingMs = Math.max(0, player.networkHandler.getLatency());

        List<Box> boxes;
        if (target instanceof ServerPlayerEntity victim) {
            boxes = manager.getState(victim).positionHistory
                    .getBoxesInWindow(System.currentTimeMillis(), pingMs, target.getBoundingBox());
        } else {
            boxes = List.of(target.getBoundingBox());
        }

        double bestDistance = Double.MAX_VALUE;
        for (Box raw : boxes) {
            Box box = raw.expand(0.10);
            double cx = MathHelper.clamp(eyePos.x, box.minX, box.maxX);
            double cy = MathHelper.clamp(eyePos.y, box.minY, box.maxY);
            double cz = MathHelper.clamp(eyePos.z, box.minZ, box.maxZ);
            double d = eyePos.distanceTo(new Vec3d(cx, cy, cz));
            if (d < bestDistance) {
                bestDistance = d;
            }
        }

        double maxAllowed = config.maxReachBlocks + (pingMs / 100.0) * (config.reachPingBufferPer100Ms * 0.5);
        if (bestDistance > maxAllowed) {
            double excess = bestDistance - maxAllowed;
            flag(player, state, Math.min(4.0, 1.0 + excess * 2.0),
                    String.format("dist=%.2f > max=%.2f (ping=%dms)", bestDistance, maxAllowed, pingMs),
                    false);
        }
    }
}
