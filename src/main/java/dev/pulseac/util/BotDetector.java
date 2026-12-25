package dev.pulseac.util;

import dev.pulseac.config.GuardConfig;
import net.minecraft.server.network.ServerPlayerEntity;

public final class BotDetector {
    private BotDetector() {}

    public static boolean isExempt(ServerPlayerEntity player, GuardConfig config) {
        if (player == null) return true;
        if (config.exemptNames.contains(player.getName().getString())) return true;
        if (config.exemptMaceBot && isMaceBot(player)) return true;
        return false;
    }

    public static boolean isMaceBot(ServerPlayerEntity player) {
        String className = player.getClass().getName();
        return className.contains("macebot") && className.contains("PlayerBot");
    }
}
