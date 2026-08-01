package dev.ricardorm.synchronizer.managers;

import com.mongodb.MongoException;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.objects.PlayerData;
import dev.ricardorm.synchronizer.objects.PlayerStats;
import dev.ricardorm.synchronizer.objects.PlayerStatsDto;
import dev.ricardorm.synchronizer.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

public class PlayerDataManager {

    private final Synchronizer plugin;
    private final HashSet<UUID> loadedPlayers;
    private final HashMap<UUID, PlayerStats> playerStats;
    private boolean syncInventory;
    private boolean syncEnderChest;
    private boolean syncHealth;
    private boolean syncFood;
    private boolean syncPotionEffects;
    private boolean syncExperience;
    private boolean syncStatistics;
    private boolean periodicSynchronizationEnabled;
    private int periodicSynchronizationInterval;
    private int periodicSynchronizationTaskId;

    public PlayerDataManager(Synchronizer plugin) {
        this.plugin = plugin;
        loadedPlayers = new HashSet<>();
        playerStats = new HashMap<>();
        periodicSynchronizationTaskId = -1;
        loadSettings();
    }

    public void loadSettings() {
        loadSynchronizationSettings();
        loadPeriodicSynchronizationSettings();
    }

    private void loadSynchronizationSettings() {
        FileConfiguration config = plugin.getConfig();
        String path = "player-data-synchronization";

        syncInventory = config.getBoolean(path + ".inventory");
        syncEnderChest = config.getBoolean(path + ".ender-chest");
        syncHealth = config.getBoolean(path + ".health");
        syncFood = config.getBoolean(path + ".food");
        syncPotionEffects = config.getBoolean(path + ".potion-effects");
        syncExperience = config.getBoolean(path + ".experience");
        syncStatistics = config.getBoolean(path + ".statistics");
    }

    private void loadPeriodicSynchronizationSettings() {
        cancelPeriodicSynchronizationTask();

        FileConfiguration config = plugin.getConfig();
        String path = "periodic-player-data-synchronization";

        periodicSynchronizationEnabled = config.getBoolean(path + ".enabled");
        periodicSynchronizationInterval = config.getInt(path + ".interval");

        if (periodicSynchronizationInterval < 60) {
            plugin.getLogger().warning("Periodic synchronization interval must be at least 1 minute. Disabling periodic synchronization.");
            periodicSynchronizationEnabled = false;
        }
        startPeriodicSynchronizationTask();
    }

    private void cancelPeriodicSynchronizationTask() {
        if (periodicSynchronizationTaskId != -1) {
            Bukkit.getScheduler().cancelTask(periodicSynchronizationTaskId);
            periodicSynchronizationTaskId = -1;
        }
    }

