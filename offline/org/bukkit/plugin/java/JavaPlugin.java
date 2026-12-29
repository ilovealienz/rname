package org.bukkit.plugin.java;

import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.*;
import java.util.logging.*;

public class JavaPlugin {
    private final FileConfiguration cfg = new FileConfiguration();

    public void onEnable() {}

    public void onDisable() {}

    public void saveDefaultConfig() {}

    public File getDataFolder() {
        return new File(System.getProperty("testDataFolder", "/tmp/rname-test"));
    }

    public FileConfiguration getConfig() {
        return cfg;
    }

    public PluginCommand getCommand(String s) {
        return new PluginCommand();
    }

    public Logger getLogger() {
        return Logger.getLogger("Test");
    }
}
