package dev.rname;

import com.earth2me.essentials.Essentials;
import com.earth2me.essentials.User;
import com.earth2me.essentials.utils.FormatUtil;

import net.ess3.api.events.NickChangeEvent;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.function.Predicate;
import java.util.logging.Logger;

/** EssentialsX-specific nickname adapter. Must be called on the server main thread. */
final class EssentialsNicknameService {
    private final Essentials essentials;
    private final Logger logger;

    EssentialsNicknameService(Essentials essentials, Logger logger) {
        this.essentials = java.util.Objects.requireNonNull(essentials);
        this.logger = java.util.Objects.requireNonNull(logger);
    }

    /**
     * Apply through EssentialsX, preserving NickChangeEvent cancellation and verifying stored
     * state.
     */
    boolean apply(Player player, String rawNickname) {
        return apply(player, rawNickname, false);
    }

    /** True when first-join processing is complete, including preservation of an existing nick. */
    boolean applyOnFirstJoin(Player player) {
        return apply(player, player.getName(), true);
    }

    private boolean apply(Player player, String rawNickname, boolean automatic) {
        if (!essentials.isEnabled()) return false;
        try {
            User user = essentials.getUser(player.getUniqueId());
            if (user == null) {
                logger.warning("EssentialsX user data not available for " + player.getUniqueId());
                return false;
            }
            String existing = user.getNickname();
            if (automatic && existing != null && !existing.isBlank()) return true;
            String formatted = FormatUtil.replaceFormat(BirdflopGradient.apply(rawNickname));
            String plain = FormatUtil.stripFormat(formatted);
            if (plain == null || !plain.equals(rawNickname)) return false;
            // Idempotent update: do not fire duplicate NickChangeEvents or rewrite
            // an already-correct nickname. This also handles repeat /rname safely.
            if (formatted.equals(existing)) return true;

            // Direct API writes bypass /nick's normal validation: enforce EssentialsX rules
            // ourselves.
            if (!formatted.matches(essentials.getSettings().getNickRegex())) return false;
            int measured =
                    essentials.getSettings().ignoreColorsInMaxLength()
                            ? plain.length()
                            : FormatUtil.unformatString(formatted).length();
            if (measured > essentials.getSettings().getMaxNickLength()) return false;
            for (Predicate<String> banned : essentials.getSettings().getNickBlacklist()) {
                if (banned.test(formatted)) return false;
            }
            String lowercase = plain.toLowerCase(Locale.ROOT);
            for (User other : essentials.getOnlineUsers()) {
                if (other.getUUID().equals(player.getUniqueId())) continue;
                String theirNick = other.getNickname();
                String theirPlain = theirNick == null ? null : FormatUtil.stripFormat(theirNick);
                if (lowercase.equals(other.getName().toLowerCase(Locale.ROOT))
                        || (theirPlain != null
                                && lowercase.equals(theirPlain.toLowerCase(Locale.ROOT))))
                    return false;
            }
            // As in EssentialsX /nick, reject nickname collisions with stored account names.
            User matchingAccount = essentials.getUser(plain);
            if (matchingAccount != null && !matchingAccount.getUUID().equals(player.getUniqueId()))
                return false;
            // Mirror EssentialsX /nick's cancellable event before changing any data.
            NickChangeEvent event = new NickChangeEvent(user, user, formatted);
            Bukkit.getPluginManager().callEvent(event);
            // Synchronous listeners may have assigned a nickname while handling our event.
            String old = user.getNickname();
            if (automatic && old != null && !old.isBlank()) return true;
            if (event.isCancelled()) return false;
            user.setNickname(formatted);
            try {
                user.setDisplayNick();
            } catch (RuntimeException exception) {
                user.setNickname(old);
                throw exception;
            }
            return formatted.equals(user.getNickname());
        } catch (RuntimeException exception) {
            logger.warning(
                    "EssentialsX nickname error for "
                            + player.getUniqueId()
                            + ": "
                            + exception.getMessage());
            return false;
        }
    }
}
