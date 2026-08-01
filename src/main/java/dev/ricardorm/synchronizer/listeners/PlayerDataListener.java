package dev.ricardorm.synchronizer.listeners;

import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.managers.PlayerDataManager;
import dev.ricardorm.synchronizer.objects.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;

public class PlayerDataListener implements Listener {

    private final Synchronizer plugin;
    private final PlayerDataManager playerDataManager;

    public PlayerDataListener(Synchronizer plugin) {
        this.plugin = plugin;
        playerDataManager = plugin.getPlayerManager();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player p = e.getPlayer();
        playerDataManager.setLoaded(p, false);
        Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, () -> {
            if (p.isOnline())
                playerDataManager.loadPlayerData(p);
        }, 20);
    }

    @EventHandler (priority = EventPriority.HIGHEST)
    public void onPlayerQuit(PlayerQuitEvent e) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> playerDataManager.savePlayerData(e.getPlayer()));
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent e) {
        if (!playerDataManager.isLoaded(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent e){
        if (!playerDataManager.isLoaded(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent e){
        if (!playerDataManager.isLoaded(e.getPlayer())) {
            e.setCancelled(true);
        }
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent e){
        if (!playerDataManager.isLoaded((Player) e.getWhoClicked()))
            e.setCancelled(true);
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onItemPickUp(EntityPickupItemEvent e){
        if (e.getEntity() instanceof Player p){
            if (!playerDataManager.isLoaded(p))
                e.setCancelled(true);
        }
    }

    @EventHandler (priority = EventPriority.LOWEST)
    public void onDropItem(PlayerDropItemEvent e){
        Player p = e.getPlayer();
        if (!playerDataManager.isLoaded(p)){
            e.setCancelled(true);
        }
    }

    @EventHandler (priority = EventPriority.LOW)
    public void onEntityDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p))
            return;
        if (!playerDataManager.isLoaded(p))
            e.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        if (!playerDataManager.isLoaded(e.getEntity())) {
            e.getDrops().clear();
            e.setShouldDropExperience(false);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerStatisticIncrement(PlayerStatisticIncrementEvent e) {
        if (e.isCancelled())
            return;
        Player p = e.getPlayer();
        PlayerStats stats = playerDataManager.getPlayerStats(p.getUniqueId());
        if (stats == null) {
            stats = new PlayerStats();
            playerDataManager.setPlayerStats(p.getUniqueId(), stats);
        }
        Statistic stat = e.getStatistic();
        String key = stat.name();
        switch (stat.getType()) {
            case ITEM, BLOCK -> {
                if (e.getMaterial() != null)
                    key += ":" + e.getMaterial().name();
            }
            case ENTITY -> {
                if (e.getEntityType() != null)
                    key += ":" + e.getEntityType().name();
            }
            default -> {}
        }
        key = key.toLowerCase();
        stats.setStat(key, e.getNewValue());
    }

}
