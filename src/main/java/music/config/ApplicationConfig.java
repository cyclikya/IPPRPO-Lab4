package music.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ApplicationConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationConfig.class);
    private static final String CONFIG_PROPERTY = "app.config";
    private static final String CONFIG_ENVIRONMENT_VARIABLE = "APP_CONFIG";
    private static final Path DEFAULT_CONFIG_PATH = Path.of("config", "dev.properties");

    private final String environment;
    private final int maxPlaylistTracks;
    private final int maxDemoDurationMinutes;

    private ApplicationConfig(String environment, int maxPlaylistTracks, int maxDemoDurationMinutes) {
        this.environment = environment;
        this.maxPlaylistTracks = maxPlaylistTracks;
        this.maxDemoDurationMinutes = maxDemoDurationMinutes;
    }

    public static ApplicationConfig load() {
        Path path = resolvePath();
        LOGGER.info("Loading application configuration from {}", path.toAbsolutePath());
        return load(path);
    }

    public static ApplicationConfig load(Path path) {
        if (path == null) {
            throw new ConfigurationException("Configuration path is not specified");
        }
        if (!Files.isRegularFile(path)) {
            throw new ConfigurationException("Configuration file does not exist: " + path);
        }

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException exception) {
            throw new ConfigurationException("Cannot read configuration file: " + path, exception);
        }

        String environment = required(properties, "app.environment");
        if (!"dev".equals(environment) && !"test".equals(environment)) {
            throw new ConfigurationException("Unsupported application environment: " + environment);
        }

        int maxPlaylistTracks = positiveInteger(properties, "playlist.max.tracks");
        int maxDemoDurationMinutes = positiveInteger(properties, "demo.max.duration.minutes");
        LOGGER.info("Configuration loaded successfully for environment {}", environment);
        return new ApplicationConfig(environment, maxPlaylistTracks, maxDemoDurationMinutes);
    }

    private static Path resolvePath() {
        String systemProperty = System.getProperty(CONFIG_PROPERTY);
        if (systemProperty != null && !systemProperty.isBlank()) {
            return Path.of(systemProperty);
        }

        String environmentVariable = System.getenv(CONFIG_ENVIRONMENT_VARIABLE);
        if (environmentVariable != null && !environmentVariable.isBlank()) {
            return Path.of(environmentVariable);
        }

        LOGGER.info("No explicit configuration path was provided; using {}", DEFAULT_CONFIG_PATH);
        return DEFAULT_CONFIG_PATH;
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigurationException("Required configuration parameter is missing: " + key);
        }
        return value.trim();
    }

    private static int positiveInteger(Properties properties, String key) {
        String value = required(properties, key);
        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                throw new ConfigurationException("Configuration parameter must be positive: " + key);
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new ConfigurationException("Configuration parameter must be an integer: " + key, exception);
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public int getMaxPlaylistTracks() {
        return maxPlaylistTracks;
    }

    public int getMaxDemoDurationMinutes() {
        return maxDemoDurationMinutes;
    }
}
