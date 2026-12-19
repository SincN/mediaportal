package mediaportal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "podcast_episodes")
public class PodcastEpisode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int episodeNumber;
    private String title;
    private String audioUrl;
    private int durationSeconds;

    protected PodcastEpisode() {
    }

    public PodcastEpisode(int episodeNumber, String title, String audioUrl, int durationSeconds) {
        this.episodeNumber = episodeNumber;
        update(title, audioUrl, durationSeconds);
    }

    public void update(String title, String audioUrl, int durationSeconds) {
        this.title = title;
        this.audioUrl = audioUrl;
        this.durationSeconds = durationSeconds;
    }

    public Long getId() {
        return id;
    }

    public int getEpisodeNumber() {
        return episodeNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }
}
