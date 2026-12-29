package dev.rname;

import com.earth2me.essentials.User;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.*;

/** Run production handlers against a deterministic fake scheduler and fake Essentials users. */
public final class JoinSmoke implements Player {
    private final User user;
    private final List<String> messages = new ArrayList<>();
    private boolean returning, custom = true;
    private static final RNamePlugin plugin = new RNamePlugin();
    private static int count;

    JoinSmoke(String name) {
        user = new User(name);
        Bukkit.PM.e.users.put(user.id, user);
    }

    public UUID getUniqueId() {
        return user.id;
    }

    public String getName() {
        return user.name;
    }

    public boolean hasPlayedBefore() {
        return returning;
    }

    public boolean hasPermission(String s) {
        return custom || !s.equals("rname.custom");
    }

    public void sendMessage(String text) {
        messages.add(text);
    }

    void join() {
        Bukkit.p = this;
        plugin.onJoin(new PlayerJoinEvent(this));
        returning = true;
    }

    void command(String... args) {
        plugin.onCommand(this, null, "rname", args);
    }

    static void check(boolean result, String description) {
        if (!result) throw new AssertionError(description);
        count++;
    }

    static void tick() {
        BukkitScheduler.flush();
    }

    public static void main(String[] args) {
        plugin.onEnable();
        JoinSmoke p = new JoinSmoke("Steve");
        p.join();
        p.join();
        check(BukkitScheduler.tasks.size() == 1, "duplicate join queued twice");
        p.user.setNickname("Chosen");
        tick();
        check("Chosen".equals(p.user.nick), "external nickname overwritten");
        check(Bukkit.PM.events == 0, "unexpected automatic event");
        p.user.setNickname(null);
        p.join();
        check(BukkitScheduler.tasks.isEmpty(), "preserved nick did not complete setup");
        plugin.getConfig().set("messages.nickname-set", "");
        plugin.getConfig().set("max-custom-length", 3);
        int saves = YamlConfiguration.saves;
        for (int i = 0; i < 10; i++) p.command();
        check(
                BirdflopGradient.apply("Steve").equals(p.user.nick),
                "custom limit affected username");
        check(YamlConfiguration.saves == saves, "repeated writes");
        check(p.messages.isEmpty(), "empty confirmation sent");
        plugin.getConfig().set("messages.nickname-set", "   ");
        p.command("Yes");
        check(p.messages.isEmpty(), "blank confirmation sent");
        p.command("Long");
        check(BirdflopGradient.apply("Yes").equals(p.user.nick), "custom limit ignored");
        check(p.messages.size() == 1, "errors must still be shown");
        plugin.getConfig().set("max-custom-length", 32);
        plugin.getConfig().set("messages.nickname-set", "&#44CCFFName &r%NICK%");
        JoinSmoke manual = new JoinSmoke("Alex");
        manual.join();
        manual.command("My", "Name");
        tick();
        check(BirdflopGradient.apply("My Name").equals(manual.user.nick), "manual choice lost");
        check(
                manual.messages.equals(
                        List.of(NicknameMessage.render("&#44CCFFName &r%NICK%", "My Name"))),
                "config ignored");
        manual.custom = false;
        manual.command("Denied");
        check(
                BirdflopGradient.apply("My Name").equals(manual.user.nick),
                "custom permission ignored");

        JoinSmoke normal = new JoinSmoke("Normal");
        normal.join();
        tick();
        check(BirdflopGradient.apply("Normal").equals(normal.user.nick), "first join");
        check(normal.messages.isEmpty(), "automatic join sent message");
        normal.user.nick = "Later";
        normal.join();
        tick();
        check("Later".equals(normal.user.nick), "returning player overwritten");

        JoinSmoke existing = new JoinSmoke("Existing");
        existing.returning = true;
        existing.join();
        tick();
        check(existing.user.nick == null, "already played before install");
        JoinSmoke away = new JoinSmoke("Away");
        away.join();
        Bukkit.p = null;
        tick();
        check(away.user.nick == null, "offline player changed");
        away.join();
        tick();
        check(away.user.nick != null, "eligible reconnect did not retry");

        JoinSmoke cancelled = new JoinSmoke("Cancelled");
        Bukkit.PM.cancel = true;
        cancelled.join();
        tick();
        check(cancelled.user.nick == null, "cancelled event ignored");
        Bukkit.PM.cancel = false;
        cancelled.user.nick = "ChosenLater";
        cancelled.join();
        tick();
        check("ChosenLater".equals(cancelled.user.nick), "retry overwrote external nickname");
        JoinSmoke nested = new JoinSmoke("Nested");
        Bukkit.PM.listener = () -> nested.user.nick = "DuringEvent";
        nested.join();
        tick();
        Bukkit.PM.listener = null;
        check("DuringEvent".equals(nested.user.nick), "listener assignment overwritten");
        plugin.onDisable();
        System.out.println("PASS: " + count + " first-join and command assertions");
    }
}