    private void startPeriodicSynchronizationTask() {
        if (!periodicSynchronizationEnabled)
            return;
        if (periodicSynchronizationTaskId != -1)
            return;
        if (periodicSynchronizationInterval < 60)
            return;
        plugin.getLogger().info("Starting periodic player data synchronization task every " + periodicSynchronizationInterval + " seconds...");
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            plugin.debug("Running periodic player data synchronization task...");
            saveAllPlayerData();
        }, periodicSynchronizationInterval * 20L, periodicSynchronizationInterval * 20L);
        periodicSynchronizationTaskId = task.getTaskId();
    }

    public void saveAllPlayerData() {
        plugin.debug("Saving all player data...");
        for (Player p : Bukkit.getOnlinePlayers())
            savePlayerData(p);
        plugin.debug("All player data saved.");
    }

    public void savePlayerData(Player p) {
        if (!isLoaded(p))
            return;
        plugin.debug("Saving player data for " + p.getName() + " (" + p.getUniqueId() + ")...");
        long startTime = System.currentTimeMillis();
        PlayerData data = createPlayerData(p);
        if (data == null) {
            plugin.debug("No data to save for player " + p.getName() + ". Skipping.");
            return;
        }
        try {
            plugin.getDatabaseManager().getMongoCollection().replaceOne(
                    Filters.eq("uuid", p.getUniqueId().toString()),
                    data,
                    new ReplaceOptions().upsert(true)
            );
            long endTime = System.currentTimeMillis();
            plugin.debug("Player data for " + p.getName() + " saved successfully in " + (endTime - startTime) + " ms.");
        } catch (MongoException ex) {
            plugin.getLogger().warning("Error occurred while saving player data: " + ex.getMessage());
        }
    }

    public PlayerStats getPlayerStats(UUID uuid) {
        return playerStats.getOrDefault(uuid, null);
    }

    private PlayerData createPlayerData(Player p) {
        int dataCreated = 0;

        byte[] inventory = null;
        byte[] armor = null;
        byte[] offhand = null;
        if (syncInventory) {
            PlayerInventory inv = p.getInventory();
            inventory = Utils.serializeItems(inv.getStorageContents());
            armor = Utils.serializeItems(inv.getArmorContents());
            offhand = Utils.serializeItem(inv.getItemInOffHand());
            dataCreated++;
        }

        byte[] enderChest = null;
        if (syncEnderChest) {
            enderChest = Utils.serializeItems(p.getEnderChest().getContents());
            dataCreated++;
        }

        double health = -1;
        if (syncHealth) {
            health = p.getHealth();
            dataCreated++;
        }

        int food = -1;
        float saturation = -1;
        if (syncFood) {
            food = p.getFoodLevel();
            saturation = p.getSaturation();
            dataCreated++;
        }

        float experience = -1;
        int experienceLevel = -1;
        if (syncExperience) {
            experience = p.getExp();
            experienceLevel = p.getLevel();
            dataCreated++;
        }

        byte[] potionEffects = null;
        double absorption = -1;
        if (syncPotionEffects) {
            potionEffects = Utils.serializePotionEffects(new ArrayList<>(p.getActivePotionEffects()));
            absorption = p.getAbsorptionAmount();
            dataCreated++;
        }

        PlayerStatsDto stats = null;
        if (syncStatistics) {
            PlayerStats aux = getPlayerStats(p.getUniqueId());
            if (aux != null && aux.isDirty()) {
                stats = new PlayerStatsDto(aux.getStats());
                aux.setDirty(false);
                dataCreated++;
            }
        }

        if (dataCreated == 0)
            return null;
        return new PlayerData(
                p.getUniqueId().toString(),
                p.getName(),
                plugin.getServerManager().getServerName(),
                Utils.locationToString(p.getLocation()),
                inventory,
                armor,
                offhand,
                enderChest,
                health,
                food,
                saturation,
                absorption,
                experience,
                experienceLevel,
                potionEffects,
                stats
        );
    }

    public void loadPlayerData(Player p) {
        plugin.debug("Loading player data for " + p.getName() + " (" + p.getUniqueId() + ")...");
        long startTime = System.currentTimeMillis();
        PlayerData data = getPlayerDataFromDatabase(p.getUniqueId());
        if (data == null) {
            setLoaded(p, true);
            plugin.debug("No data found for player " + p.getName() + ". Skipping.");
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            applyPlayerData(p, data);
            setLoaded(p, true);
            long endTime = System.currentTimeMillis();
            plugin.debug("Player data for " + p.getName() + " loaded successfully in " + (endTime - startTime) + " ms.");
        });
    }

    private PlayerData getPlayerDataFromDatabase(UUID uuid) {
        try {
            return plugin.getDatabaseManager().getMongoCollection().find(Filters.eq("uuid", uuid.toString())).first();
        } catch (MongoException ex) {
            plugin.getLogger().warning("Error occurred while loading player data: " + ex.getMessage());
            return null;
        }
    }

    private void applyPlayerData(Player p, PlayerData data) {
        if (data.hasInventory())
            p.getInventory().setStorageContents(Utils.deserializeItems(data.getInventory()));

        if (data.hasArmor())
            p.getInventory().setArmorContents(Utils.deserializeItems(data.getArmor()));

        if (data.hasOffhand())
            p.getInventory().setItemInOffHand(Utils.deserializeItem(data.getOffhand()));

        if (data.hasEnderChest())
            p.getEnderChest().setContents(Utils.deserializeItems(data.getEnderChest()));

        if (data.hasHealth())
            p.setHealth(data.getHealth());

        if (data.hasFood())
            p.setFoodLevel(data.getFood());

        if (data.hasSaturation())
            p.setSaturation(data.getSaturation());

        if (data.hasAbsorption())
            p.setAbsorptionAmount(data.getAbsorption());

        if (data.hasExperience())
            p.setExp(data.getExperience());

        if (data.hasExperienceLevel())
            p.setLevel(data.getExperienceLevel());

        if (data.hasPotionEffects())
            p.addPotionEffects(Utils.deserializePotionEffects(data.getPotionEffects()));

        if (data.hasStats())
            applyStats(p, data.getStats().stats());
    }

    private void applyStats(Player p, HashMap<String, Integer> stats) {
        String stat, subStat;
        Statistic statistic;
        String[] parts;
        Material material;
        EntityType entityType;
        int currentValue, newValue;
        for (String statData : stats.keySet()) {
            try {
                stat = null;
                subStat = null;
                if (statData.contains(":")) {
                    parts = statData.split(":");
                    stat = parts[0];
                    subStat = parts[1];
                } else {
                    stat = statData;
                }
                statistic = Statistic.valueOf(stat.toUpperCase());
                newValue = stats.get(statData);
                switch (statistic.getType()) {
                    case ITEM, BLOCK -> {
                        if (subStat != null) {
                            material = Material.getMaterial(subStat.toUpperCase());
                            if (material != null) {
                                currentValue = p.getStatistic(statistic, material);
                                if (currentValue < newValue)
                                    p.setStatistic(statistic, material, stats.get(statData));
                            }
                        }
                    }
                    case ENTITY -> {
                        if (subStat != null) {
                            entityType = EntityType.valueOf(subStat.toUpperCase());
                            currentValue = p.getStatistic(statistic, entityType);
                            if (currentValue < newValue)
                                p.setStatistic(statistic, entityType, stats.get(statData));
                        }
                    }
                    default -> {
                        currentValue = p.getStatistic(statistic);
                        if (currentValue < newValue)
                            p.setStatistic(statistic, newValue);
                    }
                }
            } catch (IllegalArgumentException ex) {
                plugin.getLogger().warning("Failed to apply stat " + statData + " for player " + p.getUniqueId() + ": " + ex.getMessage());
            }
        }
    }

    public void setLoaded(Player p, boolean loaded) {
        if (loaded) {
            plugin.debug("Setting " + p.getName() + " as loaded.");
            loadedPlayers.add(p.getUniqueId());
        } else {
            plugin.debug("Setting " + p.getName() + " as not loaded.");
            loadedPlayers.remove(p.getUniqueId());
        }
    }

    public boolean isLoaded(Player p) {
        return loadedPlayers.contains(p.getUniqueId());
    }

    public void setPlayerStats(UUID uuid, PlayerStats stats) {
        playerStats.put(uuid, stats);
    }

}
