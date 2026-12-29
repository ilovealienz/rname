package org.bukkit.configuration.file;

import java.io.*;
import java.util.*;

public class YamlConfiguration {
    public static int saves;
    private final Map<String, Object> vals = new HashMap<>();

    public Object get(String k) {
        return vals.get(k);
    }

    public boolean contains(String k) {
        return vals.containsKey(k);
    }

    public boolean isConfigurationSection(String k) {
        return false;
    }

    public org.bukkit.configuration.ConfigurationSection getConfigurationSection(String k) {
        return null;
    }

    public void load(File f) {
        throw new AssertionError("use JUnit for disk reload tests");
    }

    public boolean getBoolean(String k, boolean d) {
        return (boolean) vals.getOrDefault(k, d);
    }

    public void set(String k, Object v) {
        if (v == null) vals.remove(k);
        else vals.put(k, v);
    }

    public void save(File f) throws IOException {
        saves++;
        java.nio.file.Files.writeString(f.toPath(), vals.toString());
    }
}
