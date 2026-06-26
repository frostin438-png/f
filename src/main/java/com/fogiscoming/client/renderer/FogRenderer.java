package com.fogiscoming.client.renderer;

import com.fogiscoming.manager.FogManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

/**
 * Registers world-render hooks that drive visual fog effects on the client.
 *
 * Actual render-distance reduction is done via the BackgroundRendererMixin.
 * This class handles registration and exposes per-frame fog parameters.
 */
@Environment(EnvType.CLIENT)
public final class FogRenderer {

    private FogRenderer() {}

    public static void register() {
        // We hook into the world render start to signal the mixin
        WorldRenderEvents.START.register(context -> {
            // Nothing to do here; the mixin reads FogManager directly.
            // This event registration is kept as a hook point for future
            // particle / post-process effects.
        });
    }

    // ─── Values read by BackgroundRendererMixin ───────────────────────────────

    /**
     * How far (in blocks) the render fog should end.
     * Returns a very large number when fog is inactive.
     */
    public static float getFogEnd() {
        FogManager fog = FogManager.getInstance();
        if (!fog.isFogActive()) return Float.MAX_VALUE;

        return switch (fog.getFogLevel()) {
            case 1  -> 48f;
            case 2  -> 32f;
            case 3  -> 20f;
            default -> 12f;   // level 4+
        };
    }

    /**
     * Where the fog begins to fade in.
     */
    public static float getFogStart() {
        FogManager fog = FogManager.getInstance();
        if (!fog.isFogActive()) return Float.MAX_VALUE;

        return getFogEnd() * 0.25f;
    }

    /**
     * Fog colour tinted from grey-white (level 1) toward dark crimson (level 4+).
     * Returns [r, g, b] in [0, 1].
     */
    public static float[] getFogColor() {
        FogManager fog = FogManager.getInstance();
        if (!fog.isFogActive()) return new float[]{ 1f, 1f, 1f };

        return switch (fog.getFogLevel()) {
            case 1  -> new float[]{ 0.75f, 0.75f, 0.80f };   // grey-white
            case 2  -> new float[]{ 0.55f, 0.45f, 0.50f };   // murky grey-purple
            case 3  -> new float[]{ 0.40f, 0.15f, 0.15f };   // dark red tint
            default -> new float[]{ 0.20f, 0.00f, 0.05f };   // near-black red
        };
    }
}
