package music;

import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import music.config.ApplicationConfig;
import music.config.ConfigurationCheck;
import music.model.Track;
import music.monitoring.MonitoringServer;
import music.service.PlaybackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final int APPLICATION_PORT = 8081;

    public static void main(String[] args) throws IOException {
        ApplicationConfig config = ApplicationConfig.load();
        ConfigurationCheck.runBusinessScenario(config);

        PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        PlaybackService playbackService = new PlaybackService(registry);

        playbackService.registerTrack(new Track(1, "Днями и ночами", "Бушидо Джо"));
        playbackService.registerTrack(new Track(2, "Колыбельная", "Мильковский"));

//      http-сервер
        MonitoringServer server = new MonitoringServer(APPLICATION_PORT, registry, playbackService);
        server.start();

        LOGGER.info("Music service running: http://localhost:{}", APPLICATION_PORT);
        LOGGER.info("Metrics: http://localhost:{}/metrics", APPLICATION_PORT);
        LOGGER.info("Play 1: http://localhost:{}/play?trackId=1", APPLICATION_PORT);
        LOGGER.info("Play 999: http://localhost:{}/play?trackId=999", APPLICATION_PORT);
    }
}
