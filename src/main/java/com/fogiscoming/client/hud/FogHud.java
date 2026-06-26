package com.fogiscoming.client.hud;

import com.fogiscoming.event.FogServerEvents;
import com.fogiscoming.manager.FogManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/**
 * Renders the fog status HUD in the top-center of the screen.
 *
 * When fog is NOT active (but close):
 *   ┌─────────────────────┐
 *   │   Fog is Coming...  │
 *   │      02:15:34       │
 *   └─────────────────────┘
 *
 * When fog IS active:
 *   ┌─────────────────────┐
 *   │    ☁ Fog Level 2    │
 *   │ Remaining: 01:43:18 │
 *   └─────────────────────┘
 */
@Environment(EnvType.CLIENT)
public final class FogHud {

    private static final int PADDING     = 4;
    private static final int PANEL_COLOR = 0x88_000000;  // semi-transparent black

    private FogHud() {}

    public static void onHudRender(DrawContext context, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.debugEnabled) return;  // hide during F3

        FogManager fog = FogManager.getInstance();

        // Only draw when fog is approaching or active
        if (!fog.isFogActive() && !fog.isWarningActive()) return;

        TextRenderer font    = mc.textRenderer;
        int          screenW = mc.getWindow().getScaledWidth();

        String line1;
        String line2;
        int    color1;
        int    color2;

        if (fog.isFogActive()) {
            line1  = "☁ Fog Level " + fog.getFogLevel();
            line2  = "Remaining: " + formatTime(fog.getSecondsRemaining());
            color1 = fogLevelColor(fog.getFogLevel());
            color2 = 0xFF_FF5555;
        } else {
            line1  = "Fog is Coming...";
            line2  = formatTime(fog.getSecondsUntilFog());
            color1 = 0xFF_FFAA00;
            color2 = 0xFF_FFDD55;
        }

        int textW = Math.max(font.getWidth(line1), font.getWidth(line2));
        int panelW = textW + PADDING * 2;
        int panelH = font.fontHeight * 2 + PADDING * 3;
        int panelX = (screenW - panelW) / 2;
        int panelY = 6;

        // Background
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL_COLOR);

        // Line 1 (centered)
        int x1 = panelX + (panelW - font.getWidth(line1)) / 2;
        context.drawTextWithShadow(font, line1, x1, panelY + PADDING, color1);

        // Line 2 (centered)
        int x2 = panelX + (panelW - font.getWidth(line2)) / 2;
        context.drawTextWithShadow(font, line2, x2, panelY + PADDING + font.fontHeight + 2, color2);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    /** Returns a colour matching the danger level. */
    private static int fogLevelColor(int level) {
        return switch (level) {
            case 1  -> 0xFF_FFAA00;   // orange
            case 2  -> 0xFF_FF6600;   // dark orange
            case 3  -> 0xFF_FF2200;   // red
            default -> 0xFF_AA00AA;   // purple for 4+
        };
    }

    private static String formatTime(int totalSeconds) {
        int h = totalSeconds / 3600;
        int m = (totalSeconds % 3600) / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
