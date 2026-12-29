package dev.rname;

import com.earth2me.essentials.*;

import org.bukkit.*;
import org.bukkit.entity.*;

import java.util.*;
import java.util.logging.*;

public final class AdapterSmoke {
    static int count = 0;

    static void check(boolean good, String why) {
        count++;
        if (!good) throw new AssertionError(why);
    }

    static Player player(UUID id) {
        return () -> id;
    }

    public static void main(String[] args) {
        Essentials e = new Essentials();
        User a = new User("Steve"), b = new User("Alex");
        e.users.put(a.id, a);
        e.online.add(a);
        EssentialsNicknameService svc =
                new EssentialsNicknameService(e, Logger.getAnonymousLogger());
        Player p = player(a.id);
        check(svc.apply(p, "Steve"), "apply");
        check(a.nick != null && a.nick.contains("&#"), "colours");
        check(a.displayCount == 1, "display");
        check(Bukkit.PM.events == 1, "event");
        check(svc.apply(p, "Steve"), "idempotence");
        check(a.displayCount == 1 && Bukkit.PM.events == 1, "no duplicate event");
        Bukkit.PM.cancel = true;
        String previous = a.nick;
        check(!svc.apply(p, "Other"), "cancel");
        check(previous.equals(a.nick), "unchanged on cancel");
        Bukkit.PM.cancel = false;
        e.settings.banned.add(s -> true);
        check(!svc.apply(p, "Bad"), "blacklist");
        e.settings.banned.clear();
        e.settings.max = 2;
        check(!svc.apply(p, "Long"), "length");
        e.settings.max = 32;
        e.settings.regex = "[^ ]+";
        check(!svc.apply(p, "Cool Name"), "regex");
        e.settings.regex = ".*";
        e.online.add(b);
        b.nick = "Alex";
        check(!svc.apply(p, "Alex"), "collision");
        e.online.remove(b);
        e.externalMatch = b;
        check(!svc.apply(p, "Alex"), "account collision");
        e.externalMatch = null;
        a.failDisplay = true;
        check(!svc.apply(p, "Other"), "display failure");
        check(previous.equals(a.nick), "rollback");
        a.failDisplay = false;
        e.enabled = false;
        check(!svc.apply(p, "Other"), "disabled");
        e.enabled = true;
        check(!svc.apply(player(UUID.randomUUID()), "Other"), "missing EssentialsX user");
        System.out.println("PASS: " + count + " offline EssentialsX-adapter assertions");
    }
}
