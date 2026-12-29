package org.bukkit.entity;

import org.bukkit.command.CommandSender;

import java.util.UUID;

public interface Player extends CommandSender {
    UUID getUniqueId();

    default String getName() {
        return "Steve";
    }

    default boolean hasPlayedBefore() {
        return false;
    }

    default boolean isOnline() {
        return true;
    }

    default boolean hasPermission(String name) {
        return true;
    }

    default void sendMessage(String text) {}
}
