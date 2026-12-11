package music.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ApplicationConfigTest {
    @TempDir
    private Path tempDirectory;

    @Test
    void shouldLoadValidConfiguration() throws IOException {
        Path configFile = writeConfig(
                "app.environment=dev\n"
                        + "playlist.max.tracks=2\n"
                        + "demo.max.duration.minutes=3\n"
        );

        ApplicationConfig config = ApplicationConfig.load(configFile);

        assertEquals("dev", config.getEnvironment());
        assertEquals(2, config.getMaxPlaylistTracks());
        assertEquals(3, config.getMaxDemoDurationMinutes());
    }

    @Test
    void shouldRejectMissingRequiredParameter() throws IOException {
        Path configFile = writeConfig(
                "app.environment=dev\n"
                        + "playlist.max.tracks=2\n"
        );

        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load(configFile));
    }

    @Test
    void shouldRejectNonNumericParameter() throws IOException {
        Path configFile = writeConfig(
                "app.environment=dev\n"
                        + "playlist.max.tracks=many\n"
                        + "demo.max.duration.minutes=3\n"
        );

        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load(configFile));
    }

    @Test
    void shouldRejectNonPositiveParameter() throws IOException {
        Path configFile = writeConfig(
                "app.environment=dev\n"
                        + "playlist.max.tracks=0\n"
                        + "demo.max.duration.minutes=-1\n"
        );

        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load(configFile));
    }

    @Test
    void shouldRejectUnsupportedEnvironment() throws IOException {
        Path configFile = writeConfig(
                "app.environment=prod\n"
                        + "playlist.max.tracks=2\n"
                        + "demo.max.duration.minutes=3\n"
        );

        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load(configFile));
    }

    @Test
    void shouldRejectMissingFile() {
        Path missingFile = tempDirectory.resolve("missing.properties");

        assertThrows(ConfigurationException.class, () -> ApplicationConfig.load(missingFile));
    }

    private Path writeConfig(String content) throws IOException {
        Path configFile = tempDirectory.resolve("application.properties");
        Files.writeString(configFile, content);
        return configFile;
    }
}
