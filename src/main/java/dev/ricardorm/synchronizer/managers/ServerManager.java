package dev.ricardorm.synchronizer.managers;

import dev.ricardorm.synchronizer.Synchronizer;

public class ServerManager {

    private final Synchronizer plugin;
    private String serverName;

    public ServerManager(Synchronizer plugin) {
        this.plugin = plugin;
        loadSettings();
    }

    public void loadSettings() {
        serverName = plugin.getConfig().getString("server");

        if (serverName == null || serverName.isEmpty()) {
            plugin.getLogger().warning("Server name is not set in the config.yml.");
        }
    }

    public String getServerName() {
        return serverName;
    }

}
