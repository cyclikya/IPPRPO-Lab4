package music.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DemoListeningService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DemoListeningService.class);

    private final int maxDurationMinutes;

    public DemoListeningService(int maxDurationMinutes) {
        if (maxDurationMinutes <= 0) {
            throw new IllegalArgumentException("Demo listening limit must be positive");
        }
        this.maxDurationMinutes = maxDurationMinutes;
    }

    public void startDemo(int requestedDurationMinutes) {
        if (requestedDurationMinutes <= 0) {
            throw new IllegalArgumentException("Requested listening duration must be positive");
        }
        if (requestedDurationMinutes > maxDurationMinutes) {
            LOGGER.warn(
                    "Demo listening request of {} minutes exceeds the configured limit of {} minutes",
                    requestedDurationMinutes,
                    maxDurationMinutes
            );
            throw new IllegalStateException("Demo listening duration limit exceeded");
        }
        LOGGER.info("Demo listening started for {} minutes", requestedDurationMinutes);
    }
}
