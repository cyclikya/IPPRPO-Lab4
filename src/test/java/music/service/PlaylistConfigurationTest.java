package music.service;

import music.model.Playlist;
import music.model.Track;
import music.model.User;
import music.repository.InMemoryPlaylistRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PlaylistConfigurationTest {
    @Test
    void shouldRejectTrackWhenConfiguredLimitIsReached() {
        PlaylistService service = new PlaylistService(new InMemoryPlaylistRepository(), 2);
        Playlist playlist = service.createPlaylist(1, "Limited", new User(1, "Violetta"));
        service.addTrackToPlaylist(1, new Track(1, "First", "Artist"));
        service.addTrackToPlaylist(1, new Track(2, "Second", "Artist"));

        assertThrows(
                IllegalStateException.class,
                () -> service.addTrackToPlaylist(1, new Track(3, "Third", "Artist"))
        );
        assertEquals(2, playlist.getTracks().size());
    }

    @Test
    void shouldRejectInvalidConfiguredLimit() {
        InMemoryPlaylistRepository repository = new InMemoryPlaylistRepository();

        assertThrows(IllegalArgumentException.class, () -> new PlaylistService(repository, 0));
    }
}
