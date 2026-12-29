package org.bukkit.configuration;

public interface ConfigurationSection {
    java.util.Set<String> getKeys(boolean b);

    boolean isBoolean(String k);
}
