package com.fogiscoming.util;

import com.fogiscoming.config.FogConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

/**
 * Determines whether a player is "safe" from the fog.
 *
 * Safety rules (any one is sufficient):
 *   1. High enough block-light at the player's position.
 *   2. A light-source block within {@link FogConfig#TORCH_RADIUS} blocks.
 *   3. The player is "inside" (ceiling overhead) and
 *      {@link FogConfig#CAN_HIDE_INSIDE_HOUSE} is true.
 */
public final class LightChecker {

    /** All block types that count as protective light sources. */
    private static final Block[] LIGHT_SOURCE_BLOCKS = {
        Blocks.TORCH,
        Blocks.WALL_TORCH,
        Blocks.SOUL_TORCH,
        Blocks.SOUL_WALL_TORCH,
        Blocks.CAMPFIRE,
        Blocks.SOUL_CAMPFIRE,
        Blocks.LANTERN,
        Blocks.SOUL_LANTERN,
        Blocks.GLOWSTONE,
        Blocks.SEA_LANTERN,
        Blocks.SHROOMLIGHT,
        Blocks.JACK_O_LANTERN,
        Blocks.MAGMA_BLOCK
    };

    private LightChecker() {}

    /**
     * Returns {@code true} when the player is protected from fog effects.
     */
    public static boolean isPlayerSafe(PlayerEntity player, ServerWorld world) {
        BlockPos pos = player.getBlockPos();

        // ── Rule 1: sufficient ambient block-light ────────────────────────────
        int blockLight = world.getLightLevel(LightType.BLOCK, pos);
        if (blockLight >= FogConfig.SAFE_LIGHT_LEVEL) {
            return true;
        }

        // ── Rule 2: a light-source block within radius ─────────────────────────
        if (hasNearbLightSource(world, pos)) {
            return true;
        }

        // ── Rule 3: inside a structure ────────────────────────────────────────
        if (FogConfig.CAN_HIDE_INSIDE_HOUSE && isIndoor(world, pos)) {
            return true;
        }

        return false;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private static boolean hasNearbLightSource(ServerWorld world, BlockPos center) {
        int r = FogConfig.TORCH_RADIUS;

        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    // Sphere check (avoids corners of cube being too generous)
                    if (dx * dx + dy * dy + dz * dz > r * r) continue;

                    BlockPos check = center.add(dx, dy, dz);
                    Block block = world.getBlockState(check).getBlock();

                    for (Block source : LIGHT_SOURCE_BLOCKS) {
                        if (block == source) return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Considers a player "indoors" if there is a solid (non-transparent) block
     * somewhere in the 10 blocks directly above them.
     */
    private static boolean isIndoor(ServerWorld world, BlockPos pos) {
        for (int dy = 1; dy <= 10; dy++) {
            BlockPos above = pos.up(dy);
            if (!world.getBlockState(above).isAir()
                    && world.getBlockState(above).isOpaque()) {
                return true;
            }
        }
        return false;
    }
}
