package org.bukkit.scheduler;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class BukkitScheduler {
    public static final List<Runnable> tasks = new ArrayList<>();

    public BukkitTask runTaskLater(JavaPlugin plugin, Runnable r, long delay) {
        tasks.add(r);
        return null;
    }

    public static void flush() {
        List<Runnable> copy = new ArrayList<>(tasks);
        tasks.clear();
        for (Runnable r : copy) r.run();
    }
}
