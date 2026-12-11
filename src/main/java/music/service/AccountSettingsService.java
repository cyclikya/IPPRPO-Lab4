package music.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AccountSettingsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountSettingsService.class);

    private final String accessToken;
    private String playbackQuality = "standard";

    public AccountSettingsService(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalArgumentException("Account settings access token is required");
        }
        this.accessToken = accessToken;
    }

    public void changePlaybackQuality(String newQuality, String providedToken) {
        if (!accessToken.equals(providedToken)) {
            throw new SecurityException("Invalid account settings access token");
        }
        if (newQuality == null || newQuality.isBlank()) {
            throw new IllegalArgumentException("Playback quality must not be empty");
        }
        playbackQuality = newQuality;
        LOGGER.info("Account playback quality was changed successfully");
    }

    public String getPlaybackQuality() {
        return playbackQuality;
    }
}
