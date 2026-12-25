package dev.pulseac.data;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public final class PlayerState {
    private final Map<String, Double> violations = new HashMap<>();
    private final Deque<Long> attackTimestamps = new ArrayDeque<>();
    private final Deque<Long> moveTimestamps = new ArrayDeque<>();
    public final PositionHistory positionHistory = new PositionHistory();

    public Vec3d lastPos;
    public Vec3d lastGroundPos;
    public float lastYaw;
    public float lastPitch;
    public float lastDeltaYaw;
    public float lastDeltaPitch;
    public float prevDeltaYaw;
    public float prevDeltaPitch;

    public boolean lastOnGround = true;
    public int airTicks = 0;
    public int velocityExemptTicks = 0;
    public int teleportExemptTicks = 0;
    public int elytraExemptTicks = 0;
    public double peakAirY = Double.NEGATIVE_INFINITY;
    public double accumulatedFallDistance = 0.0;
    public long lastAlertMs = 0L;
    public long lastWarnMs = 0L;
    public long lastCheckPunishMs = 0L;
    public long lastAttackMs = 0L;
    public Entity lastAttackedEntity = null;
    public long lastTargetEnterMs = 0L;
    public int suspiciousFastReactions = 0;
    public boolean currentlyLookingAtTarget = false;
    public double gcdBuffer = 0.0;
    public int aimLockStreak = 0;
    public int aimSmoothStreak = 0;
    public int aimSnapStreak = 0;
    public int spiderStreak = 0;
    public int jesusStreak = 0;
    public int noSlowStreak = 0;
    public int pendingKbTicks = 0;
    public double maxHorizSinceKb = 0.0;
    public boolean hadOffhandTotem = false;
    public int ticksSinceTotemLost = 100;
    public int lastOffhandTotemCount = 0;
    public boolean alertsEnabled;
    public boolean initialized = false;

    public PlayerState(boolean alertsEnabled) {
        this.alertsEnabled = alertsEnabled;
    }

    public void updatePosition(Vec3d pos, float yaw, float pitch, boolean onGround) {
        if (!initialized) {
            lastPos = pos;
            lastGroundPos = pos;
            lastYaw = yaw;
            lastPitch = pitch;
            lastOnGround = onGround;
            peakAirY = pos.y;
            initialized = true;
            return;
        }
        prevDeltaYaw = lastDeltaYaw;
        prevDeltaPitch = lastDeltaPitch;
        lastDeltaYaw = Math.abs(wrapAngle(yaw - lastYaw));
        lastDeltaPitch = Math.abs(pitch - lastPitch);
        lastYaw = yaw;
        lastPitch = pitch;
        lastPos = pos;
        lastOnGround = onGround;
        if (onGround) {
            lastGroundPos = pos;
            airTicks = 0;
            peakAirY = pos.y;
        } else {
            airTicks++;
            if (pos.y > peakAirY) {
                peakAirY = pos.y;
            }
        }
    }

    public void tickExemptions() {
        if (velocityExemptTicks > 0) velocityExemptTicks--;
        if (teleportExemptTicks > 0) teleportExemptTicks--;
        if (elytraExemptTicks > 0) elytraExemptTicks--;
    }

    public void grantVelocityExemption(int ticks) {
        velocityExemptTicks = Math.max(velocityExemptTicks, ticks);
    }

    public void grantTeleportExemption(int ticks) {
        teleportExemptTicks = Math.max(teleportExemptTicks, ticks);
    }

    public void grantElytraExemption(int ticks) {
        elytraExemptTicks = Math.max(elytraExemptTicks, ticks);
    }

    public boolean isMoveExempt() {
        return velocityExemptTicks > 0 || teleportExemptTicks > 0 || elytraExemptTicks > 0;
    }

    public int recordAttackAndGetCps(long nowMs) {
        attackTimestamps.addLast(nowMs);
        long cutoff = nowMs - 1000L;
        while (!attackTimestamps.isEmpty() && attackTimestamps.peekFirst() < cutoff) {
            attackTimestamps.pollFirst();
        }
        return attackTimestamps.size();
    }

    public int recordMoveAndGetRate(long nowMs) {
        moveTimestamps.addLast(nowMs);
        long cutoff = nowMs - 1000L;
        while (!moveTimestamps.isEmpty() && moveTimestamps.peekFirst() < cutoff) {
            moveTimestamps.pollFirst();
        }
        return moveTimestamps.size();
    }

    public double addViolation(String checkName, double amount) {
        double next = violations.getOrDefault(checkName, 0.0) + amount;
        violations.put(checkName, next);
        return getTotalViolations();
    }

    public double getViolations(String checkName) {
        return violations.getOrDefault(checkName, 0.0);
    }

    public double getTotalViolations() {
        double sum = 0.0;
        for (double v : violations.values()) {
            sum += v;
        }
        return sum;
    }

    public void decayAll(double amount) {
        violations.replaceAll((k, v) -> Math.max(0.0, v - amount));
    }

    public void resetViolations() {
        violations.clear();
    }

    public Map<String, Double> getViolationsSnapshot() {
        return new HashMap<>(violations);
    }

    public static float wrapAngle(float angle) {
        float a = angle % 360.0f;
        if (a >= 180.0f) a -= 360.0f;
        if (a < -180.0f) a += 360.0f;
        return a;
    }
}
