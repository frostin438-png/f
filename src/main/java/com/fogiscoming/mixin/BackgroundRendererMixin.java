package com.fogiscoming.mixin;

import com.fogiscoming.client.renderer.FogRenderer;
import com.fogiscoming.manager.FogManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.FogShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts Minecraft's fog rendering to apply custom fog density and colour
 * when the fog event is active.
 */
@Environment(EnvType.CLIENT)
@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    /**
     * Overrides fog distance when the fog event is active.
     * Targets the applyFog method which sets RenderSystem fog parameters.
     */
    @Inject(
        method = "applyFog",
        at = @At("TAIL")
    )
    private static void fogIsComingApplyFog(
            Camera camera,
            BackgroundRenderer.FogType fogType,
            float viewDistance,
            boolean thickFog,
            float tickDelta,
            CallbackInfo ci
    ) {
        FogManager fog = FogManager.getInstance();
        if (!fog.isFogActive()) return;

        float start = FogRenderer.getFogStart();
        float end   = FogRenderer.getFogEnd();

        // Override Minecraft's fog distances
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(start);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(end);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogShape(FogShape.SPHERE);
    }

    /**
     * Tints the sky/background colour during fog events.
     */
    @Inject(
        method = "render",
        at = @At("TAIL")
    )
    private static void fogIsComingRenderBackground(
            Camera camera,
            float tickDelta,
            net.minecraft.client.world.ClientWorld world,
            int viewDistance,
            float skyDarkness,
            CallbackInfo ci
    ) {
        FogManager fog = FogManager.getInstance();
        if (!fog.isFogActive()) return;

        float[] color = FogRenderer.getFogColor();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogColor(
                color[0], color[1], color[2], 1.0f
        );
    }
}
