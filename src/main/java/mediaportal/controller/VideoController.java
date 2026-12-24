package mediaportal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mediaportal.dto.VideoRequest;
import mediaportal.dto.VideoResponse;
import mediaportal.service.VideoService;
import mediaportal.service.PopularityService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Видео")
@RequestMapping("/api/videos")
public class VideoController {

    private final VideoService service;
    private final PopularityService popularity;

    public VideoController(VideoService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @GetMapping
    @Operation(summary = "Получить список")
    public List<VideoResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить видео")
    public VideoResponse getById(@PathVariable Long id) {
        VideoResponse response = service.getById(id);
        popularity.recordView("video", id);
        return response;
    }

    @PostMapping
    @Operation(summary = "Создать видео")
    @ResponseStatus(HttpStatus.CREATED)
    public VideoResponse create(@Valid @RequestBody VideoRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить видео")
    public VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить видео")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
        popularity.remove("video", id);
    }
}
