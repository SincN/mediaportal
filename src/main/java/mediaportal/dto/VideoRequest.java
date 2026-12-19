package mediaportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record VideoRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @URL String url,
        @NotNull @Positive Integer durationSeconds
) {
}
