package com.earth2me.essentials;

public class User {
    public java.util.UUID id;
    public String name, nick;
    public int displayCount;
    public boolean failDisplay;

    public User(String name) {
        this.id = java.util.UUID.randomUUID();
        this.name = name;
    }

    public java.util.UUID getUUID() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getNickname() {
        return nick;
    }

    public void setNickname(String s) {
        nick = s;
    }

    public void setDisplayNick() {
        displayCount++;
        if (failDisplay) throw new IllegalStateException("display fail");
    }
}
