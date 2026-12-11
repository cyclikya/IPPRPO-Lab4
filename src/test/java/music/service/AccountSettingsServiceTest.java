package music.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AccountSettingsServiceTest {
    @Test
    void shouldChangeSettingsWithCorrectToken() {
        AccountSettingsService service = new AccountSettingsService("test-secret");

        service.changePlaybackQuality("high", "test-secret");

        assertEquals("high", service.getPlaybackQuality());
    }

    @Test
    void shouldRejectIncorrectToken() {
        AccountSettingsService service = new AccountSettingsService("test-secret");

        assertThrows(
                SecurityException.class,
                () -> service.changePlaybackQuality("high", "wrong-secret")
        );
        assertEquals("standard", service.getPlaybackQuality());
    }

    @Test
    void shouldRejectMissingConfiguredToken() {
        assertThrows(IllegalArgumentException.class, () -> new AccountSettingsService(" "));
    }
}
