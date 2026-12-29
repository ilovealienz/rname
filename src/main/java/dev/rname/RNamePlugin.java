package dev.rname;

import com.earth2me.essentials.Essentials;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class RNamePlugin extends JavaPlugin implements Listener, CommandExecutor {
    private PlayerRegistry registry;
    private EssentialsNicknameService nicknameService;
    private final Set<UUID> queued = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!(Bukkit.getPluginManager().getPlugin("Essentials") instanceof Essentials provider)
                || !provider.isEnabled()) {
            getLogger().severe("EssentialsX is required. Disabling RName.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        nicknameService = new EssentialsNicknameService(provider, getLogger());
        if (!provider.getSettings().ignoreColorsInMaxLength()) {
            getLogger()
                    .warning(
                            "EssentialsX setting ignore-colors-in-max-nick-length is false."
                                + " Per-character RGB codes will usually exceed its nickname length"
                                + " limit. Set this option to true in plugins/Essentials/config.yml"
                                + " and reload EssentialsX.");
        }
        try {
            registry = new PlayerRegistry(new File(getDataFolder(), "players.yml"));
        } catch (IOException | InvalidConfigurationException ex) {
            getLogger().severe("Cannot safely load players.yml: " + ex.getMessage());
            getLogger()
                    .severe(
                            "Disabling plugin instead of overwriting potentially corrupted player"
                                + " records.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        if (getCommand("rname") == null) {
            getLogger().severe("Missing /rname registration in plugin.yml");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        getCommand("rname").setExecutor(this);
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        queued.clear();
        if (registry != null) flushRegistry();
    }

    private void flushRegistry() {
        try {
            registry.flush();
        } catch (IOException ex) {
            getLogger().severe("Could not persist pending players.yml changes: " + ex.getMessage());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (registry == null || !getConfig().getBoolean("auto-first-join", true)) return;
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        if (registry.dispatched(id)) {
            flushRegistry(); // No I/O unless a previous completion save failed.
            return;
        }
        if (!registry.eligible(id)) {
            if (player.hasPlayedBefore())
                return; // Preexisting players aren't automatically changed.
            try {
                registry.setEligible(id);
            } catch (IOException ex) {
                getLogger()
                        .severe("Unable to record first join for " + id + ": " + ex.getMessage());
                return;
            }
        }
        if (!queued.add(id)) return;
        long delay =
                Math.min(72000L, Math.max(1L, getConfig().getLong("first-join-delay-ticks", 40L)));
        Bukkit.getScheduler()
                .runTaskLater(
                        this,
                        () -> {
                            try {
                                // Resolve the active session by UUID: the join-event Player may be
                                // stale after reconnect.
                                Player current = Bukkit.getPlayer(id);
                                if (current == null
                                        || !current.isOnline()
                                        || registry.dispatched(id)) return;
                                if (nicknameService.applyOnFirstJoin(current)) markDispatched(id);
                            } finally {
                                queued.remove(id);
                            }
                        },
                        delay);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use /rname.");
            return true;
        }
        if (!player.hasPermission("rname.use")) {
            player.sendMessage("You don't have permission to use /rname.");
            return true;
        }
        if (args.length > 0 && !player.hasPermission("rname.custom")) {
            player.sendMessage("You don't have permission to use a custom rainbow nickname.");
            return true;
        }
        String nickname = args.length == 0 ? player.getName() : String.join(" ", args);
        int max = Math.min(64, Math.max(1, getConfig().getInt("max-custom-length", 32)));
        if (args.length > 0
                && !NicknameFormatter.validNickname(
                        nickname, max, getConfig().getBoolean("allow-custom-spaces", true))) {
            player.sendMessage(
                    "Nickname must contain 1-"
                            + max
                            + " permitted characters (letters, digits, _, -, optionally spaces).");
            return true;
        }
        if (nicknameService.apply(player, nickname)) {
            // User-initiated /rname beats any pending first-join automatic nickname.
            UUID id = player.getUniqueId();
            if (registry.eligible(id) && !registry.dispatched(id)) markDispatched(id);
            String template =
                    getConfig().getString("messages.nickname-set", NicknameMessage.DEFAULT);
            if (template != null && !template.isBlank()) {
                player.sendMessage(NicknameMessage.render(template, nickname));
            }
        } else
            player.sendMessage(
                    "EssentialsX could not apply that nickname. Check its nickname rules or ask an"
                        + " admin.");
        return true;
    }

    private void markDispatched(UUID id) {
        try {
            registry.setDispatched(id);
        } catch (IOException ex) {
            getLogger()
                    .severe(
                            "First-join setup completed in memory, but players.yml could not be"
                                + " saved for "
                                    + id
                                    + ": "
                                    + ex.getMessage());
        }
    }
}
