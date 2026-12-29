package org.bukkit.configuration.file;

import java.util.*;

public class FileConfiguration {
    private final Map<String, Object> vals = new HashMap<>();

    public String getString(String k, String d) {
        return (String) vals.getOrDefault(k, d);
    }

    public long getLong(String k, long d) {
        return ((Number) vals.getOrDefault(k, d)).longValue();
    }

    public int getInt(String k, int d) {
        return ((Number) vals.getOrDefault(k, d)).intValue();
    }

    public void set(String k, Object v) {
        vals.put(k, v);
    }

    public boolean getBoolean(String k, boolean d) {
        return (boolean) vals.getOrDefault(k, d);
    }
}
