package mediaportal.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import mediaportal.service.PopularityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Популярные материалы")
public class PopularityController {
    private final PopularityService service;

    public PopularityController(PopularityService service) {
        this.service = service;
    }

    @GetMapping("/api/popular")
    @Operation(summary = "Топ-10 материалов по просмотрам с начала дня по Москве")
    public List<PopularityService.PopularItem> getTop() {
        return service.getTop();
    }
}
