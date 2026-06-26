package com.fogiscoming.event;

import com.fogiscoming.FogIsComing;
import com.fogiscoming.config.FogConfig;
import com.fogiscoming.manager.FogManager;
import com.fogiscoming.util.LightChecker;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.GameRules;

/**
 * All server-side fog logic: state ticking, player effects, mob spawning.
 */
public final class FogServerEvents {

    // How often (in ticks) we apply effects / try to spawn mobs
    private static final int EFFECT_INTERVAL   = 20;   // every second
    private static final int DAMAGE_INTERVAL   = 200;  // every 10 seconds
    private static final int SPAWN_INTERVAL    = 400;  // every 20 seconds

    private static int effectTimer = 0;
    private static int damageTimer = 0;
    private static int spawnTimer  = 0;

    private FogServerEvents() {}

    /** Called by {@link net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents#END_WORLD_TICK} */
    public static void onWorldTick(ServerWorld world) {
        // Only run in the overworld
        if (world != world.getServer().getOverworld()) return;

        FogManager fog = FogManager.getInstance();
        long worldAge  = world.getTimeOfDay();   // use time-of-day for day counting

        fog.tick(worldAge);

        effectTimer++;
        damageTimer++;
        spawnTimer++;

        if (fog.isFogActive()) {
            applyFogEffects(world, fog);
        } else {
            sendCountdownTitle(world, fog);
        }
    }

    // ─── Effects while fog is active ─────────────────────────────────────────

    private static void applyFogEffects(ServerWorld world, FogManager fog) {
        int level = fog.getFogLevel();

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator()) continue;

            boolean safe = LightChecker.isPlayerSafe(player, world);

            // Always show HUD title while fog is active
            if (effectTimer % EFFECT_INTERVAL == 0) {
                showFogTitle(player, fog);
            }

            if (!safe) {
                applyEffectsForLevel(player, level);
            }

            // Damage
            if (!safe && damageTimer % DAMAGE_INTERVAL == 0) {
                applyDamageForLevel(player, level);
            }
        }

        // Monster spawning
        if (FogConfig.MONSTER_SPAWN_ENABLED && level >= 3
                && spawnTimer % SPAWN_INTERVAL == 0) {
            spawnFogMobs(world, level);
        }

        if (effectTimer >= 20)  effectTimer = 0;
        if (damageTimer >= 200) damageTimer = 0;
        if (spawnTimer  >= 400) spawnTimer  = 0;
    }

    /**
     * Status effects per danger level.
     * Duration 3 s (60 t) so they re-apply every second without a visible gap.
     */
    private static void applyEffectsForLevel(ServerPlayerEntity player, int level) {
        final int SHORT = 60;   // 3 s
        final int AMP0  = 0;
        final int AMP1  = 1;

        switch (level) {
            case 1 -> {
                // Slight hunger drain + weak blindness
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER,   SHORT, AMP0, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, SHORT, AMP0, true, false));
            }
            case 2 -> {
                // Slowness added
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER,   SHORT, AMP0, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, SHORT, AMP0, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,  SHORT, AMP0, true, false));
            }
            case 3 -> {
                // Stronger blindness + weakness
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER,    SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,  SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,   SHORT, AMP0, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,   SHORT, AMP0, true, false));
            }
            default -> {
                // Level 4+: near-instant danger outside light
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER,    SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,  SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,   SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,   SHORT, AMP1, true, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER,     SHORT, AMP0, true, false));
            }
        }
    }

    private static void applyDamageForLevel(ServerPlayerEntity player, int level) {
        if (!FogConfig.FOG_DAMAGE_ENABLED) return;

        float damage = switch (level) {
            case 1 -> 0.0f;           // no direct damage at level 1
            case 2 -> 1.0f;           // half a heart
            case 3 -> 2.0f;           // one heart
            default -> (level - 2) * 2.0f; // scales with level
        };

        if (damage > 0) {
            player.damage(player.getDamageSources().magic(), damage);
        }
    }

    // ─── Mob spawning ─────────────────────────────────────────────────────────

    private static void spawnFogMobs(ServerWorld world, int level) {
        Random rng = world.getRandom();

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator()) continue;
            if (LightChecker.isPlayerSafe(player, world)) continue;

            // Spawn 1-3 mobs per eligible player, slightly offset
            int count = 1 + rng.nextInt(Math.min(level - 1, 3));

            for (int i = 0; i < count; i++) {
                int dx = (rng.nextInt(20) - 10);
                int dz = (rng.nextInt(20) - 10);
                BlockPos spawnPos = player.getBlockPos().add(dx, 0, dz);

                // Pick mob type based on level
                if (level >= 4 && rng.nextBoolean()) {
                    PhantomEntity phantom = EntityType.PHANTOM.create(world);
                    if (phantom != null) {
                        phantom.refreshPositionAndAngles(spawnPos.getX(), spawnPos.getY() + 5, spawnPos.getZ(), 0, 0);
                        world.spawnEntityAndPassengers(phantom);
                    }
                } else if (level >= 3) {
                    SkeletonEntity skeleton = EntityType.SKELETON.create(world);
                    if (skeleton != null) {
                        skeleton.initialize(world, world.getLocalDifficulty(spawnPos), SpawnReason.MOB_SUMMONED, null, null);
                        skeleton.refreshPositionAndAngles(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), 0, 0);
                        world.spawnEntityAndPassengers(skeleton);
                    }
                } else {
                    ZombieEntity zombie = EntityType.ZOMBIE.create(world);
                    if (zombie != null) {
                        zombie.initialize(world, world.getLocalDifficulty(spawnPos), SpawnReason.MOB_SUMMONED, null, null);
                        zombie.refreshPositionAndAngles(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ(), 0, 0);
                        world.spawnEntityAndPassengers(zombie);
                    }
                }
            }
        }
    }

    // ─── HUD / Title helpers ──────────────────────────────────────────────────

    private static void showFogTitle(ServerPlayerEntity player, FogManager fog) {
        int secs = fog.getSecondsRemaining();
        String time = formatTime(secs);

        Text title    = Text.literal("§4☁ Fog Level " + fog.getFogLevel());
        Text subtitle = Text.literal("§cTime Remaining: §f" + time);

        player.networkHandler.sendPacket(
            new net.minecraft.network.packet.s2c.play.TitleS2CPacket(title)
        );
        player.networkHandler.sendPacket(
            new net.minecraft.network.packet.s2c.play.SubtitleS2CPacket(subtitle)
        );
        player.networkHandler.sendPacket(
            new net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket(0, 25, 0)
        );
    }

    private static void sendCountdownTitle(ServerWorld world, FogManager fog) {
        if (!fog.isWarningActive()) return;

        // Send warning only once per second
        if (effectTimer % EFFECT_INTERVAL != 0) return;

        String time = formatTime(fog.getSecondsUntilFog());
        Text title    = Text.literal("§6Fog is Coming...");
        Text subtitle = Text.literal("§e" + time);

        for (ServerPlayerEntity player : world.getPlayers()) {
            player.networkHandler.sendPacket(
                new net.minecraft.network.packet.s2c.play.TitleS2CPacket(title)
            );
            player.networkHandler.sendPacket(
                new net.minecraft.network.packet.s2c.play.SubtitleS2CPacket(subtitle)
            );
            player.networkHandler.sendPacket(
                new net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket(0, 25, 0)
            );
        }
    }

    /** Formats a tick count into HH:MM:SS. */
    public static String formatTime(int totalSeconds) {
        int h = totalSeconds / 3600;
        int m = (totalSeconds % 3600) / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }
}
