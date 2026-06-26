package com.fogiscoming.config;

import com.fogiscoming.FogIsComing;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Configuration for Fog is Coming mod.
 * Values are loaded from config/fogiscoming.properties on startup.
 */
public class FogConfig {

    // ─── Defaults ────────────────────────────────────────────────────────────
    /** How many in-game days until the first fog wave (default 3). */
    public static int FOG_STARTS_AFTER_DAYS = 3;

    /** Every N in-game days the fog level increases (default 2). */
    public static int DANGER_INCREASE_DAYS = 2;

    /** Torch / campfire / lantern protection radius in blocks (default 10). */
    public static int TORCH_RADIUS = 10;

    /** Minimum light level that counts as "safe" (default 7). */
    public static int SAFE_LIGHT_LEVEL = 7;

    /** Whether being inside a covered structure grants protection (default true). */
    public static boolean CAN_HIDE_INSIDE_HOUSE = true;

    /** Whether fog deals damage (default true). */
    public static boolean FOG_DAMAGE_ENABLED = true;

    /** Whether extra hostile mobs spawn during fog (default true). */
    public static boolean MONSTER_SPAWN_ENABLED = true;

    /** Duration of one fog wave in real-time seconds (default 120). */
    public static int FOG_DURATION_SECONDS = 120;

    // ─── Ticks ───────────────────────────────────────────────────────────────
    /**
     * One Minecraft day  = 24 000 ticks (at 20 tps).
     */
    public static final int TICKS_PER_DAY = 24_000;

    // ─── Config I/O ──────────────────────────────────────────────────────────
    private static final String FILE_NAME = "fogiscoming.properties";

    public static void load() {
        Path configDir  = FabricLoader.getInstance().getConfigDir();
        Path configFile = configDir.resolve(FILE_NAME);

        Properties props = new Properties();

        if (Files.exists(configFile)) {
            try (InputStream in = Files.newInputStream(configFile)) {
                props.load(in);
                FogIsComing.LOGGER.info("[Fog is Coming] Config loaded from {}", configFile);
            } catch (IOException e) {
                FogIsComing.LOGGER.error("[Fog is Coming] Failed to read config, using defaults.", e);
            }
        } else {
            FogIsComing.LOGGER.info("[Fog is Coming] No config found, creating defaults at {}", configFile);
        }

        // Parse values (fall back to defaults on error)
        FOG_STARTS_AFTER_DAYS   = parseInt(props, "FogStartsAfterDays",   FOG_STARTS_AFTER_DAYS);
        DANGER_INCREASE_DAYS    = parseInt(props, "DangerIncreaseDays",    DANGER_INCREASE_DAYS);
        TORCH_RADIUS            = parseInt(props, "TorchRadius",            TORCH_RADIUS);
        SAFE_LIGHT_LEVEL        = parseInt(props, "SafeLightLevel",         SAFE_LIGHT_LEVEL);
        FOG_DURATION_SECONDS    = parseInt(props, "FogDurationSeconds",     FOG_DURATION_SECONDS);
        CAN_HIDE_INSIDE_HOUSE   = parseBool(props, "CanHideInsideHouse",   CAN_HIDE_INSIDE_HOUSE);
        FOG_DAMAGE_ENABLED      = parseBool(props, "FogDamageEnabled",     FOG_DAMAGE_ENABLED);
        MONSTER_SPAWN_ENABLED   = parseBool(props, "MonsterSpawnEnabled",  MONSTER_SPAWN_ENABLED);

        // Always write back so missing keys get defaults saved
        try (OutputStream out = Files.newOutputStream(configFile)) {
            props.setProperty("FogStartsAfterDays",  String.valueOf(FOG_STARTS_AFTER_DAYS));
            props.setProperty("DangerIncreaseDays",  String.valueOf(DANGER_INCREASE_DAYS));
            props.setProperty("TorchRadius",          String.valueOf(TORCH_RADIUS));
            props.setProperty("SafeLightLevel",       String.valueOf(SAFE_LIGHT_LEVEL));
            props.setProperty("FogDurationSeconds",   String.valueOf(FOG_DURATION_SECONDS));
            props.setProperty("CanHideInsideHouse",   String.valueOf(CAN_HIDE_INSIDE_HOUSE));
            props.setProperty("FogDamageEnabled",     String.valueOf(FOG_DAMAGE_ENABLED));
            props.setProperty("MonsterSpawnEnabled",  String.valueOf(MONSTER_SPAWN_ENABLED));
            props.store(out, "Fog is Coming - Configuration");
        } catch (IOException e) {
            FogIsComing.LOGGER.warn("[Fog is Coming] Could not write config file.", e);
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────
    private static int parseInt(Properties p, String key, int def) {
        try { return Integer.parseInt(p.getProperty(key, String.valueOf(def)).trim()); }
        catch (NumberFormatException e) { return def; }
    }

    private static boolean parseBool(Properties p, String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, String.valueOf(def)).trim());
    }
}
