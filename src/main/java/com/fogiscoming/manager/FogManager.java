package com.fogiscoming.manager;

import com.fogiscoming.config.FogConfig;

/**
 * Holds all runtime state for the fog cycle.
 * This is a pure data/logic class – no Minecraft API calls here.
 */
public class FogManager {

    // ─── Singleton ───────────────────────────────────────────────────────────
    private static final FogManager INSTANCE = new FogManager();
    public static FogManager getInstance() { return INSTANCE; }

    // ─── State ───────────────────────────────────────────────────────────────
    private boolean fogActive       = false;
    private int     fogLevel        = 0;       // 0 = inactive; 1-4+ = active danger level
    private long    ticksUntilFog   = -1;      // ticks until next fog starts
    private long    fogTicksLeft    = 0;       // ticks remaining in current fog wave
    private long    worldAge        = 0;       // last known world age in ticks
    private long    nextLevelUpTick = 0;       // absolute tick when fog level next increases

    // ─── Computed from config (cached for performance) ────────────────────────
    private long fogStartTicks;                // ticks between fog waves
    private long dangerIncreaseTicks;          // ticks between level-ups
    private long fogDurationTicks;             // total ticks per fog wave

    // ─── Public API ──────────────────────────────────────────────────────────

    /** Called once per world tick with the current world age. */
    public void tick(long currentWorldAge) {
        // Re-cache config values in case they changed (hot-reload friendly)
        fogStartTicks       = (long) FogConfig.FOG_STARTS_AFTER_DAYS  * FogConfig.TICKS_PER_DAY;
        dangerIncreaseTicks = (long) FogConfig.DANGER_INCREASE_DAYS   * FogConfig.TICKS_PER_DAY;
        fogDurationTicks    = (long) FogConfig.FOG_DURATION_SECONDS   * 20L;

        long elapsed = currentWorldAge - worldAge;
        worldAge = currentWorldAge;

        if (!fogActive) {
            ticksUntilFog -= elapsed;

            // First fog initialisation
            if (ticksUntilFog < 0) {
                ticksUntilFog = fogStartTicks;
            }

            if (ticksUntilFog <= 0) {
                startFog(currentWorldAge);
            }
        } else {
            fogTicksLeft -= elapsed;

            // Level up check
            if (currentWorldAge >= nextLevelUpTick) {
                fogLevel++;
                nextLevelUpTick = currentWorldAge + dangerIncreaseTicks;
            }

            if (fogTicksLeft <= 0) {
                endFog(currentWorldAge);
            }
        }
    }

    private void startFog(long worldAge) {
        fogActive       = true;
        fogLevel        = 1;
        fogTicksLeft    = fogDurationTicks;
        nextLevelUpTick = worldAge + dangerIncreaseTicks;
        ticksUntilFog   = fogStartTicks;
    }

    private void endFog(long worldAge) {
        fogActive     = false;
        fogLevel      = 0;
        fogTicksLeft  = 0;
        ticksUntilFog = fogStartTicks;
    }

    // ─── Getters (thread-safe reads are fine; ticking is single-threaded) ─────
    public boolean isFogActive()       { return fogActive; }
    public int     getFogLevel()       { return fogLevel; }
    public long    getTicksUntilFog()  { return Math.max(0, ticksUntilFog); }
    public long    getFogTicksLeft()   { return Math.max(0, fogTicksLeft); }

    /** Seconds (real-time at 20 tps) until fog begins. */
    public int getSecondsUntilFog()    { return (int) (getTicksUntilFog() / 20); }

    /** Seconds (real-time at 20 tps) remaining in current fog wave. */
    public int getSecondsRemaining()   { return (int) (getFogTicksLeft() / 20); }

    /**
     * Whether the "Fog is Coming" warning banner should show.
     * True when fog is not yet active but ≤ 60 seconds away.
     */
    public boolean isWarningActive() {
        return !fogActive && getSecondsUntilFog() <= 60;
    }

    /** Force-reset the manager (useful for /fog reset command). */
    public void reset() {
        fogActive     = false;
        fogLevel      = 0;
        fogTicksLeft  = 0;
        ticksUntilFog = -1;    // will be initialised on next tick
        worldAge      = 0;
    }
}
