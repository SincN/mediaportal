package mediaportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import mediaportal.entity.Podcast;

import java.util.List;

public record PodcastResponse(Long id, String title, List<Episode> episodes) {
    @Schema(name = "EpisodeResponse")
    public record Episode(Long id, int episodeNumber, String title, String audioUrl, int durationSeconds) {
    }

    public static PodcastResponse from(Podcast podcast) {
        List<Episode> episodes = podcast.getEpisodes().stream()
                .map(e -> new Episode(e.getId(), e.getEpisodeNumber(), e.getTitle(),
                        e.getAudioUrl(), e.getDurationSeconds()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}
