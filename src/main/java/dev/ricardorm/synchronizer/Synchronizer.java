package dev.ricardorm.synchronizer;

import dev.ricardorm.synchronizer.commands.SynchronizerCommand;
import dev.ricardorm.synchronizer.commands.SynchronizerCommandTab;
import dev.ricardorm.synchronizer.listeners.PlayerDataListener;
import dev.ricardorm.synchronizer.managers.*;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class Synchronizer extends JavaPlugin {

    private static Synchronizer instance;
    private ConfigManager configManager;
    private MessageManager messageManager;
    private DatabaseManager databaseManager;
    private ServerManager serverManager;
    private PlayerDataManager playerDataManager;

    private boolean debugEnabled;

    @Override
    public void onEnable() {
        PluginManager pluginManager = getServer().getPluginManager();

        instance = this;
        configManager = new ConfigManager(this);
        messageManager = new MessageManager(this);
        databaseManager = new DatabaseManager(this);
        serverManager = new ServerManager(this);
        playerDataManager = new PlayerDataManager(this);

        pluginManager.registerEvents(new PlayerDataListener(this), this);

        getCommand("synchronizer").setExecutor(new SynchronizerCommand(this));
        getCommand("synchronizer").setTabCompleter(new SynchronizerCommandTab(this));
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null)
            playerDataManager.saveAllPlayerData();
        if (databaseManager != null)
            databaseManager.closeConnections();
    }

    public static Synchronizer getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public ServerManager getServerManager() {
        return serverManager;
    }

    public PlayerDataManager getPlayerManager() {
        return playerDataManager;
    }

    public void reloadDebugStatus() {
        debugEnabled = getConfig().getBoolean("debug");
    }

    public void debug(String m) {
        if (debugEnabled) {
            getLogger().info("[DEBUG] " + m);
        }
    }

}
