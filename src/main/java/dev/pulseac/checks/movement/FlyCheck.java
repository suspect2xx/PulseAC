package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class FlyCheck extends Check {
    public FlyCheck(CheckManager manager) {
        super("Fly", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || onGround || state.isMoveExempt()) return;
        if (player.isGliding() || player.isTouchingWater() || player.isInLava() || player.isClimbing() || player.hasVehicle()) return;
        if (player.hasStatusEffect(StatusEffects.LEVITATION) || player.hasStatusEffect(StatusEffects.SLOW_FALLING)) return;
        if (isNearLiquid(player, to)) {
            state.airTicks = 0;
            return;
        }

        double dy = to.y - from.y;
        double maxGain = config.maxVerticalGain;
        if (player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
            int amp = player.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier() + 1;
            maxGain += amp * 0.14;
        }

        if (dy > maxGain && state.airTicks > 2) {
            flag(player, state, 1.5, String.format("dy=%.3f > %.3f (air=%d)", dy, maxGain, state.airTicks), true);
            return;
        }

        if (state.airTicks > config.maxAirTicks && dy >= -0.04) {
            flag(player, state, 1.2, String.format("hover air=%d dy=%.3f", state.airTicks, dy), true);
        }
    }

    private static boolean isNearLiquid(ServerPlayerEntity player, Vec3d pos) {
        BlockPos feet = BlockPos.ofFloored(pos.x, pos.y, pos.z);
        BlockPos below = BlockPos.ofFloored(pos.x, pos.y - 0.65, pos.z);
        return player.getWorld().getBlockState(feet).isOf(Blocks.WATER)
                || player.getWorld().getBlockState(feet).isOf(Blocks.LAVA)
                || player.getWorld().getBlockState(below).isOf(Blocks.WATER)
                || player.getWorld().getBlockState(below).isOf(Blocks.LAVA);
    }
}
