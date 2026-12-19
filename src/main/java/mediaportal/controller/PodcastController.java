package mediaportal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mediaportal.dto.PodcastRequest;
import mediaportal.dto.PodcastResponse;
import mediaportal.service.PodcastService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Подкасты")
@RequestMapping("/api/podcasts")
public class PodcastController {

    private final PodcastService service;

    public PodcastController(PodcastService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Получить список")
    public List<PodcastResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить подкаст")
    public PodcastResponse getById(@PathVariable Long id) {
        return service.getById(id);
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
    }
}
