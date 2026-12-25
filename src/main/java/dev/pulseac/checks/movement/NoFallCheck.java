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

public final class NoFallCheck extends Check {
    public NoFallCheck(CheckManager manager) {
        super("NoFall", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || state.isMoveExempt() || player.isGliding()) return;
        if (player.isTouchingWater() || player.isInLava() || player.isClimbing()) return;
        if (player.hasStatusEffect(StatusEffects.SLOW_FALLING)) return;

        double dy = to.y - from.y;
        if (!onGround && dy < 0) {
            state.accumulatedFallDistance += (-dy);
        }

        if (onGround && state.accumulatedFallDistance >= config.minNoFallDrop) {
            BlockPos below = player.getBlockPos().down();
            boolean safeBlock = player.getWorld().getBlockState(below).isOf(Blocks.SLIME_BLOCK)
                    || player.getWorld().getBlockState(below).isOf(Blocks.HAY_BLOCK)
                    || player.getWorld().getBlockState(below).isOf(Blocks.COBWEB)
                    || player.getWorld().getBlockState(player.getBlockPos()).isOf(Blocks.WATER);

            if (!safeBlock && player.fallDistance < 0.5f && state.airTicks > 6) {
                flag(player, state, 1.5, String.format("drop=%.2f serverFall=%.2f", state.accumulatedFallDistance, player.fallDistance), true);
            }
            state.accumulatedFallDistance = 0.0;
        } else if (onGround) {
            state.accumulatedFallDistance = 0.0;
        }
    }
}
