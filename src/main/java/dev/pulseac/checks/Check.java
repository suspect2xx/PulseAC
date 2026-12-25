package dev.pulseac.checks;

import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

public abstract class Check {
    private final String name;
    private final String category;
    private final CheckManager manager;

    protected Check(String name, String category, CheckManager manager) {
        this.name = name;
        this.category = category;
        this.manager = manager;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public boolean isEnabled(GuardConfig config) {
        return config.isCheckEnabled(name);
    }

    protected void flag(ServerPlayerEntity player, PlayerState state, double vlDelta, String details, boolean allowSetback) {
        manager.handleViolation(this, player, state, vlDelta, details, allowSetback);
    }

    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
    }

    public void onAttack(ServerPlayerEntity player, PlayerState state, Entity target, GuardConfig config) {
    }
}
