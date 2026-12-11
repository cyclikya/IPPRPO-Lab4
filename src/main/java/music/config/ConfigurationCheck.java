package music.config;

import music.model.Playlist;
import music.model.Track;
import music.model.User;
import music.repository.InMemoryPlaylistRepository;
import music.service.AccountSettingsService;
import music.service.DemoListeningService;
import music.service.PlaylistService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigurationCheck {
    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigurationCheck.class);
    private static final String ACCOUNT_SETTINGS_TOKEN = "ACCOUNT_SETTINGS_TOKEN";

    private ConfigurationCheck() {
    }

    public static void main(String[] args) {
        ApplicationConfig config = ApplicationConfig.load();
        runBusinessScenario(config);
        verifyJenkinsCredential();
        LOGGER.info("Configuration check completed successfully for {}", config.getEnvironment());
    }

    public static void runBusinessScenario(ApplicationConfig config) {
        LOGGER.info(
                "Running configuration scenario: environment={}, playlistLimit={}, demoLimitMinutes={}",
                config.getEnvironment(),
                config.getMaxPlaylistTracks(),
                config.getMaxDemoDurationMinutes()
        );

        PlaylistService playlistService = new PlaylistService(
                new InMemoryPlaylistRepository(),
                config.getMaxPlaylistTracks()
        );
        Playlist playlist = playlistService.createPlaylist(700, "Configuration demo", new User(700, "Demo"));
        addTrackForDemo(playlistService, playlist, new Track(701, "First", "Demo Artist"));
        addTrackForDemo(playlistService, playlist, new Track(702, "Second", "Demo Artist"));
        addTrackForDemo(playlistService, playlist, new Track(703, "Third", "Demo Artist"));

        DemoListeningService listeningService = new DemoListeningService(config.getMaxDemoDurationMinutes());
        try {
            listeningService.startDemo(5);
            LOGGER.info("Five-minute demo listening is allowed in {}", config.getEnvironment());
        } catch (IllegalStateException exception) {
            LOGGER.info("Five-minute demo listening is rejected in {}", config.getEnvironment());
        }
    }

    private static void addTrackForDemo(PlaylistService service, Playlist playlist, Track track) {
        try {
            service.addTrackToPlaylist(playlist.getId(), track);
        } catch (IllegalStateException exception) {
            LOGGER.info("Track {} was rejected by the configured playlist limit", track.getId());
        }
    }

    private static void verifyJenkinsCredential() {
        String token = System.getenv(ACCOUNT_SETTINGS_TOKEN);
        if (token == null || token.isBlank()) {
            throw new ConfigurationException(
                    "Environment variable " + ACCOUNT_SETTINGS_TOKEN + " must be supplied by Jenkins Credentials"
            );
        }
        AccountSettingsService settingsService = new AccountSettingsService(token);
        settingsService.changePlaybackQuality("high", token);
        LOGGER.info("Jenkins credential was accepted without exposing its value");
    }
}
