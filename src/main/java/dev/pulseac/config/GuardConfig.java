package dev.pulseac.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class GuardConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("pulseac");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("pulseac.json");

    public boolean enabled = true;
    public String language = "ru";
    public boolean alertsEnabledByDefault = true;
    public boolean exemptMaceBot = true;
    public boolean setbackEnabled = true;
    public boolean kickEnabled = false;
    public double vlDecayPerSecond = 0.5;
    public double maxVlBeforeKick = 50.0;

    // Automatic punishment module (configurable commands, no hardcoded maps)
    public boolean punishWarnEnabled = true;
    public double warnVlThreshold = 10.0;
    public int warnCooldownSeconds = 15;
    public String warnCommand = "";

    public boolean punishCheckEnabled = false;
    public double checkVlThreshold = 20.0;
    public String checkCommand = "check %player%";

    public boolean punishBanEnabled = false;
    public double banVlThreshold = 35.0;
    public String banCommand = "ban %player% [pulseac] %check%";

    // Combat thresholds
    public double maxReachBlocks = 3.75;
    public double reachPingBufferPer100Ms = 0.35;
    public double maxAttackAngleDegrees = 54.0;
    public double hitboxRayExpand = 0.22;
    public int maxCps = 20;
    public long triggerBotMinReactionMs = 45L;
    public double rotationSnapThreshold = 115.0;
    public double aimAssistLockDegrees = 3.2;
    public int aimAssistMinStreak = 12;

    // Movement thresholds
    public double maxHorizontalSpeed = 0.92;
    public double maxVerticalGain = 0.68;
    public int maxAirTicks = 20;
    public int maxMovePacketsPerSecond = 45;
    public double minNoFallDrop = 4.2;
    public double velocityMinResponse = 0.09;

    public Set<String> exemptNames = new HashSet<>();
    public Map<String, Boolean> enabledChecks = new HashMap<>();

    public GuardConfig() {
        ensureDefaults();
    }

    public boolean isCheckEnabled(String checkName) {
        return enabledChecks.getOrDefault(checkName, true);
    }

    public void setCheckEnabled(String checkName, boolean enabled) {
        enabledChecks.put(checkName, enabled);
    }

    public static GuardConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                GuardConfig loaded = GSON.fromJson(reader, GuardConfig.class);
                if (loaded != null) {
                    loaded.ensureDefaults();
                    return loaded;
                }
            } catch (IOException e) {
                LOGGER.warn("Failed to read pulseac.json, using defaults", e);
            }
        }
        GuardConfig config = new GuardConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to save pulseac.json", e);
        }
    }

    private void ensureDefaults() {
        if (exemptNames == null) exemptNames = new HashSet<>();
        if (enabledChecks == null) enabledChecks = new HashMap<>();
        String[] defaults = {
                "Reach", "Hitbox", "Angle", "Trigger", "CPS", "Rotation",
                "AimGCD", "AimAssist", "AimAccel", "AutoTotem", "Crit",
                "Speed", "Fly", "Spider", "Jesus", "NoSlow",
                "Velocity", "BadPackets", "NoFall", "Timer"
        };
        for (String name : defaults) {
            enabledChecks.putIfAbsent(name, true);
        }
    }
}
