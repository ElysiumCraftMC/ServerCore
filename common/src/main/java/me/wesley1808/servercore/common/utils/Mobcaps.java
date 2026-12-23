package me.wesley1808.servercore.common.utils;

import me.wesley1808.servercore.common.config.ConfigEntry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;

public class Mobcaps {

    /**
     * Checks whether a mob that normally ignores the mobcap is still allowed to spawn.
     */
    public static boolean canSpawnForCategory(ServerLevel level, ChunkPos pos, MobCategory category, ConfigEntry<Boolean> enforceMobcap, ConfigEntry<Integer> additionalCapacity) {
        NaturalSpawner.SpawnState state = level.getChunkSource().getLastSpawnState();
        if (!enforceMobcap.get() || state == null || category == MobCategory.MISC) {
            return true;
        }

        final int capacity = category.getMaxInstancesPerChunk() + additionalCapacity.get();
        final int globalCapacity = capacity * state.getSpawnableChunkCount() / NaturalSpawner.MAGIC_NUMBER;
        if (state.getMobCategoryCounts().getInt(category) >= globalCapacity) {
            return false;
        }

        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayersCloseForSpawning(pos)) {
            var mobCounts = state.localMobCapCalculator.playerMobCounts.get(player);
            if (mobCounts == null || mobCounts.counts.getOrDefault(category, 0) < capacity) {
                return true;
            }
        }

        return false;
    }
}
