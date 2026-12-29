package com.earth2me.essentials;

import java.util.*;
import java.util.function.*;

public class Essentials {
    public boolean enabled = true;
    public final Settings settings = new Settings();
    public Map<java.util.UUID, User> users = new HashMap<>();
    public Collection<User> online = new ArrayList<>();
    public User externalMatch;

    public boolean isEnabled() {
        return enabled;
    }

    public User getUser(java.util.UUID id) {
        return users.get(id);
    }

    public User getUser(String name) {
        return externalMatch;
    }

    public Settings getSettings() {
        return settings;
    }

    public Collection<User> getOnlineUsers() {
        return online;
    }

    public static class Settings {
        public String regex = ".*";
        public int max = 32;
        public boolean ignore = true;
        public java.util.List<Predicate<String>> banned = new ArrayList<>();

        public String getNickRegex() {
            return regex;
        }

        public int getMaxNickLength() {
            return max;
        }

        public boolean ignoreColorsInMaxLength() {
            return ignore;
        }

        public java.util.List<Predicate<String>> getNickBlacklist() {
            return banned;
        }
    }
}
