package mediaportal;

import jakarta.persistence.EntityManager;
import mediaportal.entity.Podcast;
import mediaportal.entity.PodcastEpisode;
import mediaportal.repository.PodcastRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PodcastRepositoryTest {

    private final PodcastRepository repository;
    private final EntityManager entityManager;

    @Autowired
    PodcastRepositoryTest(PodcastRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Test
    void savesAndRemovesEpisodes() {
        Podcast podcast = new Podcast("Java");
        podcast.getEpisodes().add(new PodcastEpisode(2, "JPA", "https://example.org/2.mp3", 600));
        podcast.getEpisodes().add(new PodcastEpisode(1, "Spring", "https://example.org/1.mp3", 300));
        repository.saveAndFlush(podcast);
        entityManager.clear();

        Podcast saved = repository.findById(podcast.getId()).orElseThrow();
        assertThat(saved.getEpisodes()).extracting(PodcastEpisode::getEpisodeNumber)
                .containsExactly(1, 2);

        PodcastEpisode first = saved.getEpisodes().removeFirst();
        repository.flush();
        entityManager.clear();

        assertThat(entityManager.find(PodcastEpisode.class, first.getId())).isNull();
        assertThat(repository.findById(podcast.getId()).orElseThrow().getEpisodes())
                .extracting(PodcastEpisode::getEpisodeNumber).containsExactly(2);
    }
}
