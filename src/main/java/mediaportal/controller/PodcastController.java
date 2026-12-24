package mediaportal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mediaportal.dto.PodcastRequest;
import mediaportal.dto.PodcastResponse;
import mediaportal.service.PodcastService;
import mediaportal.service.PopularityService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Подкасты")
@RequestMapping("/api/podcasts")
public class PodcastController {

    private final PodcastService service;
    private final PopularityService popularity;

    public PodcastController(PodcastService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @GetMapping
    @Operation(summary = "Получить список")
    public List<PodcastResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст")
    public PodcastResponse getById(@PathVariable Long id) {
        PodcastResponse response = service.getById(id);
        popularity.recordView("podcast", id);
        return response;
    }

    @PostMapping
    @Operation(summary = "Создать подкаст")
    @ResponseStatus(HttpStatus.CREATED)
    public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить подкаст",
            description = "Передайте весь список эпизодов. Эпизоды сопоставляются по номеру, пропущенные удаляются.")
    public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить подкаст")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
        popularity.remove("podcast", id);
    }
}
