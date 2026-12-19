package mediaportal.service;

import mediaportal.dto.ArticleRequest;
import mediaportal.entity.Article;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.ArticleRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ArticleServiceTest {
    private final ArticleRepository repository = mock(ArticleRepository.class);
    private final ArticleService service = new ArticleService(repository);

    @Test
    void updateArticle() {
        Article article = new Article("Java", "Text", "Alex", LocalDate.of(2026, 1, 1));
        when(repository.findById(1L)).thenReturn(Optional.of(article));
        var request = new ArticleRequest("Spring", "New text", "Anna", LocalDate.of(2026, 2, 1));

        var response = service.update(1L, request);

        assertThat(article.getTitle()).isEqualTo("Spring");
        assertThat(response.content()).isEqualTo("New text");
        assertThat(response.author()).isEqualTo("Anna");
        assertThat(response.publicationDate()).isEqualTo(request.publicationDate());
    }

    @Test
    void deleteMissingArticle() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.delete(5L));
        verify(repository, never()).delete(any());
    }
}
