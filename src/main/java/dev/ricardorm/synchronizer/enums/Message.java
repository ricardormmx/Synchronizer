package dev.ricardorm.synchronizer.enums;

public enum Message {

    NO_PERMISSION("NO_PERMISSION", "no-permission"),
    COMMAND_USAGE("COMMAND_USAGE", "command-usage"),
    CONFIG_RELOADED("CONFIG_RELOADED", "config-reloaded"),
    HELP("HELP", "help"),;

    private final String name;
    private final String path;

    Message(String name, String path) {
        this.name = name;
        this.path = path;
    }

    public String getName() {
        return name;
    }

    public String getPath() {
        return path;
    }

}
