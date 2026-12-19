package mediaportal.dto;

import java.time.LocalDate;

public record ArticleRequest(
        String title,
        String content,
        String author,
        LocalDate publicationDate
) {
}
