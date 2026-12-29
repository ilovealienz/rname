package org.bukkit;

import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.*;

public class Bukkit {
    public static final PluginManager PM = new PluginManager();
    static final BukkitScheduler S = new BukkitScheduler();

    public static PluginManager getPluginManager() {
        return PM;
    }

    public static BukkitScheduler getScheduler() {
        return S;
    }

    public static org.bukkit.entity.Player p;

    public static org.bukkit.entity.Player getPlayer(UUID id) {
        return p != null && p.getUniqueId().equals(id) ? p : null;
    }
}
