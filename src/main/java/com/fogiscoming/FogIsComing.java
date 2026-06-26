package com.fogiscoming;

import com.fogiscoming.command.FogCommand;
import com.fogiscoming.config.FogConfig;
import com.fogiscoming.event.FogServerEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FogIsComing implements ModInitializer {

    public static final String MOD_ID = "fogiscoming";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("[Fog is Coming] Initializing...");

        // Load config
        FogConfig.load();

        // Register server-side tick event
        ServerTickEvents.END_WORLD_TICK.register(FogServerEvents::onWorldTick);

        // Register /fog admin command
        CommandRegistrationCallback.EVENT.register(FogCommand::register);

        LOGGER.info("[Fog is Coming] Ready. Fog arrives after {} in-game days. Level increases every {} days.",
                FogConfig.FOG_STARTS_AFTER_DAYS, FogConfig.DANGER_INCREASE_DAYS);
    }
}
