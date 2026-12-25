package dev.pulseac.checks.movement;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class SpiderCheck extends Check {
    public SpiderCheck(CheckManager manager) {
        super("Spider", "Movement", manager);
    }

    @Override
    public void onMove(ServerPlayerEntity player, PlayerState state, Vec3d from, Vec3d to, boolean onGround, GuardConfig config) {
        if (!state.initialized || onGround || state.isMoveExempt()) {
            state.spiderStreak = 0;
            return;
        }
        if (player.isClimbing() || player.isGliding() || player.isTouchingWater() || player.isInLava() || player.hasVehicle()) {
            state.spiderStreak = 0;
            return;
        }

        double dy = to.y - from.y;
        // Normal jump apex happens within ~6 ticks; spider climbs past tick 9 against a full vertical wall
        if (dy > 0.12 && dy < 0.55 && state.airTicks >= 9 && isNextToFullWall(player)) {
            state.spiderStreak++;
            if (state.spiderStreak >= 5) {
                state.spiderStreak = 1;
                flag(player, state, 1.5, String.format("wall-climb dy=%.3f air=%d", dy, state.airTicks), true);
            }
        } else {
            state.spiderStreak = Math.max(0, state.spiderStreak - 1);
        }
    }

    private static boolean isNextToFullWall(ServerPlayerEntity player) {
        BlockPos pos = player.getBlockPos();
        BlockPos[] neighbors = { pos.north(), pos.south(), pos.east(), pos.west() };
        for (BlockPos n : neighbors) {
            BlockState lower = player.getWorld().getBlockState(n);
            BlockState upper = player.getWorld().getBlockState(n.up());
            if (isFullVerticalBlock(lower, player, n) && isFullVerticalBlock(upper, player, n.up())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFullVerticalBlock(BlockState state, ServerPlayerEntity player, BlockPos pos) {
        if (state.isAir()) return false;
        if (state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock
                || state.getBlock() instanceof StairsBlock) {
            return false;
        }
        return state.isFullCube(player.getWorld(), pos);
    }
}
