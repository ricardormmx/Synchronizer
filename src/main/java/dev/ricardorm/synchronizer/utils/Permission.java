package dev.ricardorm.synchronizer.utils;

import org.bukkit.command.CommandSender;

public class Permission {

    public static final String ADMIN = "sync.*";
    public static final String COMMAND = "sync.command";
    public static final String COMMAND_RELOAD = "sync.command.reload";

    private Permission() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean hasPermission(CommandSender sender, String permission) {
        return sender.hasPermission(permission) || sender.hasPermission(ADMIN);
    }

}
