package mediaportal.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank @Size(max = 255) String title,
        @Schema(example = "https://example.org/java.mp4") @NotBlank @URL String url,
        @Schema(minimum = "1", example = "120") @NotNull @Positive Integer durationSeconds
) {
}
