package music.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DemoListeningServiceTest {
    @Test
    void shouldAllowDurationWithinConfiguredLimit() {
        DemoListeningService service = new DemoListeningService(5);

        assertDoesNotThrow(() -> service.startDemo(5));
    }

    @Test
    void shouldRejectDurationAboveConfiguredLimit() {
        DemoListeningService service = new DemoListeningService(5);

        assertThrows(IllegalStateException.class, () -> service.startDemo(6));
    }

    @Test
    void shouldRejectInvalidConfiguredDuration() {
        assertThrows(IllegalArgumentException.class, () -> new DemoListeningService(0));
    }
}
