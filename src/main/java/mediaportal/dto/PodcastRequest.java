package mediaportal.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.HashSet;
import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull List<@NotNull @Valid Episode> episodes
) {
    public record Episode(
            @NotNull @Positive Integer episodeNumber,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @URL String audioUrl,
            @NotNull @Positive Integer durationSeconds
    ) {
    }

    @AssertTrue(message = "Episode numbers must be unique")
    public boolean isEpisodeNumbersUnique() {
        if (episodes == null) {
            return true;
        }
        var numbers = new HashSet<Integer>();
        for (Episode episode : episodes) {
            if (episode != null && !numbers.add(episode.episodeNumber())) {
                return false;
            }
        }
        return true;
    }
}
