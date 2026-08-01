package dev.ricardorm.synchronizer.commands;

import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.enums.Message;
import dev.ricardorm.synchronizer.managers.MessageManager;
import dev.ricardorm.synchronizer.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SynchronizerCommand implements CommandExecutor {

    private final Synchronizer plugin;
    private final MessageManager messageManager;

    public SynchronizerCommand(Synchronizer plugin) {
        this.plugin = plugin;
        messageManager = plugin.getMessageManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String a, String[] args) {
        boolean isPlayer = sender instanceof Player;
        Player p = isPlayer ? (Player) sender : null;
        int length = args.length;
        if (!Permission.hasPermission(sender, Permission.COMMAND)) {
            messageManager.sendMessage(sender, Message.NO_PERMISSION);
            return true;
        }
        if (length == 0) {
            messageManager.sendMessage(sender, Message.HELP);
            return true;
        }
        switch (args[0]) {
            case "reload" -> {
                if (!Permission.hasPermission(sender, Permission.COMMAND_RELOAD)) {
                    messageManager.sendMessage(sender, Message.NO_PERMISSION);
                    return true;
                }
                if (length != 1) {
                    messageManager.sendUsage(sender, "/synchronizer reload");
                    return true;
                }
                plugin.getConfigManager().reloadConfigs();
                messageManager.sendMessage(sender, Message.CONFIG_RELOADED);
            }
            default -> messageManager.sendMessage(sender, Message.HELP);
        }
        return true;
    }

}
