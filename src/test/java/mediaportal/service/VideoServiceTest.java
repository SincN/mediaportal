package mediaportal.service;

import mediaportal.dto.VideoRequest;
import mediaportal.entity.Video;
import mediaportal.exception.NotFoundException;
import mediaportal.repository.VideoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.Mockito.*;

class VideoServiceTest {
    private final VideoRepository repository = mock(VideoRepository.class);
    private final VideoService service = new VideoService(repository);

    @Test
    void createVideo() {
        var request = new VideoRequest("Java", "https://example.org/java.mp4", 120);
        when(repository.save(any(Video.class))).thenAnswer(returnsFirstArg());

        var response = service.create(request);

        verify(repository).save(any(Video.class));
        assertThat(response.title()).isEqualTo(request.title());
        assertThat(response.url()).isEqualTo(request.url());
        assertThat(response.durationSeconds()).isEqualTo(120);
    }

    @Test
    void getMissingVideo() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getById(7L));
    }
}
