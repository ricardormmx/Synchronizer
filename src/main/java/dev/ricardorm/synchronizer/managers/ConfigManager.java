package dev.ricardorm.synchronizer.managers;

import dev.ricardorm.synchronizer.Synchronizer;

public class ConfigManager {

    private final Synchronizer plugin;

    public ConfigManager(Synchronizer plugin) {
        this.plugin = plugin;
        loadConfigs();
        plugin.reloadDebugStatus();
    }

    public void loadConfigs() {
        plugin.saveDefaultConfig();
    }

    public void reloadConfigs() {
        plugin.reloadConfig();

        // Recargar las configuraciones de los managers
        plugin.reloadDebugStatus();
        plugin.getMessageManager().loadMessages();
        plugin.getPlayerManager().loadSettings();
    }

}
