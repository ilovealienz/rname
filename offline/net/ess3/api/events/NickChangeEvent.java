package net.ess3.api.events;

import com.earth2me.essentials.User;

public class NickChangeEvent {
    private boolean cancelled;
    public final String nickname;

    public NickChangeEvent(User a, User b, String name) {
        nickname = name;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean flag) {
        cancelled = flag;
    }
}
