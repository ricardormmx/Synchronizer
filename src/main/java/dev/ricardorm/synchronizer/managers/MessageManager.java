package dev.ricardorm.synchronizer.managers;

import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.enums.Message;
import dev.ricardorm.synchronizer.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;

public class MessageManager {

    private final Synchronizer plugin;
    private final HashMap<Message, List<String>> messages;

    public MessageManager(Synchronizer plugin) {
        this.plugin = plugin;
        messages = new HashMap<>();
        loadMessages();
    }

    public void loadMessages() {
        FileConfiguration config = plugin.getConfig();
        messages.clear();
        for (Message message : Message.values())
            loadMessage(config, message);
    }

    private void loadMessage(FileConfiguration config, Message message) {
        String path = "messages." + message.getPath();
        if (!config.isSet(path)) {
            plugin.getLogger().warning("Message '" + message.getPath() + "' is not set in the configuration file.");
            return;
        }

        List<String> content;
        if (config.isList(path)) {
            content = config.getStringList(path);
        } else {
            content = List.of(config.getString(path));
        }
        messages.put(message, content);
    }

    public List<String> getMessage(Message message) {
        return messages.getOrDefault(message, null);
    }

    public String getFirstMessage(Message message){
        List<String> m = getMessage(message);
        return m != null && !m.isEmpty() ? m.getFirst() : null;
    }

    public void sendMessage(Player p, Message message) {
        sendMessage(p, getMessage(message));
    }

    public void sendMessage(Player p, List<String> messages) {
        for (String m : messages)
            p.sendMessage(Utils.colorize(m));
    }

    public void sendMessage(CommandSender sender, Message message) {
        sendMessage(sender, getMessage(message));
    }

    public void sendMessage(CommandSender sender, Message message, String... replacements) {
        if (replacements != null && replacements.length % 2 != 0) {
            plugin.getLogger().warning("Invalid number of replacements for message '" + message.getPath() + "'. Replacements should be in pairs of target and replacement.");
            return;
        }
        sendMessage(sender, Utils.applyReplacements(getMessage(message), replacements));
    }

    public void sendMessage(CommandSender sender, List<String> lines) {
        for (String line : lines)
            sender.sendMessage(Utils.colorize(line));
    }

    public void broadcastMessage(Message message, String... replacements) {
        if (replacements != null && replacements.length % 2 != 0) {
            plugin.getLogger().warning("Invalid number of replacements for message '" + message.getName() + "'. Replacements should be in pairs of target and replacement.");
            return;
        }
        List<String> lines = Utils.applyReplacements(getMessage(message), replacements);
        for (String line : lines)
            Bukkit.broadcast(Utils.colorize(line));
    }

    public void sendUsage(CommandSender sender, String usage) {
        sendMessage(sender, Message.COMMAND_USAGE, "%command%", usage);
    }

    public void sendError(CommandSender sender, String message) {
        sender.sendMessage(Utils.colorize("<red>Error: <gray>" + message));
    }

}
