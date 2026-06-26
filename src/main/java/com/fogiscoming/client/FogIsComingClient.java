package com.fogiscoming.client;

import com.fogiscoming.FogIsComing;
import com.fogiscoming.client.hud.FogHud;
import com.fogiscoming.client.renderer.FogRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

@Environment(EnvType.CLIENT)
public class FogIsComingClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FogIsComing.LOGGER.info("[Fog is Coming] Client initializing...");

        // Register the heads-up display (timer + level indicator)
        HudRenderCallback.EVENT.register(FogHud::onHudRender);

        // Register custom fog rendering
        FogRenderer.register();

        FogIsComing.LOGGER.info("[Fog is Coming] Client ready.");
    }
}
