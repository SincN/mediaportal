package mediaportal.service;

import mediaportal.dto.PodcastRequest;
import mediaportal.dto.PodcastResponse;
import mediaportal.entity.Podcast;
import mediaportal.entity.PodcastEpisode;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.PodcastRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
@Transactional
public class PodcastService {

    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<PodcastResponse> getAll() {
        return repository.findAll().stream().map(PodcastResponse::from).toList();
    }

    @Transactional(readOnly = true)
    @Cacheable("podcasts")
    public PodcastResponse getById(Long id) {
        return PodcastResponse.from(findPodcast(id));
    }

    public PodcastResponse create(PodcastRequest request) {
        Podcast podcast = new Podcast(request.title());
        updateEpisodes(podcast, request.episodes());
        return PodcastResponse.from(repository.save(podcast));
    }

    @CacheEvict(value = "podcasts", key = "#id")
    public PodcastResponse update(Long id, PodcastRequest request) {
        Podcast podcast = findPodcast(id);
        podcast.setTitle(request.title());
        updateEpisodes(podcast, request.episodes());
        repository.flush();
        return PodcastResponse.from(podcast);
    }

    @CacheEvict("podcasts")
    public void delete(Long id) {
        repository.delete(findPodcast(id));
    }

    private Podcast findPodcast(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Podcast " + id + " not found"));
    }

    private void updateEpisodes(Podcast podcast, List<PodcastRequest.Episode> episodes) {
        var remaining = new HashMap<Integer, PodcastEpisode>();
        for (PodcastEpisode episode : podcast.getEpisodes()) {
            remaining.put(episode.getEpisodeNumber(), episode);
        }

        for (var item : episodes) {
            PodcastEpisode episode = remaining.remove(item.episodeNumber());
            if (episode == null) {
                podcast.getEpisodes().add(new PodcastEpisode(item.episodeNumber(), item.title(),
                        item.audioUrl(), item.durationSeconds()));
            } else {
                episode.update(item.title(), item.audioUrl(), item.durationSeconds());
            }
        }
        podcast.getEpisodes().removeAll(remaining.values());
    }
}
