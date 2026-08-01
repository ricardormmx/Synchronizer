package dev.ricardorm.synchronizer.commands;

import dev.ricardorm.synchronizer.Synchronizer;
import dev.ricardorm.synchronizer.utils.Permission;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public class SynchronizerCommandTab implements TabCompleter {

    private final Synchronizer plugin;

    public SynchronizerCommandTab(Synchronizer plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        List<String> filteredSuggestions = new ArrayList<>();
        List<String> suggestions;
        int length = args.length;
        boolean isAdmin = sender.hasPermission(Permission.ADMIN);
        if (!isAdmin && !sender.hasPermission(Permission.COMMAND))
            return filteredSuggestions;
        if (length == 1) {
            suggestions = new ArrayList<>();
            if (isAdmin || sender.hasPermission(Permission.COMMAND_RELOAD))
                suggestions.add("reload");
            if (args[0].isEmpty()) {
                filteredSuggestions.addAll(suggestions);
            } else {
                for (String s : suggestions) {
                    if (s.toLowerCase().startsWith(args[0].toLowerCase()))
                        filteredSuggestions.add(s);
                }
            }
        }
        return filteredSuggestions;
    }

}
