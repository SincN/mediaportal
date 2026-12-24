package mediaportal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mediaportal.dto.ArticleRequest;
import mediaportal.dto.ArticleResponse;
import mediaportal.service.ArticleService;
import mediaportal.service.PopularityService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Статьи")
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService service;
    private final PopularityService popularity;

    public ArticleController(ArticleService service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @GetMapping
    @Operation(summary = "Получить список")
    public List<ArticleResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить статью")
    public ArticleResponse getById(@PathVariable Long id) {
        ArticleResponse response = service.getById(id);
        popularity.recordView("article", id);
        return response;
    }

    @PostMapping
    @Operation(summary = "Создать статью")
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить статью")
    public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить статью")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
        popularity.remove("article", id);
    }
}
