package mediaportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.HashSet;
import java.util.List;

public record PodcastRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull List<@NotNull @Valid Episode> episodes
) {
    @Schema(name = "EpisodeRequest")
    public record Episode(
            @Schema(minimum = "1") @NotNull @Positive Integer episodeNumber,
            @NotBlank @Size(max = 255) String title,
            @Schema(example = "https://example.org/1.mp3") @NotBlank @URL String audioUrl,
            @Schema(minimum = "1", example = "120") @NotNull @Positive Integer durationSeconds
    ) {
    }

    @Schema(hidden = true)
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
