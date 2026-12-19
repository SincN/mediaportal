package mediaportal.service;

import mediaportal.dto.PodcastRequest;
import mediaportal.entity.Podcast;
import mediaportal.entity.PodcastEpisode;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.PodcastRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PodcastServiceTest {
    private final PodcastRepository repository = mock(PodcastRepository.class);
    private final PodcastService service = new PodcastService(repository);

    @Test
    void updateEpisodesByNumber() {
        Podcast podcast = new Podcast("Java");
        var second = new PodcastEpisode(2, "JPA", "https://example.org/2.mp3", 100);
        podcast.getEpisodes().add(new PodcastEpisode(1, "Intro", "https://example.org/1.mp3", 60));
        podcast.getEpisodes().add(second);
        when(repository.findById(1L)).thenReturn(Optional.of(podcast));
        var request = new PodcastRequest("Backend", List.of(
                new PodcastRequest.Episode(3, "SQL", "https://example.org/3.mp3", 200),
                new PodcastRequest.Episode(2, "Hibernate", "https://example.org/new.mp3", 150)
        ));

        var response = service.update(1L, request);

        assertThat(response.title()).isEqualTo("Backend");
        assertThat(podcast.getEpisodes()).contains(second);
        assertThat(second.getTitle()).isEqualTo("Hibernate");
        assertThat(second.getAudioUrl()).isEqualTo("https://example.org/new.mp3");
        assertThat(second.getDurationSeconds()).isEqualTo(150);
        assertThat(response.episodes()).extracting(episode -> episode.episodeNumber())
                .containsExactlyInAnyOrder(2, 3);
    }

    @Test
    void emptyListRemovesAllEpisodes() {
        Podcast podcast = new Podcast("Java");
        podcast.getEpisodes().add(new PodcastEpisode(1, "Intro", "https://example.org/1.mp3", 60));
        when(repository.findById(1L)).thenReturn(Optional.of(podcast));

        var response = service.update(1L, new PodcastRequest("Java", List.of()));

        assertThat(podcast.getEpisodes()).isEmpty();
        assertThat(response.episodes()).isEmpty();
    }

    @Test
    void updateMissingPodcast() {
        when(repository.findById(3L)).thenReturn(Optional.empty());
        var request = new PodcastRequest("Java", List.of());

        assertThrows(NotFoundException.class, () -> service.update(3L, request));
    }
}
