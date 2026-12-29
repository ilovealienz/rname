package org.bukkit.plugin;

import net.ess3.api.events.NickChangeEvent;

public class PluginManager {
    public Runnable listener;
    public boolean cancel = false;
    public int events = 0;

    public void callEvent(NickChangeEvent event) {
        events++;
        if (listener != null) listener.run();
        if (cancel) event.setCancelled(true);
    }

    public final com.earth2me.essentials.Essentials e = new com.earth2me.essentials.Essentials();

    public Object getPlugin(String n) {
        return "Essentials".equals(n) ? e : null;
    }

    public void disablePlugin(Object p) {
        throw new AssertionError("unexpected disable");
    }

    public void registerEvents(Object l, Object p) {}
}
