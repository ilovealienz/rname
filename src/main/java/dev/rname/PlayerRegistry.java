package dev.rname;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Persists UUID eligibility and dispatch status; rejects malformed existing YAML. */
public final class PlayerRegistry {
    private final File file;
    private final YamlConfiguration state;
    private boolean dirty;

    public PlayerRegistry(File file) throws IOException, InvalidConfigurationException {
        this.file = file;
        this.state = new YamlConfiguration();
        if (file.isFile()) state.load(file); // Unlike loadConfiguration(), surfaces parse errors.
        if (state.contains("eligible") && !state.isConfigurationSection("eligible"))
            throw new InvalidConfigurationException("eligible must be a YAML section");
        if (state.contains("applied") && !state.isConfigurationSection("applied"))
            throw new InvalidConfigurationException("applied must be a YAML section");
        validateEntries("eligible");
        validateEntries("applied");
    }

    private void validateEntries(String sectionName) throws InvalidConfigurationException {
        ConfigurationSection section = state.getConfigurationSection(sectionName);
        if (section == null) return;
        for (String key : section.getKeys(false)) {
            try {
                UUID parsed = UUID.fromString(key);
                if (!parsed.toString().equals(key))
                    throw new IllegalArgumentException("noncanonical UUID");
            } catch (IllegalArgumentException ex) {
                throw new InvalidConfigurationException(
                        "Invalid UUID in " + sectionName + ": " + key);
            }
            if (!section.isBoolean(key)) {
                throw new InvalidConfigurationException(
                        "Expected boolean at " + sectionName + "." + key);
            }
        }
    }

    public boolean eligible(UUID id) {
        return state.getBoolean("eligible." + id, false);
    }

    /** Automatic setup finished, including when we kept an existing nickname. */
    public boolean dispatched(UUID id) {
        return state.getBoolean("applied." + id, false);
    }

    public void setEligible(UUID id) throws IOException {
        String key = "eligible." + id;
        if (eligible(id)) return;
        Object previous = state.get(key);
        boolean wasDirty = dirty;
        state.set(key, true);
        dirty = true;
        try {
            flush();
        } catch (IOException ex) {
            // Do not start an automatic change if first-join eligibility could not be recorded.
            state.set(key, previous);
            dirty = wasDirty;
            throw ex;
        }
    }

    public void setDispatched(UUID id) throws IOException {
        if (!dispatched(id)) {
            state.set("applied." + id, true);
            dirty = true;
        }
        // Never roll back completion in memory. EssentialsX may already have changed the name.
        flush();
    }

    public void flush() throws IOException {
        if (!dirty) return;
        saveAtomically();
        dirty = false;
    }

    private void saveAtomically() throws IOException {
        Path destination = file.toPath();
        Path parent = destination.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "players-", ".yml.tmp");
        try {
            state.save(temporary.toFile());
            try {
                Files.move(
                        temporary,
                        destination,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
