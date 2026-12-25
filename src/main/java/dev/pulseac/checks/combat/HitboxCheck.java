package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public final class HitboxCheck extends Check {
    private final CheckManager manager;

    public HitboxCheck(CheckManager manager) {
        super("Hitbox", "Combat", manager);
        this.manager = manager;
    }

    @Override
    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
        if (target == null) return;
        Vec3d eyePos = player.getEyePos();
        double dist = eyePos.distanceTo(target.getBoundingBox().getCenter());
        if (dist < 1.15) return;

        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d end = eyePos.add(look.multiply(config.maxReachBlocks + 1.5));
        int pingMs = Math.max(0, player.networkHandler.getLatency());

        List<Box> boxes;
        if (target instanceof ServerPlayerEntity victim) {
            boxes = manager.getState(victim).positionHistory
                    .getBoxesInWindow(System.currentTimeMillis(), pingMs, target.getBoundingBox());
        } else {
            boxes = List.of(target.getBoundingBox());
        }

        double expand = config.hitboxRayExpand;
        for (Box raw : boxes) {
            Box box = raw.expand(expand);
            if (box.contains(eyePos) || box.raycast(eyePos, end).isPresent()) {
                return;
            }
        }

        flag(player, state, 1.8,
                String.format("ray miss dist=%.2f expand=%.2f ping=%dms", dist, expand, pingMs),
                false);
    }
}
