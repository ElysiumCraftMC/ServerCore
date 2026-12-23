package me.wesley1808.servercore.common.config.tables;

import me.wesley1808.servercore.common.config.ConfigEntry;
import net.minecraft.world.entity.MobCategory;

public class MobSpawnConfig {
    public static final ConfigEntry<Boolean> ZOMBIE_REINFORCEMENTS_ENFORCE_MOBCAP = new ConfigEntry<>(
            false, """
            (Default = false) Whether zombie reinforcements should be affected by the mobcap.
            Additional Capacity = How many mobs this type of mobspawning can spawn over the regular mobcap.
            It is recommended to allow them to spawn a bit over the regular mobcap as they would otherwise never get a chance to spawn."""
    );

    public static final ConfigEntry<Integer> ZOMBIE_REINFORCEMENTS_ADDITIONAL_CAPACITY = new ConfigEntry<>(32, (value) -> value >= 0);

    public static final ConfigEntry<Boolean> NETHER_PORTAL_RANDOMTICKS_ENFORCE_MOBCAP = new ConfigEntry<>(
            false, "(Default = false) Whether zombified piglins spawned from nether portal random ticks should be affected by the mobcap."
    );

    public static final ConfigEntry<Integer> NETHER_PORTAL_RANDOMTICKS_ADDITIONAL_CAPACITY = new ConfigEntry<>(32, (value) -> value >= 0);

    public static final ConfigEntry<Boolean> MONSTER_SPAWNERS_ENFORCE_MOBCAP = new ConfigEntry<>(
            false, "(Default = false) Whether mobs from monster spawners should be affected by the mobcap."
    );

    public static final ConfigEntry<Integer> MONSTER_SPAWNERS_ADDITIONAL_CAPACITY = new ConfigEntry<>(32, (value) -> value >= 0);

    public static final ConfigEntry<Integer> MONSTER_MOBCAP = new ConfigEntry<>(
            MobCategory.MONSTER.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024,
            "The maximum amount of entities in the same category that can spawn near a player."
    );

    public static final ConfigEntry<Integer> CREATURE_MOBCAP = new ConfigEntry<>(
            MobCategory.CREATURE.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> AMBIENT_MOBCAP = new ConfigEntry<>(
            MobCategory.AMBIENT.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> AXOLOTLS_MOBCAP = new ConfigEntry<>(
            MobCategory.AXOLOTLS.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> UNDERGROUND_WATER_CREATURE_MOBCAP = new ConfigEntry<>(
            MobCategory.UNDERGROUND_WATER_CREATURE.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> WATER_CREATURE_MOBCAP = new ConfigEntry<>(
            MobCategory.WATER_CREATURE.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> WATER_AMBIENT_MOBCAP = new ConfigEntry<>(
            MobCategory.WATER_AMBIENT.getMaxInstancesPerChunk(), (value) -> value >= 0 && value <= 1024
    );

    public static final ConfigEntry<Integer> MONSTER_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.MONSTER), (value) -> value >= 1,
            "The interval between spawn attempts in ticks. Higher values mean less frequent spawn attempts."
    );

    public static final ConfigEntry<Integer> CREATURE_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.CREATURE), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> AMBIENT_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.AMBIENT), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> AXOLOTLS_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.AXOLOTLS), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> UNDERGROUND_WATER_CREATURE_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.UNDERGROUND_WATER_CREATURE), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> WATER_CREATURE_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.WATER_CREATURE), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> WATER_AMBIENT_SPAWN_INTERVAL = new ConfigEntry<>(
            defaultSpawnInterval(MobCategory.WATER_AMBIENT), (value) -> value >= 1
    );

    public static final ConfigEntry<Integer> MONSTER_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.MONSTER.getDespawnDistance(), (value) -> value >= 24,
            "The distance in blocks from players where non-persistent mobs of this category will immediately despawn."
    );

    public static final ConfigEntry<Integer> CREATURE_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.CREATURE.getDespawnDistance(), (value) -> value >= 24
    );

    public static final ConfigEntry<Integer> AMBIENT_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.AMBIENT.getDespawnDistance(), (value) -> value >= 24
    );

    public static final ConfigEntry<Integer> AXOLOTLS_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.AXOLOTLS.getDespawnDistance(), (value) -> value >= 24
    );

    public static final ConfigEntry<Integer> UNDERGROUND_WATER_CREATURE_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.UNDERGROUND_WATER_CREATURE.getDespawnDistance(), (value) -> value >= 24
    );

    public static final ConfigEntry<Integer> WATER_CREATURE_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.WATER_CREATURE.getDespawnDistance(), (value) -> value >= 24
    );

    public static final ConfigEntry<Integer> WATER_AMBIENT_DESPAWN_DISTANCE = new ConfigEntry<>(
            MobCategory.WATER_AMBIENT.getDespawnDistance(), (value) -> value >= 24
    );

    private static int defaultSpawnInterval(MobCategory category) {
        return category.isPersistent() ? 400 : 1;
    }
}
