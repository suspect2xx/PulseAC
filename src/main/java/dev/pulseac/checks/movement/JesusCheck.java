package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Detects walking/hovering on top of water or lava surfaces without a boat or swimming.
 */
public final class JesusCheck extends Check {
    public JesusCheck(CheckManager manager) {
        super("Jesus", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt()) return;
        if (player.hasVehicle() || player.isGliding() || player.isSwimming()) return;

        BlockPos below = BlockPos.ofFloored(to.x, to.y - 0.15, to.z);
        BlockPos at = BlockPos.ofFloored(to.x, to.y + 0.05, to.z);
        BlockState belowState = player.getWorld().getBlockState(below);
        BlockState atState = player.getWorld().getBlockState(at);

        boolean liquidBelow = belowState.isOf(Blocks.WATER) || belowState.isOf(Blocks.LAVA);
        boolean airAtFeet = atState.isAir();
        double dy = Math.abs(to.y - from.y);
        double horiz = Math.hypot(to.x - from.x, to.z - from.z);

        if (liquidBelow && airAtFeet && !player.isTouchingWater() && !player.isInLava() && dy < 0.03 && horiz > 0.14) {
            state.jesusStreak++;
            if (state.jesusStreak >= 6) {
                state.jesusStreak = 2;
                flag(player, state, 1.5, String.format("liquid-walk dy=%.3f h=%.2f", dy, horiz), true);
            }
        } else {
            state.jesusStreak = Math.max(0, state.jesusStreak - 1);
        }
    }
}
