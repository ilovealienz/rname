package dev.rname;

import static org.junit.jupiter.api.Assertions.*;

import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

class PlayerRegistryTest {
    @TempDir Path dir;

    @Test
    void savesAndReloadsUuidFlags() throws Exception {
        File file = dir.resolve("players.yml").toFile();
        UUID id = UUID.randomUUID();
        PlayerRegistry first = new PlayerRegistry(file);
        assertFalse(first.eligible(id));
        assertFalse(first.dispatched(id));
        first.setEligible(id);
        assertTrue(first.eligible(id));
        PlayerRegistry second = new PlayerRegistry(file);
        assertTrue(second.eligible(id));
        assertFalse(second.dispatched(id));
        second.setDispatched(id);
        PlayerRegistry third = new PlayerRegistry(file);
        assertTrue(third.eligible(id));
        assertTrue(third.dispatched(id));
    }

    @Test
    void malformedUuidIsRejectedWithoutOverwritingFile() throws Exception {
        Path path = dir.resolve("players.yml");
        String original = "eligible:\n  not-a-uuid: true\n";
        Files.writeString(path, original, StandardCharsets.UTF_8);
        assertThrows(InvalidConfigurationException.class, () -> new PlayerRegistry(path.toFile()));
        assertEquals(original, Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void nonBooleanIsRejectedWithoutOverwritingFile() throws Exception {
        Path path = dir.resolve("players.yml");
        String original = "eligible:\n  " + UUID.randomUUID() + ": banana\n";
        Files.writeString(path, original, StandardCharsets.UTF_8);
        assertThrows(InvalidConfigurationException.class, () -> new PlayerRegistry(path.toFile()));
        assertEquals(original, Files.readString(path, StandardCharsets.UTF_8));
    }

    @Test
    void malformedYamlIsRejected() throws Exception {
        Path path = dir.resolve("players.yml");
        Files.writeString(path, "eligible: [\n", StandardCharsets.UTF_8);
        assertThrows(InvalidConfigurationException.class, () -> new PlayerRegistry(path.toFile()));
    }

    @Test
    void loadsCompletedPlayerFromYaml() throws Exception {
        UUID id = UUID.randomUUID();
        Path path = dir.resolve("players.yml");
        Files.writeString(
                path,
                "eligible:\n  " + id + ": true\napplied:\n  " + id + ": true\n",
                StandardCharsets.UTF_8);
        PlayerRegistry registry = new PlayerRegistry(path.toFile());
        assertTrue(registry.eligible(id));
        assertTrue(registry.dispatched(id));
    }

    @Test
    void completedEntriesDoNotRewriteRegistry() throws Exception {
        Path path = dir.resolve("players.yml");
        UUID id = UUID.randomUUID();
        PlayerRegistry registry = new PlayerRegistry(path.toFile());
        registry.setEligible(id);
        registry.setDispatched(id);
        // A marker comment would disappear if the registry were rewritten.
        Files.writeString(path, "# untouched\n", java.nio.file.StandardOpenOption.APPEND);
        for (int i = 0; i < 10; i++) {
            registry.setEligible(id);
            registry.setDispatched(id);
            registry.flush();
        }
        assertTrue(Files.readString(path).endsWith("# untouched\n"));
    }

    @Test
    void failedCompletionRemainsInMemoryAndCanBeFlushed() throws Exception {
        Path folder = dir.resolve("data");
        Path path = folder.resolve("players.yml");
        UUID id = UUID.randomUUID();
        UUID newcomer = UUID.randomUUID();
        PlayerRegistry registry = new PlayerRegistry(path.toFile());
        registry.setEligible(id);
        Files.move(folder, dir.resolve("backup"));
        Files.writeString(folder, "simulate a blocked directory");
        assertThrows(java.io.IOException.class, () -> registry.setDispatched(id));
        assertTrue(registry.dispatched(id));
        assertThrows(java.io.IOException.class, () -> registry.setEligible(newcomer));
        assertFalse(registry.eligible(newcomer));
        Files.delete(folder);
        Files.move(dir.resolve("backup"), folder);
        registry.flush();
        PlayerRegistry reloaded = new PlayerRegistry(path.toFile());
        assertTrue(reloaded.dispatched(id));
        assertTrue(reloaded.eligible(id));
        assertFalse(reloaded.eligible(newcomer));
    }
}
