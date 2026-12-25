package dev.pulseac.checks.combat;

import dev.pulseac.checks.Check;
import dev.pulseac.checks.CheckManager;
import dev.pulseac.config.GuardConfig;
import dev.pulseac.data.PlayerState;

/**
 * Detects abnormally fast automatic totem re-equipping into the offhand (0-1 ticks after losing one).
 * Driven from CheckManager#tickServer which inspects offhand state transitions every tick.
 */
public final class AutoTotemCheck extends Check {
    public AutoTotemCheck(CheckManager manager) {
        super("AutoTotem", "Combat", manager);
    }
}
